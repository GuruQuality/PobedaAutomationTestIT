package org.example;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;
import com.codeborne.selenide.WebDriverRunner;
import io.qameta.allure.Step;
import ru.testit.annotations.Description;
import org.openqa.selenium.support.FindBy;

import java.time.Duration;

import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.executeJavaScript;
import static com.codeborne.selenide.Selenide.switchTo;

public class BookingManagementPage extends PobedaHomePage {

    @FindBy(css = "[data-testid='ads-popup-close-icon']")
    private SelenideElement noThanksButtonPopup;

    @FindBy(xpath = "//a[contains(@class, 'root-root') and contains(text(), 'Управление бронированием')]")
    private SelenideElement bookingManagement;

    @FindBy(css = "input[placeholder='Фамилия клиента']")
    SelenideElement lastNameField;

    @FindBy(css = "input[placeholder='Номер бронирования или билета']")
    SelenideElement orderNumber;

    @FindBy(xpath = "//button[contains(@class,'root-root-submitBtn')]")
    SelenideElement buttonSearchBM;

    private String urlBookingManagement = "https://www.flypobeda.ru/services/booking-management";

    private String originalWindow;

    //Константы Заголовков в Блоке Информация
    private static final String EXPECTED_ORDER_NUMBER = "Номер бронирования или билета";
    private static final String EXPECTED_LAST_NAME_FIELD = "Фамилия клиента";
    private static final String EXPECTED_BUTTON_SEARCH_BM = "ПОИСК";

    public BookingManagementPage() {
    }

    // Метод для "обновления" страницы после переключения окна
    public void refreshPage() {
        WebDriverRunner.getWebDriver().navigate().refresh();
    }

    @Step("Закрыть всплывающий Pop-up")
    @Description("Закрыть всплывающий Pop-up")
    public void closePromoPopup() {
        noThanksButtonPopup.shouldBe(Condition.visible, Duration.ofSeconds(10));
        if (noThanksButtonPopup.isDisplayed()) {
            noThanksButtonPopup.click();
        }
    }

    @Step("Проскролить до блока «Управление бронированием»")
    @Description("Проскролить до блока «Управление бронированием»")
    public void scrollAndClickBookingManagement() throws InterruptedException {
        executeJavaScript("arguments[0].scrollIntoView(true);", bookingManagement);
        bookingManagement.click();
    }

    // Проверка URL
    public void verifyURL() {
        String actualUrl = WebDriverRunner.url();
        softly.assertThat(actualUrl)
                .as("URL не одинаковые")
                .isEqualTo(urlBookingManagement);
    }

    @Step("Проверить наличие полей «Номер заказа или билета», «Фамилия клиента» и кнопки «Поиск»")
    @Description("Проверить наличие полей «Номер заказа или билета», «Фамилия клиента» и кнопки «Поиск»")
    public void BookingManagementIsDisplayed() {
        this.softAssert(() ->
                orderNumber
                        .shouldBe(Condition.visible, Duration.ofSeconds(10))
                        .shouldHave(attribute("placeholder", EXPECTED_ORDER_NUMBER))
        );
        this.softAssert(() ->
                lastNameField
                        .shouldBe(Condition.visible, Duration.ofSeconds(10))
                        .shouldHave(attribute("placeholder", EXPECTED_LAST_NAME_FIELD))
        );
        this.softAssert(() ->
                buttonSearchBM
                        .shouldBe(exist, Duration.ofSeconds(10))
                        .shouldHave(text(EXPECTED_BUTTON_SEARCH_BM))
        );
    }

    @Step("Заполнить поля «Номер заказа или билета», «Фамилия клиента» и кликнуть Поиск")
    @Description("Заполнить поля «Номер заказа или билета», «Фамилия клиента» и кликнуть Поиск")
    public void fillSearchFormAndSubmit() throws InterruptedException {
        //refreshPage();
        orderNumber.shouldBe(visible).setValue("XXXXXX");
        lastNameField.shouldBe(visible).setValue("Qwerty");
        buttonSearchBM.click();

        // Сохраняем дескриптор текущей вкладки
        String originalWindow = WebDriverRunner.getWebDriver().getWindowHandle();

        // Переключаемся на другую вкладку
        switchTo().window(1);

        SearchOrderPage searchOrderPageSelenide = Selenide.page(new SearchOrderPage());
        searchOrderPageSelenide.confirmAndSearch();

        // Возвращаемся на сохраненную вкладку
        //switchTo().window(originalWindow);
    }

    @Step("Проверить появления ошибки 'Заказ с указанными параметрами не найден'")
    @Description("Проверить появления ошибки 'Заказ с указанными параметрами не найден'")
    public void errorMessageDisplayed(String expectedError) {
        try {
            SearchOrderPage searchOrderPageSelenide = Selenide.page(new SearchOrderPage());
            searchOrderPageSelenide.setErrors(this.errors);
            searchOrderPageSelenide.errorMessageIsChecked(expectedError);
            //searchOrderPageSelenide.getSoftlyResult();
        } catch (Exception e) {
            System.out.println("Появилась Катча");
        }

    }
}