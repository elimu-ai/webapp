package selenium.content.letter_sound;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

public class LetterSoundListPage {
    
    private WebDriver driver;

    public LetterSoundListPage(WebDriver driver) {
        this.driver = driver;

        driver.findElement(By.id("letterSoundListPage"));
    }

    public void pressRandomLetterSound() {
        List<WebElement> links = driver.findElements(By.cssSelector("a[href*='/content/letter-sound/edit/']"));
        int randomIndex = (int) (Math.random() * links.size());
        WebElement randomLink = links.get(randomIndex);
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", randomLink);
        randomLink.click();
    }

    public void openCreatePage() {
        // The create button is only shown to signed-on contributors, so navigate to the page directly
        driver.get(driver.getCurrentUrl().replaceFirst("/list.*$", "/create"));
    }
}
