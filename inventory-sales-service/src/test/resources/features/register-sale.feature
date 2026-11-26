Feature: Register a sale
  As a store owner
  I want to register what I sell
  So that the stock is discounted automatically

  Background:
    Given I am signed in as the owner of the store "Bodega Rosa"

  Scenario: The sale discounts the stock
    Given the product "Leche Gloria 400g" has stock 10 in my store
    When I register a sale with 2 units of "Leche Gloria 400g"
    Then the sale is confirmed
    And the stock of "Leche Gloria 400g" is 8
    And the sale is stored in the outbox for the other services

  Scenario: The same sale is sent twice
    Given the product "Leche Gloria 400g" has stock 10 in my store
    And I registered a sale with client sale id "a1b2c3" for 2 units of "Leche Gloria 400g"
    When I send the sale with client sale id "a1b2c3" again
    Then I receive the original confirmation
    And the stock of "Leche Gloria 400g" is 8

  Scenario: Not enough stock
    Given the product "Leche Gloria 400g" has stock 1 in my store
    When I register a sale with 3 units of "Leche Gloria 400g"
    Then I receive a conflict error
    And the stock of "Leche Gloria 400g" is 1
