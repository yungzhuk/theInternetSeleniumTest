package formValidationTest;

import core.BaseTest;
import formValidation.FormValidationPage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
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

        page.fillName(name)
                .fillEmail(ConfigProvider.VALID_EMAIL)
                .fillAge(ConfigProvider.VALID_AGE)
                .fillWebsite(ConfigProvider.VALID_WEBSITE)
                .fillPassword(ConfigProvider.VALID_PASSWORD)
                .acceptTerms()
                .submit();

        String message = page.getSuccessMessage();
        assertTrue(message.contains("Account created for " + name));
    }

    @DisplayName("Невалидные данные")
    @ParameterizedTest(name = "[{index}] {0}")
    @CsvSource({
            "пустое имя,            '',         vlad@mail.com, 25, 123456789",
            "пустой email,          vladislav,  '',            25, 123456789",
            "пустой возраст,        vladislav,  vlad@mail.com, '', 123456789",
            "пустой пароль,         vladislav,  vlad@mail.com, 25, ''",
            "короткое имя,          ab,         vlad@mail.com, 25, 123456789",
            "заглавные в имени,     Vladislav,  vlad@mail.com, 25, 123456789",
            "неверный email,        vladislav,  abc,           25, 123456789",
            "возраст < 18,          vladislav,  vlad@mail.com, 17, 123456789",
            "возраст > 120,         vladislav,  vlad@mail.com, 121, 123456789",
            "пароль < 8,            vladislav,  vlad@mail.com, 25, 1234567",
            "имя 21 символ,         abcdefghijklmnopqrstu, vlad@mail.com, 25, 123456789"
    })
    void notValidForm(String caseName, String name, String email, String age, String password) {
        page.fillName(name)
                .fillEmail(email)
                .fillAge(age)
                .fillWebsite("https://example.com")
                .fillPassword(password)
                .acceptTerms()
                .submit();

        assertFalse(page.isElementDisplayed(FormValidationPage.SUCCESS_MESSAGE),
                "Форма не должна отправляться: " + caseName);
    }

    @DisplayName("Тест с занятым логином")
    @ParameterizedTest(name = "[{index}] {0}")
    @ValueSource(strings = {"tomsmith", "admin"})
    void takenUsername(String user) {
        page.fillName(user)
                .fillEmail(ConfigProvider.VALID_EMAIL)
                .fillAge(ConfigProvider.VALID_AGE)
                .fillWebsite(ConfigProvider.VALID_WEBSITE)
                .fillPassword(ConfigProvider.VALID_PASSWORD)
                .acceptTerms()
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
        page.fillName(ConfigProvider.VALID_USERNAME)
                .fillEmail(ConfigProvider.VALID_EMAIL)
                .fillAge(ConfigProvider.VALID_AGE)
                .fillWebsite(ConfigProvider.VALID_WEBSITE)
                .fillPassword(ConfigProvider.VALID_PASSWORD)
                .submit();

        assertAll("Форма не должна отправляться без согласия",
                () -> assertFalse(page.isElementDisplayed(FormValidationPage.SUCCESS_MESSAGE)),
                () -> assertFalse(page.isFieldValid(FormValidationPage.I_ACCEPT)),
                () -> assertTrue(page.getValidationMessage(FormValidationPage.I_ACCEPT)
                        .contains("установите этот флажок")));
    }

    @DisplayName("Невалидный website")
    @ParameterizedTest(name = "[{index}] {0}")
    @ValueSource(strings = {"not-a-url", "example.com", "www.example.com/page"})
    void invalidWebsite(String website) {
        page.fillName(ConfigProvider.VALID_USERNAME)
                .fillEmail(ConfigProvider.VALID_EMAIL)
                .fillAge(ConfigProvider.VALID_AGE)
                .fillWebsite(website)
                .fillPassword(ConfigProvider.VALID_PASSWORD)
                .acceptTerms()
                .submit();

        assertAll("Проверка невалидного Website",
                () -> assertFalse(page.isElementDisplayed(FormValidationPage.SUCCESS_MESSAGE),
                        "Форма не должна отправляться с невалидным URL"),
                () -> assertFalse(page.isFieldValid(FormValidationPage.WEBSITE),
                        "Поле Website должно быть невалидным"),
                () -> assertTrue(page.getValidationMessage(FormValidationPage.WEBSITE)
                                .contains("Введите URL"),
                        "Должно быть сообщение о неверном URL")
        );
    }

    @DisplayName("Граничные валидные значения")
    @ParameterizedTest(name = "[{index}] {0}")
    @CsvSource({
            "имя 3 символа,          abc,        vlad@mail.com, 25,  123456789",
            "имя 20 символов,        abcdefghijklmnopqrst, vlad@mail.com, 25, 123456789",
            "возраст 18,             vladislav,  vlad@mail.com, 18,  123456789",
            "возраст 120,            vladislav,  vlad@mail.com, 120, 123456789",
            "пароль ровно 8,         vladislav,  vlad@mail.com, 25,  12345678"
    })
    void validBoundaryForm(String caseName, String name, String email, String age, String password) {
        page.fillName(name)
                .fillEmail(email)
                .fillAge(age)
                .fillWebsite("https://example.com")
                .fillPassword(password)
                .acceptTerms()
                .submit();

        String message = page.getSuccessMessage();
        assertTrue(message.contains("Account created for " + name),
                "Форма должна отправляться при граничном валидном значении: " + caseName);
    }
}