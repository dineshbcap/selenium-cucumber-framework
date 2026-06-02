package com.selenium.framework.pages.controls;

import com.selenium.framework.config.ConfigReader;
import com.selenium.framework.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Page object demonstrating file upload interactions.
 *
 * <p><b>How Selenium handles file upload:</b><br>
 * Native file upload inputs ({@code <input type="file">}) cannot be interacted
 * with by clicking — they open an OS-level file picker dialog that WebDriver
 * cannot control. Instead, use {@code sendKeys(absoluteFilePath)} directly on
 * the input element to set the file path programmatically.</p>
 *
 * <p><b>Standard file upload pattern:</b>
 * <pre>{@code
 *   WebElement fileInput = driver.findElement(By.id("file-upload"));
 *   // Don't click — send the absolute file path as the value
 *   fileInput.sendKeys("/absolute/path/to/file.txt");
 *   // Then click the upload/submit button
 *   driver.findElement(By.id("file-submit")).click();
 * }</pre>
 * </p>
 *
 * <p><b>Headless mode note:</b> The {@code sendKeys} approach works in headless
 * mode too — the file picker dialog is never opened.</p>
 *
 * <p><b>Multiple file upload:</b>
 * Provide multiple paths separated by newlines:
 * {@code fileInput.sendKeys("/path/to/file1.txt\n/path/to/file2.txt")}</p>
 *
 * <p><b>Target:</b> https://the-internet.herokuapp.com/upload</p>
 */
public class FileUploadPage extends BasePage {

    private static final String URL = ConfigReader.getBaseUrl() + "/upload";

    @FindBy(id = "file-upload")    private WebElement fileInput;
    @FindBy(id = "file-submit")    private WebElement uploadButton;
    @FindBy(id = "uploaded-files") private WebElement uploadedFileName;

    private static final By FILE_INPUT     = By.id("file-upload");
    private static final By UPLOAD_BTN     = By.id("file-submit");
    private static final By UPLOADED_FILE  = By.id("uploaded-files");
    private static final By SUCCESS_HEADER = By.tagName("h3");

    // ── Navigation ────────────────────────────────────────────────────────────

    /** Navigates to the file upload demo page. */
    public void goToPage() { navigateTo(URL); }

    // ── Actions ───────────────────────────────────────────────────────────────

    /**
     * Uploads a file by sending its absolute path to the file input element.
     *
     * <p>This is the only reliable cross-browser, cross-OS way to interact with
     * file inputs in Selenium. The path must be absolute and the file must exist
     * on the machine running the WebDriver (local or Grid node).</p>
     *
     * @param filePath the absolute path of the file to upload
     */
    public void uploadFile(String filePath) {
        log.info("Uploading file: {}", filePath);
        // No need to click — just send the path as text to the hidden file input
        find(FILE_INPUT).sendKeys(filePath);
        click(UPLOAD_BTN);
    }

    /**
     * Creates a temporary file with the given content and uploads it.
     *
     * <p>Used in tests where there is no pre-existing file — creates a temp file
     * on the fly, uploads it, and returns its path for assertion purposes.</p>
     *
     * @param fileName a prefix for the temp file name
     * @param content  the text content to write into the file
     * @return the absolute path of the created (and uploaded) temp file
     * @throws IOException if the temp file cannot be created
     */
    public String createTempFileAndUpload(String fileName, String content) throws IOException {
        // Create a temporary .txt file — it is placed in the system's temp directory
        Path tmp = Files.createTempFile(fileName, ".txt");
        Files.writeString(tmp, content);
        String path = tmp.toAbsolutePath().toString();
        uploadFile(path);
        return path;
    }

    // ── Assertions ────────────────────────────────────────────────────────────

    /**
     * Returns the filename shown on the success page after upload.
     *
     * @return the uploaded file name text
     */
    public String getUploadedFileName() { return getText(UPLOADED_FILE); }

    /**
     * Returns {@code true} if the "File Uploaded!" success heading is shown.
     *
     * @return {@code true} if the upload completed successfully
     */
    public boolean isUploadSuccessful() {
        return getText(SUCCESS_HEADER).equals("File Uploaded!");
    }
}
