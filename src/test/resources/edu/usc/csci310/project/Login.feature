Feature: Login and app security

  Scenario: Login page must have link to signup page
    Given the user is on the login page
    When the login page loads
    Then there should be a visible link labeled "Sign up"
    And clicking the "Sign up" link should take the user to signup page

  Scenario: Initial page when going to host 8080 should be login page
    When the user navigates to localhost:8080
    Then the login page should be displayed

  Scenario: User login fails 3 times but not in 1 minute, no account lock
    Given the user is on the login page
    And the user enters their username
    And the user enters in an incorrect password
    And the user clicks the log in button
    And the user enters their username
    And the user enters in an incorrect password
    And the user clicks the log in button
    And the user waits one minute
    And the user enters their username
    And the user enters in an incorrect password
    When the user clicks the log in button
    Then the user's account is not locked

  Scenario: After 3 log in failures in a minute, the account is locked
    Given the user is on the login page
    And the user enters their username
    And the user enters in an incorrect password
    And the user clicks the log in button
    And the user enters their username
    And the user enters in an incorrect password
    And the user clicks the log in button
    And the user enters their username
    And the user enters in an incorrect password
    And the user clicks the log in button
    And the user enters their username
    And the user enters in the correct password
    When the user clicks the log in button
    Then a message is shown "Account is locked."
    And the user cannot access account

  Scenario: A locked account is reset after 30 seconds
    Given the user is on the login page
    And the user locked their account
    When the user waits 30 seconds
    And the user enters their username
    And the user enters in the correct password
    And the user clicks the log in button
    Then the user can log in successfully
