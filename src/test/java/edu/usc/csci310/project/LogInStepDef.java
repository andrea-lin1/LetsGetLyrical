package edu.usc.csci310.project;

import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Wait;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

public class LogInStepDef {
    @And("the user waits one minute")
    public void the_user_waits_one_minute() throws InterruptedException {
        Thread.sleep(1000*60);
    }

    @And("the user waits 30 seconds")
    public void the_user_waits_30_seconds() throws InterruptedException {
        Thread.sleep(1000*30);
    }

    @Given("the user is on the login page")
    public void the_user_is_on_the_login_page() {
        WebDriverManager.getDriver().get(Hooks.ROOT_URL);
    }

    @When("the user navigates to localhost:8080")
    public void the_user_navigates_to_the_login_page() {
        WebDriverManager.getDriver().get(Hooks.ROOT_URL);
    }

    @Then("the login page should be displayed")
    public void the_login_page_should_be_displayed() {
        Wait<WebDriver> wait = new WebDriverWait(WebDriverManager.getDriver(), Duration.ofSeconds(10));
        wait.until(ExpectedConditions.presenceOfElementLocated(By.ById.id("username")));
        assertTrue(WebDriverManager.getDriver().getPageSource().contains("Login"));
    }

    @When("the login page loads")
    public void the_login_page_loads() {
        Wait<WebDriver> wait = new WebDriverWait(WebDriverManager.getDriver(), Duration.ofSeconds(10));
        wait.until(ExpectedConditions.presenceOfElementLocated(By.ById.id("username")));
    }

    @Then("there should be a visible link labeled \"Sign up\"")
    public void there_should_be_a_visible_link_labeled_sign_up() {
        assertTrue(WebDriverManager.getDriver().findElement(By.linkText("Sign up")).isDisplayed());
    }

    @And("clicking the \"Sign up\" link should take the user to signup page")
    public void clicking_the_sign_up_link_should_take_the_user_to_signup_page() {
        WebDriverManager.getDriver().findElement(By.linkText("Sign up")).click();
        Wait<WebDriver> wait = new WebDriverWait(WebDriverManager.getDriver(), Duration.ofSeconds(10));
        wait.until(ExpectedConditions.urlMatches(Hooks.ROOT_URL + "/signup"));
        assertEquals(Hooks.ROOT_URL + "/signup", WebDriverManager.getDriver().getCurrentUrl());
    }

    @And("the user cannot access account")
    public void the_user_cannot_access_account() {
        assertEquals(Hooks.ROOT_URL + "/", WebDriverManager.getDriver().getCurrentUrl());
    }

    @And("the user enters their username")
    public void the_user_enters_their_username() {
        Wait<WebDriver> wait = new WebDriverWait(WebDriverManager.getDriver(), Duration.ofSeconds(10));
        WebElement usernameField = wait.until(ExpectedConditions.presenceOfElementLocated(By.ById.id("username")));
        usernameField.clear();
        usernameField.sendKeys("user1");
    }

    @And("the user locked their account")
    public void the_user_locked_their_account() {
        the_user_enters_their_username();
        the_user_enters_in_an_incorrect_password();
        the_user_clicks_the_login_button();
        the_user_enters_their_username();
        the_user_enters_in_an_incorrect_password();
        the_user_clicks_the_login_button();
        the_user_enters_their_username();
        the_user_enters_in_an_incorrect_password();
        the_user_clicks_the_login_button();
    }

    @Then("the user can log in successfully")
    public void the_user_can_log_in_successfully() {
        Wait<WebDriver> wait = new WebDriverWait(WebDriverManager.getDriver(), Duration.ofSeconds(10));
        wait.until(ExpectedConditions.urlMatches(Hooks.ROOT_URL + "/song-lookup"));
        assertEquals(Hooks.ROOT_URL + "/song-lookup", WebDriverManager.getDriver().getCurrentUrl());
    }

    @And("the user enters in an incorrect password")
    public void the_user_enters_in_an_incorrect_password() {
        Wait<WebDriver> wait = new WebDriverWait(WebDriverManager.getDriver(), Duration.ofSeconds(10));
        WebElement passwordField = wait.until(ExpectedConditions.presenceOfElementLocated(By.ById.id("password")));
        passwordField.clear();
        passwordField.sendKeys("blah");
    }

    @And("the user enters in the correct password")
    public void the_user_enters_in_the_correct_password() {
        Wait<WebDriver> wait = new WebDriverWait(WebDriverManager.getDriver(), Duration.ofSeconds(10));
        WebElement passwordField = wait.until(ExpectedConditions.presenceOfElementLocated(By.ById.id("password")));
        passwordField.clear();
        passwordField.sendKeys("Password123!");
    }

    @And("the user clicks the log in button")
    public void the_user_clicks_the_login_button() {
        Wait<WebDriver> wait = new WebDriverWait(WebDriverManager.getDriver(), Duration.ofSeconds(10));
        WebElement logInButton = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//*[contains(text(), \"Submit\")]")));
        logInButton.click();
    }

    @Then("the user's account is not locked")
    public void the_users_account_is_not_locked() {
        Wait<WebDriver> wait = new WebDriverWait(WebDriverManager.getDriver(), Duration.ofSeconds(10));
        WebElement popup = wait.until(ExpectedConditions.presenceOfElementLocated(By.ByClassName.className("popup-message")));
        //assertEquals("Too many failed attempts. Account locked for 30 seconds.", popup.getText());
        assertNotEquals("Too many failed attempts. Account locked for 30 seconds", popup.getText());
    }

    @Then("a message is shown {string}")
    public void a_message_is_shown(String message) {
        Wait<WebDriver> wait = new WebDriverWait(WebDriverManager.getDriver(), Duration.ofSeconds(10));
        WebElement popup = wait.until(ExpectedConditions.presenceOfElementLocated(By.ByClassName.className("popup-message")));
        assertEquals(message, popup.getText());
    }
}