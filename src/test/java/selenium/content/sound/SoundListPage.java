package selenium.content.sound;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

public class SoundListPage {
    
    private WebDriver driver;

    public SoundListPage(WebDriver driver) {
        this.driver = driver;

        driver.findElement(By.id("soundListPage"));
    }

    public void pressRandomSound() {
        List<WebElement> links = driver.findElements(By.className("editLink"));
        int randomIndex = (int) (Math.random() * links.size());
        WebElement randomLink = links.get(randomIndex);
        randomLink.click();
    }

    public void openCreatePage() {
        // The create button is only shown to signed-on contributors, so navigate to the page directly
        driver.get(driver.getCurrentUrl().replaceFirst("/list.*$", "/create"));
    }
}
