Feature: Products about to expire
  As a store owner
  I want to know which products are about to expire
  So that I sell them before I lose them

  Background:
    Given I am signed in as the owner of the store "Bodega Rosa"
    And the product "Yogurt Gloria 1L" has stock 10 in my store

  Scenario: A lot that expires in less than 30 days is listed
    When I register a lot of 4 units of "Yogurt Gloria 1L" that expires in 6 days
    Then the lot is registered
    And the products about to expire are:
      | product          | units | days |
      | Yogurt Gloria 1L | 4     | 6    |
    And the "LotRegistered" event is stored in the outbox for the other services

  Scenario: A sale takes the units of the lot that expires first
    Given a lot of 4 units of "Yogurt Gloria 1L" expires in 6 days
    And a lot of 3 units of "Yogurt Gloria 1L" expires in 20 days
    When I register a sale with 5 units of "Yogurt Gloria 1L"
    Then the products about to expire are:
      | product          | units | days |
      | Yogurt Gloria 1L | 2     | 20   |

  Scenario: A lot cannot have more units than the stock without a date
    Given a lot of 8 units of "Yogurt Gloria 1L" expires in 6 days
    When I register a lot of 3 units of "Yogurt Gloria 1L" that expires in 20 days
    Then I receive the error "LOT_EXCEEDS_STOCK"
