package com.demo.selenium.base;

import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.TestWatcher;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Base64;

/** Chup man hinh vao target/screenshots/ khi test fail, va ghi PASS/FAIL vao Extent Report. */
public class ScreenshotExtension implements TestWatcher {

    private static final Path DIR = Paths.get("target", "screenshots");

    @Override
    public void testSuccessful(ExtensionContext context) {
        ExtentManager.pass("PASS");
    }

    @Override
    public void testFailed(ExtensionContext context, Throwable cause) {
        capture(SeleniumBase.driver(), context.getDisplayName() + "_FAILED");
        ExtentManager.fail("FAIL: " + cause.getMessage());
    }

    /** Chup man hinh tai thoi diem goi (dung cho cac buoc quan trong). */
    public static String capture(WebDriver driver, String name) {
        if (!(driver instanceof TakesScreenshot)) {
            return null;
        }
        try {
            String base64 = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BASE64);
            Files.createDirectories(DIR);
            Files.write(DIR.resolve(sanitize(name) + ".png"), Base64.getDecoder().decode(base64));
            ExtentManager.attachBase64(base64, name);
            return base64;
        } catch (IOException e) {
            throw new IllegalStateException("Khong ghi duoc screenshot: " + name, e);
        }
    }

    private static String sanitize(String name) {
        return name == null ? "unnamed" : name.replaceAll("[^a-zA-Z0-9_-]+", "_");
    }
}