package pe.stocklab.repone.replenishment.acceptance;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.nio.charset.StandardCharsets;
import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.StreamSupport;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import pe.stocklab.repone.replenishment.application.eventhandlers.IntegrationEventDispatcher;
import pe.stocklab.repone.shared.security.JwtTokenService;

public class ReplenishmentStepDefinitions {

  private static final UUID OWNER_ID = UUID.fromString("00000000-0000-4000-8000-000000000001");
  private static final ZoneId LIMA = ZoneId.of("America/Lima");
  private static final Map<String, UUID> STORES =
      Map.of(
          "Bodega Rosa", UUID.fromString("00000000-0000-4000-8000-000000000101"),
          "Minimarket Don Jorge", UUID.fromString("00000000-0000-4000-8000-000000000102"));

  @Autowired private TestRestTemplate rest;
  @Autowired private JwtTokenService tokenService;
  @Autowired private JdbcTemplate jdbcTemplate;
  @Autowired private ObjectMapper objectMapper;
  @Autowired private IntegrationEventDispatcher dispatcher;

  private String token;
  private UUID storeId;
  private ResponseEntity<String> response;
  private UUID orderId;
  private final Map<String, Integer> reorderPoints = new HashMap<>();

  @Before
  public void cleanDatabase() {
    jdbcTemplate.execute(
        "TRUNCATE receipt_lines, receipts, order_lines, orders, suggestion_adjustments,"
            + " recommendations, alerts, devices, lots, daily_sales, product_metrics,"
            + " store_suppliers, store_settings, outbox, processed_events CASCADE");
  }

  // Background and events from the other services

  @Given("I am signed in as the owner of the store {string}")
  public void signedInAsOwner(String storeName) {
    storeId = STORES.get(storeName);
    token = tokenService.issue(OWNER_ID, "rosa.quispe@repone.pe", List.of(storeId)).value();
  }

  @Given("the supplier {string} is linked to my store and registered on the platform")
  public void registeredSupplier(String name) {
    linkSupplier(name, null, true);
  }

  @Given(
      "the supplier {string} is linked to my store with phone {string} and not registered on the"
          + " platform")
  public void unregisteredSupplier(String name, String phone) {
    linkSupplier(name, phone, false);
  }

  @Given("the product {string} of {string} has stock {int} and reorder point {int}")
  public void productOfSupplier(String name, String supplier, int stock, int reorderPoint) {
    registerProduct(name, supplierId(supplier), stock, reorderPoint);
  }

  @Given("the product {string} without supplier has stock {int} and reorder point {int}")
  public void productWithoutSupplier(String name, int stock, int reorderPoint) {
    registerProduct(name, null, stock, reorderPoint);
  }

  @Given("{string} sold {int} units per week during the last {int} weeks")
  public void soldPerWeek(String name, int units, int weeks) {
    LocalDate weekStart =
        LocalDate.now(LIMA).with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
    for (int week = 1; week <= weeks; week++) {
      Instant soldAt =
          weekStart.minusWeeks(week).plusDays(2).atTime(12, 0).atZone(LIMA).toInstant();
      Map<String, Object> payload = new HashMap<>();
      payload.put("saleId", UUID.randomUUID());
      payload.put("storeId", storeId);
      payload.put("clientSaleId", UUID.randomUUID());
      payload.put("soldAt", soldAt.toString());
      payload.put("total", units * 4.20);
      payload.put(
          "lines",
          List.of(Map.of("productId", productId(name), "quantity", units, "unitPrice", 4.20)));
      deliver(UUID.randomUUID(), "SaleRegistered", payload);
    }
  }

  @When("the stock of {string} changes to {int}")
  public void stockChanges(String name, int quantity) {
    deliver(UUID.randomUUID(), "StockChanged", stockChanged(name, quantity));
  }

  @When("the same stock change of {string} to {int} is delivered twice")
  public void sameStockChangeTwice(String name, int quantity) {
    UUID eventId = UUID.randomUUID();
    deliver(eventId, "StockChanged", stockChanged(name, quantity));
    deliver(eventId, "StockChanged", stockChanged(name, quantity));
  }

