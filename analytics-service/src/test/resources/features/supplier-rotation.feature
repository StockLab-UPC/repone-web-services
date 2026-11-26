Feature: Rotation by zone for a distributor
  As an executive of a distributor
  I want to see how fast my products sell in the stores of my network
  So that I can plan my route

  Background:
    Given the stores of the platform are known:
      | store                | zone                   |
      | Bodega Rosa          | San Juan de Lurigancho |
      | Minimarket Don Jorge | Comas                  |
      | Bodega Lucha         | Comas                  |
    And "Distribuidora Lima Norte" sells these products:
      | store                | product          | stock | reorderPoint |
      | Bodega Rosa          | Aceite Primor 1L | 4     | 6            |
      | Minimarket Don Jorge | Aceite Primor 1L | 30    | 6            |
      | Bodega Lucha         | Aceite Primor 1L | 2     | 6            |
    And "Bodega Rosa" and "Minimarket Don Jorge" authorized "Distribuidora Lima Norte"
    And I am signed in as an executive of "Distribuidora Lima Norte"

  Scenario: Rotation grouped by zone, only for the stores that authorized the distributor
    Given these sales happened in the last weeks:
      | store                | product          | units | daysAgo |
      | Bodega Rosa          | Aceite Primor 1L | 28    | 3       |
      | Minimarket Don Jorge | Aceite Primor 1L | 14    | 10      |
      | Bodega Lucha         | Aceite Primor 1L | 50    | 2       |
      | Bodega Rosa          | Aceite Primor 1L | 40    | 45      |
    When I open the rotation panel for the last 4 weeks
    Then the zone "San Juan de Lurigancho" sold 28 units, 7.0 per week, in 1 store
    And the zone "Comas" sold 14 units, 3.5 per week, in 1 store
    And the product "Aceite Primor 1L" sold 42 units in the network
    And the panel does not include "Bodega Lucha"

  Scenario: The stores about to run out come first
    Given these sales happened in the last weeks:
      | store                | product          | units | daysAgo |
      | Minimarket Don Jorge | Aceite Primor 1L | 14    | 10      |
      | Bodega Rosa          | Aceite Primor 1L | 28    | 3       |
    When I open the rotation panel for the last 4 weeks
    Then the stores at risk are, in order:
      | store                | product          | stock | daysOfCover |
      | Bodega Rosa          | Aceite Primor 1L | 4     | 4.0         |
      | Minimarket Don Jorge | Aceite Primor 1L | 30    | 60.0        |

  Scenario: The same sale delivered twice is counted once
    Given these sales happened in the last weeks:
      | store       | product          | units | daysAgo |
      | Bodega Rosa | Aceite Primor 1L | 28    | 3       |
    And the last sale event is delivered again
    When I open the rotation panel for the last 4 weeks
    Then the zone "San Juan de Lurigancho" sold 28 units, 7.0 per week, in 1 store

  Scenario: A sale that arrives before the product data still counts
    Given a sale of 10 units of "Galletas Soda 6 unid." in "Bodega Rosa" arrives before the product is announced
    And "Distribuidora Lima Norte" sells these products:
      | store       | product               | stock | reorderPoint |
      | Bodega Rosa | Galletas Soda 6 unid. | 8     | 10           |
    When I open the rotation panel for the last 4 weeks
    Then the zone "San Juan de Lurigancho" sold 10 units, 2.5 per week, in 1 store

  Scenario: An executive of another distributor cannot open the panel
    Given I am signed in as an executive of "Distribuidora Sur"
    When I open the rotation panel of "Distribuidora Lima Norte"
    Then I receive a not found error
