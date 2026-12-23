Feature: Shopping cart calculates totals, discounts and shipping correctly
  As a customer
  I want the cart to track items, discounts and shipping accurately
  So that I am charged the correct amount at checkout

  Background:
    Given an empty cart

  @smoke
  Scenario: Adding a single item
    When the customer adds 1 "Pen" to the cart
    Then the cart should contain 1 "Pen"

  @smoke
  Scenario: Adding the same item twice increases its quantity
    When the customer adds 1 "Pen" to the cart
    And the customer adds 1 "Pen" to the cart
    Then the cart should contain 2 "Pen"

  @smoke
  Scenario: Removing an item
    When the customer adds 1 "Notebook" to the cart
    And the customer removes "Notebook" from the cart
    Then the cart should not contain "Notebook"

  @smoke
  Scenario: Empty cart has zero total
    Then the cart total should be "$0.00"

  @regression
  Scenario: Subtotal of mixed items
    When the customer adds 2 "Pen" to the cart
    And the customer adds 1 "Notebook" to the cart
    Then the subtotal should be "$9.00"
    And the subtotal should be exactly 9.0 dollars

  @regression
  Scenario: Shipping is charged below the free-shipping threshold
    When the customer adds 1 "Backpack" to the cart
    Then the shipping cost should be "$5.00"

  @regression
  Scenario: Shipping is free at or above the threshold
    When the customer adds 1 "Backpack" to the cart
    And the customer adds 1 "Notebook" to the cart
    And the customer adds 1 "Notebook" to the cart
    Then the shipping cost should be "$0.00"

  @negative
  Scenario: Quantity of zero is rejected
    When the customer tries to add 0 "Pen" to the cart
    Then an error "Quantity must be at least 1" should be shown
    But the cart total should be "$0.00"

  @negative
  Scenario: Adding an eleventh unit is rejected
    When the customer adds 10 "Pen" to the cart
    And the customer tries to add 1 "Pen" to the cart
    Then an error "Cannot have more than 10 of Pen in the cart" should be shown

  @negative
  Scenario: Removed item does not reappear in the cart
    When the customer adds 1 "Headphones" to the cart
    And the customer removes "Headphones" from the cart
    Then the cart should not contain "Headphones"

  @regression
  Scenario Outline: Discount codes and the shipping boundary
    When the customer adds these items:
      | item    | quantity |
      | <item1> | <qty1>   |
      | <item2> | <qty2>   |
      | <item3> | <qty3>   |
    And the customer tries to apply discount code "<code>"
    Then the discounted subtotal should be "<discountedSubtotal>"
    And the shipping cost should be "<shipping>"

    # Backpack = $40, Notebook = $5, Headphones = $60, Pen = $2
    # A quantity of 0 means that item slot is unused for this row.
    # "N/A" shipping / "ERROR:..." subtotal is used for the invalid-code row,
    # where no cart value applies - see CartSteps for how that is asserted.
    Examples:
      | item1      | qty1 | item2    | qty2 | item3 | qty3 | code       | discountedSubtotal  | shipping |
      | Headphones | 1    | Pen      | 0    | Pen   | 0    | SAVE10     | $54.00              | $0.00    |
      | Backpack   | 2    | Notebook | 3    | Pen   | 2    | SAVE20     | $99.00              | $0.00    |
      | Backpack   | 2    | Notebook | 4    | Pen   | 0    | SAVE20     | $80.00              | $0.00    |
      | Notebook   | 9    | Pen      | 2    | Pen   | 0    | NONE       | $49.00              | $5.00    |
      | Notebook   | 10   | Pen      | 0    | Pen   | 0    | NONE       | $50.00              | $0.00    |
      | Backpack   | 1    | Pen      | 0    | Pen   | 0    | SAVE10     | $36.00              | $5.00    |
      | Pen        | 1    | Pen      | 0    | Pen   | 0    | WRONGCODE  | ERROR:Invalid code  | N/A      |

  @negative
  Scenario: An invalid discount code is rejected
    When the customer adds 1 "Pen" to the cart
    And the customer tries to apply discount code "WRONGCODE"
    Then an error "Invalid code" should be shown

  @regression
  Scenario: Adding several items at once via a data table
    When the customer adds these items:
      | item     | quantity |
      | Pen      | 2        |
      | Notebook | 1        |
    Then the subtotal should equal $9.00
    And the total should equal $14.00
