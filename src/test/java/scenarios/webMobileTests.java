package scenarios;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;
import org.testng.annotations.Test;
import setup.BaseTest;
import utils.Properties;

public class webMobileTests extends BaseTest {

    @Test(groups = {"web"}, description = "Open Google search page and search for EPAM")
    public void simpleWebTest() {
        getDriver().get(Properties.getProperty("url")); // open Google homepage

        // Make sure that page has been loaded completely
        new WebDriverWait(getDriver(), Duration.ofSeconds(10)).until(
                wd -> ((JavascriptExecutor) wd).executeScript("return document.readyState").equals("complete")
        );

        // Submitting the field instead of clicking the search button: Google's
        // button class names are obfuscated and rotate, the field name does not.
        getDriver().findElement(By.xpath("//input[@name='q']")).sendKeys("EPAM", Keys.ENTER);

        // Same reasoning for the check: result titles follow Google's layout,
        // a link to the searched domain does not.
        new WebDriverWait(getDriver(), Duration.ofSeconds(10)).until(
                wd -> !wd.findElements(By.cssSelector("a[href*='epam.com']")).isEmpty());
    }

}
