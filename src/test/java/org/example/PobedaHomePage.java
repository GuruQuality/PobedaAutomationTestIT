package org.example;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;
import com.codeborne.selenide.WebDriverRunner;
import io.qameta.allure.Step;
import ru.testit.annotations.Description;
import org.openqa.selenium.support.FindBy;

import java.time.Duration;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.actions;
import static org.assertj.core.api.SoftAssertions.assertSoftly;

public class PobedaHomePage extends AbstractPage {

    @FindBy(xpath = "//img[contains(@src, 'logo-rus-white')]")
    SelenideElement logo2;

    @FindBy(xpath = "//a[@href='/information']")
    SelenideElement informationMenu;

    @FindBy(xpath = "//a[@href='/information#flight']")
    SelenideElement flightPreparation;

    @FindBy(xpath = "//a[@href='/information#useful']")
    SelenideElement usefulInfo;

    @FindBy(xpath = "//a[@href='/information#company']")
    SelenideElement aboutCompany;

    //public String url = "https://pobeda.aero";
    public String url = "https://www.flypobeda.ru/";

    //Константы Заголовков
    private static final String EXPECTED_FLIGHT_PREP = "Подготовка к полёту";
    private static final String EXPECTED_USEFUL_INFO = "Полезная информация";
    private static final String EXPECTED_ABOUT_COMPANY = "О компании";

    public PobedaHomePage() {
    }

    // Получить заголовок страницы
    public String getTitle() {
        return Selenide.title();
    }

    @Step("Проверить заголовок на соответствие ожидаемому {expectedTitle}")
    // Проверка заголовка (простая версия)
    public void verifyTitle(String expectedTitle) {
        String actualTitle = Selenide.title();
        softly.assertThat(actualTitle)
                .as("Заголовок не совпадает!", expectedTitle, actualTitle)
                .isEqualTo(expectedTitle);
    }

    @Step("Проверить отображение логотипа")
    @Description("Тест проверяет отображение логотипа")
    public void isLogoDisplayed() {
        try {
            logo2.should(visible, Duration.ofSeconds(10));
        } catch (AssertionError e) {
            softly.fail("Логотип Победы не отображается на странице", e);
        }
    }

    @Step("Проверить URL на соответствие ожидаемому https://www.flypobeda.ru/")
    @Description("Шаг проверяет соответствие URL ожидаемому")
    public void verifyURL() {
        String actualUrl = WebDriverRunner.url();
        softly.assertThat(actualUrl)
                .as("URL не одинаковые")
                .isEqualTo(url);
    }

    @Step("Проверить блок Информация")
    @Description("Шаг проверяет отображение блока Информация при наведении на раздел мышкой")
    public void moveToInformationMenu() {
        informationMenu.shouldBe(visible);
        actions().moveToElement(informationMenu).perform();
    }

    @Step("Проверить заголовки блока Информация")
    @Description("Шаг проверяет соответствие текста заголовков блока Информация ожидаемым Константам")
    //Проверка заголовков в Popup 'Информация'
    public void verifyPopupHeaders() {
        flightPreparation.shouldBe(Condition.visible, Duration.ofSeconds(10));
        assertSoftly(softly -> {
            // Selenide сам выбросит сообщение, но его нельзя кастомизировать
            flightPreparation.shouldHave(text(EXPECTED_FLIGHT_PREP));
            usefulInfo.shouldHave(text(EXPECTED_USEFUL_INFO));
            aboutCompany.shouldHave(text(EXPECTED_ABOUT_COMPANY));
        });
    }
}