  @When("a lot of {int} units of {string} that expires in {int} days is registered")
  public void lotRegistered(int units, String name, int days) {
    Map<String, Object> payload = new HashMap<>();
    payload.put("storeId", storeId);
    payload.put("productId", productId(name));
    payload.put("lotId", UUID.randomUUID());
    payload.put("expiresOn", LocalDate.now(LIMA).plusDays(days).toString());
    payload.put("remainingQuantity", units);
    deliver(UUID.randomUUID(), "LotRegistered", payload);
  }

  @When("the distributor accepts the order")
  public void distributorAccepts() {
    Map<String, Object> payload = new HashMap<>();
    payload.put("storeId", storeId);
    payload.put("orderId", orderId);
    payload.put("supplierId", supplierId("Distribuidora Lima Norte"));
    payload.put("acceptedAt", Instant.now().toString());
    deliver(UUID.randomUUID(), "PurchaseRequestAccepted", payload);
  }

  // Suggestions

  @Given("{int} units of {string} are already ordered and not received")
  public void alreadyOrdered(int units, String name) {
    generatedAndSent(units, name);
  }

  @When("I request the replenishment suggestions")
  public void requestSuggestions() {
    response = get("/api/v1/stores/" + storeId + "/recommendations");
  }

  @When("I request the replenishment suggestions of the store {string}")
  public void requestSuggestionsOfStore(String storeName) {
    response = get("/api/v1/stores/" + STORES.get(storeName) + "/recommendations");
  }

  @When("I change the quantity of {string} to {int}")
  public void changeQuantity(String name, int quantity) {
    response =
        rest.exchange(
            "/api/v1/stores/" + storeId + "/recommendations/" + productId(name) + "/adjustment",
            HttpMethod.PUT,
            new HttpEntity<>(Map.of("approvedQuantity", quantity), headers()),
            String.class);
  }

  @Given("I changed the quantity of {string} to {int}")
  public void changedQuantity(String name, int quantity) {
    changeQuantity(name, quantity);
    assertThat(response.getStatusCode().value()).isEqualTo(200);
  }

  @Then("the suggestion for {string} is {int} units")
  public void suggestionIs(String name, int quantity) {
    JsonNode suggestion = suggestionOf(name);
    assertThat(suggestion.get("status").asText()).isEqualTo("READY");
    assertThat(suggestion.get("suggestedQuantity").asInt()).isEqualTo(quantity);
  }

  @Then("the explanation of {string} is {string}")
  public void explanationIs(String name, String explanation) {
    assertThat(suggestionOf(name).get("explanation").asText()).isEqualTo(explanation);
  }

  @Then("{string} is learning with the explanation {string}")
  public void isLearning(String name, String explanation) {
    JsonNode suggestion = suggestionOf(name);
    assertThat(suggestion.get("status").asText()).isEqualTo("LEARNING");
    assertThat(suggestion.get("suggestedQuantity").asInt()).isZero();
    assertThat(suggestion.get("explanation").asText()).isEqualTo(explanation);
  }

  @Then("the approved quantity of {string} is {int}")
  public void approvedQuantityIs(String name, int quantity) {
    JsonNode suggestion = suggestionOf(name);
    assertThat(suggestion.get("adjusted").asBoolean()).isTrue();
    assertThat(suggestion.get("approvedQuantity").asInt()).isEqualTo(quantity);
  }

  @Then("the adjustment keeps the original quantity {int} and the approved quantity {int}")
  public void adjustmentIsKept(int original, int approved) {
    Map<String, Object> row =
        jdbcTemplate.queryForMap(
            "SELECT original_quantity, approved_quantity, actor_user_id FROM suggestion_adjustments"
                + " WHERE cleared_at IS NULL");
    assertThat(row.get("original_quantity")).isEqualTo(original);
    assertThat(row.get("approved_quantity")).isEqualTo(approved);
    assertThat(row.get("actor_user_id")).isEqualTo(OWNER_ID);
  }

  // Orders

