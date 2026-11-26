Feature: Supplier of a product
  As a store owner
  I want to say which supplier brings each product
  So that my purchase orders are split by supplier

  Background:
    Given I am signed in as the owner of the store "Bodega Rosa"
    And the product "Leche Gloria 400g" has stock 10 in my store

  Scenario: Assign a supplier that is linked to my store
    Given the supplier "Distribuidora Lima Norte" is linked to my store
    When I assign the supplier "Distribuidora Lima Norte" to "Leche Gloria 400g"
    Then the product shows the supplier "Distribuidora Lima Norte"
    And the "ProductSupplierAssigned" event is stored in the outbox for the other services

  Scenario: A supplier that is not linked to my store
    When I assign the supplier "Mayorista Desconocido" to "Leche Gloria 400g"
    Then I receive the error "SUPPLIER_NOT_FOUND"
