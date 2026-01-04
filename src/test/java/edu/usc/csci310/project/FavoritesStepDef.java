package edu.usc.csci310.project;

import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Wait;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class FavoritesStepDef {
    @When("the user hovers over the song title {string}")
    public void theUserHoversOverTheSongTitle(String arg0) {
        WebDriver driver = WebDriverManager.getDriver();
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        WebElement songElement = wait.until(ExpectedConditions.presenceOfElementLocated(
                By.xpath("//div[contains(@class, 'song-title') and text()='" + arg0 + "']")));
        Actions actions = new Actions(driver);
        actions.moveToElement(songElement).perform();

    }

    @Then("up and down arrow buttons should appear next to the song")
    public void upAndDownArrowButtonsShouldAppearNextToTheSong() {
        WebDriver driver = WebDriverManager.getDriver();
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));

        WebElement upButton = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//button[contains(@class, 'up-btn')]")));
        WebElement downButton = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//button[contains(@class, 'down-btn')]")));

        assertTrue(upButton.isDisplayed(), "Up arrow button is not visible");
        assertTrue(downButton.isDisplayed(), "Down arrow button is not visible");
    }

    @And("{string} is below {string} in the favorites list")
    public void isBelowInTheFavoritesList(String lowerSongTitle, String upperSongTitle) {
        WebDriver driver = WebDriverManager.getDriver();
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("favorites-list")));

        boolean isOrderedCorrectly = wait.until(d -> {
            List<WebElement> favoriteList = d.findElements(By.xpath(
                    "//li[contains(@class, 'song-item')]//div[contains(@class, 'song-title')]"
            ));

            int upper = -1;
            int lower = -1;

            for (int i = 0; i < favoriteList.size(); i++) {
                String songTitle = favoriteList.get(i).getText().trim();
                if (songTitle.equals(upperSongTitle)) {
                    upper = i;
                } else if (songTitle.equals(lowerSongTitle)) {
                    lower = i;
                }
            }

            return upper != -1 && lower != -1 && lower > upper;
        });

        assertTrue(isOrderedCorrectly, lowerSongTitle + " is not below " + upperSongTitle + " in the favorites list");
    }


    @And("the user clicks the up arrow for the song {string}")
    public void theUserClicksTheUpArrowForTheSong(String arg0) {
        WebDriver driver = WebDriverManager.getDriver();
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        WebElement up = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//div[contains(@class, 'song-title') and text()='" + arg0 + "']" +
                        "/following-sibling::div[contains(@class, 'song-controls')]//button[contains(@class, 'up-btn')]")));

        up.click();
    }

    @And("the user clicks the down arrow for the song {string}")
    public void theUserClicksTheDownArrowForTheSong(String arg0) {
        WebDriver driver = WebDriverManager.getDriver();
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        WebElement down = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//div[contains(@class, 'song-title') and text()='" + arg0 + "']" +
                        "/following-sibling::div[contains(@class, 'song-controls')]//button[contains(@class, 'down-btn')]")));
        down.click();
    }

    @Then("a delete button should appear next to the song title")
    public void aDeleteButtonShouldAppearNextToTheSongTitle() {
        WebDriver driver = WebDriverManager.getDriver();
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        WebElement delete = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//button[contains(@class, 'delete-btn')]")));
        assertTrue(delete.isDisplayed(), "Delete button is not visible");
    }

    @When("the user clicks the delete button for the song title {string}")
    public void theUserClicksTheDeleteButtonForTheSongTitle(String arg0) {
        WebDriver driver = WebDriverManager.getDriver();
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        WebElement delete = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//div[contains(@class, 'song-title') and text()='" + arg0 + "']" +
                        "/following-sibling::div[contains(@class, 'song-controls')]//button[contains(@class, 'delete-btn')]")));

        delete.click();
    }

    @Then("a popup asks {string}")
    public void aPopupAsks(String arg0) {
        WebDriver driver = WebDriverManager.getDriver();
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        WebElement popUpWindow = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector(".confirmation-modal")));

        WebElement popUp = popUpWindow.findElement(By.tagName("p"));
        assertEquals(arg0, popUp.getText());
    }

    @Then("{string} should be removed from the favorites list")
    public void shouldBeRemovedFromTheFavoritesList(String arg0) {
        WebDriver driver = WebDriverManager.getDriver();
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        //source: https://www.selenium.dev/selenium/docs/api/java/org/openqa/selenium/support/ui/ExpectedConditions.html
        boolean isRemoved = wait.until(ExpectedConditions.invisibilityOfElementLocated(
                By.xpath("//div[contains(@class, 'song-title') and text()='" + arg0 + "']")
        ));

        assertTrue(isRemoved, "Song is gone");
    }

    @Then("{string} should not be removed from the favorites list")
    public void shouldNotBeRemovedFromTheFavoritesList(String arg0) {
        WebDriver driver = WebDriverManager.getDriver();
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        WebElement song = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//div[contains(@class, 'song-title') and text()='" + arg0 + "']")));

        assertTrue(song.isDisplayed(), arg0 + " is not removed");
    }

    @Then("the favorites list should be empty")
    public void theFavoritesListShouldBeEmpty() {
        WebDriver driver = WebDriverManager.getDriver();
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("favorites-container")));
        List<WebElement> songTitles = driver.findElements(By.className("song-title"));

        assertTrue(songTitles.isEmpty(), "Favorites list is not empty");
    }

    @And("I enter my username on login page")
    public void iEnterMyUsernameOnLoginPage() {
        Wait<WebDriver> wait = new WebDriverWait(WebDriverManager.getDriver(), Duration.ofSeconds(10));
        WebElement usernameField = wait.until(ExpectedConditions.presenceOfElementLocated(By.ById.id("username")));
        usernameField.clear();
        usernameField.sendKeys("user");
    }

    @And("I enter my password on login page")
    public void iEnterMyPasswordOnLoginPage() {
        Wait<WebDriver> wait = new WebDriverWait(WebDriverManager.getDriver(), Duration.ofSeconds(10));
        WebElement passwordField = wait.until(ExpectedConditions.presenceOfElementLocated(By.ById.id("password")));
        passwordField.clear();
        passwordField.sendKeys("Password123");
    }


    @Then("the visibility toggle button should show {string}")
    public void theVisibilityToggleButtonShouldShow(String arg0) {
        WebDriver driver = WebDriverManager.getDriver();
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        WebElement visible = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.className("privacy-toggle")
        ));
        String buttonText = visible.getText();
        assertEquals(arg0, buttonText, "The text is not correct");

    }

    @And("the user goes to the word cloud page")
    public void theUserGoesToTheWordCloudPage() {
        WebDriver driver = WebDriverManager.getDriver();
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        try {
            wait.until(ExpectedConditions.alertIsPresent());
            driver.switchTo().alert().accept();
        } catch (Exception ignored) {
        }

        WebElement lookupLink = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//a[text()='Lookup']")
        ));
        lookupLink.click();

    }

    @When("the user clicks on the song title {string}")
    public void theUserClicksOnTheSongTitle(String arg0) {
        WebDriver driver = WebDriverManager.getDriver();
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        WebElement song = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//div[@class='song-title' and text()='" + arg0 + "']")
        ));
        song.click();
    }


    @Then("a popup should appear showing the song details of {string}")
    public void aPopupShouldAppearShowingTheSongDetailsOf(String arg0) {
        WebDriver driver = WebDriverManager.getDriver();
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        WebElement popup = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector(".song-details-modal")
        ));

        String textContent = popup.getText();

        assertFalse(textContent.isBlank());
    }

    @And("the user logs out")
    public void theUserLogsOut() {
        WebDriver driver = WebDriverManager.getDriver();
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        WebElement logout = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//a[text()='Sign Out']")
        ));
        logout.click();
    }
    //that is username: user1
    //password: Password!123
}

