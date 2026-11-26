package pe.stocklab.repone.inventory.acceptance;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import pe.stocklab.repone.inventory.application.eventhandlers.IntegrationEventHandler;
import pe.stocklab.repone.shared.security.JwtTokenService;

public class InventoryStepDefinitions {

  private static final UUID OWNER_ID = UUID.fromString("00000000-0000-4000-8000-000000000001");
  private static final Map<String, UUID> STORES =
      Map.of(
          "Bodega Rosa", UUID.fromString("00000000-0000-4000-8000-000000000101"),
          "Minimarket Don Jorge", UUID.fromString("00000000-0000-4000-8000-000000000102"));
  private static final ZoneId LIMA = ZoneId.of("America/Lima");

  @Autowired private TestRestTemplate rest;
  @Autowired private JwtTokenService tokenService;
  @Autowired private JdbcTemplate jdbcTemplate;
  @Autowired private ObjectMapper objectMapper;
  @Autowired private IntegrationEventHandler eventHandler;

  private String token;
  private UUID storeId;
  private ResponseEntity<String> response;
  private JsonNode originalSale;
  private int productsBefore;
  private final Map<String, UUID> productIds = new HashMap<>();
  private final List<Map<String, Object>> offlineSales = new ArrayList<>();
  private final Map<String, UUID> supplierIds = new HashMap<>();
  private final Map<String, String> receiptEvents = new HashMap<>();

  @Before
  public void cleanDatabase() {
    jdbcTemplate.execute(
        "TRUNCATE outbox, processed_events, receipt_applications, store_suppliers,"
            + " product_suppliers, movements, sale_lines, sales, lots, stocks, products CASCADE");
  }

  @Given("I am signed in as the owner of the store {string}")
  public void signedInAsOwner(String storeName) {
    storeId = STORES.get(storeName);
    token = tokenService.issue(OWNER_ID, "rosa.quispe@repone.pe", List.of(storeId)).value();
  }

  @Given("a product with sku {string} already exists in my store")
  public void productWithSkuExists(String sku) {
    ResponseEntity<String> created = post(productsPath(storeId), product("Leche Gloria 400g", sku, "4.20", 24));
    assertThat(created.getStatusCode().value()).isEqualTo(201);
    productsBefore = countProducts();
  }

  @Given("the product {string} has stock {int} in my store")
  public void productHasStock(String name, int stock) {
    ResponseEntity<String> created =
        post(productsPath(storeId), product(name, "SKU-" + productIds.size(), "4.20", stock));
    assertThat(created.getStatusCode().value()).isEqualTo(201);
    productIds.put(name, UUID.fromString(json(created).get("id").asText()));
  }

  @Given("I registered a sale with client sale id {string} for {int} units of {string}")
  public void registeredSale(String clientSaleLabel, int units, String name) {
    ResponseEntity<String> first = post(salesPath(), sale(clientSaleId(clientSaleLabel), name, units));
    assertThat(first.getStatusCode().value()).isEqualTo(201);
    originalSale = json(first);
  }

  @When("I register the product {string} with sku {string}, price {double} and stock {int}")
  public void registerProduct(String name, String sku, double price, int stock) {
    response = post(productsPath(storeId), product(name, sku, String.valueOf(price), stock));
  }

  @When("I register another product with sku {string}")
  public void registerAnotherProduct(String sku) {
    response = post(productsPath(storeId), product("Leche Gloria 1L", sku, "6.50", 10));
  }

  @When("I register a sale with {int} units of {string}")
  public void registerSale(int units, String name) {
    response = post(salesPath(), sale(UUID.randomUUID(), name, units));
  }

  @When("I send the sale with client sale id {string} again")
  public void sendSaleAgain(String clientSaleLabel) {
    response =
        post(salesPath(), sale(clientSaleId(clientSaleLabel), productIds.keySet().iterator().next(), 2));
  }

  @When("I request the products of the store {string}")
  public void requestProductsOfStore(String storeName) {
    response = get(productsPath(STORES.get(storeName)));
  }

