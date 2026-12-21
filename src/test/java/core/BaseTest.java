package core;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.logging.LogEntries;
import org.openqa.selenium.logging.LogEntry;
import org.openqa.selenium.logging.LogType;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Map;
import java.util.logging.Logger;

public abstract class BaseTest {
    protected WebDriver driver;
    protected WebDriverWait wait;
    private static final Logger log = Logger.getLogger(BaseTest.class.getName());

    @BeforeEach
    void setUp() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--window-size=1920,1080");

        if (Boolean.parseBoolean(System.getProperty("headless", "true"))) {
            options.addArguments("--headless=new");
            // т.к. долго грузился в headless-режиме, добавлено:
            options.addArguments("--user-agent=Mozilla/5.0 (Windows NT 10.0; Win64; x64) "
                    + "AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36");
        }

        // Логирование WebDriver (browser console)
        options.setCapability("goog:loggingPrefs", Map.of("browser", "ALL"));

        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(30));
        log.info("ChromeDriver started (headless=" + System.getProperty("headless", "true") + ")");
    }

    @AfterEach
    void tearDown() throws IOException {
        if (driver != null) {
            // 1. Логи браузера в консоль
            LogEntries logs = driver.manage().logs().get(LogType.BROWSER);
            for (LogEntry entry : logs) {
                log.info("BROWSER: " + entry.getLevel() + " " + entry.getMessage());
            }

            // 2. Скриншот
            byte[] png = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            Files.createDirectories(Path.of("target"));
            Files.write(Path.of("target", "last-screen.png"), png);

            // 3. Закрыть браузер
            driver.quit();
            log.info("ChromeDriver closed");
        }
    }
}