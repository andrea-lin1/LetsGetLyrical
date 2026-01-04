package edu.usc.csci310.project;

import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Wait;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

public class SearchStepDef {

    @Given("a user is logged in")
    public void aUserIsLoggedIn() {
        WebDriverManager.getDriver().get(Hooks.ROOT_URL);
        Wait<WebDriver> wait = new WebDriverWait(WebDriverManager.getDriver(), Duration.ofSeconds(10));
        WebElement usernameField = wait.until(ExpectedConditions.presenceOfElementLocated(By.ById.id("username")));
        usernameField.clear();
        usernameField.sendKeys("user1");
        WebElement passwordField = wait.until(ExpectedConditions.presenceOfElementLocated(By.ById.id("password")));
        passwordField.clear();
        passwordField.sendKeys("Password123!");
        WebElement logInButton = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//*[contains(text(), \"Submit\")]")));
        logInButton.click();
    }

    @And("the user is on the word cloud page")
    public void theUserIsOnTheWordCloudPage() {
        Wait<WebDriver> wait = new WebDriverWait(WebDriverManager.getDriver(), Duration.ofSeconds(10));
        wait.until(ExpectedConditions.urlMatches(Hooks.ROOT_URL + "/song-lookup"));
    }

    @When("the user searches {string}")
    public void theUserSearches(String artist) {
        Wait<WebDriver> wait = new WebDriverWait(WebDriverManager.getDriver(), Duration.ofSeconds(10));
        WebElement artistField = wait.until(ExpectedConditions.presenceOfElementLocated(By.ById.id("artist-input")));
        artistField.clear();
        artistField.sendKeys(artist);
    }

    @And("the user clicks the {string} button")
    public void theUserClicksTheButton(String button) {
        Wait<WebDriver> wait = new WebDriverWait(WebDriverManager.getDriver(), Duration.ofSeconds(10));
        WebElement myButton = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//*[contains(text(), \""+ button +"\")]")));
        myButton.click();
    }

    @Then("a list of songs by Taylor Swift is displayed")
    public void aListOfSongsByTaylorSwiftIsDisplayed() {
        Wait<WebDriver> wait = new WebDriverWait(WebDriverManager.getDriver(), Duration.ofSeconds(15));
        WebElement songResults = wait.until(ExpectedConditions.visibilityOfElementLocated(By.ByClassName.className("song-results")));
        assertTrue(songResults.isDisplayed());
    }

    @When("the user selects \"Fortnight\"")
    public void theUserSelectsFortnight(){
        Wait<WebDriver> wait = new WebDriverWait(WebDriverManager.getDriver(), Duration.ofSeconds(15));
        WebElement checkBox = wait.until(ExpectedConditions.visibilityOfElementLocated(By.ByXPath.xpath("//*[@id=\"root\"]/div/div[1]/div[2]/div[1]/div[3]/div[1]")));
        checkBox.click();
    }

    @And("the user selects \"cardigan\"")
    public void theUserSelectsCardigan(){
        Wait<WebDriver> wait = new WebDriverWait(WebDriverManager.getDriver(), Duration.ofSeconds(15));
        WebElement checkBox = wait.until(ExpectedConditions.visibilityOfElementLocated(By.ByXPath.xpath("//*[@id=\"root\"]/div/div[1]/div[2]/div[1]/div[4]/div[1]")));
        checkBox.click();
    }

    @And("the user enters number of songs {string}")
    public void theUserEntersNumberOfSongs(String songsNum) {
        Wait<WebDriver> wait = new WebDriverWait(WebDriverManager.getDriver(), Duration.ofSeconds(10));
        WebElement numField = wait.until(ExpectedConditions.presenceOfElementLocated(By.ById.id("top-songs-input")));
        numField.clear();
        numField.clear();
        numField.sendKeys(songsNum);
    }