  @When("I register the product {string} in the store {string}")
  public void registerProductInStore(String name, String storeName) {
    response = post(productsPath(STORES.get(storeName)), product(name, "OTHER-1", "1.00", 1));
  }

  @Given("I synced {int} offline sales of {int} units of {string}")
  public void syncedOfflineSales(int count, int units, String name) {
    syncOfflineSales(count, units, name);
    assertThat(response.getStatusCode().value()).isEqualTo(200);
  }

  @When("I sync {int} offline sales of {int} units of {string}")
  public void syncOfflineSales(int count, int units, String name) {
    offlineSales.clear();
    for (int i = 0; i < count; i++) {
      offlineSales.add(sale(UUID.randomUUID(), name, units));
    }
    response = post(salesPath() + "/sync", Map.of("sales", offlineSales));
  }

  @When("I sync the same offline sales again")
  public void syncSameOfflineSalesAgain() {
    response = post(salesPath() + "/sync", Map.of("sales", offlineSales));
  }

  @Then("{int} sales are synced and {int} are in conflict")
  public void salesAreSynced(int synced, int conflicts) {
    assertThat(response.getStatusCode().value()).isEqualTo(200);
    JsonNode body = json(response);
    assertThat(body.get("synced").asInt()).isEqualTo(synced);
    assertThat(body.get("conflicts").asInt()).isEqualTo(conflicts);
  }

  @Then("the product appears in my product list")
  public void productAppearsInList() {
    assertThat(response.getStatusCode().value()).isEqualTo(201);
    String sku = json(response).get("sku").asText();
    JsonNode page = json(get(productsPath(storeId)));
    assertThat(page.get("content").findValuesAsText("sku")).contains(sku);
  }

  @Then("its stock is {int}")
  public void itsStockIs(int stock) {
    assertThat(json(response).get("quantity").asInt()).isEqualTo(stock);
  }

  @Then("I receive a conflict error")
  public void receiveConflict() {
    assertThat(response.getStatusCode().value()).isEqualTo(409);
    assertThat(json(response).get("correlationId").asText()).isNotBlank();
  }

  @Then("I receive a not found error")
  public void receiveNotFound() {
    assertThat(response.getStatusCode().value()).isEqualTo(404);
    assertThat(json(response).get("code").asText()).isEqualTo("RESOURCE_NOT_FOUND");
  }

  @Then("the product list does not change")
  public void productListDoesNotChange() {
    assertThat(countProducts()).isEqualTo(productsBefore);
  }

  @Then("the sale is confirmed")
  public void saleIsConfirmed() {
    assertThat(response.getStatusCode().value()).isEqualTo(201);
    JsonNode sale = json(response);
    assertThat(sale.get("status").asText()).isEqualTo("CONFIRMED");
    assertThat(sale.get("total").decimalValue()).isEqualByComparingTo("8.40");
  }

  @Then("the stock of {string} is {int}")
  public void stockOfProductIs(String name, int stock) {
    JsonNode page = json(get(productsPath(storeId) + "?query=" + name));
    assertThat(page.get("content").get(0).get("quantity").asInt()).isEqualTo(stock);
  }

  @Then("I receive the original confirmation")
  public void receiveOriginalConfirmation() {
    assertThat(response.getStatusCode().value()).isEqualTo(200);
    assertThat(json(response).get("saleId")).isEqualTo(originalSale.get("saleId"));
  }

  @Then("the sale is stored in the outbox for the other services")
  public void saleIsInOutbox() {
    String saleId = json(response).get("saleId").asText();
    Integer events =
        jdbcTemplate.queryForObject(
            "SELECT count(*) FROM outbox WHERE event_type = 'SaleRegistered' AND aggregate_id = ?::uuid",
            Integer.class,
            saleId);
    assertThat(events).isEqualTo(1);
  }

