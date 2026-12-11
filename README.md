# SemyonKomyaginMobile

Mobile homework from the QA Automation bootcamp at EPAM Training Center — my work
**as a student** (2020). One small framework on top of Appium that drives the same
scenarios two ways:

- **native** — installs a demo app (`EPAMTestApp.apk` / `.ipa` in
  `src/main/resources`), registers an account, logs in, checks the landing screen;
- **mobile web** — opens Chrome on the device, searches Google, checks the result.

Page objects are built once and chosen at runtime by the `appType` suite parameter,
so the scenario code does not know whether it is talking to a native screen or a
browser. Locators are resolved through reflection (`PageObject.getWebElement`),
which is what keeps the two variants interchangeable.

## Layout

```
src/main/java/setup/          driver + TestNG fixture (capabilities per platform)
src/main/java/pageObjects/    native / web page objects, reflection-based selector
src/test/java/scenarios/      the two scenarios
src/test/resources/           TestNG suites (one per platform × target) + config.properties
src/main/resources/           EPAMTestApp.apk / EPAMTestApp.ipa
```

## Running locally

Requirements: [Appium 2](https://appium.io) with the UiAutomator2 driver, an Android
emulator (`emulator-5554`) or a device with `adb` visible, and JDK 17+.

```bash
appium                                  # Appium 2 server on 127.0.0.1:4723
appium driver install uiautomator2      # once

mvn test                                # native suite on the local emulator
mvn test -Pweb                          # mobile-browser suite
```

The server address is a Maven property, so a different host or port is
`-Dappium-server.address=http://host:4723`.

## Cloud device farms

The `cloudNative`, `cloudWeb`, `iosCloudNative` and `iosCloudWeb` profiles run the
same suites against a device farm. They were written for the internal EPAM cloud
back then, so the device names and UDIDs in those suite files are examples: point
`-Dappium-server.address` at your provider (BrowserStack, Sauce, Headspin…) and
adjust the parameters. iOS suites use `XCUITestOptions`, Android ones
`UiAutomator2Options` — the platform is picked from the `platformName` parameter.

CI only compiles: GitHub-hosted runners have no emulator or Appium server, and a
mobile suite that silently skips is worse than a build that says "compiled".

## Tech notes

- Java 17, TestNG, Appium java-client 9.x (Selenium 4 under the hood).
- java-client 8+ dropped `MobileDriver` and the `AppiumDriver` constructor that
  took plain capabilities; the fixture now builds typed `UiAutomator2Options` /
  `XCUITestOptions` and returns an `AppiumDriver`.
- Surefire is pinned to 3.5.x: 3.6 dropped `suiteXmlFiles`, and per-target suite
  selection through Maven profiles is how this project is driven.
- The mobile-web scenario depends on Google's own markup, so it is the one part
  that can break without anything here changing.

## License

MIT — see [LICENSE](LICENSE).