  @When("I generate the order with {int} units of {string} and {int} units of {string}")
  public void generateTwoProducts(int units, String name, int otherUnits, String otherName) {
    response =
        post(
            ordersPath(),
            Map.of(
                "lines",
                List.of(
                    Map.of("productId", productId(name), "quantity", units),
                    Map.of("productId", productId(otherName), "quantity", otherUnits))));
  }

  @When("I generate the order with {int} units of {string}")
  public void generateOrder(int units, String name) {
    response =
        post(
            ordersPath(),
            Map.of("lines", List.of(Map.of("productId", productId(name), "quantity", units))));
  }

  @Given("I generated an order with {int} units of {string}")
  public void generatedOrder(int units, String name) {
    generateOrder(units, name);
    assertThat(response.getStatusCode().value()).isEqualTo(201);
    orderId = UUID.fromString(json(response).get(0).get("id").asText());
  }

  @Given("I generated and sent an order with {int} units of {string}")
  public void generatedAndSent(int units, String name) {
    generatedOrder(units, name);
    sendOrder();
    assertThat(response.getStatusCode().value()).isEqualTo(200);
  }

  @When("I send the order")
  public void sendOrder() {
    response = post(ordersPath() + "/" + orderId + "/sending", Map.of());
  }

  @When("I receive {int} units of {string}")
  public void receive(int units, String name) {
    response = receipt(UUID.randomUUID(), units, name);
  }

  @Given("I received {int} units of {string} with the receipt {string}")
  public void received(int units, String name, String receiptLabel) {
    response = receipt(label(receiptLabel), units, name);
    assertThat(response.getStatusCode().value()).isEqualTo(201);
    acknowledgeReceipt();
  }

  @When("I send the receipt {string} again with {int} units of {string}")
  public void receiptAgain(String receiptLabel, int units, String name) {
    response = receipt(label(receiptLabel), units, name);
  }

  @When("I request the orders of the store {string}")
  public void requestOrdersOfStore(String storeName) {
    response = get("/api/v1/stores/" + STORES.get(storeName) + "/orders");
  }

  @Then("{int} draft orders are created, one per supplier")
  public void draftOrdersCreated(int count) {
    assertThat(response.getStatusCode().value()).isEqualTo(201);
    JsonNode orders = json(response);
    assertThat(orders.size()).isEqualTo(count);
    assertThat(orders.findValuesAsText("supplierId")).doesNotHaveDuplicates();
    orders.forEach(order -> assertThat(order.get("status").asText()).isEqualTo("DRAFT"));
  }

  @Then("I am asked to assign a supplier to {string}")
  public void askedToAssignSupplier(String name) {
    assertThat(response.getStatusCode().value()).isEqualTo(422);
    JsonNode error = json(response);
    assertThat(error.get("code").asText()).isEqualTo("PRODUCTS_WITHOUT_SUPPLIER");
    assertThat(error.get("message").asText()).contains(name);
  }

  @Then("the order is sent through the platform")
  public void sentThroughPlatform() {
    assertThat(response.getStatusCode().value()).isEqualTo(200);
    JsonNode result = json(response);
    assertThat(result.get("channel").asText()).isEqualTo("PLATFORM");
    assertThat(result.get("whatsappUrl").isNull()).isTrue();
    assertThat(result.get("order").get("status").asText()).isEqualTo("SENT");
    assertThat(result.get("order").get("supplierRegistered").asBoolean()).isTrue();
  }

  @Then("I can share it by WhatsApp with the number {string}")
  public void shareByWhatsApp(String phone) {
    assertThat(response.getStatusCode().value()).isEqualTo(200);
    JsonNode result = json(response);
    assertThat(result.get("channel").asText()).isEqualTo("WHATSAPP");
    assertThat(result.get("whatsappUrl").asText()).startsWith("https://wa.me/" + phone + "?text=");
    assertThat(result.get("message").asText()).contains("Galletas Soda 6 unid.");
    assertThat(result.get("order").get("status").asText()).isEqualTo("SENT");
  }

