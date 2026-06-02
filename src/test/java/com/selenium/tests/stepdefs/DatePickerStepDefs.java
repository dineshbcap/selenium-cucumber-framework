package com.selenium.tests.stepdefs;

import com.selenium.framework.pages.controls.DatePickerPage;
import io.cucumber.java.en.*;
import org.assertj.core.api.Assertions;

public class DatePickerStepDefs {

    private final DatePickerPage page = new DatePickerPage();

    @Given("the user is on the date picker page")
    public void navigateToDatePickerPage() { page.goToPage(); }

    @When("the user selects the date {string}")
    public void selectDate(String date) { page.selectDate(date); }

    @When("the user opens the calendar")
    public void openCalendar() { page.openCalendar(); }

    @When("the user closes the calendar")
    public void closeCalendar() { page.closeCalendar(); }

    @When("the user selects month {string}")
    public void selectMonth(String month) { page.selectMonth(month); }

    @When("the user selects year {string}")
    public void selectYear(String year) { page.selectYear(year); }

    @When("the user selects day {int} in the calendar")
    public void selectDay(int day) { page.selectDayInCalendar(day); }

    @Then("the selected date should be {string}")
    public void selectedDateShouldBe(String expected) {
        Assertions.assertThat(page.getSelectedDate()).isEqualTo(expected);
    }

    @Then("the calendar should be open")
    public void calendarShouldBeOpen() {
        Assertions.assertThat(page.isCalendarOpen()).isTrue();
    }
}
