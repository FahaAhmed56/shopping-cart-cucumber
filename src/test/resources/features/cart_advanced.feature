Feature: Shopping cart - discount codes, data-driven checkout and shared state
  Builds on cart.feature: same Cart rules, now organised with a Background,
  a data-driven Scenario Outline, tags and a shared World (Task 2).

  Background:
    Given the shared cart is empty

  @smoke
  Scenario: Adding multiple items at once via a data table
    When the customer adds these items
      | item     | quantity |
      | Pen      | 3        |
      | Notebook | 2        |
    Then the cart should hold 3 "Pen"
    And the cart should hold 2 "Notebook"
    And the grand total should be $21.00

  @regression
  Scenario: Grand total and shipping fee use the money parameter type
    When the customer adds these items
      | item     | quantity |
      | Backpack | 1        |
    Then the shipping fee should be $5.00
    And the grand total should be $45.00

  @regression
  Scenario Outline: Discount codes and the $50 free-shipping boundary
    When the customer adds these items
      | item       | quantity     |
      | Pen        | <pens>       |
      | Notebook   | <notebooks>  |
      | Backpack   | <backpacks>  |
      | Headphones | <headphones> |
    And the customer applies discount code "<code>"
    Then applying the code should result in "<expected>"

    Examples:
      | pens | notebooks | backpacks | headphones | code    | expected     |
      | 0    | 1         | 0         | 0          | SAVE10  | $9.50        |
      | 2    | 7         | 0         | 1          | SAVE20  | $99.00       |
      | 0    | 0         | 1         | 1          | SAVE20  | $80.00       |
      | 0    | 1         | 0         | 0          | BOGUS50 | Invalid code |
      | 2    | 0         | 1         | 0          | SAVE10  | $44.60       |
      | 0    | 2         | 1         | 0          |         | $50.00       |
      | 2    | 1         | 1         | 0          |         | $54.00       |

  @negative
  Scenario: Zero quantity is refused (shared World)
    When the customer attempts to add 0 "Pen" to the cart
    Then the attempt should fail with "Quantity must be at least 1"

  @negative
  Scenario: An eleventh unit is refused (shared World)
    When the customer adds these items
      | item | quantity |
      | Pen  | 10       |
    And the customer attempts to add 1 "Pen" to the cart
    Then the attempt should fail with "Cannot have more than 10 of Pen in the cart"

  @negative
  Scenario: An invalid discount code is refused (shared World)
    When the customer applies discount code "NOPE"
    Then applying the code should result in "Invalid code"