  @When("I upload a catalog file with these rows:")
  public void uploadCatalog(DataTable table) {
    StringBuilder csv = new StringBuilder();
    for (List<String> row : table.asLists()) {
      csv.append(String.join(";", row.stream().map(cell -> cell == null ? "" : cell).toList()));
      csv.append('\n');
    }
    MultiValueMap<String, Object> form = new LinkedMultiValueMap<>();
    form.add(
        "file",
        new ByteArrayResource(csv.toString().getBytes(StandardCharsets.UTF_8)) {
          @Override
          public String getFilename() {
            return "catalogo.csv";
          }
        });
    HttpHeaders headers = new HttpHeaders();
    headers.setContentType(MediaType.MULTIPART_FORM_DATA);
    headers.setBearerAuth(token);
    response =
        rest.exchange(
            productsPath(storeId) + "/imports",
            HttpMethod.POST,
            new HttpEntity<>(form, headers),
            String.class);
  }

  @Then("{int} products are created and {int} rows fail")
  public void productsAreCreated(int created, int failed) {
    assertThat(response.getStatusCode().value()).isEqualTo(200);
    JsonNode body = json(response);
    assertThat(body.get("created").asInt()).isEqualTo(created);
    assertThat(body.get("failed").asInt()).isEqualTo(failed);
  }

  @Then("row {int} fails with {string}")
  public void rowFailsWith(int row, String message) {
    JsonNode errors = json(response).get("errors");
    List<String> messages = new ArrayList<>();
    errors.forEach(
        error -> {
          if (error.get("row").asInt() == row) {
            messages.add(error.get("message").asText());
          }
        });
    assertThat(messages).anySatisfy(text -> assertThat(text).contains(message));
  }

  @When("I register a lot of {int} units of {string} that expires in {int} days")
  public void registerLot(int units, String name, int days) {
    response =
        post(
            productsPath(storeId) + "/" + productIds.get(name) + "/lots",
            Map.of("expiresOn", LocalDate.now(LIMA).plusDays(days).toString(), "quantity", units));
  }

  @Given("a lot of {int} units of {string} expires in {int} days")
  public void lotExpires(int units, String name, int days) {
    registerLot(units, name, days);
    assertThat(response.getStatusCode().value()).isEqualTo(201);
  }

  @Then("the lot is registered")
  public void lotIsRegistered() {
    assertThat(response.getStatusCode().value()).isEqualTo(201);
  }

  @Then("the products about to expire are:")
  public void productsAboutToExpire(DataTable expected) {
    JsonNode lots = json(get("/api/v1/stores/" + storeId + "/lots?expiringWithinDays=30"));
    List<List<String>> actual = new ArrayList<>();
    lots.forEach(
        lot ->
            actual.add(
                List.of(
                    lot.get("productName").asText(),
                    lot.get("remainingQuantity").asText(),
                    lot.get("daysToExpire").asText())));
    assertThat(actual).isEqualTo(expected.asLists().subList(1, expected.height()));
  }

  @When("I request the summary of today")
  public void requestSummaryOfToday() {
    response = get(salesPath() + "/summary");
  }

  @Then("the summary shows {int} sales, {int} units and a total of {string}")
  public void summaryShows(int sales, int units, String total) {
    assertThat(response.getStatusCode().value()).isEqualTo(200);
    JsonNode body = json(response);
    assertThat(body.get("salesCount").asInt()).isEqualTo(sales);
    assertThat(body.get("unitsSold").asInt()).isEqualTo(units);
    assertThat(body.get("total").decimalValue()).isEqualByComparingTo(total);
  }

  @When("the receipt {string} of {int} units of {string} is confirmed")
  public void receiptIsConfirmed(String receipt, int units, String name) {
    String event =
        envelope(
            "ReceiptConfirmed",
            Map.of(
                "storeId", storeId,
                "orderId", UUID.randomUUID(),
                "receiptId", clientSaleId(receipt),
                "receivedAt", Instant.now().toString(),
                "lines", List.of(Map.of("productId", productIds.get(name), "quantity", units))));
    receiptEvents.put(receipt, event);
    eventHandler.handle(event);
  }

