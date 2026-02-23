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
Задание №2. Page Object. Инициирование поиска
1. Перейти на сайт pobeda.aero.
2. Убедиться, что сайт открылся:
а) текст заголовка страницы: Авиакомпания «Победа» - купить билеты на самолёт дешево онлайн, прямые и трансферные рейсы;
б) на странице есть логотип Победы.
3. Проскроллить страницу к блоку поиска билета и убедиться, что блок с поиском билета действительно отображается (есть поле Откуда, Куда, Дата вылета Туда, Дата вылета Обратно)
4. Выбрать (или ввести) следующие критерии поиска:
откуда – Москва (без выбора аэропорта) + нажать Enter
куда – Санкт-Петербург + нажать Enter.
5. Нажать кнопку «Поиск».
6. Убедиться, что около поля «Туда» появилась красная обводка.
 */
//@Epic("PobedaSearchPage")
@Description("PobedaSearchPage")
public class PobedaEx2Test {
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
    public void testTitlePage() {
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
    //@Feature("Проверка функциональности поиска авиабилетов ")
    @ExternalId("Проверка функциональности поиска авиабилетов ")
    //@Description("Проверка функциональности поиска авиабилетов на сайте Победа: валидация информационного блока, заполнение маршрута и проверка обязательных полей")
    @DisplayName("Проверка функциональности поиска авиабилетов на сайте Победа: валидация информационного блока, заполнение маршрута и проверка обязательных полей")
    public void testISearchBlock() {
        SoftAssertions softly = new SoftAssertions();
        // 1. Перейти на сайт
        PobedaSearchPage pobedaSearchPage = open("https://pobeda.aero", PobedaSearchPage.class);
        pobedaSearchPage.setSoftly(softly);
        pobedaSearchPage.verifySearchBlock();//появилось окно с заголовками
        pobedaSearchPage.enterToCity("Москва", "Санкт-Петербург");//добавление городов в блок Поиска
        pobedaSearchPage.closePromoPopup();
        pobedaSearchPage.clickSearch();
        pobedaSearchPage.hasRedBorderOnDepartureDate();
        softly.assertAll(); // Здесь бросится исключение со ВСЕМИ ошибками
    }

    @AfterAll
    public static void closeDriverAndGetSoftlyAssert() {
    }
}