package pe.stocklab.repone.analytics.acceptance;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import pe.stocklab.repone.analytics.application.eventhandlers.RotationEventHandler;
import pe.stocklab.repone.shared.security.JwtTokenService;

public class RotationStepDefinitions {

  private static final UUID EXECUTIVE_ID = UUID.fromString("00000000-0000-4000-8000-000000000003");
  private static final BigDecimal UNIT_PRICE = new BigDecimal("11.90");

  @Autowired private TestRestTemplate rest;
  @Autowired private JwtTokenService tokenService;
  @Autowired private JdbcTemplate jdbcTemplate;
  @Autowired private ObjectMapper objectMapper;
  @Autowired private RotationEventHandler eventHandler;

  private String token;
  private ResponseEntity<String> response;
  private String lastSaleEvent;
  private final Map<String, UUID> stores = new HashMap<>();
  private final Map<String, UUID> suppliers = new HashMap<>();
  private final Map<String, UUID> products = new HashMap<>();

  @Before
  public void cleanDatabase() {
    jdbcTemplate.execute(
        "TRUNCATE processed_events, rotation_daily, supplier_stores, products, stores");
  }

  @Given("the stores of the platform are known:")
  public void storesAreKnown(DataTable table) {
    for (Map<String, String> row : table.asMaps()) {
      UUID storeId = storeId(row.get("store"));
      deliver(
          event(
              "StoreRegistered",
              storeId,
              Map.of("storeId", storeId, "name", row.get("store"), "zone", row.get("zone"))));
    }
  }

  @Given("{string} sells these products:")
  public void supplierSellsProducts(String supplierName, DataTable table) {
    for (Map<String, String> row : table.asMaps()) {
      UUID storeId = storeId(row.get("store"));
      UUID productId = productId(row.get("store"), row.get("product"));
      int stock = Integer.parseInt(row.get("stock"));
      Map<String, Object> product = new HashMap<>();
      product.put("storeId", storeId);
      product.put("productId", productId);
      product.put("sku", sku(row.get("product")));
      product.put("barcode", null);
      product.put("name", row.get("product"));
      product.put("price", UNIT_PRICE);
      product.put("quantity", stock);
      product.put("reorderPoint", Integer.parseInt(row.get("reorderPoint")));
      product.put("supplierId", null);
      deliver(event("ProductRegistered", storeId, product));
      deliver(
          event(
              "ProductSupplierAssigned",
              storeId,
              Map.of(
                  "storeId",
                  storeId,
                  "productId",
                  productId,
                  "supplierId",
                  supplierId(supplierName))));
    }
  }

  @Given("{string} and {string} authorized {string}")
  public void storesAuthorized(String firstStore, String secondStore, String supplierName) {
    for (String store : List.of(firstStore, secondStore)) {
      UUID storeId = storeId(store);
      deliver(
          event(
              "SupplierLinked",
              storeId,
              Map.of(
                  "storeId", storeId,
                  "supplierId", supplierId(supplierName),
                  "name", supplierName,
                  "contact", "Carla Mendoza",
                  "phone", "51987654321",
                  "registered", true,
                  "authorized", true)));
    }
  }

  @Given("these sales happened in the last weeks:")
  public void salesHappened(DataTable table) {
    for (Map<String, String> row : table.asMaps()) {
      sale(
          row.get("store"),
          row.get("product"),
          Integer.parseInt(row.get("units")),
          Integer.parseInt(row.get("daysAgo")));
    }
  }

  @Given("a sale of {int} units of {string} in {string} arrives before the product is announced")
  public void saleBeforeProduct(int units, String product, String store) {
    sale(store, product, units, 2);
  }

  @Given("the last sale event is delivered again")
  public void lastSaleDeliveredAgain() {
    deliver(lastSaleEvent);
  }

  @Given("I am signed in as an executive of {string}")
  public void signedInAsExecutive(String supplierName) {
    token =
        tokenService
            .issue(
                EXECUTIVE_ID,
                "carla.mendoza@limanorte.pe",
                List.of(),
                List.of(supplierId(supplierName)))
            .value();
  }

  @When("I open the rotation panel for the last {int} weeks")
  public void openRotationPanel(int weeks) {
    UUID supplierId = tokenService.parse(token).supplierIds().iterator().next();
    response = get("/api/v1/suppliers/" + supplierId + "/rotation?weeks=" + weeks);
  }

  @When("I open the rotation panel of {string}")
  public void openRotationPanelOf(String supplierName) {
    response = get("/api/v1/suppliers/" + supplierId(supplierName) + "/rotation");
  }

