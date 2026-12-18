package com.demo.selenium.base;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;

import java.io.File;

/** Quan ly Extent Report, xuat ra target/extent-reports/selenium-report.html. */
public final class ExtentManager {

    private static final String REPORT_PATH = "target/extent-reports/selenium-report.html";
    private static final ExtentReports EXTENT;
    private static final ThreadLocal<ExtentTest> CURRENT = new ThreadLocal<>();

    static {
        new File("target/extent-reports").mkdirs();
        ExtentSparkReporter spark = new ExtentSparkReporter(REPORT_PATH);
        spark.config().setReportName("SOF309 - Selenium E2E");
        EXTENT = new ExtentReports();
        EXTENT.attachReporter(spark);
        EXTENT.setSystemInfo("Browser", "Chrome");
        EXTENT.setSystemInfo("Project", "EV Bike Mini");
    }

    private ExtentManager() {
    }

    public static void startTest(String name, String className) {
        CURRENT.set(EXTENT.createTest(className + " - " + name));
    }

    public static void pass(String message) {
        if (CURRENT.get() != null) {
            CURRENT.get().pass(message);
        }
    }

    public static void fail(String message) {
        if (CURRENT.get() != null) {
            CURRENT.get().fail(message);
        }
    }

    public static void info(String message) {
        if (CURRENT.get() != null) {
            CURRENT.get().info(message);
        }
    }

    public static void attachBase64(String base64, String title) {
        if (CURRENT.get() != null) {
            CURRENT.get().addScreenCaptureFromBase64String(base64, title);
        }
    }

    public static void flush() {
        EXTENT.flush();
    }
}