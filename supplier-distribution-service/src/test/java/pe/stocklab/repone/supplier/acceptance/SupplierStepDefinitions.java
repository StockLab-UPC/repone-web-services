package pe.stocklab.repone.supplier.acceptance;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import pe.stocklab.repone.shared.security.JwtTokenService;
import pe.stocklab.repone.supplier.application.eventhandlers.DistributionEventHandler;

public class SupplierStepDefinitions {

  private static final UUID OWNER_ID = UUID.fromString("00000000-0000-4000-8000-000000000001");
  private static final UUID EXECUTIVE_ID = UUID.fromString("00000000-0000-4000-8000-000000000003");
  private static final Map<String, UUID> STORES =
      Map.of(
          "Bodega Rosa", UUID.fromString("00000000-0000-4000-8000-000000000101"),
          "Minimarket Don Jorge", UUID.fromString("00000000-0000-4000-8000-000000000102"));
  private static final Map<String, String> ZONES =
      Map.of("Bodega Rosa", "San Juan de Lurigancho", "Minimarket Don Jorge", "Comas");

  @Autowired private TestRestTemplate rest;
  @Autowired private JwtTokenService tokenService;
  @Autowired private JdbcTemplate jdbcTemplate;
  @Autowired private ObjectMapper objectMapper;
  @Autowired private DistributionEventHandler eventHandler;

  private String token;
  private UUID storeId;
  private ResponseEntity<String> response;
  private final Map<String, UUID> suppliers = new HashMap<>();
  private UUID orderId;
  private String orderSentEvent;

  @Before
  public void cleanDatabase() {
    jdbcTemplate.execute(
        "TRUNCATE outbox, processed_events, purchase_requests, supplier_stores, store_directory,"
            + " suppliers CASCADE");
  }

