Feature: Alerts
  As a store owner
  I want to be warned when a product runs out or is about to expire
  So that I do not lose sales or merchandise

  Background:
    Given I am signed in as the owner of the store "Bodega Rosa"
    And the supplier "Distribuidora Lima Norte" is linked to my store and registered on the platform
    And the product "Aceite Primor 1L" of "Distribuidora Lima Norte" has stock 8 and reorder point 6

  Scenario: One low stock alert per episode
    When the stock of "Aceite Primor 1L" changes to 5
    And the stock of "Aceite Primor 1L" changes to 4
    Then I have 1 "LOW_STOCK" alert
    And the newest "LOW_STOCK" alert says "Aceite Primor 1L se está acabando: quedan 5"

  Scenario: A new episode starts after a restock
    When the stock of "Aceite Primor 1L" changes to 5
    And the stock of "Aceite Primor 1L" changes to 20
    And the stock of "Aceite Primor 1L" changes to 3
    Then I have 2 "LOW_STOCK" alerts
    And the newest "LOW_STOCK" alert says "Aceite Primor 1L se está acabando: quedan 3"

  Scenario: An event delivered twice is applied once
    When the same stock change of "Aceite Primor 1L" to 5 is delivered twice
    Then I have 1 "LOW_STOCK" alert

  Scenario: A lot about to expire
    When a lot of 4 units of "Aceite Primor 1L" that expires in 6 days is registered
    Then I have 1 "EXPIRING" alert
    And the newest "EXPIRING" alert says "4 unidades de Aceite Primor 1L vencen en 6 días"

  Scenario: A lot that expires later does not alert yet
    When a lot of 4 units of "Aceite Primor 1L" that expires in 45 days is registered
    Then I have 0 "EXPIRING" alerts
