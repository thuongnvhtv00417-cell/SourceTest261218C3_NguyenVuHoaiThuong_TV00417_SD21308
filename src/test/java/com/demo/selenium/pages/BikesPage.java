package com.demo.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class BikesPage extends BasePage {

    private static final By BIKE_ID = By.id("bike-id");
    private static final By CODE = By.name("code");
    private static final By NAME = By.name("name");
    private static final By HOURLY_RATE = By.name("hourlyRate");
    private static final By BATTERY = By.name("batteryLevel");
    private static final By STATION = By.name("station");
    private static final By SAVE = By.id("btn-save");
    private static final By EDIT_BUTTONS = By.cssSelector("[id^='btn-edit-']");
    private static final By KEYWORD = By.name("keyword");

    public BikesPage(WebDriver driver) {
        super(driver);
    }

    public BikesPage open(String baseUrl) {
        driver.get(baseUrl + "/bikes");
        wait.until(ExpectedConditions.visibilityOfElementLocated(CODE));
        return this;
    }

    public void createBike(String code, String name, String hourlyRate, String batteryLevel, String station) {
        type(CODE, code);
        type(NAME, name);
        type(HOURLY_RATE, hourlyRate);
        type(BATTERY, batteryLevel);
        type(STATION, station);
        save();
    }

    public void setName(String name) {
        type(NAME, name);
    }

    public void save() {
        clickAndWaitForReload(SAVE);
    }

    /** Bam nut Sua dau tien, cho form nap dung id, tra ve id do. */
    public String editFirstBike() {
        WebElement editButton = wait.until(ExpectedConditions.elementToBeClickable(EDIT_BUTTONS));
        String bikeId = editButton.getAttribute("id").replace("btn-edit-", "");
        editButton.click();
        wait.until(d -> bikeId.equals(d.findElement(BIKE_ID).getAttribute("value")));
        return bikeId;
    }

    /** Nhap tu khoa va nhan Enter. */
    public void searchBy(String keyword) {
        WebElement input = wait.until(ExpectedConditions.visibilityOfElementLocated(KEYWORD));
        input.clear();
        input.sendKeys(keyword + Keys.ENTER);
    }

    /** Bam nut Xoa tren dong co ma xe, xac nhan hop thoai (neu co) va cho ma xe bien mat. */
    public void deleteBike(String code) {
        By deleteButton = By.xpath(String.format(
                "//tr[td[contains(normalize-space(.), '%s')]]//button[contains(normalize-space(.), 'Xóa')]", code));
        wait.until(ExpectedConditions.elementToBeClickable(deleteButton)).click();
        acceptAlertIfPresent();
        waitForTextAbsent(code);
    }

    private void acceptAlertIfPresent() {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(2))
                    .until(ExpectedConditions.alertIsPresent())
                    .accept();
        } catch (TimeoutException ignored) {
            // khong co hop thoai xac nhan
        }
    }
}