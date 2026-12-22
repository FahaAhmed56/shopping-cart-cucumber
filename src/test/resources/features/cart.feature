Feature: Shopping cart basics
  As a customer of the shop
  I want items, quantities and totals in my cart to behave predictably
  So that I always see the correct subtotal before I check out

  # --- Task 1B: core behaviour, one behaviour per scenario ---

  Scenario: Add one item to an empty cart
    Given an empty cart
    When the customer adds 1 "Pen" to the cart
    Then the cart should contain 1 "Pen"
    And the subtotal should be $2.00

  Scenario: Adding the same item twice increases its quantity
    Given an empty cart
    When the customer adds 2 "Notebook" to the cart
    And the customer adds 3 "Notebook" to the cart
    Then the cart should contain 5 "Notebook"
    And the subtotal should be $25.00

  Scenario: Remove an item from the cart
    Given an empty cart
    When the customer adds 1 "Backpack" to the cart
    And the customer removes "Backpack" from the cart
    Then the cart should not contain "Backpack"

  Scenario: An empty cart has a total of $0
    Given an empty cart
    Then the subtotal should be $0.00
    But the total should be $0.00

  Scenario: Subtotal of a mix of different items
    Given an empty cart
    When the customer adds 2 "Pen" to the cart
    And the customer adds 1 "Notebook" to the cart
    And the customer adds 1 "Backpack" to the cart
    Then the subtotal should be $49.00

  Scenario: Shipping is charged below the free-shipping threshold
    Given an empty cart
    When the customer adds 1 "Notebook" to the cart
    Then the subtotal should be $5.00
    And shipping should cost $5.00

  Scenario: Shipping is free once the discounted subtotal reaches the threshold
    Given an empty cart
    When the customer adds 1 "Headphones" to the cart
    Then the subtotal should be $60.00
    And shipping should cost $0.00

  # --- Task 1E: negative scenarios - something refused or absent ---

  Scenario: Zero quantity is refused
    Given an empty cart
    When the customer tries to add 0 "Pen" to the cart
    Then the cart operation should fail with "Quantity must be at least 1"

  Scenario: An eleventh unit of the same item is refused
    Given an empty cart
    When the customer adds 10 "Pen" to the cart
    And the customer tries to add 1 "Pen" to the cart
    Then the cart operation should fail with "Cannot have more than 10 of Pen in the cart"

  Scenario: A removed item is absent from the cart afterwards
    Given an empty cart
    When the customer adds 1 "Pen" to the cart
    And the customer adds 1 "Backpack" to the cart
    And the customer removes "Backpack" from the cart
    Then the cart should not contain "Backpack"
    But the cart should contain 1 "Pen"
