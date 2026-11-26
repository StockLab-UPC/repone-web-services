Feature: Sync offline sales
  As a store owner
  I want the sales I registered without internet to be sent when the connection comes back
  So that my stock stays right even after a connection cut

  Background:
    Given I am signed in as the owner of the store "Bodega Rosa"

  Scenario: Offline sales are synced when the connection comes back
    Given the product "Leche Gloria 400g" has stock 10 in my store
    When I sync 3 offline sales of 2 units of "Leche Gloria 400g"
    Then 3 sales are synced and 0 are in conflict
    And the stock of "Leche Gloria 400g" is 4

  Scenario: A sale that is sent again is not discounted twice
    Given the product "Leche Gloria 400g" has stock 10 in my store
    And I synced 2 offline sales of 2 units of "Leche Gloria 400g"
    When I sync the same offline sales again
    Then 2 sales are synced and 0 are in conflict
    And the stock of "Leche Gloria 400g" is 6

  Scenario: An offline sale without enough stock stays in conflict
    Given the product "Leche Gloria 400g" has stock 3 in my store
    When I sync 2 offline sales of 2 units of "Leche Gloria 400g"
    Then 1 sales are synced and 1 are in conflict
    And the stock of "Leche Gloria 400g" is 1