    @Then("the user should see a word cloud displayed")
    public void theUserShouldSeeAWordCloudDisplayed() {
        Wait<WebDriver> wait = new WebDriverWait(WebDriverManager.getDriver(), Duration.ofSeconds(25));
        WebElement cloud = wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("[style='-webkit-tap-highlight-color: rgba(0, 0, 0, 0);']")));
        assertTrue(cloud.isDisplayed());
    }

    @And("the user sees a word cloud displayed")
    public void theUserSeesAWordCloudDisplayed() {
        Wait<WebDriver> wait = new WebDriverWait(WebDriverManager.getDriver(), Duration.ofSeconds(25));
        WebElement cloud = wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("[style='-webkit-tap-highlight-color: rgba(0, 0, 0, 0);']")));
    }

    @Then("the word cloud should update")
    public void theWordCloudShouldUpdate() throws InterruptedException {
        Wait<WebDriver> wait = new WebDriverWait(WebDriverManager.getDriver(), Duration.ofSeconds(25));
        Thread.sleep(20000);
        WebElement cloud = wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("[style='-webkit-tap-highlight-color: rgba(0, 0, 0, 0);']")));
        assertTrue(cloud.isDisplayed());
        WebElement tableButton = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//*[contains(text(), \"Change To Table View\")]")));
        tableButton.click();
        WebElement touch = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//*[@id=\"root\"]/div/div[1]/div[1]/div[2]/ul/li[2]")));
        assertTrue(WebDriverManager.getDriver().getPageSource().contains("touch: 15"));
    }

    @Then("the {string} top {string} songs are used in the cloud")
    public void theTopSongsAreUsedInTheCloud(String arg0, String arg1) {
        Wait<WebDriver> wait = new WebDriverWait(WebDriverManager.getDriver(), Duration.ofSeconds(25));
        WebElement cloud = wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("[style='-webkit-tap-highlight-color: rgba(0, 0, 0, 0);']")));
        assertTrue(cloud.isDisplayed());
    }

    @And("the user does not enter 1 for number of songs")
    @And("the user leaves the number of songs field empty")
    public void theUserLeavesTheNumberOfSongsFieldEmpty() {
        Wait<WebDriver> wait = new WebDriverWait(WebDriverManager.getDriver(), Duration.ofSeconds(10));
        WebElement numField = wait.until(ExpectedConditions.presenceOfElementLocated(By.ById.id("top-songs-input")));
        numField.clear();
    }

    @And("there is no word cloud")
    public void thereIsNoWordCloud() {}

    @Then("an error message is displayed \"Artist name cannot be blank\"")
    public void anErrorMessageIsDisplayedArtistBlank() {
        Wait<WebDriver> wait = new WebDriverWait(WebDriverManager.getDriver(), Duration.ofSeconds(15));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.ByClassName.className("modal")));
        assertTrue(WebDriverManager.getDriver().getPageSource().contains("Please enter an artist name."));
    }

    @Then("an error message is displayed \"Artist does not exist\"")
    public void anErrorMessageIsDisplayedArtistDoesNotExist() {
        Wait<WebDriver> wait = new WebDriverWait(WebDriverManager.getDriver(), Duration.ofSeconds(15));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.ByClassName.className("modal")));
        assertTrue(WebDriverManager.getDriver().getPageSource().contains("No artist found with that name."));
    }

    @And("the user does not select any songs")
    public void theUserDoesNotSelectAnySongs() {
        Wait<WebDriver> wait = new WebDriverWait(WebDriverManager.getDriver(), Duration.ofSeconds(15));
        WebElement songResults = wait.until(ExpectedConditions.visibilityOfElementLocated(By.ByClassName.className("song-results")));
    }

    @Then("an error message is displayed \"Please select at least one song\"")
    public void anErrorMessageIsDisplayedSongsPleaseSelectAtLeastOneSong() {
        Wait<WebDriver> wait = new WebDriverWait(WebDriverManager.getDriver(), Duration.ofSeconds(15));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.ByClassName.className("modal")));
        assertTrue(WebDriverManager.getDriver().getPageSource().contains("Please select at least one song."));
    }

    @Then("an error message is displayed \"Please enter a number of songs\"")
    public void anErrorMessageIsDisplayedNumberOfSongs() {
        Wait<WebDriver> wait = new WebDriverWait(WebDriverManager.getDriver(), Duration.ofSeconds(15));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.ByClassName.className("modal")));
        assertTrue(WebDriverManager.getDriver().getPageSource().contains("Please enter a valid number of songs (1 or more)."));
    }

    @Then("an error message is displayed \"No pre existing cloud\"")
    public void anErrorMessageIsDisplayedNoPreExistingCloud() {
        Wait<WebDriver> wait = new WebDriverWait(WebDriverManager.getDriver(), Duration.ofSeconds(15));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.ByClassName.className("modal")));
        assertTrue(WebDriverManager.getDriver().getPageSource().contains("The word cloud is empty."));
    }

    @Then("the song \"Baby\" is listed on the page")
    public void theSongBabyIsListedOnThePage() {
        Wait<WebDriver> wait = new WebDriverWait(WebDriverManager.getDriver(), Duration.ofSeconds(15));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.ByClassName.className("song-results")));
        assertTrue(WebDriverManager.getDriver().getPageSource().contains("Baby"));
    }

    @Then("a selection popup appears with possible artist names and photos")
    public void aSelectionPopupAppearsWithPossibleArtistNamesAndPhotos() {
        Wait<WebDriver> wait = new WebDriverWait(WebDriverManager.getDriver(), Duration.ofSeconds(15));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.ByXPath.xpath("//*[@id=\"root\"]/div/div/div[3]/div")));
    }


    @Then("{string} top songs by {string} are used to create the word cloud")
    public void topSongsByAreUsedToCreateTheWordCloud(String arg0, String arg1) {
        Wait<WebDriver> wait = new WebDriverWait(WebDriverManager.getDriver(), Duration.ofSeconds(15));
        WebElement cloud = wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("[style='-webkit-tap-highlight-color: rgba(0, 0, 0, 0);']")));
        assertTrue(cloud.isDisplayed());
    }

    @Then("user's favorite songs are added to word cloud")
    public void usersFavoriteSongsAreAddedToWordCloud() throws InterruptedException {
        Wait<WebDriver> wait = new WebDriverWait(WebDriverManager.getDriver(), Duration.ofSeconds(25));
        Thread.sleep(20000);
        WebElement cloud = wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("[style='-webkit-tap-highlight-color: rgba(0, 0, 0, 0);']")));
        assertTrue(cloud.isDisplayed());
        WebElement tableButton = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//*[contains(text(), \"Change To Table View\")]")));
        tableButton.click();
        WebElement touch = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//*[@id=\"root\"]/div/div[1]/div[1]/div[2]/ul/li[2]")));
        assertTrue(WebDriverManager.getDriver().getPageSource().contains("please"));
    }

    @Then("a new word cloud is created from favorites list")
    public void wordCloudFromFavorites() {
        Wait<WebDriver> wait = new WebDriverWait(WebDriverManager.getDriver(), Duration.ofSeconds(15));
        WebElement cloud = wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("[style='-webkit-tap-highlight-color: rgba(0, 0, 0, 0);']")));
        assertTrue(cloud.isDisplayed());
    }

    @When("the user selects \"Justin Bieber\" from the popup")
    public void theUserSelectsFromThePopup() {
        Wait<WebDriver> wait = new WebDriverWait(WebDriverManager.getDriver(), Duration.ofSeconds(15));
        WebElement checkBox = wait.until(ExpectedConditions.visibilityOfElementLocated(By.ByXPath.xpath("//*[@id=\"root\"]/div/div/div[3]/div/div[1]")));
        checkBox.click();
    }

    @When("the user leaves artist field blank")
    public void theUserLeavesArtistFieldBlank() {
        Wait<WebDriver> wait = new WebDriverWait(WebDriverManager.getDriver(), Duration.ofSeconds(10));
        WebElement artistField = wait.until(ExpectedConditions.presenceOfElementLocated(By.ById.id("artist-input")));
        artistField.clear();
    }

    @And("the user has songs in their favorites list")
    public void theUserHasSongsInTheirFavoritesList() {}

    @And("a word cloud already exists")
    public void aWordCloudAlreadyExists() {
        Wait<WebDriver> wait = new WebDriverWait(WebDriverManager.getDriver(), Duration.ofSeconds(25));
        theUserSearches("Taylor Swift");
        theUserClicksTheButton("Search");
        theUserSelectsFortnight();
        theUserEntersNumberOfSongs("1");
        theUserClicksTheButton("Submit");
        wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("[style='-webkit-tap-highlight-color: rgba(0, 0, 0, 0);']")));
    }

    @Then("an error message is displayed \"Please enter the number of songs\"")
    public void anErrorMessageIsDisplayedSongsPleaseEnterTheNumberOfSongs() {
        Wait<WebDriver> wait = new WebDriverWait(WebDriverManager.getDriver(), Duration.ofSeconds(15));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.ByClassName.className("modal")));
        assertTrue(WebDriverManager.getDriver().getPageSource().contains("Please enter a valid number of songs (1 or more)."));
    }

    @And("the user selects 1 song")
    public void theUserSelectsSongs() {
        Wait<WebDriver> wait = new WebDriverWait(WebDriverManager.getDriver(), Duration.ofSeconds(15));
        WebElement checkBox = wait.until(ExpectedConditions.visibilityOfElementLocated(By.ByXPath.xpath("//*[@id=\"root\"]/div/div/div[2]/div[1]/div[2]/div[1]")));
        checkBox.click();
    }
}