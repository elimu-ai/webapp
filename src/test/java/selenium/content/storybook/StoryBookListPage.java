package selenium.content.storybook;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

public class StoryBookListPage {
    
    private WebDriver driver;

    public StoryBookListPage(WebDriver driver) {
        this.driver = driver;

        driver.findElement(By.id("storyBookListPage"));
    }

    public void pressRandomStoryBook() {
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