  @Given("I am signed in as the owner of the store {string}")
  public void signedInAsOwner(String storeName) {
    storeId = STORES.get(storeName);
    token = ownerToken(storeId);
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

  @Given("the distributor {string} is registered on the platform")
  public void distributorIsRegistered(String name) {
    UUID id = UUID.randomUUID();
    jdbcTemplate.update(
        "INSERT INTO suppliers (id, name, contact, phone, registered, created_at, updated_at)"
            + " VALUES (?, ?, 'Carla Mendoza', '51987654321', TRUE, now(), now())",
        id,
        name);
    suppliers.put(name, id);
  }

  @Given("the stores of the platform are known")
  public void storesAreKnown() {
    STORES.forEach(
        (name, id) ->
            deliver(
                event(
                    "StoreRegistered",
                    id,
                    Map.of("storeId", id, "name", name, "zone", ZONES.get(name)))));
  }

  @Given("the store {string} authorized {string}")
  public void storeAuthorized(String storeName, String supplierName) {
    UUID store = STORES.get(storeName);
    ResponseEntity<String> linked =
        exchange(
            HttpMethod.POST,
            suppliersPath(store),
            Map.of("platformSupplierId", supplierId(supplierName)),
            ownerToken(store));
    assertThat(linked.getStatusCode().value()).isEqualTo(201);
  }

  @Given("the directory of my store offers {string}")
  public void directoryOffers(String name) {
    assertThat(directoryNames()).contains(name);
  }

  @Given("I linked the distributor {string}")
  public void linkedDistributor(String name) {
    linkDistributor(name);
    assertThat(response.getStatusCode().value()).isEqualTo(201);
  }

  @When("I register the supplier {string} with contact {string} and phone {string}")
  public void registerSupplier(String name, String contact, String phone) {
    response =
        exchange(
            HttpMethod.POST,
            suppliersPath(storeId),
            Map.of("name", name, "contact", contact, "phone", phone),
            token);
  }

  @When("I register the supplier {string} in the store {string}")
  public void registerSupplierInStore(String name, String storeName) {
    response =
        exchange(
            HttpMethod.POST, suppliersPath(STORES.get(storeName)), Map.of("name", name), token);
  }

  @When("I link the distributor {string}")
  public void linkDistributor(String name) {
    response =
        exchange(
            HttpMethod.POST,
            suppliersPath(storeId),
            Map.of("platformSupplierId", supplierId(name)),
            token);
  }

  @Given("the store {string} sent an order to {string} with {int} units of {string}")
  @When("the store {string} sends an order to {string} with {int} units of {string}")
  public void storeSendsOrder(String storeName, String supplierName, int units, String product) {
    UUID store = STORES.get(storeName);
    UUID supplier = supplierId(supplierName);
    orderId = UUID.randomUUID();
    BigDecimal price = new BigDecimal("11.90");
    orderSentEvent =
        event(
            "OrderSent",
            store,
            Map.of(
                "storeId", store,
                "orderId", orderId,
                "supplierId", supplier,
                "issuedAt", Instant.now().toString(),
                "total", price.multiply(BigDecimal.valueOf(units)),
                "lines",
                    List.of(
                        Map.of(
                            "lineNo", 1,
                            "productId", UUID.randomUUID(),
                            "productName", product,
                            "sku", "AC-PRI-1L",
                            "quantity", units,
                            "priceSnapshot", price))));
    deliver(orderSentEvent);
  }

  @When("the same order event is delivered again")
  public void sameOrderEventAgain() {
    deliver(orderSentEvent);
  }

  @When("the store {string} cancels the order")
  public void storeCancelsOrder(String storeName) {
    UUID store = STORES.get(storeName);
    deliver(
        event(
            "OrderCancelled",
            store,
            Map.of("storeId", store, "orderId", orderId, "supplierId", UUID.randomUUID())));
  }

  @When("I accept the purchase request")
  public void acceptPurchaseRequest() {
    response =
        exchange(
            HttpMethod.POST,
            purchaseRequestsPath(supplierIdOfToken()) + "/" + orderId + "/acceptance",
            null,
            token);
  }

  @When("I request the purchase requests of {string}")
  public void requestPurchaseRequestsOf(String supplierName) {
    response =
        exchange(HttpMethod.GET, purchaseRequestsPath(supplierId(supplierName)), null, token);
  }

  @Then("the supplier is created as not registered on the platform")
  public void supplierCreatedNotRegistered() {
    assertThat(response.getStatusCode().value()).isEqualTo(201);
    JsonNode supplier = json(response);
    assertThat(supplier.get("registered").asBoolean()).isFalse();
    assertThat(supplier.get("authorized").asBoolean()).isTrue();
    assertThat(supplier.get("phone").asText()).isEqualTo("51912345678");
  }

  @Then("it appears in the suppliers of my store")
  public void appearsInSuppliersOfStore() {
    String name = json(response).get("name").asText();
    JsonNode list = json(exchange(HttpMethod.GET, suppliersPath(storeId), null, token));
    assertThat(list.findValuesAsText("name")).contains(name);
  }

  @Then("the other services are notified that the supplier was linked")
  public void otherServicesNotified() {
    Integer events =
        jdbcTemplate.queryForObject(
            "SELECT count(*) FROM outbox WHERE event_type = 'SupplierLinked'"
                + " AND payload->'payload'->>'storeId' = ?"
                + " AND payload->'payload'->>'supplierId' = ?",
            Integer.class,
            storeId.toString(),
            json(response).get("id").asText());
    assertThat(events).isEqualTo(1);
  }

  @Then("the supplier is linked as registered and authorized")
  public void linkedAsRegisteredAndAuthorized() {
    assertThat(response.getStatusCode().value()).isEqualTo(201);
    JsonNode supplier = json(response);
    assertThat(supplier.get("registered").asBoolean()).isTrue();
    assertThat(supplier.get("authorized").asBoolean()).isTrue();
  }

  @Then("the directory of my store no longer offers {string}")
  public void directoryNoLongerOffers(String name) {
    assertThat(directoryNames()).doesNotContain(name);
  }

  @Then("I receive a conflict error with code {string}")
  public void receiveConflictWithCode(String code) {
    assertThat(response.getStatusCode().value()).isEqualTo(409);
    assertThat(json(response).get("code").asText()).isEqualTo(code);
    assertThat(json(response).get("correlationId").asText()).isNotBlank();
  }

  @Then("I receive a not found error")
  public void receiveNotFound() {
    assertThat(response.getStatusCode().value()).isEqualTo(404);
    assertThat(json(response).get("code").asText()).isEqualTo("RESOURCE_NOT_FOUND");
  }

  @Then("I see a pending purchase request from {string} with {int} units of {string}")
  public void seePendingPurchaseRequest(String storeName, int units, String product) {
    JsonNode requests = purchaseRequests("?status=PENDING");
    assertThat(requests.size()).isEqualTo(1);
    JsonNode request = requests.get(0);
    assertThat(request.get("storeName").asText()).isEqualTo(storeName);
    assertThat(request.get("zone").asText()).isEqualTo(ZONES.get(storeName));
    assertThat(request.get("lines").get(0).get("productName").asText()).isEqualTo(product);
    assertThat(request.get("lines").get(0).get("quantity").asInt()).isEqualTo(units);
  }

  @Then("I have no purchase requests")
  public void noPurchaseRequests() {
    assertThat(purchaseRequests("").size()).isZero();
  }

  @Then("the purchase request is accepted")
  public void purchaseRequestAccepted() {
    assertThat(response.getStatusCode().value()).isEqualTo(200);
    JsonNode request = json(response);
    assertThat(request.get("status").asText()).isEqualTo("ACCEPTED");
    assertThat(request.get("acceptedAt").isNull()).isFalse();
  }

  @Then("the store is notified that the order was accepted")
  public void storeNotifiedOfAcceptance() {
    Integer events =
        jdbcTemplate.queryForObject(
            "SELECT count(*) FROM outbox WHERE event_type = 'PurchaseRequestAccepted'"
                + " AND aggregate_id = ?",
            Integer.class,
            orderId);
    assertThat(events).isEqualTo(1);
  }

  @Then("the purchase request appears as {word}")
  public void purchaseRequestHasStatus(String status) {
    JsonNode requests = purchaseRequests("");
    assertThat(requests.size()).isEqualTo(1);
    assertThat(requests.get(0).get("status").asText()).isEqualToIgnoringCase(status);
  }

  private JsonNode purchaseRequests(String query) {
    ResponseEntity<String> list =
        exchange(HttpMethod.GET, purchaseRequestsPath(supplierIdOfToken()) + query, null, token);
    assertThat(list.getStatusCode().value()).isEqualTo(200);
    return json(list);
  }

  private List<String> directoryNames() {
    ResponseEntity<String> directory =
        exchange(
            HttpMethod.GET, "/api/v1/stores/" + storeId + "/supplier-directory", null, token);
    assertThat(directory.getStatusCode().value()).isEqualTo(200);
    return json(directory).findValuesAsText("name");
  }

  private UUID supplierId(String name) {
    return suppliers.computeIfAbsent(name, ignored -> UUID.randomUUID());
  }

  private UUID supplierIdOfToken() {
    return tokenService.parse(token).supplierIds().iterator().next();
  }

  private String ownerToken(UUID store) {
    return tokenService.issue(OWNER_ID, "rosa.quispe@repone.pe", List.of(store)).value();
  }

  private String event(String type, UUID store, Map<String, Object> payload) {
    try {
      return objectMapper.writeValueAsString(
          Map.of(
              "eventId", UUID.randomUUID(),
              "schemaVersion", 1,
              "eventType", type,
              "storeId", store,
              "occurredAt", Instant.now().toString(),
              "payload", payload));
    } catch (Exception e) {
      throw new IllegalStateException(e);
    }
  }

  private void deliver(String message) {
    eventHandler.handle(message);
  }

  private static String suppliersPath(UUID store) {
    return "/api/v1/stores/" + store + "/suppliers";
  }

  private static String purchaseRequestsPath(UUID supplier) {
    return "/api/v1/suppliers/" + supplier + "/purchase-requests";
  }

  private ResponseEntity<String> exchange(
      HttpMethod method, String path, Object body, String bearer) {
    HttpHeaders headers = new HttpHeaders();
    headers.setContentType(MediaType.APPLICATION_JSON);
    headers.setBearerAuth(bearer);
    return rest.exchange(path, method, new HttpEntity<>(body, headers), String.class);
  }

  private JsonNode json(ResponseEntity<String> entity) {
    try {
      return objectMapper.readTree(entity.getBody());
    } catch (Exception e) {
      throw new IllegalStateException("Response is not JSON: " + entity.getBody(), e);
    }
  }
}
