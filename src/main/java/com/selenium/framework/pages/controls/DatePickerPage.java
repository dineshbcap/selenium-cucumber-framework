package com.selenium.framework.pages.controls;

import com.selenium.framework.pages.BasePage;
import com.selenium.framework.utils.JavaScriptUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

/**
 * Page object for interacting with a React-based date picker widget.
 *
 * <p><b>Date picker interaction strategies:</b>
 *
 * <h3>1. Direct keyboard entry (preferred when supported)</h3>
 * <p>Type the date string directly into the input field after clearing it.
 * Use keyboard shortcuts to replace existing content:
 * <pre>{@code
 *   element.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.DELETE);
 *   element.sendKeys("05/15/2025");
 *   element.sendKeys(Keys.ENTER);
 * }</pre>
 * </p>
 *
 * <h3>2. JavaScript value injection (for stubborn fields)</h3>
 * <p>Some date pickers ignore keyboard input but read the {@code value} attribute.
 * Set the value directly via JavaScript:
 * <pre>{@code
 *   ((JavascriptExecutor) driver).executeScript(
 *       "arguments[0].value = '2025-05-15';", element);
 * }</pre>
 * After setting, fire a {@code change} event so the framework updates its state.
 * </p>
 *
 * <h3>3. Navigate the calendar UI</h3>
 * <p>Click the input to open the calendar pop-up, then click through
 * month/year selectors and individual day cells.
 * Use the {@link org.openqa.selenium.support.ui.Select} class for
 * month/year {@code <select>} dropdowns inside the calendar.</p>
 *
 * <p><b>Target:</b> https://demoqa.com/date-picker</p>
 *
 * @see JavaScriptUtils
 */
public class DatePickerPage extends BasePage {

    private static final String URL = "https://demoqa.com/date-picker";

    @FindBy(id = "datePickerMonthYearInput")  private WebElement dateInput;
    @FindBy(id = "dateAndTimePickerInput")    private WebElement dateTimeInput;

    private static final By DATE_INPUT     = By.id("datePickerMonthYearInput");
    private static final By DATETIME_INPUT = By.id("dateAndTimePickerInput");
    private static final By MONTH_SELECT   = By.className("react-datepicker__month-select");
    private static final By YEAR_SELECT    = By.className("react-datepicker__year-select");
    private static final By CALENDAR       = By.className("react-datepicker");

    // ── Navigation ────────────────────────────────────────────────────────────

    /** Navigates to the DemoQA date picker page. */
    public void goToPage() { navigateTo(URL); }

    // ── Date entry strategies ─────────────────────────────────────────────────

    /**
     * Sets the date field by typing directly into it via keyboard.
     *
     * <p>Strategy: click the field → select all existing content (Ctrl+A) →
     * delete → type the new date → press Enter to close the calendar pop-up.</p>
     *
     * @param date the date string in the format shown by the field (e.g. "05/15/2025")
     */
    public void selectDate(String date) {
        log.info("Setting date to: {}", date);
        WebElement el = find(DATE_INPUT);
        el.click();
        // Select all existing text and delete — more reliable than clear() on
        // React-controlled inputs which can leave ghost text
        el.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.DELETE);
        el.sendKeys(date);
        el.sendKeys(Keys.ENTER);
    }

    /**
     * Sets the date via JavaScript value injection.
     *
     * <p>Used when the field rejects direct keyboard input. Note: the React
     * datepicker may not update its internal state from a JS-only value change —
     * consider triggering a DOM change event afterwards.</p>
     *
     * @param date the date string to inject into the {@code value} attribute
     */
    public void setDateViaJS(String date) {
        JavaScriptUtils.setValue(find(DATE_INPUT), date);
    }

    // ── Calendar UI navigation ────────────────────────────────────────────────

    /** Opens the date picker calendar by clicking the input field. */
    public void openCalendar()  { click(DATE_INPUT); }

    /** Closes the calendar by pressing Escape. */
    public void closeCalendar() { find(DATE_INPUT).sendKeys(Keys.ESCAPE); }

    /**
     * Selects a month using the month {@code <select>} dropdown inside the calendar.
     *
     * @param month the month name (e.g. "June", "January")
     */
    public void selectMonth(String month) {
        openCalendar();
        selectByVisibleText(MONTH_SELECT, month);
    }

    /**
     * Selects a year using the year {@code <select>} dropdown inside the calendar.
     *
     * @param year the year string (e.g. "2025")
     */
    public void selectYear(String year) {
        openCalendar();
        selectByVisibleText(YEAR_SELECT, year);
    }

    /**
     * Clicks the day cell with the given number in the open calendar grid.
     *
     * <p>Uses XPath to find the correct day cell, excluding cells from adjacent
     * months (which have the {@code outside-month} class).</p>
     *
     * @param day the day number (1-31)
     */
    public void selectDayInCalendar(int day) {
        openCalendar();
        // XPath: day cell that does NOT have outside-month class, with the exact day text
        By dayCell = By.xpath(
            "//div[contains(@class,'react-datepicker__day') "
            + "and not(contains(@class,'outside-month')) "
            + "and text()='" + day + "']");
        click(dayCell);
    }

    // ── Assertions ────────────────────────────────────────────────────────────

    /**
     * Returns the currently selected date from the date input's {@code value} attribute.
     *
     * @return the date string (same format as typed)
     */
    public String getSelectedDate()     { return getAttribute(DATE_INPUT, "value"); }

    /**
     * Returns the currently selected date-time from the datetime input's value.
     *
     * @return the date-time string
     */
    public String getSelectedDateTime() { return getAttribute(DATETIME_INPUT, "value"); }

    /**
     * Returns {@code true} if the calendar pop-up is currently open.
     *
     * @return {@code true} if the calendar widget is displayed
     */
    public boolean isCalendarOpen()     { return isDisplayed(CALENDAR); }
}
