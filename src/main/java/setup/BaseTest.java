package setup;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import io.appium.java_client.ios.IOSDriver;
import io.appium.java_client.ios.options.XCUITestOptions;
import io.appium.java_client.remote.options.BaseOptions;
import org.testng.annotations.*;
import pageObjects.PageObject;

import java.io.File;
import java.net.URL;
import java.time.Duration;

public class BaseTest implements IDriver {

    private static AppiumDriver appiumDriver; // singleton
    IPageObject pageObject;

    @Override
    public AppiumDriver getDriver() { return appiumDriver; }

    public IPageObject getPageObject() {
        return pageObject;
    }

    @Parameters({"platformName","appType","deviceName", "udid", "browserName","app", "appPackage", "appActivity", "bundleId"})
    @BeforeSuite(alwaysRun = true)
    public void setUp(String platformName,
                      String appType,
                      @Optional("") String deviceName,
                      @Optional("") String udid,
                      @Optional("") String browserName,
                      @Optional("") String app,
                      @Optional("") String appPackage,
                      @Optional("") String appActivity,
                      @Optional("") String bundleId
    ) throws Exception {
        System.out.println("Before: app type - " + appType);
        setAppiumDriver(platformName, deviceName, udid, browserName, app, appPackage, appActivity, bundleId);
        setPageObject(appType, appiumDriver);
    }

    @AfterSuite(alwaysRun = true)
    public void tearDown() {
        if (appiumDriver != null) {
            appiumDriver.quit();
        }
        System.out.println("After: tear down done");
    }

    private void setAppiumDriver(String platformName, String deviceName, String udid, String browserName,
                                 String app, String appPackage, String appActivity, String bundleId) throws Exception {
        URL serverUrl = new URL(System.getProperty("ts.appium", "http://127.0.0.1:4723"));

        if (platformName.toLowerCase().contains("ios")) {
            XCUITestOptions options = applyCommon(new XCUITestOptions(), deviceName, udid, browserName, app);
            if (!bundleId.isEmpty()) {
                options.setBundleId(bundleId);
            }
            appiumDriver = new IOSDriver(serverUrl, options);
        } else {
            UiAutomator2Options options = applyCommon(new UiAutomator2Options(), deviceName, udid, browserName, app);
            if (!appPackage.isEmpty()) {
                options.setAppPackage(appPackage).setAppActivity(appActivity);
            }
            appiumDriver = new AndroidDriver(serverUrl, options);
        }

        // Timeouts tuning
        appiumDriver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
    }

    private static <T extends BaseOptions<T>> T applyCommon(T options, String deviceName, String udid,
                                                            String browserName, String app) {
        options.setCapability("appium:deviceName", deviceName);
        if (!udid.isEmpty()) {
            options.setCapability("appium:udid", udid);
        }
        if (!browserName.isEmpty()) {
            // browserName is a standard W3C capability: no appium: prefix
            options.setCapability("browserName", browserName);
        }
        if (app != null && app.endsWith(".apk")) {
            options.setCapability("appium:app", new File(app).getAbsolutePath());
        }
        return options;
    }

    private void setPageObject(String appType, AppiumDriver appiumDriver) throws Exception {
        pageObject = new PageObject(appType, appiumDriver);
    }
}
