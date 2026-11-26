Feature: Store isolation
  As a store owner
  I want my inventory to be visible only to my store
  So that other stores cannot see or change my data

  Background:
    Given I am signed in as the owner of the store "Bodega Rosa"

  Scenario: Reading the products of another store
    When I request the products of the store "Minimarket Don Jorge"
    Then I receive a not found error

  Scenario: Registering a product in another store
    When I register the product "Inca Kola 500ml" in the store "Minimarket Don Jorge"
    Then I receive a not found error
