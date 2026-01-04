package edu.usc.csci310.project;

import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.openqa.selenium.Alert;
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

public class DisplayWordCloudStepDef {

    @And("the user clicks the word \"know\"")
    public void the_user_clicks_the_word_know() {
        Wait<WebDriver> wait = new WebDriverWait(WebDriverManager.getDriver(), Duration.ofSeconds(15));
        wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("[style='-webkit-tap-highlight-color: rgba(0, 0, 0, 0);']")));
        WebElement tableButton = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//*[contains(text(), \"Change To Table View\")]")));
        tableButton.click();
        WebElement know = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//*[@id=\"root\"]/div/div[1]/div[1]/div[2]/ul/li[1]")));
        know.click();
    }

    @Then("all songs in the cloud are displayed with their frequency of \"know\"")
    public void all_songs_in_the_cloud_are_displayed_with_frequency(){
        Wait<WebDriver> wait = new WebDriverWait(WebDriverManager.getDriver(), Duration.ofSeconds(10));
        wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//*[@id=\"root\"]/div/div[1]/div[1]/div[3]/ul/li/span")));
        assertTrue(WebDriverManager.getDriver().getPageSource().contains("cardigan by Taylor Swift — 17 time(s)"));
    }

    @Then("the word cloud should not contain the words \"the\" and \"a\"")
    public void the_word_cloud_should_not_contain_the_words_and_a(){
        Wait<WebDriver> wait = new WebDriverWait(WebDriverManager.getDriver(), Duration.ofSeconds(15));
        wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("[style='-webkit-tap-highlight-color: rgba(0, 0, 0, 0);']")));
        WebElement tableButton = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//*[contains(text(), \"Change To Table View\")]")));
        tableButton.click();
        wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//*[@id=\"root\"]/div/div[1]/div[1]/div[2]/ul")));
        assertFalse(WebDriverManager.getDriver().getPageSource().contains("a: "));
        assertFalse(WebDriverManager.getDriver().getPageSource().contains("the: "));
    }

    @Then("the word \"touch\" should appear larger than the word \"about\"")
    public void the_word_touch_should_appear_larger_than_the_word_about(){
        Wait<WebDriver> wait = new WebDriverWait(WebDriverManager.getDriver(), Duration.ofSeconds(15));
        wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("[style='-webkit-tap-highlight-color: rgba(0, 0, 0, 0);']")));
        WebElement tableButton = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//*[contains(text(), \"Change To Table View\")]")));
        tableButton.click();
        wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//*[@id=\"root\"]/div/div[1]/div[1]/div[2]/ul")));
        assertTrue(WebDriverManager.getDriver().getPageSource().contains("touch: 15"));
        assertTrue(WebDriverManager.getDriver().getPageSource().contains("about: 3"));
    }

    @Then("word cloud only displays the 100 words with highest frequencies")
    public void word_cloud_only_displays_the_100_words_with_highest_frequencies(){
        Wait<WebDriver> wait = new WebDriverWait(WebDriverManager.getDriver(), Duration.ofSeconds(15));
        wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("[style='-webkit-tap-highlight-color: rgba(0, 0, 0, 0);']")));
        WebElement tableButton = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//*[contains(text(), \"Change To Table View\")]")));
        tableButton.click();
        wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//*[@id=\"root\"]/div/div[1]/div[1]/div[2]/ul")));
        List<WebElement> wordsList = WebDriverManager.getDriver().findElements(By.cssSelector("[style='cursor: pointer; text-decoration: underline;']"));
        assertTrue(wordsList.size() <= 100);
    }

    @Then("the user clicks on the \"Change to Table View\" button")
    public void the_user_clicks_on_the_table_view_button(){
        Wait<WebDriver> wait = new WebDriverWait(WebDriverManager.getDriver(), Duration.ofSeconds(15));
        wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("[style='-webkit-tap-highlight-color: rgba(0, 0, 0, 0);']")));
        WebElement tableButton = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//*[contains(text(), \"Change To Table View\")]")));
        tableButton.click();
    }

    @Then("words are displayed as a table ordered by freq from high to low")
    public void words_are_displayed_in_as_a_table_ordered_by_freq_from_high_to_low(){
        Wait<WebDriver> wait = new WebDriverWait(WebDriverManager.getDriver(), Duration.ofSeconds(15));
        WebElement wordsTable = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//*[@id=\"root\"]/div/div[1]/div[1]/div[2]/ul")));
        assertTrue(wordsTable.isDisplayed());
    }

    @And("each word should be displayed with its frequency")
    public void each_word_should_be_displayed_with_its_frequency(){
        assertTrue(WebDriverManager.getDriver().getPageSource().contains("know: 17"));
    }

    @And("the user clicks on \"Fortnight\" in the list")
    @And("the user clicks on \"cardigan\" in the list")
    public void the_user_clicks_on_in_the_list(){
        Wait<WebDriver> wait = new WebDriverWait(WebDriverManager.getDriver(), Duration.ofSeconds(10));
        WebElement song = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//*[@id=\"root\"]/div/div[1]/div[1]/div[3]/ul/li/span")));
        song.click();
    }

    @Then("a popup should display the full lyrics of the song")
    public void a_popup_should_display_the_full_lyrics_of_song(){
        Wait<WebDriver> wait = new WebDriverWait(WebDriverManager.getDriver(), Duration.ofSeconds(10));
        WebElement popup = wait.until(ExpectedConditions.presenceOfElementLocated(By.className("modal")));
        assertTrue(popup.isDisplayed());
    }

    @And("the user clicks the word \"touch\"")
    public void the_user_clicks_the_word_touch(){
        Wait<WebDriver> wait = new WebDriverWait(WebDriverManager.getDriver(), Duration.ofSeconds(15));
        wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("[style='-webkit-tap-highlight-color: rgba(0, 0, 0, 0);']")));
        WebElement tableButton = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//*[contains(text(), \"Change To Table View\")]")));
        tableButton.click();
        WebElement touchWord = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//*[@id=\"root\"]/div/div[1]/div[1]/div[2]/ul/li[2]")));
        touchWord.click();
    }

    @And("the word \"touch\" should be highlighted in the lyrics")
    public void the_word_should_be_highlighted_in_the_lyrics(){
        assertTrue(WebDriverManager.getDriver().getPageSource().contains("<mark>touch</mark>"));
    }

    @And("the popup displays \"Fortnight\" for song")
    public void the_popup_displays_for_song(){
        assertTrue(WebDriverManager.getDriver().getPageSource().contains("Fortnight"));
    }

    @And("the popup displays \"Taylor Swift\" for artist")
    public void the_popup_displays_for_artist(){
        assertTrue(WebDriverManager.getDriver().getPageSource().contains("Taylor Swift"));
    }

    @And("the popup displays \"2024\" for year")
    public void the_popup_displays_for_year(){
        assertTrue(WebDriverManager.getDriver().getPageSource().contains("2024"));
    }

    @Then("the cloud displays \"ruin\" instead of \"ruining\"")
    public void the_cloud_displays_ruin_instead_of_ruining(){
        Wait<WebDriver> wait = new WebDriverWait(WebDriverManager.getDriver(), Duration.ofSeconds(15));
        wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("[style='-webkit-tap-highlight-color: rgba(0, 0, 0, 0);']")));
        WebElement tableButton = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//*[contains(text(), \"Change To Table View\")]")));
        tableButton.click();
        wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//*[@id=\"root\"]/div/div[1]/div[1]/div[2]/ul")));
        assertTrue(WebDriverManager.getDriver().getPageSource().contains("ruin: "));
        assertFalse(WebDriverManager.getDriver().getPageSource().contains("ruining: "));
    }

    @And("the user is on the word cloud page in table view")
    public void the_user_is_on_the_word_cloud_page_in_table_view(){
        Wait<WebDriver> wait = new WebDriverWait(WebDriverManager.getDriver(), Duration.ofSeconds(10));
        wait.until(ExpectedConditions.urlMatches(Hooks.ROOT_URL + "/song-lookup"));

        WebElement artistField = wait.until(ExpectedConditions.presenceOfElementLocated(By.ById.id("artist-input")));
        artistField.clear();
        artistField.sendKeys("Taylor Swift");
        WebElement search = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//*[contains(text(), \"Search\")]")));
        search.click();
        WebElement fortnight = wait.until(ExpectedConditions.presenceOfElementLocated(By.ByXPath.xpath("//*[@id=\"root\"]/div/div[1]/div[2]/div[1]/div[3]/div[1]")));
        fortnight.click();
        WebElement numField = wait.until(ExpectedConditions.presenceOfElementLocated(By.ById.id("top-songs-input")));
        numField.clear();
        numField.sendKeys("1");
        WebElement submit = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//*[contains(text(), \"Submit\")]")));
        submit.click();
        the_user_clicks_on_the_table_view_button();
        WebElement wordsTable = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//*[@id=\"root\"]/div/div[1]/div[1]/div[2]/ul")));
    }

    @Then("the words are displayed in cloud format")
    public void the_words_are_displayed_in_cloud_format(){
        Wait<WebDriver> wait = new WebDriverWait(WebDriverManager.getDriver(), Duration.ofSeconds(10));
        WebElement cloud = wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("[style='-webkit-tap-highlight-color: rgba(0, 0, 0, 0);']")));
        assertTrue(cloud.isDisplayed());
    }

    @And("hovers over the song \"cardigan\"")
    @And("hovers over the song \"Fortnight\"")
    public void hovers_over_the_song(){
        Wait<WebDriver> wait = new WebDriverWait(WebDriverManager.getDriver(), Duration.ofSeconds(10));
        Actions actions = new Actions(WebDriverManager.getDriver());
        WebElement hoverPlace = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//*[@id=\"root\"]/div/div[1]/div[1]/div[3]/ul/li")));
        actions.moveToElement(hoverPlace).perform();
    }

    @Then("a favorite button appears")
    public void a_favorite_button_appears(){
        Wait<WebDriver> wait = new WebDriverWait(WebDriverManager.getDriver(), Duration.ofSeconds(10));
        WebElement myFavorite = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//*[contains(text(), \"Add to Favorites\")]")));
        assertTrue(myFavorite.isDisplayed());
    }

    @Then("a confirmation message is displayed")
    public void a_confirmation_message_is_displayed(){
        Wait<WebDriver> wait = new WebDriverWait(WebDriverManager.getDriver(), Duration.ofSeconds(10));
        Alert alert = wait.until(ExpectedConditions.alertIsPresent());
        String alertText = alert.getText();
        assertTrue(alertText.contains("Song added successfully"));
    }

    @Then("error message is displayed \"Song is already favorited\"")
    public void error_message_is_displayed_song_is_already_favorited(){
        Wait<WebDriver> wait = new WebDriverWait(WebDriverManager.getDriver(), Duration.ofSeconds(10));
        Alert alert = wait.until(ExpectedConditions.alertIsPresent());
        String alertText = alert.getText();
        assertTrue(alertText.contains("Song already exists in favorites"));
    }

    @And("the user has \"Fortnight\" on favorites list")
    public void the_user_has_cardigan_on_favorites_list()
    {}

    @Then("a word cloud is generated in less than ten seconds")
    public void a_word_cloud_is_generated_in_less_than_ten_seconds(){
        Wait<WebDriver> wait = new WebDriverWait(WebDriverManager.getDriver(), Duration.ofSeconds(10));
        WebElement cloud = wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("[style='-webkit-tap-highlight-color: rgba(0, 0, 0, 0);']")));
        assertTrue(cloud.isDisplayed());
    }




}
