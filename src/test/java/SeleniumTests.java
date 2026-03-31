import io.github.bonigarcia.wdm.WebDriverManager;
import org.junit.jupiter.api.*;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

public class SeleniumTests {

    private WebDriver driver;
    private WebDriverWait wait;

    @BeforeEach
    public void setUp() {
        WebDriverManager.chromedriver().setup();
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    @AfterEach
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Test
    public void testLoginPositive() {
        driver.get("https://www.saucedemo.com/");
        driver.findElement(By.id("user-name")).sendKeys("standard_user");
        driver.findElement(By.id("password")).sendKeys("secret_sauce");
        driver.findElement(By.id("login-button")).click();

        assertTrue(driver.getCurrentUrl().contains("inventory.html"));
        assertTrue(driver.findElement(By.className("title")).getText().contains("Products"));
        System.out.println("Тест №1 прошел успешно. Вход выполнен.");
    }

    @Test
    public void testLoginNegative() {
        driver.get("https://www.saucedemo.com/");
        driver.findElement(By.id("user-name")).sendKeys("laskez_user");
        driver.findElement(By.id("password")).sendKeys("laskez");
        driver.findElement(By.id("login-button")).click();

        String errorText = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("[data-test='error']"))).getText();
        assertTrue(errorText.contains("Username and password do not match"));
        System.out.println("Тест №2 прошел успешно. Ошибка при неверных данных.");
    }

    @Test
    public void testLoginEmptyFields() {
        driver.get("https://www.saucedemo.com/");
        driver.findElement(By.id("login-button")).click();

        String errorText = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("[data-test='error']"))).getText();
        assertTrue(errorText.contains("Username is required"));
        System.out.println("Тест №3 прошел успешно. Ошибка при пустых полях.");
    }

    @Test
    public void testAddToCart() {
        driver.get("https://www.saucedemo.com/");
        driver.findElement(By.id("user-name")).sendKeys("standard_user");
        driver.findElement(By.id("password")).sendKeys("secret_sauce");
        driver.findElement(By.id("login-button")).click();

        driver.findElement(By.xpath("//button[contains(@id,'add-to-cart')]")).click();
        driver.findElement(By.className("shopping_cart_link")).click();

        assertTrue(driver.findElement(By.className("cart_item")).isDisplayed());
        System.out.println("Тест №4 прошел успешно. Товар был добавлен в корзину.");
    }

    @Test
    public void testCheckout() {
        driver.get("https://www.saucedemo.com/");
        driver.findElement(By.id("user-name")).sendKeys("standard_user");
        driver.findElement(By.id("password")).sendKeys("secret_sauce");
        driver.findElement(By.id("login-button")).click();

        driver.findElement(By.xpath("//button[contains(@id,'add-to-cart')]")).click();
        driver.findElement(By.className("shopping_cart_link")).click();
        driver.findElement(By.id("checkout")).click();
        driver.findElement(By.id("first-name")).sendKeys("Arseniy");
        driver.findElement(By.id("last-name")).sendKeys("Laskez");
        driver.findElement(By.id("postal-code")).sendKeys("100200");
        driver.findElement(By.id("continue")).click();
        driver.findElement(By.id("finish")).click();

        String completeText = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.className("complete-header"))).getText();
        assertTrue(completeText.contains("Thank you for your order"));
        System.out.println("Тест №5 прошел успешно. Заказ оформлен.");
    }

    @Test
    public void testCookies() {
        driver.get("https://www.saucedemo.com/");

        System.out.println("Куки до логина");
        driver.manage().getCookies().forEach(cookie ->
                System.out.println("Cookie: " + cookie.getName() + " = " + cookie.getValue())
        );

        driver.manage().addCookie(new org.openqa.selenium.Cookie("userName", "Arseniy"));
        System.out.println("Добавлен куки. userName - Arseniy");

        driver.findElement(By.id("user-name")).sendKeys("standard_user");
        driver.findElement(By.id("password")).sendKeys("secret_sauce");
        driver.findElement(By.id("login-button")).click();

        System.out.println("\nКуки после входа");
        driver.manage().getCookies().forEach(cookie ->
                System.out.println("Cookie: " + cookie.getName() + " = " + cookie.getValue())
        );

        String myCookieValue = driver.manage().getCookieNamed("userName").getValue();
        assertEquals("Arseniy", myCookieValue);
        System.out.println("Куки найден. userName - " + myCookieValue);

        driver.manage().deleteCookieNamed("userName");
        System.out.println("Куки userName удален");

        assertNull(driver.manage().getCookieNamed("userName"));
        System.out.println("Подтверждаю, что куки userName был удален");

        driver.manage().deleteAllCookies();
        System.out.println("Все куки были удалены");

        assertTrue(driver.manage().getCookies().isEmpty());
        System.out.println("Подтверждаю, что куки больше не существует");

        System.out.println("\n Тест на управление КУКИ был пройден!");
    }

    @Test
    public void testIframe() {
        driver.get("https://www.w3schools.com/html/html_iframe.asp");

        driver.switchTo().frame(0);

        String bodyText = driver.findElement(By.tagName("body")).getText();
        assertFalse(bodyText.isEmpty());
        System.out.println("Тест iframe. Внутри есть текст");

        driver.switchTo().defaultContent();
        System.out.println("Тест iframe. Вернулись обратно на страницу");

        System.out.println("Тест iframe пройден.");
    }

    @Test
    public void testWindow() {
        driver.get("https://demoqa.com/browser-windows");

        String mainWindow = driver.getWindowHandle();

        driver.findElement(By.id("windowButton")).click();

        wait.until(ExpectedConditions.numberOfWindowsToBe(2));

        for (String window : driver.getWindowHandles()) {
            if (!window.equals(mainWindow)) {
                driver.switchTo().window(window);
                break;
            }
        }

        String text = driver.findElement(By.tagName("body")).getText();
        assertTrue(text.contains("This is a sample page"));
        System.out.println("Тест window. Текст найден");

        driver.close();
        driver.switchTo().window(mainWindow);
        System.out.println("Тест Window. Вернулись обратно");

        System.out.println("Тест window пройден.");
    }
}