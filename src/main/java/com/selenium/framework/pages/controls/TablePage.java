package com.selenium.framework.pages.controls;

import com.selenium.framework.config.ConfigReader;
import com.selenium.framework.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

import java.util.List;

/**
 * Page object demonstrating HTML data table navigation and sorting.
 *
 * <p><b>Table reading strategy in Selenium:</b>
 * <ol>
 *   <li>Locate all rows: {@code By.cssSelector("#table1 tbody tr")}</li>
 *   <li>For each row, find cells: {@code row.findElements(By.tagName("td"))}</li>
 *   <li>Read cell text: {@code cell.getText().trim()}</li>
 * </ol>
 * </p>
 *
 * <p><b>CSS selectors for tables:</b>
 * <pre>{@code
 *   #table1 tbody tr          — all data rows
 *   #table1 thead th          — all header cells
 *   #table1 tbody tr:nth-child(2) td:nth-child(3)  — row 2, cell 3
 * }</pre>
 * </p>
 *
 * <p><b>XPath for tables:</b>
 * <pre>{@code
 *   //table[@id='table1']//tr[2]/td[3]          — row 2, cell 3 (1-based)
 *   //td[text()='Smith']                        — cell with exact text
 *   //td[contains(text(),'smith')]              — cell containing text
 * }</pre>
 * </p>
 *
 * <p><b>Target:</b> https://the-internet.herokuapp.com/tables</p>
 */
public class TablePage extends BasePage {

    private static final String URL = ConfigReader.getBaseUrl() + "/tables";

    private static final By TABLE_1      = By.id("table1");
    private static final By TABLE_1_ROWS = By.cssSelector("#table1 tbody tr");
    private static final By TABLE_1_COLS = By.cssSelector("#table1 thead th");

    // Clickable sort-header spans
    private static final By SORT_LAST  = By.xpath("//table[@id='table1']//span[text()='Last Name']");
    private static final By SORT_FIRST = By.xpath("//table[@id='table1']//span[text()='First Name']");
    private static final By SORT_EMAIL = By.xpath("//table[@id='table1']//span[text()='Email']");

    // ── Navigation ────────────────────────────────────────────────────────────

    /** Navigates to the sortable data tables demo page. */
    public void goToPage() { navigateTo(URL); }

    // ── Table reading ─────────────────────────────────────────────────────────

    /**
     * Returns all data row elements in the table body.
     *
     * @return list of {@code <tr>} row elements
     */
    public List<WebElement> getTableRows() { return findAll(TABLE_1_ROWS); }

    /**
     * Returns the total number of data rows (not counting the header row).
     *
     * @return row count
     */
    public int getRowCount()               { return getTableRows().size(); }

    /**
     * Returns the total number of columns (from the header row).
     *
     * @return column count
     */
    public int getColumnCount()            { return findAll(TABLE_1_COLS).size(); }

    /**
     * Returns the text content of a specific cell.
     *
     * <p>Both {@code rowIndex} and {@code colIndex} are zero-based. For example,
     * {@code getCellValue(0, 0)} returns the first cell of the first data row.</p>
     *
     * @param rowIndex zero-based row index
     * @param colIndex zero-based column index
     * @return cell text (trimmed)
     */
    public String getCellValue(int rowIndex, int colIndex) {
        List<WebElement> rows  = getTableRows();
        List<WebElement> cells = rows.get(rowIndex).findElements(By.tagName("td"));
        return cells.get(colIndex).getText().trim();
    }

    /**
     * Returns the text of the header cell at the given zero-based column index.
     *
     * @param colIndex zero-based column index
     * @return header cell text (trimmed)
     */
    public String getHeaderText(int colIndex) {
        return findAll(TABLE_1_COLS).get(colIndex).getText().trim();
    }

    /**
     * Returns all cell values in the specified column (zero-based).
     *
     * <p>Useful for verifying sort order — collect the column values, then
     * compare to a sorted copy of the same list.</p>
     *
     * @param colIndex zero-based column index
     * @return ordered list of cell texts for that column
     */
    public List<String> getColumnValues(int colIndex) {
        return getTableRows().stream()
                .map(row -> row.findElements(By.tagName("td")).get(colIndex).getText().trim())
                .toList();
    }

    /**
     * Finds the first row whose first cell (Last Name) matches {@code lastName}
     * and returns the full row text.
     *
     * @param lastName the last name to search for
     * @return the full row text, or {@code null} if not found
     */
    public String findRowByLastName(String lastName) {
        return getTableRows().stream()
                .filter(row -> row.findElements(By.tagName("td")).get(0).getText().equals(lastName))
                .findFirst()
                .map(WebElement::getText)
                .orElse(null);
    }

    // ── Sorting ───────────────────────────────────────────────────────────────

    /** Clicks the Last Name column header to sort by last name. */
    public void sortByLastName()  { click(SORT_LAST); }

    /** Clicks the First Name column header to sort by first name. */
    public void sortByFirstName() { click(SORT_FIRST); }

    /** Clicks the Email column header to sort by email. */
    public void sortByEmail()     { click(SORT_EMAIL); }

    // ── Assertions ────────────────────────────────────────────────────────────

    /** Returns {@code true} if the main table is visible on the page. */
    public boolean tableIsDisplayed() { return isDisplayed(TABLE_1); }

    /**
     * Returns {@code true} if any row in the table contains {@code cellText}.
     *
     * @param cellText the text to search for in any cell
     * @return {@code true} if found
     */
    public boolean isRowPresent(String cellText) {
        return getTableRows().stream()
                .anyMatch(row -> row.getText().contains(cellText));
    }
}
