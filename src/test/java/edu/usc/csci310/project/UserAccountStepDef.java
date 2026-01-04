package edu.usc.csci310.project;

import edu.usc.csci310.project.requests.UserRequest;
import edu.usc.csci310.project.services.UserService;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

public class UserAccountStepDef {
    private static final String DATABASE_URL = "jdbc:sqlite:data.db";

    @Given("I am on the signup page")
    public void iAmOnTheSignupPage() {
        WebDriverManager.getDriver().get(Hooks.ROOT_URL + "/signup");
    }

    @When("I enter {string} in the username field")
    public void iEnterInTheUsernameField(String arg0) throws InterruptedException {
        WebDriverManager.getDriver().findElement(By.xpath("/html/body/div[1]/div/div/div[2]/form/div[1]/input")).sendKeys(arg0);
    }

    @And("I enter {string} in the password field")
    public void iEnterInThePasswordField(String arg0) {
        WebDriverManager.getDriver().findElement(By.xpath("/html/body/div[1]/div/div/div[2]/form/div[2]/input")).sendKeys(arg0);
    }

    @And("I enter {string} in the confirm password field")
    public void iEnterInTheConfirmPasswordField(String arg0) {
        WebDriverManager.getDriver().findElement(By.xpath("/html/body/div[1]/div/div/div[2]/form/div[3]/input")).sendKeys(arg0);
    }

    @And("I click the {string} button")
    public void iClickTheButton(String arg0) {
        WebDriverWait wait = new WebDriverWait(WebDriverManager.getDriver(), Duration.ofSeconds(10));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//button[text()=\"" + arg0 +  "\"]")));
        WebDriverManager.getDriver().findElement(By.xpath("//button[text()=\"" + arg0 +  "\"]" )).click();
    }

    @Then("I should see error that says {string}")
    public void iShouldSeeErrorThatSays(String arg0) {
        assertFalse(WebDriverManager.getDriver().findElements(By.xpath("/html/body/div[1]/div/div/div[3]/div/div")).isEmpty());
    }

    @Then("I should see a confirmation message")
    public void iShouldSeeAConfirmationMessage() {
        assertFalse(WebDriverManager.getDriver().findElements(By.xpath("/html/body/div[1]/div/div/div[3]/div")).isEmpty());
    }

    @Then("I should be redirected to login page")
    public void iShouldBeRedirectedToLoginPage() {
        String expectedUrl = "https://localhost:8080/login";
        WebDriverWait wait = new WebDriverWait(WebDriverManager.getDriver(), Duration.ofSeconds(5));
        wait.until(webDriver -> WebDriverManager.getDriver().getCurrentUrl().equals(expectedUrl));
        assertEquals(expectedUrl, WebDriverManager.getDriver().getCurrentUrl());
    }

    @Then("a popup should appear asking {string}")
    public void aPopupShouldAppearAsking(String arg0) {
        assertFalse(WebDriverManager.getDriver().findElements(By.xpath("/html/body/div[1]/div/div/div[3]/div")).isEmpty());
    }

    @And("confirmation popup says {string}")
    public void confirmationPopupSays(String arg0) {
        assertFalse(WebDriverManager.getDriver().findElements(By.xpath(" /html/body/div[1]/div/div/div[3]/div")).isEmpty());
    }

    @Then("the username should be {string} in the username field")
    public void theUsernameShouldBeInTheUsernameField(String arg0) {
        String value = WebDriverManager.getDriver().findElement(By.xpath("/html/body/div[1]/div/div/div[2]/form/div[1]/input")).getAttribute("value");
        assertTrue(value.contains(arg0));
    }

    @And("there should be {string} in the password field")
    public void thereShouldBeInThePasswordField(String arg0) {
        String value = WebDriverManager.getDriver().findElement(By.xpath("/html/body/div[1]/div/div/div[2]/form/div[2]/input")).getAttribute("value");
        assertTrue(value.contains(arg0));
    }

    @And("there should be {string} in the confirm password field")
    public void thereShouldBeInTheConfirmPasswordField(String arg0) {
        String value = WebDriverManager.getDriver().findElement(By.xpath("/html/body/div[1]/div/div/div[2]/form/div[3]/input")).getAttribute("value");
        assertTrue(value.contains(arg0));
    }

    @And("the username {string} already exists")
    public void theUsernameAlreadyExists(String arg0) {}

    @Then("I should see error message that says {string}")
    public void iShouldSeeErrorMessageThatSays(String arg0) throws InterruptedException {
        Thread.sleep(10000);
        assertFalse(WebDriverManager.getDriver().findElements(By.xpath("/html/body/div[1]/div/div/div[3]/div/div")).isEmpty());
    }
}

