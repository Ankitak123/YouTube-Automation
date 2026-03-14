package demo;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;

import java.util.List;
import java.time.Duration;

import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;

import org.testng.annotations.*;
import org.testng.asserts.SoftAssert;

import demo.utils.ExcelDataProvider;

public class TestCases extends ExcelDataProvider {

    WebDriver driver;

    @BeforeClass
    public void setup() {
        System.setProperty("webdriver.chrome.driver", "chromedriver.exe");
        System.setProperty("webdriver.chrome.logfile", "build/chromedriver.log");
        driver = new ChromeDriver();
        driver.manage().window().maximize();
    }

    @AfterClass
    public void teardown() {
        if (driver != null)
            driver.quit();
    }

    @Test
    public void testCase01() throws InterruptedException {
    SoftAssert soft = new SoftAssert();
    driver.get("https://www.youtube.com/");

    soft.assertTrue(driver.getCurrentUrl().contains("youtube.com"), "Not on YouTube");

    // Scroll to "About" and click
    By about = By.xpath("//a[contains(text(),'About')]");
    driver.findElement(about).click();

    Thread.sleep(2000); // Sleep to load content (captcha if needed)
    String pageText =
    driver.findElement(By.xpath("//section[@class='ytabout__content']")).getText();
    System.out.println("About Page Content: " + pageText);

    soft.assertAll();
    }

    @Test
    public void testCase02() {

    SoftAssert soft = new SoftAssert();

    driver.get("https://www.youtube.com/");

    WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

    // Navigate to Movies tab
    By filmsTab = By.xpath("//yt-formatted-string[text()='Movies']");
    wait.until(ExpectedConditions.elementToBeClickable(filmsTab)).click();

    // Wait for movies to load
    wait.until(ExpectedConditions.visibilityOfElementLocated(
    By.xpath("(//ytd-grid-movie-renderer)[1]")));

    // Get movie rating
    List<WebElement> ratings = driver.findElements(
    By.xpath("//div[@class='yt-badge-shape__text']"));

    boolean isARated = false;

    for (WebElement r : ratings) {
    if (r.getText().contains("A")) {
    isARated = true;
    break;
    }
    }

    soft.assertTrue(isARated, "Movie not marked 'A' for Mature");
    // Get movie category
    String category = driver.findElement(
    By.xpath("(//span[contains(@class,'grid-movie-renderer-metadata')])[1]")).getText();

    boolean categoryExists = category.contains("Comedy") ||
    category.contains("Animation") ||
    category.contains("Drama");

    soft.assertTrue(categoryExists, "Movie category not correct");

    soft.assertAll();
    }

    @Test
    public void testCase03() throws InterruptedException {
    SoftAssert soft = new SoftAssert();
    driver.get("https://www.youtube.com/");
    Thread.sleep(2000);

    // Navigate to Music tab
    By musicTab = By.xpath("(//yt-formatted-string[text()='Music'])[1]");
    driver.findElement(musicTab).click();
    Thread.sleep(4000);

    // // Scroll last playlist
    // By playlistContainer = By.cssSelector("ytd-playlist-renderer");
    // ((org.openqa.selenium.JavascriptExecutor) driver)
    // .executeScript("arguments[0].scrollLeft = arguments[0].scrollWidth",
    // driver.findElement(playlistContainer));

    String playlistName =
    driver.findElement(By.xpath("(//h3[@class='yt-lockup-metadata-view-model__heading-reset'])[4]")).getText();
    System.out.println("Rightmost Playlist: " + playlistName);

    int trackCount =
    Integer.parseInt(driver.findElement(By.xpath("(//div[@class='yt-badge-shape__text'and contains(text(),'songs')])[4]"))
    .getText().replaceAll("[^0-9]", ""));
    soft.assertTrue(trackCount <= 50, "Track count > 50");

    soft.assertAll();
    }

    @Test
    public void testCase04() throws InterruptedException {

        driver.get("https://www.youtube.com/");
        Thread.sleep(2000);
        driver.findElement(
                By.xpath("(//yt-formatted-string[normalize-space()='Show more'])[1]")).click();

        // Click News tab
        driver.findElement(By.xpath("(//yt-formatted-string[text()='News'])[1]")).click();

        Thread.sleep(2000);

        // Get first 3 news posts
        List<WebElement> posts = driver.findElements(
                By.xpath("//*[@id='title' and contains(text(),'Latest news posts')]"));

        int totalLikes = 0;
        for (int i = 0; i < Math.min(3, posts.size()); i++) {
            WebElement post = posts.get(i);

            // Title
            String title = post.findElement(By.xpath("//*[@id=\"author-text\"]/span")).getText();

            // Body / description
            String body = post.findElement(
                    By.xpath("//*[@id=\"home-content-text\"]/span[1]"))
                    .getText();

            // Likes
            int likes = 0;
            try {
                String likeText = post.findElement(
                        By.xpath(".//span[contains(@aria-label,'like')]"))
                        .getAttribute("aria-label");

                likes = Integer.parseInt(likeText.replaceAll("[^0-9]", ""));
            } catch (Exception e) {
                likes = 0;
            }

            totalLikes += likes;

            System.out.println("Post " + (i + 1));
            System.out.println("Title: " + title);
            System.out.println("Body: " + body);
            System.out.println("Likes: " + likes);
            System.out.println("------------------");
        }

        System.out.println("Total Likes: " + totalLikes);

        driver.quit();
    }
    
}