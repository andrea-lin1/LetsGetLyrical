Feature: Creating a user account for the web app

  Scenario: Successful account creation
    Given I am on the signup page
    When I enter "user" in the username field
    And I enter "Password123" in the password field
    And I enter "Password123" in the confirm password field
    And I click the "Create Account" button
    And I click the "OK" button
    Then I should be redirected to login page

  Scenario: Confirming account creation redirects to login
    Given I am on the signup page
    When I enter "newuser" in the username field
    And I enter "Password123" in the password field
    And I enter "Password123" in the confirm password field
    And I click the "Create Account" button
    And I click the "OK" button
    Then I should be redirected to login page

  Scenario: Password missing uppercase, lowercase, and number
    Given I am on the signup page
    When I enter "user" in the username field
    And I enter "!!!!!!!" in the password field
    And I enter "!!!!!!!" in the confirm password field
    And I click the "Create Account" button
    Then I should see error that says "Password must contain at least"

  Scenario: Confirm password does not match
    Given I am on the signup page
    When I enter "user" in the username field
    And I enter "Password123" in the password field
    And I enter "Password321" in the confirm password field
    And I click the "Create Account" button
    Then I should see error that says "Passwords do not match"

  Scenario: Username already exists
    Given I am on the signup page
    And the username "user1" already exists
    When I enter "user1" in the username field
    And I enter "Password123" in the password field
    And I enter "Password123" in the confirm password field
    And I click the "Create Account" button
    Then I should see error message that says "Username is already taken."

  Scenario: Press no on cancelling keeps user on signup page and data unchanged
    Given I am on the signup page
    And I enter "newuser" in the username field
    And I enter "Password123" in the password field
    And I enter "Password123" in the confirm password field
    When I click the "Cancel" button
    And confirmation popup says "Are you sure you want to cancel the process?"
    And I click the "No" button
    Then the username should be "newuser" in the username field
    And there should be "Password123" in the password field
    And there should be "Password123" in the confirm password field

  Scenario: Confirming cancellation takes user to log in page
    Given I am on the signup page
    And I enter "newuser" in the username field
    And I enter "Password123" in the password field
    And I enter "Password123" in the confirm password field
    When I click the "Cancel" button
    And confirmation popup says "Are you sure you want to cancel the process?"
    And I click the "Yes" button
    Then I should be redirected to login page

  Scenario: Only password field is filled
    Given I am on the signup page
    When I enter "user" in the username field
    And I enter "Password123" in the password field
    And I click the "Create Account" button
    Then I should see error that says "Please fill in all fields."

  Scenario: Only confirm password field is filled
    Given I am on the signup page
    When I enter "user" in the username field
    And I enter "Password123" in the confirm password field
    And I click the "Create Account" button
    Then I should see error that says "Please fill in all fields."
