package org.example;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import ru.testit.annotations.Description;
import ru.testit.annotations.DisplayName;
import ru.testit.annotations.ExternalId;

import static com.codeborne.selenide.Selenide.open;

/*
Задание №3. Page Object. Результаты поиска
1. Перейти на сайт pobeda.aero.
2. Убедиться, что сайт открылся:
а) текст заголовка страницы: Авиакомпания «Победа» - купить билеты на самолёт дешево онлайн, прямые и трансферные рейсы;
б) на странице есть логотип Победы.
3. Проскроллить страницу чуть ниже и кликнуть на пункт «Управление бронированием».
4. Убедиться, что открылась необходимая страница:
а) есть поле «Номер заказа или билета»;
б) есть поле «Фамилия клиента»;
в) есть кнопка «Поиск».
5. Ввести в поля ввода данные:
номер заказа – XXXXXX, фамилия – Qwerty
и нажать кнопку «Поиск».
6. Убедиться, что в новой вкладке на экране отображается текст ошибки «Заказ с указанными параметрами не найден».
 */
//@Epic("BookingManagementPage")
@Description("BookingManagementPage")
public class PobedaEx3Test {
    SoftAssertions softly = new SoftAssertions();

    @BeforeAll
    public static void openDriver() {
        System.setProperty("org.slf4j.simpleLogger.defaultLogLevel", "error");
        System.setProperty("org.openqa.selenium.level", "OFF");
        System.setProperty("webdriver.chrome.silentOutput", "true");
    }

    @Test
    //@Feature("Проверка элементов интерфейса")
    @ExternalId("Проверка элементов интерфейса")
    //@Description("Проверка загрузки главной страницы: URL, Title и отображение логотипа")
    @DisplayName("Проверка загрузки главной страницы: URL, Title и отображение логотипа")
    public void testTitlePage() throws InterruptedException {
        SoftAssertions softly = new SoftAssertions();
        // 1. Перейти на сайт
        PobedaHomePage pobedaPage = open("https://pobeda.aero", PobedaHomePage.class);
        pobedaPage.setSoftly(softly);
        pobedaPage.verifyURL();//Проверка, что нужный нам сайт открылся
        //pobedaPage.verifyTitle("Авиакомпания «Победа» - купить билеты на самолёт дешево онлайн, прямые и трансферные рейсы");
        pobedaPage.verifyTitle("Авиакомпания «Победа» - купить авиабилеты онлайн, дешёвые билеты на самолёт, прямые и трансферные рейсы с пересадками");        pobedaPage.isLogoDisplayed();
        softly.assertAll(); // Здесь бросится исключение со ВСЕМИ ошибками
    }

    @Test
    //@Feature("Проверка страницы «Управление бронированием»")
    @ExternalId("Проверка страницы «Управление бронированием»")
    //@Description("Проверка загрузки страницы «Управление бронированием»: заполнение формы неверными данными и ожидание появления ошибки 'Заказ с указанными параметрами не найден'")
    @DisplayName("Проверка загрузки страницы «Управление бронированием»: заполнение формы неверными данными и ожидание появления ошибки 'Заказ с указанными параметрами не найден'")
    public void testISearchResults() throws InterruptedException {
        SoftAssertions softly = new SoftAssertions();
        BookingManagementPage pobedaPage = open("https://pobeda.aero", BookingManagementPage.class);
        pobedaPage.setSoftly(softly);
        pobedaPage.closePromoPopup();
        pobedaPage.scrollAndClickBookingManagement();// Скролл и клик на пункт «Управление бронированием»
        //pobedaPage.verifyURL();
        pobedaPage.BookingManagementIsDisplayed();// Проверка, что открылась нужная страница
        pobedaPage.fillSearchFormAndSubmit();// Заполнение формы и ее отправление
        pobedaPage.errorMessageDisplayed("Заказ с указанными параметрами не найден");// Проверка отображения ошибки
        softly = pobedaPage.getSoftlyResult();
        softly.assertAll(); // Здесь бросится исключение со ВСЕМИ ошибками
    }

    @AfterAll
    public static void closeDriverAndGetSoftlyAssert() {
    }
}