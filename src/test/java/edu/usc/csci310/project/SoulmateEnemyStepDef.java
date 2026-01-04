package edu.usc.csci310.project;

import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.junit.jupiter.api.Assertions;
import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class SoulmateEnemyStepDef {
//    @And("the user clicks on the word {string}")
//    public void theUserClicksOnTheWord(String word) {
//        WebDriver driver = WebDriverManager.getDriver();
//        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
//
//        WebElement wordElement = wait.until(ExpectedConditions.presenceOfElementLocated(
//                By.xpath("//*[text()='" + word + "']"))
//        );
//        wordElement.click();
//    }

    @And("the user clicks on the word {string}")
    public void theUserClicksOnTheWord(String word) {
        WebDriver driver = WebDriverManager.getDriver();
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        String cleanWord = word.split(":")[0].trim();

        WebElement wordElement = wait.until(ExpectedConditions.presenceOfElementLocated(
                By.xpath("//*[contains(text(), '" + cleanWord + "')]"))
        );
        wordElement.click();
    }

    @And("the user hovers over the song {string}")
    public void theUserHoversOverTheSong(String songTitle) {
        WebDriver driver = WebDriverManager.getDriver();
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        String testId = "word-occurrence-" + songTitle.replace(" ", "-");
        WebElement songElement = wait.until(ExpectedConditions.presenceOfElementLocated(
                By.cssSelector("[data-testid='" + testId + "']")
        ));

        Actions actions = new Actions(driver);
        actions.moveToElement(songElement).perform();
    }

    @Then("the Add to Favorites button should appear")
    public void theAddToFavoritesButtonShouldAppear() {
        WebDriver driver = WebDriverManager.getDriver();
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        WebElement btn = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector(".add-favorite-btn")
        ));
        assertTrue(btn.isDisplayed(), "Add to Favorites button is not visible.");
    }

    @And("the user clicks the Add to Favorites button")
    public void theUserClicksAddToFavoritesButton() {
        WebDriver driver = WebDriverManager.getDriver();
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector(".add-favorite-btn")
        ));
        btn.click();
    }


    @And("the user goes to the favorites page")
    public void theUserGoesToTheFavoritesPage() {
        WebDriver driver = WebDriverManager.getDriver();
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        try {
            wait.until(ExpectedConditions.alertIsPresent());
            driver.switchTo().alert().accept();
        } catch (Exception ignored) {
        }

        WebElement favoritesLink = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//a[text()='Favorites']")
        ));
        favoritesLink.click();

    }

//    @Then("the song Fortnight is in the favorites list")
//    public void theSongsFortnightIsInTheFavoritesList() {
//        WebDriver driver = WebDriverManager.getDriver();
//        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
//
//        WebElement list = wait.until(ExpectedConditions.visibilityOfElementLocated(
//                By.className("favorites-list")
//        ));
//
//        int songCount = driver.findElements(By.className("song-item")).size();
//
//        assertTrue(songCount > 0);
//    }



    @And("the user goes to the Soulmate and Enemy Page")
    public void theUserGoesToTheSoulmateAndEnemyPage() {
        WebDriver driver = WebDriverManager.getDriver();
        WebElement soulmateEnemy = driver.findElement(By.xpath("//a[text()='Soulmate/Enemy']"));
        soulmateEnemy.click();
    }


    @Then("a username of another user is displayed as their soulmate")
    public void aUsernameOfAnotherUserIsDisplayedAsTheirSoulmate() {
        WebDriver driver = WebDriverManager.getDriver();

        // Wait for the soulmate match result to appear
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        WebElement soulmateParagraph = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//p[contains(text(), 'Your soulmate is:')]"))
        );

        WebElement usernameElement = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//p[contains(text(), 'Your soulmate is:')]/strong"))
        );

        String username = usernameElement.getText();
        List<String> expectedEnemies = List.of("User2", "User4");
        Assertions.assertTrue(expectedEnemies.contains(username));
    }

    @Then("the song {string} is in the favorites list")
    public void theSongIsInTheFavoritesList(String arg0) {
        WebDriver driver = WebDriverManager.getDriver();
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        WebElement list = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.className("favorites-list")
        ));

        int songCount = driver.findElements(By.className("song-item")).size();

        assertTrue(songCount > 0);
    }

    @Then("a username of another user is displayed as their enemy")
    public void aUsernameOfAnotherUserIsDisplayedAsTheirEnemy() {
        WebDriver driver = WebDriverManager.getDriver();

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        WebElement soulmateParagraph = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//p[contains(text(), 'Your enemy is:')]"))
        );

        WebElement usernameElement = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//p[contains(text(), 'Your enemy is:')]/strong"))
        );

        String username = usernameElement.getText();
        List<String> expectedEnemies = List.of("User2", "User4");
        Assertions.assertTrue(expectedEnemies.contains(username));
    }

    @Then("a mutual overlay appears for {string}")
    public void a_mutual_overlay_appears(String type) {
        WebDriver driver = WebDriverManager.getDriver();
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        String expectedText = type.equalsIgnoreCase("soulmate") ?
                "💘 Mutual Soulmates! 💘" : "💀 Mutual Enemies... 💀";

        WebElement overlay = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.className("mutual-overlay"))
        );

        assertTrue(overlay.getText().contains(expectedText));
    }

}



