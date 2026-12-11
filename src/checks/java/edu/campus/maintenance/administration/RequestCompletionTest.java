package edu.campus.maintenance.administration;

import edu.campus.maintenance.accounts.*;
import edu.campus.maintenance.catalog.*;
import java.time.Duration;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;
import static org.junit.jupiter.api.Assertions.assertTrue;

@EnabledIfSystemProperty(named = "browserTest", matches = "true")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
    properties = "spring.datasource.url=jdbc:h2:mem:campus_browser;MODE=MySQL;DB_CLOSE_DELAY=-1")
@ActiveProfiles("checks")
class RequestCompletionTest {
    @LocalServerPort int port;
    @Autowired UserStore users;
    @Autowired CategoryStore categories;
    @Autowired PasswordEncoder encoder;
    @Test void studentSubmitsAndAdministratorCompletesRequest() {
        users.save(new CampusUser("Browser Administrator", "browseradmin@example.com", encoder.encode("BrowserPass123!"), AccountRole.ADMIN));
        categories.save(new Category("Browser Electrical", "Test"));
        ChromeOptions options = new ChromeOptions();
        if (Boolean.getBoolean("browserHeadless")) options.addArguments("--headless=new");
        options.addArguments("--window-size=1280,900");
        WebDriver driver = new ChromeDriver(options);
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(12));
        String base = "http://localhost:" + port;
        try {
            driver.get(base + "/register");
            driver.findElement(By.id("fullName")).sendKeys("Browser Student");
            driver.findElement(By.id("email")).sendKeys("browserstudent@example.com");
            driver.findElement(By.id("password")).sendKeys("BrowserPass123!");
            press(driver, By.cssSelector("form button[type=submit]"));
            wait.until(ExpectedConditions.urlContains("/login"));
            login(driver, "browserstudent@example.com");
            wait.until(ExpectedConditions.urlContains("/student/requests"));
            press(driver, By.linkText("+ New request"));
            driver.findElement(By.id("title")).sendKeys("Browser test light");
            new Select(driver.findElement(By.id("categoryId"))).selectByVisibleText("Browser Electrical");
            driver.findElement(By.id("location")).sendKeys("Room 9");
            driver.findElement(By.id("description")).sendKeys("Light does not turn on");
            press(driver, By.cssSelector("form button[type=submit]"));
            wait.until(ExpectedConditions.textToBePresentInElementLocated(By.tagName("body"), "Maintenance request submitted."));
            assertTrue(driver.getPageSource().contains("Browser test light"));
            logout(driver);
            wait.until(ExpectedConditions.urlContains("/login"));
            login(driver, "browseradmin@example.com");
            wait.until(ExpectedConditions.urlContains("/admin/requests"));
            update(driver, "IN_PROGRESS", "Work started");
            wait.until(ExpectedConditions.textToBePresentInElementLocated(By.tagName("body"), "Maintenance request updated."));
            update(driver, "COMPLETED", "Light repaired");
            wait.until(ExpectedConditions.textToBePresentInElementLocated(By.tagName("body"), "Maintenance request updated."));
            logout(driver);
            wait.until(ExpectedConditions.urlContains("/login"));
            login(driver, "browserstudent@example.com");
            wait.until(ExpectedConditions.urlContains("/student/requests"));
            openDetails(driver);
            assertTrue(driver.findElement(By.cssSelector("tbody tr .status")).getText().equals("Completed"));
            assertTrue(driver.findElement(By.tagName("body")).getText().contains("Light repaired"));
        } finally { driver.quit(); }
    }
    private void login(WebDriver driver, String email) {
        driver.findElement(By.id("email")).sendKeys(email);
        driver.findElement(By.id("password")).sendKeys("BrowserPass123!");
        press(driver, By.cssSelector("form button[type=submit]"));
    }
    private void logout(WebDriver driver) {
        press(driver, By.cssSelector("form[action$='/logout'] button"));
    }
    private void update(WebDriver driver, String status, String note) {
        openDetails(driver);
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(12));
        new Select(wait.until(ExpectedConditions.visibilityOfElementLocated(
            By.cssSelector("details[open] select[name=status]")))).selectByValue(status);
        WebElement field = driver.findElement(By.cssSelector("details textarea[name=note]"));
        field.clear(); field.sendKeys(note);
        WebElement save = press(driver, By.cssSelector("details[open] form button[type=submit]"));
        wait.until(ExpectedConditions.stalenessOf(save));
        wait.until(ExpectedConditions.textToBePresentInElementLocated(
            By.cssSelector("tbody tr .status"),
            status.equals("IN_PROGRESS") ? "In Progress" : "Completed"));
    }

    private WebElement press(WebDriver driver, By locator) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(12));
        WebElement element = wait.until(ExpectedConditions.elementToBeClickable(locator));
        ((JavascriptExecutor) driver).executeScript(
            "arguments[0].scrollIntoView({block: 'center', inline: 'center'});", element);
        element.sendKeys(Keys.ENTER);
        return element;
    }

    private void openDetails(WebDriver driver) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(12));
        WebElement summary = wait.until(ExpectedConditions.visibilityOfElementLocated(
            By.cssSelector("tbody tr details > summary")));
        WebElement details = summary.findElement(By.xpath(".."));
        if (details.getDomAttribute("open") == null) {
            ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block: 'center', inline: 'center'});", summary);
            summary.sendKeys(Keys.ENTER);
        }
        wait.until(d -> details.getDomAttribute("open") != null);
    }
}
