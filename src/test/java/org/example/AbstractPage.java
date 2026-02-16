package org.example;

import com.codeborne.selenide.ex.ElementShould;
import org.assertj.core.api.SoftAssertions;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.SoftAssertions.assertSoftly;

public abstract class AbstractPage {
    protected SoftAssertions softly;
    protected List<AssertionError> errors = new ArrayList<>();

    public void setSoftly(SoftAssertions softly) {
        this.softly = softly;
    }

    public void setErrors(List<AssertionError> errors) {
        this.errors = errors;
    }

    public SoftAssertions getSoftlyResult() {
        // Добавляем все ошибки в SoftAssertions
        assertSoftly(softly -> {
            errors.forEach(error -> {
                softly.fail("Найдена ошибка: " + error.getMessage());
            });
        });
        return softly;
    }

    public void softAssert(Runnable task) {
        try {
            task.run();
        } catch (ElementShould e) {
            errors.add(e);
            //System.out.println(e.getMessage());
        } catch (Throwable e) {
            errors.add(new AssertionError(e));
            //System.out.println("Ошибка при выполнении: " + e.getMessage());
        }
    }
}