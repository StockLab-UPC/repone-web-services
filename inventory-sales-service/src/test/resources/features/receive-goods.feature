Feature: Receive the goods of a purchase order
  As a store owner
  I want the goods I confirm as received to enter my stock
  So that my inventory stays right

  Background:
    Given I am signed in as the owner of the store "Bodega Rosa"
    And the product "Leche Gloria 400g" has stock 2 in my store

  Scenario: A confirmed receipt raises the stock
    When the receipt "r1" of 10 units of "Leche Gloria 400g" is confirmed
    Then the stock of "Leche Gloria 400g" is 12
    And the "StockChanged" event is stored in the outbox for the other services
    And the "ReceiptApplied" event is stored in the outbox for the other services

  Scenario: The same event delivered twice raises the stock once
    Given the receipt "r1" of 10 units of "Leche Gloria 400g" is confirmed
    When the same event of the receipt "r1" is delivered again
    Then the stock of "Leche Gloria 400g" is 12

  Scenario: A receipt sent again in another event raises the stock once
    Given the receipt "r1" of 10 units of "Leche Gloria 400g" is confirmed
    When the receipt "r1" of 10 units of "Leche Gloria 400g" is confirmed
    Then the stock of "Leche Gloria 400g" is 12
