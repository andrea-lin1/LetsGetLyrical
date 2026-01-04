Feature: Find your lyrical soul mate and enemy

  Scenario: A lyrical soulmate is given to the user
    Given a user is logged in
    And the user is on the word cloud page
    And the user searches "Taylor Swift"
    And the user clicks the "Search" button
    Then a list of songs by Taylor Swift is displayed
    When the user selects "Fortnight"
    And the user selects "cardigan"
    And the user enters number of songs "2"
    And the user clicks the "Submit" button
    And the user clicks on the "Change to Table View" button
    And the user clicks on the word "touch: 15"
    And the user hovers over the song "Fortnight"
    Then the Add to Favorites button should appear
    And the user clicks the Add to Favorites button
    And the user goes to the favorites page
    Then the song "Fortnight" is in the favorites list
    And I click the "Make Public" button
    And the user goes to the Soulmate and Enemy Page
    And the user clicks the "Find Soulmate" button
    Then a username of another user is displayed as their soulmate


  Scenario: A lyrical enemy is given to the user
    Given a user is logged in
    And the user is on the word cloud page
    And the user goes to the favorites page
    Then the song "Cardigan" is in the favorites list
    And I click the "Make Public" button
    And the user goes to the Soulmate and Enemy Page
    And the user clicks the "Find Enemy" button
    Then a username of another user is displayed as their enemy

  Scenario: Mutual soulmates trigger celebratory animated overlay
    Given a user is logged in
    And the user is on the word cloud page
    And the user searches "Taylor Swift"
    And the user clicks the "Search" button
    Then a list of songs by Taylor Swift is displayed
    When the user selects "Fortnight"
    And the user selects "cardigan"
    And the user enters number of songs "2"
    And the user clicks the "Submit" button
    And the user clicks on the "Change to Table View" button
    And the user clicks on the word "touch: 15"
    And the user hovers over the song "Fortnight"
    Then the Add to Favorites button should appear
    And the user clicks the Add to Favorites button
    And the user goes to the favorites page
    Then the song "Fortnight" is in the favorites list
    And I click the "Make Public" button
    And the user goes to the Soulmate and Enemy Page
    And the user clicks the "Find Soulmate" button
    Then a mutual overlay appears for "soulmate"


  Scenario: Mutual enemies trigger sinister animated overlay
    Given a user is logged in
    And the user is on the word cloud page
    And the user goes to the favorites page
    Then the song "Cardigan" is in the favorites list
    And I click the "Make Public" button
    And the user goes to the Soulmate and Enemy Page
    And the user clicks the "Find Enemy" button
    Then a username of another user is displayed as their enemy
