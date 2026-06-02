package com.selenium.tests.stepdefs;

import com.selenium.framework.pages.controls.FileUploadPage;
import io.cucumber.java.en.*;
import org.assertj.core.api.Assertions;

import java.io.IOException;

public class FileUploadStepDefs {

    private final FileUploadPage page = new FileUploadPage();

    @Given("the user is on the file upload page")
    public void navigateToFileUploadPage() { page.goToPage(); }

    @When("the user uploads a temp file named {string} with content {string}")
    public void uploadTempFile(String name, String content) throws IOException {
        page.createTempFileAndUpload(name, content);
    }

    @Then("the file upload should be successful")
    public void uploadShouldBeSuccessful() {
        Assertions.assertThat(page.isUploadSuccessful()).isTrue();
    }

    @Then("the uploaded file name should contain {string}")
    public void uploadedFileNameShouldContain(String expected) {
        Assertions.assertThat(page.getUploadedFileName()).contains(expected);
    }
}
