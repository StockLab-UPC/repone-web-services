Feature: Summary of the day
  As a store owner
  I want to see how much I sold today
  So that I can close my cash register

  Scenario: The summary adds up the sales of today
    Given I am signed in as the owner of the store "Bodega Rosa"
    And the product "Leche Gloria 400g" has stock 10 in my store
    And I registered a sale with client sale id "s1" for 2 units of "Leche Gloria 400g"
    And I registered a sale with client sale id "s2" for 1 units of "Leche Gloria 400g"
    When I request the summary of today
    Then the summary shows 2 sales, 3 units and a total of "12.60"
