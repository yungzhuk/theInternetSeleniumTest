package formValidationTest;

import core.BaseTest;
import formValidation.FormValidationPage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.openqa.selenium.By;
import readProperties.ConfigProvider;

import static formValidation.FormValidationPage.URL;
import static org.junit.jupiter.api.Assertions.*;

public class ValidationTest extends BaseTest {
    private FormValidationPage page;

    @BeforeEach
    void openPage() {
        driver.get(URL);
        page = new FormValidationPage(wait, driver);
    }

    @DisplayName("Валидные данные")
    @Test
    void validForm() {
        String name = ConfigProvider.VALID_USERNAME;

        page.fillUsername(name)
                .fillEmail(ConfigProvider.VALID_EMAIL)
                .fillAge(ConfigProvider.VALID_AGE)
                .fillWebsite(ConfigProvider.VALID_WEBSITE)
                .fillPassword(ConfigProvider.VALID_PASSWORD)
                .acceptTerms()
                .submit();

        String message = page.getSuccessMessage();
        assertNotNull(message, "Сообщение об успехе не должно быть null");
        assertTrue(message.contains("Account created for " + name));
    }

    @DisplayName("Невалидные данные")
    @ParameterizedTest(name = "[{index}] {0}")
    @CsvSource(
            ignoreLeadingAndTrailingWhitespace = true,
            nullValues = "NULL",
            value = {
                    "пустое имя,            NULL,       vlad@mail.com, 25, 123456789, username",
                    "пустой email,          vladislav,  NULL,          25, 123456789, email",
                    "пустой пароль,         vladislav,  vlad@mail.com, 25, NULL,       password",
                    "короткое имя,          ab,         vlad@mail.com, 25, 123456789, username",
                    "заглавные в имени,     Vladislav,  vlad@mail.com, 25, 123456789, username",
                    "неверный email,        vladislav,  abc,           25, 123456789, email",
                    "возраст < 18,          vladislav,  vlad@mail.com, 17, 123456789, age",
                    "возраст > 120,         vladislav,  vlad@mail.com, 121, 123456789, age",
                    "пароль < 8,            vladislav,  vlad@mail.com, 25, 1234567,   password"
            }
    )
    void notValidForm(String caseName, String name, String email, String age, String password, String field) {
        page.fillUsername(name)
                .fillEmail(email)
                .fillAge(age)
                .fillWebsite("https://example.com")
                .fillPassword(password)
                .acceptTerms()
                .submit();

        By invalidField = switch (field) {
            case "username" -> FormValidationPage.USERNAME;
            case "email"    -> FormValidationPage.EMAIL;
            case "age"      -> FormValidationPage.AGE;
            case "password" -> FormValidationPage.PASSWORD;
            default -> throw new IllegalArgumentException("Unknown field: " + field);
        };

        String validationMessage = page.getValidationMessage(invalidField);

        assertAll("Невалидные данные: " + caseName,
                () -> assertFalse(page.isElementDisplayed(FormValidationPage.SUCCESS_MESSAGE),
                        "Форма не должна отправляться: " + caseName),
                () -> assertFalse(page.isFieldValid(invalidField),
                        "Поле должно быть невалидным: " + field),
                () -> assertNotNull(validationMessage, "validationMessage не должен быть null"),
                () -> assertFalse(validationMessage.isEmpty(),
                        "Должно быть сообщение валидации для: " + field)
        );
    }

    @DisplayName("Тест с занятым логином")
    @ParameterizedTest(name = "[{index}] {0}")
    @ValueSource(strings = {"tomsmith", "admin"})
    void takenUsername(String user) {
        page.fillUsername(user)
                .fillValidExceptName(
                        ConfigProvider.VALID_EMAIL,
                        ConfigProvider.VALID_AGE,
                        ConfigProvider.VALID_WEBSITE,
                        ConfigProvider.VALID_PASSWORD)
                .submit();

        assertAll("Проверка занятого username",
                () -> assertFalse(page.isElementDisplayed(FormValidationPage.SUCCESS_MESSAGE)),
                () -> assertTrue(page.isTextPresent(
                        FormValidationPage.RESULT_STATUS, "Please fix the errors below"))
        );
    }

    @DisplayName("Чекбокс не выбран")
    @Test
    void termsNotAccepted() {
        page.fillUsername(ConfigProvider.VALID_USERNAME)
                .fillEmail(ConfigProvider.VALID_EMAIL)
                .fillAge(ConfigProvider.VALID_AGE)
                .fillWebsite(ConfigProvider.VALID_WEBSITE)
                .fillPassword(ConfigProvider.VALID_PASSWORD)
                .submit();

        String validationMessage = page.getValidationMessage(FormValidationPage.I_ACCEPT);

        assertAll("Форма не должна отправляться без согласия",
                () -> assertFalse(page.isElementDisplayed(FormValidationPage.SUCCESS_MESSAGE)),
                () -> assertFalse(page.isFieldValid(FormValidationPage.I_ACCEPT)),
                () -> assertNotNull(validationMessage, "validationMessage не должен быть null"),
                () -> assertFalse(validationMessage.isEmpty(), "Должно быть сообщение валидации для чекбокса")
        );
    }

    @DisplayName("Невалидный website")
    @ParameterizedTest(name = "[{index}] {0}")
    @ValueSource(strings = {"not-a-url", "example.com", "www.example.com/page"})
    void invalidWebsite(String website) {
        page.fillUsername(ConfigProvider.VALID_USERNAME)
                .fillEmail(ConfigProvider.VALID_EMAIL)
                .fillAge(ConfigProvider.VALID_AGE)
                .fillWebsite(website)
                .fillPassword(ConfigProvider.VALID_PASSWORD)
                .acceptTerms()
                .submit();

        String validationMessage = page.getValidationMessage(FormValidationPage.WEBSITE);

        assertAll("Проверка невалидного Website",
                () -> assertFalse(page.isElementDisplayed(FormValidationPage.SUCCESS_MESSAGE)),
                () -> assertFalse(page.isFieldValid(FormValidationPage.WEBSITE)),
                () -> assertNotNull(validationMessage, "validationMessage не должен быть null"),
                () -> assertFalse(validationMessage.isEmpty(), "Должно быть сообщение о неверном URL")
        );
    }

    @DisplayName("Граничные валидные значения")
    @ParameterizedTest(name = "[{index}] {0}")
    @CsvSource(
            ignoreLeadingAndTrailingWhitespace = true,
            value = {
                    "имя 3 символа,          abc,        vlad@mail.com, 25,  123456789",
                    "имя 20 символов,        abcdefghijklmnopqrst, vlad@mail.com, 25, 123456789",
                    "возраст 18,             vladislav,  vlad@mail.com, 18,  123456789",
                    "возраст 120,            vladislav,  vlad@mail.com, 120, 123456789",
                    "пароль ровно 8,         vladislav,  vlad@mail.com, 25,  12345678"
            }
    )
    void validBoundaryForm(String caseName, String name, String email, String age, String password) {
        page.fillUsername(name)
                .fillEmail(email)
                .fillAge(age)
                .fillWebsite("https://example.com")
                .fillPassword(password)
                .acceptTerms()
                .submit();

        String message = page.getSuccessMessage();
        assertNotNull(message, "Сообщение об успехе не должно быть null");
        assertTrue(message.contains("Account created for " + name),
                "Форма должна отправляться при граничном валидном значении: " + caseName);
    }
}