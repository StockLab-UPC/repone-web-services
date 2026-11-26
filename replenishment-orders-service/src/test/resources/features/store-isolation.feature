Feature: Store isolation
  As a store owner
  I want my suggestions and orders to be visible only to my store
  So that other stores cannot see or change my data

  Background:
    Given I am signed in as the owner of the store "Bodega Rosa"

  Scenario: Reading the suggestions of another store
    When I request the replenishment suggestions of the store "Minimarket Don Jorge"
    Then I receive a not found error

  Scenario: Reading the orders of another store
    When I request the orders of the store "Minimarket Don Jorge"
    Then I receive a not found error
