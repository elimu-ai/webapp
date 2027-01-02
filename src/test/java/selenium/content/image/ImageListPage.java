package selenium.content.image;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

public class ImageListPage {
    
    private WebDriver driver;

    public ImageListPage(WebDriver driver) {
        this.driver = driver;

        driver.findElement(By.id("imageListPage"));
    }

    public void pressRandomImage() {
        List<WebElement> links = driver.findElements(By.cssSelector("a[href*='/content/multimedia/image/edit/']"));
        int randomIndex = (int) (Math.random() * links.size());
        WebElement randomLink = links.get(randomIndex);
        randomLink.click();
    }

    public void openCreatePage() {
        // The create button is only shown to signed-on contributors, so navigate to the page directly
        driver.get(driver.getCurrentUrl().replaceFirst("/list.*$", "/create"));
    }
}