  @Then("the event {string} of the order is stored in the outbox")
  public void eventStored(String type) {
    assertThat(countEvents(type)).isEqualTo(1);
  }

  @Then("the event {string} of the order is stored {int} times in the outbox")
  public void eventStoredTimes(String type, int times) {
    assertThat(countEvents(type)).isEqualTo(times);
  }

  @Then("no {string} event of the order is stored in the outbox")
  public void noEventStored(String type) {
    assertThat(countEvents(type)).isZero();
  }

  @Then("the receipt is pending inventory confirmation")
  public void receiptPending() {
    assertThat(response.getStatusCode().value()).isEqualTo(201);
    var receipts = json(response).get("receipts");
    assertThat(receipts.get(receipts.size() - 1).get("status").asText()).isEqualTo("PENDING");
  }

  @When("inventory confirms the receipt")
  public void acknowledgeReceipt() {
    var receipts = json(response).get("receipts");
    String id = receipts.get(receipts.size() - 1).get("receiptId").asText();
    deliver(UUID.randomUUID(), "ReceiptApplied", Map.of("storeId", storeId, "orderId", orderId, "receiptId", id));
    response = get(ordersPath() + "/" + orderId);
  }

  @Then("the order is {string} with {int} units pending of {string}")
  public void orderIsWithPending(String status, int pending, String name) {
    assertThat(response.getStatusCode().value()).isEqualTo(200);
    assertOrder(json(response), status, pending, name);
  }

  @Then("I receive the same order with {int} units pending of {string}")
  public void sameOrder(int pending, String name) {
    assertThat(response.getStatusCode().value()).isEqualTo(200);
    assertOrder(json(response), "PARTIALLY_RECEIVED", pending, name);
    assertThat(json(response).get("receipts").size()).isEqualTo(1);
  }

  @Then("the order is {string}")
  public void orderIs(String status) {
    JsonNode order = json(get(ordersPath() + "/" + orderId));
    assertThat(order.get("status").asText()).isEqualTo(status);
  }

  @Then("it appears in my order history with the status {string}")
  public void appearsInHistory(String status) {
    JsonNode history = json(get(ordersPath()));
    JsonNode order =
        StreamSupport.stream(history.spliterator(), false)
            .filter(node -> node.get("id").asText().equals(orderId.toString()))
            .findFirst()
            .orElseThrow();
    assertThat(order.get("status").asText()).isEqualTo(status);
    assertThat(order.get("supplierName").asText()).isEqualTo("Distribuidora Lima Norte");
    assertThat(order.get("total").decimalValue()).isEqualByComparingTo("142.80");
  }

  @Then("I receive a conflict error with the code {string}")
  public void conflictWithCode(String code) {
    assertThat(response.getStatusCode().value()).isEqualTo(409);
    assertThat(json(response).get("code").asText()).isEqualTo(code);
  }

  @Then("I receive a not found error")
  public void receiveNotFound() {
    assertThat(response.getStatusCode().value()).isEqualTo(404);
    assertThat(json(response).get("code").asText()).isEqualTo("RESOURCE_NOT_FOUND");
  }

  // Alerts

  @Then("I have {int} {string} alert(s)")
  public void alertsOfType(int count, String type) {
    assertThat(alertsOf(type)).hasSize(count);
  }

  @Then("the newest {string} alert says {string}")
  public void newestAlertSays(String type, String message) {
    assertThat(alertsOf(type).get(0).get("message").asText()).isEqualTo(message);
  }

  // Helpers

  private void linkSupplier(String name, String phone, boolean registered) {
    Map<String, Object> payload = new HashMap<>();
    payload.put("storeId", storeId);
    payload.put("supplierId", supplierId(name));
    payload.put("name", name);
    payload.put("contact", "Ventas");
    payload.put("phone", phone);
    payload.put("registered", registered);
    payload.put("authorized", true);
    deliver(UUID.randomUUID(), "SupplierLinked", payload);
  }

