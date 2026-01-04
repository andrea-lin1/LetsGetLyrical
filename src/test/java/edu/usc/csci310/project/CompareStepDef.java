package edu.usc.csci310.project;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Wait;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class CompareStepDef {

    @And("the user is on the comparison friends page")
    public void theUserIsOnTheComparisonFriendsPage() {
        Wait<WebDriver> wait = new WebDriverWait(WebDriverManager.getDriver(), Duration.ofSeconds(10));
        wait.until(ExpectedConditions.urlMatches(Hooks.ROOT_URL + "/song-lookup"));
        WebDriverManager.getDriver().get(Hooks.ROOT_URL + "/favorites");
        wait.until(ExpectedConditions.urlMatches(Hooks.ROOT_URL + "/favorites"));
        WebElement makePublic = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//*[contains(text(), \"Make Public\")]")));
        makePublic.click();
        wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//*[contains(text(), \"Make Private\")]")));
        WebDriverManager.getDriver().get(Hooks.ROOT_URL + "/friends");
        wait.until(ExpectedConditions.urlMatches(Hooks.ROOT_URL + "/friends"));
    }


    @And("the user has \"User3\" as a friend")
    @And("the user has the friends \"User2\" and \"User4\"")
    @And("the user has \"User2\" as a friend")
    public void theUserHasAsAUser2AsAFriend() {}

    @And("\"User3\" has a private favorites list")
    public void theUserHasAPrivateFavoritesList() {}

    @And("\"User2\" has favorite song \"Please Please Please\"")
    @And("\"User2\" has favorite song \"Fortnight\"")
    @And("the user has favorite song \"Please Please Please\"")
    @And("the user has favorite song \"cardigan\"")
    public void theUserHasFavoriteSongCardigan() {}

    @When("user searches {string} in Compare With Friends")
    public void userSearchesInCompareWithFriends(String otherUser) {
        WebDriverWait wait = new WebDriverWait(WebDriverManager.getDriver(), Duration.ofSeconds(10));
        WebElement friendField = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//*[@id=\"root\"]/div/div/div[2]/div[1]/input")));
        friendField.clear();
        friendField.sendKeys(otherUser);
    }

    @And("\"User2\" is selected for comparison")
    public void userIsSelectedForComparison() {
        WebDriverWait wait = new WebDriverWait(WebDriverManager.getDriver(), Duration.ofSeconds(10));
        wait.until(ExpectedConditions.textToBePresentInElementLocated(By.xpath("//*[@id=\"root\"]/div/div/div[2]/div[2]/p"), "User2"));
    }

    @And("\"User2\" and \"User4 are selected for comparison")
    public void userIsSelectedForComparisonAnd() {
        WebDriverWait wait = new WebDriverWait(WebDriverManager.getDriver(), Duration.ofSeconds(10));
        wait.until(ExpectedConditions.textToBePresentInElementLocated(By.xpath("//*[@id=\"root\"]/div/div/div[2]/div[2]/p"), "User2, User4"));
    }

    @Then("an error message is displayed \"User not in friends list\"")
    public void anErrorMessageIsDisplayedUserNotInFriendsList() {
        WebDriverWait wait = new WebDriverWait(WebDriverManager.getDriver(), Duration.ofSeconds(10));
        wait.until(ExpectedConditions.presenceOfElementLocated(By.ByClassName.className("error-message")));
        assertTrue(WebDriverManager.getDriver().getPageSource().contains("User not in your friends list."));
    }

    @Then("list of songs favorited by \"User2\" and user is displayed")
    public void listOfSongsFavoritedByUserIsDisplayed() {
        WebDriverWait wait = new WebDriverWait(WebDriverManager.getDriver(), Duration.ofSeconds(10));
        WebElement list = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//*[@id=\"root\"]/div/div/div[2]/div[3]/ul")));
        assertTrue(list.isDisplayed());
    }

    @Then("\"Please Please Please\" is listed with frequency of \"2\"")
    public void pleasePleaseIsListedWithFrequencyOf2() {
        Wait<WebDriver> wait = new WebDriverWait(WebDriverManager.getDriver(), Duration.ofSeconds(10));
        WebElement pleasePleasePlease = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//*[@id=\"root\"]/div/div/div[2]/div[3]/ul/li[1]/span[1]")));
        assertTrue(WebDriverManager.getDriver().getPageSource().contains("Please Please Please"));
        WebElement number = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//*[@id=\"root\"]/div/div/div[2]/div[3]/ul/li[1]/span[2]")));
        assertTrue(number.getText().contains("2"));
    }

    @Then("comparison list is ordered from highest to lowest frequency")
    public void comparisonListIsOrderedFromHighestToLowestFrequency() {
        Wait<WebDriver> wait = new WebDriverWait(WebDriverManager.getDriver(), Duration.ofSeconds(10));
        WebElement pleasePleasePlease = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//*[@id=\"root\"]/div/div/div[2]/div[3]/ul/li[1]/span[1]")));
        assertTrue(pleasePleasePlease.getText().contains("Please Please Please"));
    }

    @Then("the comparison list is ordered from lowest to highest frequency")
    public void theComparisonListIsOrderedFromLowestToHighestFrequency() {
        Wait<WebDriver> wait = new WebDriverWait(WebDriverManager.getDriver(), Duration.ofSeconds(10));
        WebElement pleasePleasePlease = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//*[@id=\"root\"]/div/div/div[2]/div[3]/ul/li[3]/span[1]")));
        assertTrue(pleasePleasePlease.getText().contains("Please Please Please"));
    }

    @And("the user clicks on \"Please Please Please\" in comparison list")
    public void theUserClicksOnPleasePleaseInComparisonList() {
        WebDriverWait wait = new WebDriverWait(WebDriverManager.getDriver(), Duration.ofSeconds(10));
        WebElement pleasePleasePlease = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//*[@id=\"root\"]/div/div/div[2]/div[3]/ul/li[1]/span[1]")));
        pleasePleasePlease.click();
    }

    @Then("a popup displays \"Sabrina Carpenter\" and \"2024\"")
    public void aPopupDisplayesSabrinaCarpenterAnd2024() {
        WebDriverWait wait = new WebDriverWait(WebDriverManager.getDriver(), Duration.ofSeconds(10));
        WebElement popup = wait.until(ExpectedConditions.presenceOfElementLocated(By.ByClassName.className("popup-content")));
        assertTrue(popup.isDisplayed());
        assertTrue(WebDriverManager.getDriver().getPageSource().contains("Artist: Sabrina Carpenter"));
        assertTrue(WebDriverManager.getDriver().getPageSource().contains("Year: 2024"));
    }

    @And("the user clicks on the \"Compare\" button")
    public void theUserClicksOnTheCompareButton() {
        WebDriverWait wait = new WebDriverWait(WebDriverManager.getDriver(), Duration.ofSeconds(10));
        WebElement compare = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//*[@id=\"root\"]/div/div/div[2]/button")));
        compare.click();
        compare.click();
    }

    @And("the user clicks on frequency of \"Please Please Please\"")
    public void theUserClicksOnFrequencyOfPleasePlease() {
        WebDriverWait wait = new WebDriverWait(WebDriverManager.getDriver(), Duration.ofSeconds(10));
        WebElement number = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//*[@id=\"root\"]/div/div/div[2]/div[3]/ul/li[1]/span[2]")));
        number.click();
    }

    @Then("\"User2\" and user's name is displayed for the song")
    public void usersNameIsDisplayedForTheSong() {
        WebDriverWait wait = new WebDriverWait(WebDriverManager.getDriver(), Duration.ofSeconds(10));
        WebElement popup = wait.until(ExpectedConditions.presenceOfElementLocated(By.ByClassName.className("popup-content")));
        assertTrue(popup.isDisplayed());
        assertTrue(WebDriverManager.getDriver().getPageSource().contains("user"));
        assertTrue(WebDriverManager.getDriver().getPageSource().contains("User2"));
    }

    @Then("an error message is displayed \"User3’s favorites are private\"")
    public void anErrorMessageIsDisplayedUser3sFavoritesArePrivate() {
        WebDriverWait wait = new WebDriverWait(WebDriverManager.getDriver(), Duration.ofSeconds(10));
        wait.until(ExpectedConditions.presenceOfElementLocated(By.ByClassName.className("error-message")));
        assertTrue(WebDriverManager.getDriver().getPageSource().contains("This user's favorites are private."));
    }

    @Then("info comparing the three favorites lists is displayed")
    public void infoComparingThreeFavoriteListsIsDisplayed() {
        WebDriverWait wait = new WebDriverWait(WebDriverManager.getDriver(), Duration.ofSeconds(10));
        WebElement list = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//*[@id=\"root\"]/div/div/div[2]/div[3]/ul")));
        assertTrue(list.isDisplayed());
    }

}
