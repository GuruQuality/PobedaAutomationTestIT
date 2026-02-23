package org.example;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import ru.testit.annotations.Description;
import ru.testit.annotations.DisplayName;
import org.junit.jupiter.api.Test;
import ru.testit.annotations.ExternalId;
import ru.testit.annotations.Tags;

import static com.codeborne.selenide.Selenide.open;
/*
Задание №1. Page Object. Всплывающее окно
1. Перейти на сайт pobeda.aero.
2. Убедиться, что сайт открылся:
а) текст заголовка страницы: Авиакомпания «Победа» - купить билеты на самолёт дешево онлайн, прямые и трансферные рейсы;
б) на странице есть логотип Победы.
3. Навести мышку на пункт «Информация».
4. Убедиться, что появилось всплывающее окно, которое содержит следующие заголовки: «Подготовка к полету», «Полезная информация», «О компании».
 */
//@Description("Проверка загрузки главной страницы и всплывающего окна Информация")
//@Epic("PobedaHome")
@Description("PobedaHome")
public class PobedaEx1Test {

    @BeforeAll
    public static void openDriver() {
        System.setProperty("org.slf4j.simpleLogger.defaultLogLevel", "error");
        System.setProperty("org.openqa.selenium.level", "OFF");
        System.setProperty("webdriver.chrome.silentOutput", "true");
    }

    @Test
    @ExternalId("Проверка элементов интерфейса")
    //@Feature("Проверка элементов интерфейса")
    @DisplayName("Проверка загрузки главной страницы: URL, Title и отображение логотипа")
    //@Description("Проверка загрузки главной страницы: URL, Title и отображение логотипа")
    @Tags("smoke")
    public void testTitlePage() throws InterruptedException {
        SoftAssertions softly = new SoftAssertions();
        // 1. Перейти на сайт
        PobedaHomePage pobedaPage = open("https://pobeda.aero", PobedaHomePage.class);
        pobedaPage.setSoftly(softly);
        pobedaPage.verifyURL();//Проверка, что нужный нам сайт открылся
        //pobedaPage.verifyTitle("Авиакомпания «Победа» - купить билеты на самолёт дешево онлайн, прямые и трансферные рейсы");
        pobedaPage.verifyTitle("Авиакомпания «Победа» - купить авиабилеты онлайн, дешёвые билеты на самолёт, прямые и трансферные рейсы с пересадками");
        pobedaPage.isLogoDisplayed();
        softly.assertAll(); // Здесь бросится исключение со ВСЕМИ ошибками
    }

    @Test
    @ExternalId("Проверка заголовков  раздела 'Информация'")
    //@Feature("Проверка заголовков  раздела 'Информация'")
    @DisplayName("Проверка всплывающего окна при наведении на пункт 'Информация'")
    //@Description("Проверка всплывающего окна при наведении на пункт 'Информация'")
    @Tags("smoke")
    public void testInformationPopup() {
        SoftAssertions softly = new SoftAssertions();
        // 1. Перейти на сайт
        PobedaHomePage pobedaPage = open("https://pobeda.aero", PobedaHomePage.class);
        pobedaPage.setSoftly(softly);
        pobedaPage.moveToInformationMenu();// Навести мышку на пункт «Информация»
        pobedaPage.verifyPopupHeaders();//появилось всплывающее окно с заголовками
        softly.assertAll(); // Здесь бросится исключение со ВСЕМИ ошибками
    }

    @AfterAll
    public static void closeDriverAndGetSoftlyAssert() {
    }
}