  private void registerProduct(String name, UUID supplierId, int stock, int reorderPoint) {
    reorderPoints.put(name, reorderPoint);
    Map<String, Object> payload = new HashMap<>();
    payload.put("storeId", storeId);
    payload.put("productId", productId(name));
    payload.put("sku", "SKU-" + Math.abs(name.hashCode()));
    payload.put("barcode", null);
    payload.put("name", name);
    payload.put("price", 11.90);
    payload.put("quantity", stock);
    payload.put("reorderPoint", reorderPoint);
    payload.put("supplierId", supplierId);
    deliver(UUID.randomUUID(), "ProductRegistered", payload);
  }

  private Map<String, Object> stockChanged(String name, int quantity) {
    int reorderPoint = reorderPoints.get(name);
    Map<String, Object> payload = new HashMap<>();
    payload.put("storeId", storeId);
    payload.put("productId", productId(name));
    payload.put("quantity", quantity);
    payload.put("reorderPoint", reorderPoint);
    payload.put("lowStock", quantity <= reorderPoint);
    payload.put("reason", "SALE");
    return payload;
  }

  /** Hands the event to the same class the RabbitMQ listener uses. */
  private void deliver(UUID eventId, String type, Map<String, Object> payload) {
    Map<String, Object> envelope = new LinkedHashMap<>();
    envelope.put("eventId", eventId);
    envelope.put("schemaVersion", 1);
    envelope.put("eventType", type);
    envelope.put("storeId", storeId);
    envelope.put("occurredAt", Instant.now().toString());
    envelope.put("payload", payload);
    try {
      dispatcher.handle(objectMapper.writeValueAsString(envelope));
    } catch (Exception e) {
      throw new IllegalStateException("Could not deliver " + type, e);
    }
  }

  private ResponseEntity<String> receipt(UUID receiptId, int units, String name) {
    return post(
        ordersPath() + "/" + orderId + "/receipts",
        Map.of(
            "receiptId",
            receiptId,
            "lines",
            List.of(Map.of("productId", productId(name), "quantity", units))));
  }

  private void assertOrder(JsonNode order, String status, int pending, String name) {
    assertThat(order.get("status").asText()).isEqualTo(status);
    JsonNode line =
        StreamSupport.stream(order.get("lines").spliterator(), false)
            .filter(node -> node.get("productName").asText().equals(name))
            .findFirst()
            .orElseThrow();
    assertThat(line.get("pendingQuantity").asInt()).isEqualTo(pending);
  }

  private JsonNode suggestionOf(String name) {
    assertThat(response.getStatusCode().value()).isEqualTo(200);
    return StreamSupport.stream(json(response).spliterator(), false)
        .filter(node -> name.equals(node.get("productName").asText()))
        .findFirst()
        .orElseThrow(() -> new AssertionError(name + " is not in " + response.getBody()));
  }

  private List<JsonNode> alertsOf(String type) {
    ResponseEntity<String> alerts = get("/api/v1/stores/" + storeId + "/alerts");
    assertThat(alerts.getStatusCode().value()).isEqualTo(200);
    List<JsonNode> result = new ArrayList<>();
    json(alerts)
        .forEach(
            alert -> {
              if (alert.get("type").asText().equals(type)) {
                result.add(alert);
              }
            });
    return result;
  }

  private int countEvents(String type) {
    return jdbcTemplate.queryForObject(
        "SELECT count(*) FROM outbox WHERE event_type = ? AND aggregate_id = ?",
        Integer.class,
        type,
        orderId);
  }

  private UUID productId(String name) {
    return UUID.nameUUIDFromBytes((storeId + "/" + name).getBytes(StandardCharsets.UTF_8));
  }

  private static UUID supplierId(String name) {
    return label("supplier/" + name);
  }

  private static UUID label(String value) {
    return UUID.nameUUIDFromBytes(value.getBytes(StandardCharsets.UTF_8));
  }

  private String ordersPath() {
    return "/api/v1/stores/" + storeId + "/orders";
  }

  private ResponseEntity<String> post(String path, Object body) {
    return rest.exchange(path, HttpMethod.POST, new HttpEntity<>(body, headers()), String.class);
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
