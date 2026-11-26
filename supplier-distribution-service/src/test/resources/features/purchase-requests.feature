Feature: Receive purchase requests from the stores
  As an executive of a distributor
  I want to receive in my panel the orders that the stores generate
  So that I do not have to take them at each store

  Background:
    Given the distributor "Distribuidora Lima Norte" is registered on the platform
    And the stores of the platform are known
    And the store "Bodega Rosa" authorized "Distribuidora Lima Norte"
    And I am signed in as an executive of "Distribuidora Lima Norte"

  Scenario: An order of an authorized store reaches the panel
    When the store "Bodega Rosa" sends an order to "Distribuidora Lima Norte" with 12 units of "Aceite Primor 1L"
    Then I see a pending purchase request from "Bodega Rosa" with 12 units of "Aceite Primor 1L"

  Scenario: The same order event is delivered twice
    When the store "Bodega Rosa" sends an order to "Distribuidora Lima Norte" with 12 units of "Aceite Primor 1L"
    And the same order event is delivered again
    Then I see a pending purchase request from "Bodega Rosa" with 12 units of "Aceite Primor 1L"

  Scenario: An order of a store that did not authorize the distributor is ignored
    When the store "Minimarket Don Jorge" sends an order to "Distribuidora Lima Norte" with 5 units of "Arroz Costeño 1kg"
    Then I have no purchase requests

  Scenario: Accepting a purchase request
    Given the store "Bodega Rosa" sent an order to "Distribuidora Lima Norte" with 12 units of "Aceite Primor 1L"
    When I accept the purchase request
    Then the purchase request is accepted
    And the store is notified that the order was accepted

  Scenario: The store cancels the order
    Given the store "Bodega Rosa" sent an order to "Distribuidora Lima Norte" with 12 units of "Aceite Primor 1L"
    When the store "Bodega Rosa" cancels the order
    Then the purchase request appears as cancelled

  Scenario: An executive of another distributor cannot see the requests
    Given the distributor "Distribuidora Sur" is registered on the platform
    And I am signed in as an executive of "Distribuidora Sur"
    When I request the purchase requests of "Distribuidora Lima Norte"
    Then I receive a not found error
