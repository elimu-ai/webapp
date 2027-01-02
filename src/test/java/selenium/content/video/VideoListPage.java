package selenium.content.video;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

public class VideoListPage {
    
    private WebDriver driver;

    public VideoListPage(WebDriver driver) {
        this.driver = driver;

        driver.findElement(By.id("videoListPage"));
    }

    public void pressRandomVideo() {
        List<WebElement> links = driver.findElements(By.cssSelector("a[href*='/content/multimedia/video/edit/']"));
        int randomIndex = (int) (Math.random() * links.size());
        WebElement randomLink = links.get(randomIndex);
        randomLink.click();
    }

    public void openCreatePage() {
        // The create button is only shown to signed-on contributors, so navigate to the page directly
        driver.get(driver.getCurrentUrl().replaceFirst("/list.*$", "/upload"));
    }
}
