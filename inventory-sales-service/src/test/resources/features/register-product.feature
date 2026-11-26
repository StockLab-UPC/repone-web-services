Feature: Register a product
  As a store owner
  I want to register a new product
  So that it becomes part of my inventory

  Background:
    Given I am signed in as the owner of the store "Bodega Rosa"

  Scenario: Register a new product
    When I register the product "Leche Gloria 400g" with sku "LG-400", price 4.20 and stock 24
    Then the product appears in my product list
    And its stock is 24

  Scenario: Duplicated sku in the same store
    Given a product with sku "LG-400" already exists in my store
    When I register another product with sku "LG-400"
    Then I receive a conflict error
    And the product list does not change
