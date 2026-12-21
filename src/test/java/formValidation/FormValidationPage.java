package formValidation;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class FormValidationPage extends BasePage {

    private static final By USER_NAME = By.xpath("//input[@id='username']");
    private static final By EMAIL = By.xpath("//input[@id='email']");
    private static final By AGE = By.xpath("//input[@id='age']");
    public static final By WEBSITE = By.xpath("//input[@id='website']");
    private static final By PASSWORD = By.xpath("//input[@id='password']");
    private static final By BUTTON = By.xpath("//button[@class='button']");

    public static final By I_ACCEPT = By.xpath("//input[@id='terms']");
    public static final By SUCCESS_MESSAGE = By.xpath("//*[contains(text(), 'Account created for')]");
    public static final By RESULT_STATUS = By.id("result");

    public static final String URL = "https://the-internet.herokuapp.com/form_validation";

    public FormValidationPage(WebDriverWait wait, WebDriver driver) {
        super(wait, driver);
    }

    // --- Шаги ---
    public FormValidationPage fillName(String name) {
        fill(USER_NAME, name);
        return this;
    }

    public FormValidationPage fillEmail(String email) {
        fill(EMAIL, email);
        return this;
    }

    public FormValidationPage fillAge(String age) {
        fill(AGE, age);
        return this;
    }

    public FormValidationPage fillWebsite(String website) {
        fill(WEBSITE, website);
        return this;
    }

    public FormValidationPage fillPassword(String password) {
        fill(PASSWORD, password);
        return this;
    }

    public FormValidationPage acceptTerms() {
        click(I_ACCEPT);
        return this;
    }

    public FormValidationPage submit() {
        click(BUTTON);
        return this;
    }

    // --- Позитивная проверка: дождаться текста и вернуть его ---
    public String getSuccessMessage() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(SUCCESS_MESSAGE))
                .getText();
    }

    public boolean isElementDisplayed(By locator) {
        return !driver.findElements(locator).isEmpty()
                && driver.findElement(locator).isDisplayed();
    }

    public boolean isTextPresent(By locator, String expectedText) {
        return wait.until(
                ExpectedConditions.textToBePresentInElementLocated(locator, expectedText));
    }

    public boolean isFieldValid(By locator) {
        WebElement el = wait.until(ExpectedConditions.presenceOfElementLocated(locator));
        return (Boolean) ((JavascriptExecutor) driver)
                .executeScript("return arguments[0].checkValidity();", el);
    }

    public String getValidationMessage(By locator) {
        WebElement el = wait.until(ExpectedConditions.presenceOfElementLocated(locator));
        return (String) ((JavascriptExecutor) driver)
                .executeScript("return arguments[0].validationMessage;", el);
    }
}