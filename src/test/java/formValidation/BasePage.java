package formValidation;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public abstract class BasePage {
    protected WebDriverWait wait;
    protected WebDriver driver;

    protected BasePage(WebDriverWait wait, WebDriver driver) {
        this.wait = wait;
        this.driver = driver;
    }

    protected void fill(By locator, String text) {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        el.clear();
        if (text != null) {
            el.sendKeys(text);
        }
    }

    protected void click(By locator) {
        wait.ignoring(ElementClickInterceptedException.class, StaleElementReferenceException.class)
                .until(d -> {
                    WebElement el = d.findElement(locator);
                    if (!el.isDisplayed() || !el.isEnabled()) {
                        return false;
                    }
                    ((JavascriptExecutor) d).executeScript(
                            "arguments[0].scrollIntoView({block: 'center'});", el);
                    el.click();
                    return true;
                });
    }

}
