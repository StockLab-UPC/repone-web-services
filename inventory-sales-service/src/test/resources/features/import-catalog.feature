Feature: Load the catalog from a file
  As a store owner
  I want to load my product list from an Excel or CSV file
  So that I do not have to register the products one by one

  Background:
    Given I am signed in as the owner of the store "Bodega Rosa"

  Scenario: Every valid row becomes a product
    When I upload a catalog file with these rows:
      | nombre            | sku       | codigo_barras | precio | stock_inicial | punto_reorden |
      | Arroz Costeño 1kg | AR-COS-1K | 7750243000011 | 5.20   | 30            | 10            |
      | Aceite Primor 1L  | AC-PRI-1L |               | 11,90  | 12            | 6             |
    Then 2 products are created and 0 rows fail
    And the stock of "Aceite Primor 1L" is 12

  Scenario: Rows with errors are reported and the other rows are created
    Given a product with sku "LG-400" already exists in my store
    When I upload a catalog file with these rows:
      | nombre               | sku      | codigo_barras | precio | stock_inicial | punto_reorden |
      | Leche Gloria 400g    | LG-400   |               | 4.20   | 24            | 6             |
      | Galletas Soda 6 unid | GA-SOD-6 |               | -1.20  | 30            | 10            |
      | Inca Kola 500ml      | IK-500   |               | 2.50   | 48            | 12            |
    Then 1 products are created and 2 rows fail
    And row 2 fails with "Ya existe un producto con el código LG-400"
    And row 3 fails with "El precio no puede ser negativo"