  @Then("the zone {string} sold {int} units, {double} per week, in {int} store(s)")
  public void zoneSold(String zone, int units, double weekly, int storeCount) {
    JsonNode found = zone(zone);
    assertThat(found).as("zone %s", zone).isNotNull();
    assertThat(found.get("unitsSold").asInt()).isEqualTo(units);
    assertThat(found.get("weeklyUnits").decimalValue())
        .isEqualByComparingTo(BigDecimal.valueOf(weekly));
    assertThat(found.get("stores").asInt()).isEqualTo(storeCount);
  }

  @Then("the product {string} sold {int} units in the network")
  public void productSold(String product, int units) {
    JsonNode products = panel().get("products");
    assertThat(products.size()).isEqualTo(1);
    assertThat(products.get(0).get("productName").asText()).isEqualTo(product);
    assertThat(products.get(0).get("unitsSold").asInt()).isEqualTo(units);
  }

  @Then("the panel does not include {string}")
  public void panelDoesNotInclude(String store) {
    assertThat(panel().get("storesAtRisk").findValuesAsText("storeName")).doesNotContain(store);
  }

  @Then("the stores at risk are, in order:")
  public void storesAtRiskInOrder(DataTable table) {
    JsonNode risks = panel().get("storesAtRisk");
    List<Map<String, String>> expected = table.asMaps();
    assertThat(risks.size()).isEqualTo(expected.size());
    for (int i = 0; i < expected.size(); i++) {
      Map<String, String> row = expected.get(i);
      JsonNode risk = risks.get(i);
      assertThat(risk.get("storeName").asText()).isEqualTo(row.get("store"));
      assertThat(risk.get("productName").asText()).isEqualTo(row.get("product"));
      assertThat(risk.get("stock").asInt()).isEqualTo(Integer.parseInt(row.get("stock")));
      String cover = row.get("daysOfCover");
      if (cover == null || cover.isBlank()) {
        assertThat(risk.get("daysOfCover").isNull()).isTrue();
      } else {
        assertThat(risk.get("daysOfCover").decimalValue()).isEqualByComparingTo(cover);
      }
    }
  }

  @Then("I receive a not found error")
  public void receiveNotFound() {
    assertThat(response.getStatusCode().value()).isEqualTo(404);
    assertThat(json(response).get("code").asText()).isEqualTo("RESOURCE_NOT_FOUND");
  }

  private void sale(String store, String product, int units, int daysAgo) {
    UUID storeId = storeId(store);
    lastSaleEvent =
        event(
            "SaleRegistered",
            storeId,
            Map.of(
                "saleId", UUID.randomUUID(),
                "storeId", storeId,
                "clientSaleId", UUID.randomUUID(),
                "soldAt", Instant.now().minus(Duration.ofDays(daysAgo)).toString(),
                "total", UNIT_PRICE.multiply(BigDecimal.valueOf(units)),
                "lines",
                    List.of(
                        Map.of(
                            "productId", productId(store, product),
                            "quantity", units,
                            "unitPrice", UNIT_PRICE))));
    deliver(lastSaleEvent);
  }

  private JsonNode panel() {
    assertThat(response.getStatusCode().value()).isEqualTo(200);
    return json(response);
  }

  private JsonNode zone(String zone) {
    for (JsonNode node : panel().get("zones")) {
      if (node.get("zone").asText().equals(zone)) {
        return node;
      }
    }
    return null;
  }

  private UUID storeId(String name) {
    return stores.computeIfAbsent(name, ignored -> UUID.randomUUID());
  }

  private UUID supplierId(String name) {
    return suppliers.computeIfAbsent(name, ignored -> UUID.randomUUID());
  }

  private UUID productId(String store, String product) {
    return products.computeIfAbsent(store + "|" + product, ignored -> UUID.randomUUID());
  }

  private static String sku(String product) {
    return product.toUpperCase(Locale.ROOT).replaceAll("[^A-Z0-9]+", "-");
  }

  private String event(String type, UUID storeId, Map<String, Object> payload) {
    try {
      return objectMapper.writeValueAsString(
          Map.of(
              "eventId", UUID.randomUUID(),
              "schemaVersion", 1,
              "eventType", type,
              "storeId", storeId,
              "occurredAt", Instant.now().toString(),
              "payload", payload));
    } catch (Exception e) {
      throw new IllegalStateException(e);
    }
  }

  private void deliver(String message) {
    eventHandler.handle(message);
  }

  private ResponseEntity<String> get(String path) {
    HttpHeaders headers = new HttpHeaders();
    headers.setBearerAuth(token);
    return rest.exchange(path, HttpMethod.GET, new HttpEntity<>(headers), String.class);
  }

  private JsonNode json(ResponseEntity<String> entity) {
    try {
      return objectMapper.readTree(entity.getBody());
    } catch (Exception e) {
      throw new IllegalStateException("Response is not JSON: " + entity.getBody(), e);
    }
  }
}
