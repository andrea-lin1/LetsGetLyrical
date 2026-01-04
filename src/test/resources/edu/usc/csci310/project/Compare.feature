Feature: Compare favorite song list with friends

  Scenario: Error if user tries to select nonexistent user to compare
    Given a user is logged in
    And the user is on the comparison friends page
    And the user has "User2" as a friend
    When user searches "User5" in Compare With Friends
    And the user clicks the "Select" button
    Then an error message is displayed "User not in friends list"

  Scenario: Comparing will display list of all songs in at least one’s friend list
    Given a user is logged in
    And the user is on the comparison friends page
    And the user has "User2" as a friend
    When user searches "User2" in Compare With Friends
    And the user clicks the "Select" button
    And "User2" is selected for comparison
    And the user clicks on the "Compare" button
    Then list of songs favorited by "User2" and user is displayed

  Scenario: Comparing will display number of lists each song appears in
    Given a user is logged in
    And the user has favorite song "Please Please Please"
    And the user is on the comparison friends page
    And the user has "User2" as a friend
    And "User2" has favorite song "Please Please Please"
    When user searches "User2" in Compare With Friends
    And the user clicks the "Select" button
    And "User2" is selected for comparison
    And the user clicks on the "Compare" button
    Then "Please Please Please" is listed with frequency of "2"

  Scenario: Comparison list ordered by number of lists song appears in
    Given a user is logged in
    And the user has favorite song "Please Please Please"
    And the user is on the comparison friends page
    And the user has "User2" as a friend
    And "User2" has favorite song "Fortnight"
    And "User2" has favorite song "Please Please Please"
    When user searches "User2" in Compare With Friends
    And the user clicks the "Select" button
    And "User2" is selected for comparison
    And the user clicks on the "Compare" button
    Then comparison list is ordered from highest to lowest frequency

  Scenario: Reverse button reverses comparison list ordering
    Given a user is logged in
    And the user has favorite song "cardigan"
    And the user has favorite song "Please Please Please"
    And the user is on the comparison friends page
    And the user has "User2" as a friend
    And "User2" has favorite song "Please Please Please"
    When user searches "User2" in Compare With Friends
    And the user clicks the "Select" button
    And "User2" is selected for comparison
    And the user clicks on the "Compare" button
    And the user clicks the "Reverse Order" button
    Then the comparison list is ordered from lowest to highest frequency

  Scenario: Clicking on song name displays artist and year of recording
    Given a user is logged in
    And the user has favorite song "Please Please Please"
    And the user is on the comparison friends page
    And the user has "User2" as a friend
    And "User2" has favorite song "Please Please Please"
    When user searches "User2" in Compare With Friends
    And the user clicks the "Select" button
    And "User2" is selected for comparison
    And the user clicks on the "Compare" button
    And the user clicks on "Please Please Please" in comparison list
    Then a popup displays "Sabrina Carpenter" and "2024"

  Scenario: Click or hover over list number lists users with song in favorites
    Given a user is logged in
    And the user has favorite song "Please Please Please"
    And the user is on the comparison friends page
    And the user has "User2" as a friend
    And "User2" has favorite song "Please Please Please"
    When user searches "User2" in Compare With Friends
    And the user clicks the "Select" button
    And "User2" is selected for comparison
    And the user clicks on the "Compare" button
    And "Please Please Please" is listed with frequency of "2"
    And the user clicks on frequency of "Please Please Please"
    Then "User2" and user's name is displayed for the song

  Scenario: Error if comparing friend with private favorites list
    Given a user is logged in
    And the user is on the comparison friends page
    And the user has "User3" as a friend
    And "User3" has a private favorites list
    When user searches "User3" in Compare With Friends
    And the user clicks the "Select" button
    Then an error message is displayed "User3’s favorites are private"

  Scenario: User compares favorites with a user on their friend list
    Given a user is logged in
    And the user is on the comparison friends page
    And the user has the friends "User2" and "User4"
    When user searches "User2" in Compare With Friends
    And the user clicks the "Select" button
    And user searches "User4" in Compare With Friends
    And the user clicks the "Select" button
    And "User2" and "User4 are selected for comparison
    And the user clicks on the "Compare" button
    Then info comparing the three favorites lists is displayed
