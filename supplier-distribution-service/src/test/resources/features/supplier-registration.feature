Feature: Register suppliers
  As a store owner
  I want to register my suppliers
  So that I can send them my purchase orders

  Background:
    Given I am signed in as the owner of the store "Bodega Rosa"
    And the distributor "Distribuidora Lima Norte" is registered on the platform

  Scenario: Register a supplier that is not on the platform
    When I register the supplier "Mayorista Don Pepe" with contact "José Pérez" and phone "+51 912 345 678"
    Then the supplier is created as not registered on the platform
    And it appears in the suppliers of my store
    And the other services are notified that the supplier was linked

  Scenario: Link a distributor registered on the platform
    Given the directory of my store offers "Distribuidora Lima Norte"
    When I link the distributor "Distribuidora Lima Norte"
    Then the supplier is linked as registered and authorized
    And it appears in the suppliers of my store
    And the directory of my store no longer offers "Distribuidora Lima Norte"
    And the other services are notified that the supplier was linked

  Scenario: Link the same distributor twice
    Given I linked the distributor "Distribuidora Lima Norte"
    When I link the distributor "Distribuidora Lima Norte"
    Then I receive a conflict error with code "SUPPLIER_ALREADY_LINKED"

  Scenario: Register a supplier in another store
    When I register the supplier "Mayorista Don Pepe" in the store "Minimarket Don Jorge"
    Then I receive a not found error
