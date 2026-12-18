package com.demo.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.net.URI;
import java.time.Duration;

public abstract class BasePage {

    protected static final Duration TIMEOUT = Duration.ofSeconds(10);
    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, TIMEOUT);
        this.wait.ignoring(StaleElementReferenceException.class);
    }

    /**
     * Bam nut lam form gui di va cho trang tai lai.
     * Element cu bi thay the (stale) khi trang reload, day la dau hieu da chuyen trang.
     */
    protected void clickAndWaitForReload(By locator) {
        WebElement element = wait.until(ExpectedConditions.elementToBeClickable(locator));
        element.click();
        wait.until(ExpectedConditions.stalenessOf(element));
        waitForDocumentReady();
    }

    protected void waitForDocumentReady() {
        wait.until(d -> "complete".equals(((JavascriptExecutor) d).executeScript("return document.readyState")));
    }

    protected void type(By locator, String text) {
        WebElement element = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        element.clear();
        element.sendKeys(text);
    }

    public String currentPath() {
        return URI.create(driver.getCurrentUrl()).getPath();
    }

    public String bodyText() {
        return bodyTextOf(driver);
    }

    public void waitForPath(String path) {
        wait.until(d -> path.equals(URI.create(d.getCurrentUrl()).getPath()));
    }

    public void waitForText(String text) {
        wait.until(d -> bodyTextOf(d).contains(text));
    }

    public void waitForTextAbsent(String text) {
        wait.until(d -> !bodyTextOf(d).contains(text));
    }

    private static String bodyTextOf(WebDriver d) {
        return d.findElement(By.tagName("body")).getText();
    }
}