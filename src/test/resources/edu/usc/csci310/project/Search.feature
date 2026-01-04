Feature: Search for songs to make word clouds

  Scenario: User searches artist, songs are displayed, creates cloud
    Given a user is logged in
    And the user is on the word cloud page
    When the user searches "Taylor Swift"
    And the user clicks the "Search" button
    Then a list of songs by Taylor Swift is displayed
    When the user selects "Fortnight"
    And the user selects "cardigan"
    And the user enters number of songs "2"
    And the user clicks the "Submit" button
    Then the user should see a word cloud displayed

  Scenario: An error is displayed if artist does not exist
    Given a user is logged in
    And the user is on the word cloud page
    When the user searches "Isai Rajaraman jfdkafjdskfdjlk"
    And the user clicks the "Search" button
    Then an error message is displayed "Artist does not exist"

  Scenario: Word cloud updates when new song is added
    Given a user is logged in
    And the user is on the word cloud page
    And the user searches "Taylor Swift"
    And the user clicks the "Search" button
    When the user selects "cardigan"
    And the user enters number of songs "1"
    And the user clicks the "Submit" button
    And the user sees a word cloud displayed
    And the user searches "Taylor Swift"
    And the user clicks the "Search" button
    And the user selects "Fortnight"
    And the user enters number of songs "1"
    And the user clicks the "Add to Result" button
    Then the word cloud should update

  Scenario: User adds favorite songs to the word cloud
    Given a user is logged in
    And the user has songs in their favorites list
    And the user is on the word cloud page
    And a word cloud already exists
    When the user clicks the "Add Favorites to Cloud" button
    Then user's favorite songs are added to word cloud

  Scenario: User creates word cloud from favorites list
    Given a user is logged in
    And the user has songs in their favorites list
    And the user is on the word cloud page
    When the user clicks the "Create Cloud from Favorites" button
    Then a new word cloud is created from favorites list

  Scenario: Creates word cloud from specified number of top songs
    Given a user is logged in
    And the user is on the word cloud page
    And the user searches "Ariana Grande"
    And the user enters number of songs "5"
    When the user clicks the "Submit" button
    Then the "5" top "Ariana Grande" songs are used in the cloud

  Scenario: Ambiguous artist name shows selection popup
    Given a user is logged in
    And the user is on the word cloud page
    When the user searches "Justin"
    And the user enters number of songs "2"
    And the user clicks the "Search" button
    Then a selection popup appears with possible artist names and photos
    When the user selects "Justin Bieber" from the popup
    Then the song "Baby" is listed on the page

  Scenario: Error when no number is provided for top songs
    Given a user is logged in
    And the user is on the word cloud page
    When the user searches "Taylor Swift"
    And the user leaves the number of songs field empty
    And the user clicks the "Submit" button
    Then an error message is displayed "Please enter a number of songs"

  Scenario: Error when artist name is blank
    Given a user is logged in
    And the user is on the word cloud page
    When the user leaves artist field blank
    And the user clicks the "Submit" button
    Then an error message is displayed "Artist name cannot be blank"

  Scenario: Error when no songs are selected for manual submission
    Given a user is logged in
    And the user is on the word cloud page
    When the user searches "Taylor Swift"
    And the user enters number of songs "2"
    And the user clicks the "Search" button
    And the user does not select any songs
    And the user clicks the "Submit" button
    Then an error message is displayed "Please select at least one song"

  Scenario: Error when no number is provided for manual submission
    Given a user is logged in
    And the user is on the word cloud page
    When the user searches "Taylor Swift"
    And the user clicks the "Search" button
    And the user selects 1 song
    And the user does not enter 1 for number of songs
    And the user clicks the "Submit" button
    Then an error message is displayed "Please enter the number of songs"

  Scenario: Error when adding to cloud with no pre existing cloud
    Given a user is logged in
    And the user is on the word cloud page
    And there is no word cloud
    And the user searches "Taylor Swift"
    And the user clicks the "Search" button
    When the user selects "Fortnight"
    And the user enters number of songs "1"
    And the user clicks the "Add to Result" button
    Then an error message is displayed "No pre existing cloud"
