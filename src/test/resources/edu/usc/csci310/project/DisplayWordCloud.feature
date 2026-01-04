Feature: Displaying and interacting with the word cloud

  Scenario: User clicks on a word in the word cloud and displays list of songs
    Given a user is logged in
    And the user is on the word cloud page
    When the user searches "Taylor Swift"
    And the user clicks the "Search" button
    And the user selects "Fortnight"
    And the user selects "cardigan"
    And the user enters number of songs "2"
    And the user clicks the "Submit" button
    And the user clicks the word "know"
    Then all songs in the cloud are displayed with their frequency of "know"

  Scenario: Word cloud excludes filler words
    Given a user is logged in
    And the user is on the word cloud page
    When the user searches "Taylor Swift"
    And the user clicks the "Search" button
    And the user selects "cardigan"
    And the user enters number of songs "1"
    And the user clicks the "Submit" button
    Then the word cloud should not contain the words "the" and "a"

  Scenario: Word size in cloud is proportional to frequency
    Given a user is logged in
    And the user is on the word cloud page
    When the user searches "Taylor Swift"
    And the user clicks the "Search" button
    And the user selects "Fortnight"
    And the user enters number of songs "1"
    And the user clicks the "Submit" button
    Then the word "touch" should appear larger than the word "about"

  Scenario: Word cloud has maximum 100 unique words
    Given a user is logged in
    And the user is on the word cloud page
    When the user searches "Taylor Swift"
    And the user clicks the "Search" button
    And the user selects "Fortnight"
    And the user selects "cardigan"
    And the user enters number of songs "2"
    And the user clicks the "Submit" button
    Then word cloud only displays the 100 words with highest frequencies

  Scenario: User switches to tabular representation of word cloud
    Given a user is logged in
    And the user is on the word cloud page
    When the user searches "Taylor Swift"
    And the user clicks the "Search" button
    And the user selects "Fortnight"
    And the user selects "cardigan"
    And the user enters number of songs "2"
    And the user clicks the "Submit" button
    And the user clicks on the "Change to Table View" button
    Then words are displayed as a table ordered by freq from high to low
    And each word should be displayed with its frequency

  Scenario: User views song lyrics and info from word cloud interaction
    Given a user is logged in
    And the user is on the word cloud page
    When the user searches "Taylor Swift"
    And the user clicks the "Search" button
    And the user selects "Fortnight"
    And the user selects "cardigan"
    And the user enters number of songs "2"
    And the user clicks the "Submit" button
    And the user clicks the word "touch"
    And the user clicks on "Fortnight" in the list
    Then a popup should display the full lyrics of the song
    And the word "touch" should be highlighted in the lyrics
    And the popup displays "Fortnight" for song
    And the popup displays "Taylor Swift" for artist
    And the popup displays "2024" for year

  Scenario: Words in word cloud are stemmed
    Given a user is logged in
    And the user is on the word cloud page
    When the user searches "Taylor Swift"
    And the user clicks the "Search" button
    And the user selects "Fortnight"
    And the user enters number of songs "1"
    And the user clicks the "Submit" button
    Then the cloud displays "ruin" instead of "ruining"

  Scenario: User switches back to cloud representation from table view
    Given a user is logged in
    And the user is on the word cloud page in table view
    When the user clicks the "Change To Word Cloud View" button
    Then the words are displayed in cloud format

  Scenario: Hovering over a song in the list shows a favorite button
    Given a user is logged in
    And the user is on the word cloud page
    When the user searches "Taylor Swift"
    And the user clicks the "Search" button
    And the user selects "cardigan"
    And the user selects "Fortnight"
    And the user enters number of songs "2"
    And the user clicks the "Submit" button
    And the user clicks the word "touch"
    And hovers over the song "Fortnight"
    Then a favorite button appears

  Scenario: User adds song to favorites list
    Given a user is logged in
    And the user is on the word cloud page
    When the user searches "Taylor Swift"
    And the user clicks the "Search" button
    And the user selects "cardigan"
    And the user selects "Fortnight"
    And the user enters number of songs "2"
    And the user clicks the "Submit" button
    And the user clicks the word "touch"
    And hovers over the song "Fortnight"
    And a favorite button appears
    And the user clicks the "Add to Favorites" button
    Then a confirmation message is displayed

  Scenario: Error if favorite song that is already on favorites list
    Given a user is logged in
    And the user has "Fortnight" on favorites list
    And the user is on the word cloud page
    When the user searches "Taylor Swift"
    And the user clicks the "Search" button
    And the user selects "cardigan"
    And the user enters number of songs "1"
    And the user clicks the "Submit" button
    And the user clicks the word "know"
    And hovers over the song "cardigan"
    And the user clicks the "Add to Favorites" button
    Then error message is displayed "Song is already favorited"

  Scenario: Word cloud must be generated in less than one second
    Given a user is logged in
    And the user is on the word cloud page
    When the user searches "Taylor Swift"
    And the user clicks the "Search" button
    And the user selects "cardigan"
    And the user selects "Fortnight"
    And the user enters number of songs "2"
    And the user clicks the "Submit" button
    Then a word cloud is generated in less than ten seconds
