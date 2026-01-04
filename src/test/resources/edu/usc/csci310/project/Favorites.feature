Feature: Update and review favorite song list

  Scenario: Hovering over a song title shows up and down arrows
    Given a user is logged in
    And the user is on the word cloud page
    And the user goes to the favorites page
    Then the song "cardigan" is in the favorites list
    When the user hovers over the song title "cardigan"
    Then up and down arrow buttons should appear next to the song

  Scenario: Moving a song up
    Given a user is logged in
    And the user is on the word cloud page
    And the user goes to the favorites page
    Then the song "Please Please Please" is in the favorites list
    And "Please Please Please" is below "cardigan" in the favorites list
    When the user hovers over the song title "Please Please Please"
    And the user clicks the up arrow for the song "Please Please Please"
   Then "cardigan" is below "Please Please Please" in the favorites list

  Scenario: Moving a song down
    Given a user is logged in
    And the user is on the word cloud page
    And the user goes to the favorites page
    Then the song "Please Please Please" is in the favorites list
    And "Please Please Please" is below "cardigan" in the favorites list
    When the user hovers over the song title "cardigan"
    And the user clicks the down arrow for the song "cardigan"
    Then "cardigan" is below "Please Please Please" in the favorites list

  Scenario: Hovering over a song title reveals the delete button
    Given a user is logged in
    And the user is on the word cloud page
    And the user goes to the favorites page
    Then the song "cardigan" is in the favorites list
    When the user hovers over the song title "cardigan"
    Then a delete button should appear next to the song title

  Scenario: Clicking the delete button shows a confirmation popup
    Given a user is logged in
    And the user is on the word cloud page
    And the user goes to the favorites page
    Then the song "cardigan" is in the favorites list
    When the user hovers over the song title "cardigan"
    Then a delete button should appear next to the song title
    When the user clicks the delete button for the song title "cardigan"
    Then a popup asks "Are you sure you want to delete this song?"

  Scenario: Confirming delete removes the song from the favorites list
    Given a user is logged in
    And the user is on the word cloud page
    And the user goes to the favorites page
    Then the song "cardigan" is in the favorites list
    When the user hovers over the song title "cardigan"
    Then a delete button should appear next to the song title
    When the user clicks the delete button for the song title "cardigan"
    And a popup asks "Are you sure you want to delete this song?"
    And I click the "Confirm" button
    Then "cardigan" should be removed from the favorites list

  Scenario: Canceling delete keeps the song in the favorites list
    Given a user is logged in
    And the user is on the word cloud page
    And the user goes to the favorites page
    Then the song "cardigan" is in the favorites list
    When the user hovers over the song title "cardigan"
    Then a delete button should appear next to the song title
    When the user clicks the delete button for the song title "cardigan"
    And a popup asks "Are you sure you want to delete this song?"
    And I click the "Cancel" button
    Then "cardigan" should not be removed from the favorites list

  Scenario: Clicking "Delete All" opens a confirmation popup
    Given a user is logged in
    And the user is on the word cloud page
    And the user goes to the favorites page
    And "Please Please Please" is below "cardigan" in the favorites list
    When the user clicks the "Delete all Favorites" button
    Then a popup asks "Are you sure you want to delete all songs?"

  Scenario: Confirming "Delete All" removes all songs from the favorites list
    Given a user is logged in
    And the user is on the word cloud page
    And the user goes to the favorites page
    And "Please Please Please" is below "cardigan" in the favorites list
    When the user clicks the "Delete all Favorites" button
    Then a popup asks "Are you sure you want to delete all songs?"
    And the user clicks the "Confirm" button
    Then the favorites list should be empty

  Scenario: Canceling "Delete All" keeps songs in the favorites list
    Given a user is logged in
    And the user is on the word cloud page
    And the user goes to the favorites page
    And "Please Please Please" is below "cardigan" in the favorites list
    When the user clicks the "Delete all Favorites" button
    Then a popup asks "Are you sure you want to delete all songs?"
    And the user clicks the "Cancel" button
    Then "Please Please Please" is below "cardigan" in the favorites list

  Scenario: Favorites list is private by default
    Given I am on the signup page
    When I enter "user" in the username field
    And I enter "Password123" in the password field
    And I enter "Password123" in the confirm password field
    And I click the "Create Account" button
    And I click the "OK" button
    Then I should be redirected to login page
    And I enter my username on login page
    And I enter my password on login page
    And I click the "Submit" button
    And the user is on the word cloud page
    And the user goes to the favorites page
    Then the visibility toggle button should show "Make Public"

  Scenario: Making the favorites list public
    Given a user is logged in
    And the user is on the word cloud page
    And the user goes to the favorites page
    When the user clicks the "Make Public" button
    Then the visibility toggle button should show "Make Private"

  Scenario: Making the favorites list private
    Given a user is logged in
    And the user is on the word cloud page
    And the user goes to the favorites page
    And the user clicks the "Make Public" button
    And the user clicks the "Make Private" button
    Then the visibility toggle button should show "Make Public"

  Scenario: Users can visit a page that lists songs in favorites list
    Given a user is logged in
    And the user is on the word cloud page
    And the user goes to the favorites page
    Then "Please Please Please" is below "cardigan" in the favorites list

  Scenario: Changes to favorites list persist
    Given a user is logged in
    And the user is on the word cloud page
    And the user goes to the favorites page
    Then the song "Please Please Please" is in the favorites list
    And "Please Please Please" is below "cardigan" in the favorites list
    When the user hovers over the song title "Please Please Please"
    And the user clicks the up arrow for the song "Please Please Please"
    And "cardigan" is below "Please Please Please" in the favorites list
    And the user goes to the word cloud page
    And the user goes to the favorites page
    Then "cardigan" is below "Please Please Please" in the favorites list

  Scenario: Clicking a song displays additional song information
    Given a user is logged in
    And the user is on the word cloud page
    And the user goes to the favorites page
    When the user clicks on the song title "cardigan"
    Then a popup should appear showing the song details of "cardigan"


  Scenario: Changed privacy status persists after logging back in
    Given I am on the signup page
    When I enter "user" in the username field
    And I enter "Password123" in the password field
    And I enter "Password123" in the confirm password field
    And I click the "Create Account" button
    And I click the "OK" button
    Then I should be redirected to login page
    And I enter my username on login page
    And I enter my password on login page
    And I click the "Submit" button
    And the user is on the word cloud page
    And the user goes to the favorites page
    When the user clicks the "Make Public" button
    Then the visibility toggle button should show "Make Private"
    And the user logs out
    Then I should be redirected to login page
    And I enter my username on login page
    And I enter my password on login page
    And I click the "Submit" button
    And the user is on the word cloud page
    And the user goes to the favorites page
    Then the visibility toggle button should show "Make Private"