  @When("the same event of the receipt {string} is delivered again")
  public void sameReceiptEventAgain(String receipt) {
    eventHandler.handle(receiptEvents.get(receipt));
  }

  @Given("the supplier {string} is linked to my store")
  public void supplierIsLinked(String supplier) {
    UUID supplierId = UUID.nameUUIDFromBytes(supplier.getBytes(StandardCharsets.UTF_8));
    supplierIds.put(supplier, supplierId);
    eventHandler.handle(
        envelope(
            "SupplierLinked",
            Map.of(
                "storeId", storeId,
                "supplierId", supplierId,
                "name", supplier,
                "contact", "Carla Mendoza",
                "phone", "51987654321",
                "registered", true,
                "authorized", true)));
  }

  @When("I assign the supplier {string} to {string}")
  public void assignSupplier(String supplier, String name) {
    UUID supplierId =
        supplierIds.getOrDefault(
            supplier, UUID.nameUUIDFromBytes(supplier.getBytes(StandardCharsets.UTF_8)));
    response =
        exchange(
            HttpMethod.PUT,
            productsPath(storeId) + "/" + productIds.get(name) + "/supplier",
            Map.of("supplierId", supplierId));
  }

  @Then("the product shows the supplier {string}")
  public void productShowsSupplier(String supplier) {
    assertThat(response.getStatusCode().value()).isEqualTo(200);
    assertThat(json(response).get("supplierId").asText())
        .isEqualTo(supplierIds.get(supplier).toString());
  }

  @Then("the {string} event is stored in the outbox for the other services")
  public void eventIsInOutbox(String type) {
    Integer events =
        jdbcTemplate.queryForObject(
            "SELECT count(*) FROM outbox WHERE event_type = ?", Integer.class, type);
    assertThat(events).isPositive();
  }

  @Then("I receive the error {string}")
  public void receiveError(String code) {
    assertThat(response.getStatusCode().is4xxClientError()).isTrue();
    assertThat(json(response).get("code").asText()).isEqualTo(code);
  }

  private String envelope(String type, Map<String, Object> payload) {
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

  private String productsPath(UUID store) {
    return "/api/v1/stores/" + store + "/products";
  }

  private String salesPath() {
    return "/api/v1/stores/" + storeId + "/sales";
  }

  private Map<String, Object> product(String name, String sku, String price, int stock) {
    return Map.of(
        "sku", sku, "name", name, "price", price, "initialStock", stock, "reorderPoint", 2);
  }

  private Map<String, Object> sale(UUID clientSaleId, String productName, int units) {
    return Map.of(
        "clientSaleId", clientSaleId,
        "soldAt", OffsetDateTime.now().toString(),
        "lines",
            List.of(
                Map.of(
                    "productId", productIds.get(productName),
                    "quantity", units,
                    "unitPrice", "4.20")));
  }

  private static UUID clientSaleId(String label) {
    return UUID.nameUUIDFromBytes(label.getBytes(StandardCharsets.UTF_8));
  }

  private int countProducts() {
    return jdbcTemplate.queryForObject("SELECT count(*) FROM products", Integer.class);
  }

  private ResponseEntity<String> post(String path, Object body) {
    return exchange(HttpMethod.POST, path, body);
  }

  private ResponseEntity<String> exchange(HttpMethod method, String path, Object body) {
    return rest.exchange(path, method, new HttpEntity<>(body, headers()), String.class);
  }

  private ResponseEntity<String> get(String path) {
    return rest.exchange(path, HttpMethod.GET, new HttpEntity<>(headers()), String.class);
  }

  private HttpHeaders headers() {
    HttpHeaders headers = new HttpHeaders();
    headers.setContentType(MediaType.APPLICATION_JSON);
    headers.setBearerAuth(token);
    return headers;
  }

  private JsonNode json(ResponseEntity<String> entity) {
    try {
      return objectMapper.readTree(entity.getBody());
    } catch (Exception e) {
      throw new IllegalStateException("Response is not JSON: " + entity.getBody(), e);
    }
  }
}
