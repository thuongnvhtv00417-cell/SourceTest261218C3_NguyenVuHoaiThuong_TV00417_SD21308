package com.demo.selenium.base;

import com.demo.repository.DataStore;
import com.demo.selenium.pages.LoginPage;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.RegisterExtension;
import org.junit.jupiter.api.TestInfo;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

/**
 * Lop nen cho test Selenium: khoi dong Tomcat nhung, tao ChromeDriver (headless khi -Dheadless=true),
 * reset DataStore va cookie truoc moi test, ghi nhan vao Extent Report.
 */
public abstract class SeleniumBase {

    protected static String baseUrl;
    private static WebDriver driver;

    @RegisterExtension
    static ScreenshotExtension screenshots = new ScreenshotExtension();

    @BeforeAll
    static void startEnvironment() throws Exception {
        baseUrl = EmbeddedServer.start();
        driver = createDriver();
    }

    @AfterAll
    static void tearDownEnvironment() {
        if (driver != null) {
            driver.quit();
            driver = null;
        }
        ExtentManager.flush();
    }

    @BeforeEach
    void resetState(TestInfo info) {
        DataStore.getInstance().reset();
        // Phai mo mot trang truoc khi xoa cookie, neu khong ChromeDriver se bao loi
        driver.get(baseUrl + "/login");
        driver.manage().deleteAllCookies();
        ExtentManager.startTest(info.getDisplayName(), info.getTestClass().map(Class::getSimpleName).orElse(""));
    }

    protected static WebDriver driver() {
        return driver;
    }

    protected static void loginAs(String username, String password) {
        new LoginPage(driver).open(baseUrl).submitLogin(username, password);
    }

    /** Chuoi so theo timestamp, dung cho username va email. */
    protected static String uniqueSuffix() {
        return String.valueOf(System.currentTimeMillis() % 1_000_000_000L);
    }

    /** Ma xe theo BR-BIKE-02, dang BK-<6 so>, tong 9 ky tu (hop le ^[A-Z0-9-]{3,15}$). */
    protected static String uniqueBikeCode() {
        return "BK-" + String.format("%06d", System.currentTimeMillis() % 1_000_000L);
    }

    private static WebDriver createDriver() {
        ChromeOptions options = new ChromeOptions();
        if (Boolean.getBoolean("headless")) {
            options.addArguments("--headless=new");
        }
        options.addArguments("--window-size=1366,900", "--no-sandbox", "--disable-dev-shm-usage");
        return new ChromeDriver(options);
    }
}