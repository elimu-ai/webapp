package selenium.analytics;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import selenium.util.ErrorHelper;

public class MainAnalyticsPage {

    private WebDriver driver;

    public MainAnalyticsPage(WebDriver driver) {
        this.driver = driver;

        driver.findElement(By.id("mainAnalyticsPage"));
        
        ErrorHelper.verifyNoScriptOrMarkupError(driver);
    }
}
