Feature: Purchase orders
  As a store owner
  I want my approved list to become orders that reach my suppliers
  So that I do not write them by hand and my stock is right when the goods arrive

  Background:
    Given I am signed in as the owner of the store "Bodega Rosa"
    And the supplier "Distribuidora Lima Norte" is linked to my store and registered on the platform
    And the supplier "Mayorista Don Pepe" is linked to my store with phone "51912345678" and not registered on the platform
    And the product "Aceite Primor 1L" of "Distribuidora Lima Norte" has stock 4 and reorder point 6
    And the product "Galletas Soda 6 unid." of "Mayorista Don Pepe" has stock 8 and reorder point 10

  Scenario: The approved list becomes one order per supplier
    When I generate the order with 12 units of "Aceite Primor 1L" and 20 units of "Galletas Soda 6 unid."
    Then 2 draft orders are created, one per supplier

  Scenario: A product without supplier
    Given the product "Azúcar rubia 1kg" without supplier has stock 2 and reorder point 5
    When I generate the order with 5 units of "Azúcar rubia 1kg"
    Then I am asked to assign a supplier to "Azúcar rubia 1kg"

  Scenario: Sending to a supplier registered on the platform
    Given I generated an order with 12 units of "Aceite Primor 1L"
    When I send the order
    Then the order is sent through the platform
    And the event "OrderSent" of the order is stored in the outbox

  Scenario: Sending to a supplier outside the platform
    Given I generated an order with 20 units of "Galletas Soda 6 unid."
    When I send the order
    Then I can share it by WhatsApp with the number "51912345678"
    And no "OrderSent" event of the order is stored in the outbox

  Scenario: Goods arrive in two parts
    Given I generated and sent an order with 12 units of "Aceite Primor 1L"
    When I receive 8 units of "Aceite Primor 1L"
    Then the receipt is pending inventory confirmation
    When inventory confirms the receipt
    Then the order is "PARTIALLY_RECEIVED" with 4 units pending of "Aceite Primor 1L"
    When I receive 4 units of "Aceite Primor 1L"
    Then the receipt is pending inventory confirmation
    When inventory confirms the receipt
    Then the order is "RECEIVED" with 0 units pending of "Aceite Primor 1L"
    And the event "ReceiptConfirmed" of the order is stored 2 times in the outbox

  Scenario: The same receipt is sent twice
    Given I generated and sent an order with 12 units of "Aceite Primor 1L"
    And I received 8 units of "Aceite Primor 1L" with the receipt "r-1"
    When I send the receipt "r-1" again with 8 units of "Aceite Primor 1L"
    Then I receive the same order with 4 units pending of "Aceite Primor 1L"
    And the event "ReceiptConfirmed" of the order is stored 1 times in the outbox

  Scenario: More units than ordered
    Given I generated and sent an order with 12 units of "Aceite Primor 1L"
    When I receive 13 units of "Aceite Primor 1L"
    Then I receive a conflict error with the code "RECEIPT_EXCEEDS_PENDING"

  Scenario: The distributor accepts the order
    Given I generated and sent an order with 12 units of "Aceite Primor 1L"
    When the distributor accepts the order
    Then the order is "ACCEPTED"
    And it appears in my order history with the status "ACCEPTED"
