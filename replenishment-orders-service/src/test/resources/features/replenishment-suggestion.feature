Feature: Replenishment suggestion
  As a store owner
  I want to see how much to buy of each product and why
  So that I build my order without guessing

  Background:
    Given I am signed in as the owner of the store "Bodega Rosa"
    And the supplier "Distribuidora Lima Norte" is linked to my store and registered on the platform

  Scenario: A product with four weeks of sales gets a suggestion with its explanation
    Given the product "Aceite Primor 1L" of "Distribuidora Lima Norte" has stock 10 and reorder point 6
    And "Aceite Primor 1L" sold 28 units per week during the last 6 weeks
    And 8 units of "Aceite Primor 1L" are already ordered and not received
    When I request the replenishment suggestions
    Then the suggestion for "Aceite Primor 1L" is 16 units
    And the explanation of "Aceite Primor 1L" is "Vende 28 por semana · le quedan 10 · 8 ya pedidas"

  Scenario: A product with less than four weeks of sales is still learning
    Given the product "Galletas Soda 6 unid." of "Distribuidora Lima Norte" has stock 8 and reorder point 10
    And "Galletas Soda 6 unid." sold 10 units per week during the last 2 weeks
    When I request the replenishment suggestions
    Then "Galletas Soda 6 unid." is learning with the explanation "Aprendiendo · faltan 3 semanas de ventas"

  Scenario: I change the suggested quantity
    Given the product "Aceite Primor 1L" of "Distribuidora Lima Norte" has stock 10 and reorder point 6
    And "Aceite Primor 1L" sold 28 units per week during the last 6 weeks
    When I change the quantity of "Aceite Primor 1L" to 20
    And I request the replenishment suggestions
    Then the approved quantity of "Aceite Primor 1L" is 20
    And the explanation of "Aceite Primor 1L" is "Usted lo cambió · sugerido 24"
    And the adjustment keeps the original quantity 24 and the approved quantity 20

  Scenario: Generating the order uses the quantity I approved
    Given the product "Aceite Primor 1L" of "Distribuidora Lima Norte" has stock 10 and reorder point 6
    And "Aceite Primor 1L" sold 28 units per week during the last 6 weeks
    And I changed the quantity of "Aceite Primor 1L" to 20
    When I generate the order with 20 units of "Aceite Primor 1L"
    And I request the replenishment suggestions
    Then the explanation of "Aceite Primor 1L" is "Vende 28 por semana · le quedan 10"
