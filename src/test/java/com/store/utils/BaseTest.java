package com.store.utils;

import com.store.pages.*;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;

import java.net.MalformedURLException;
import java.time.Duration;

public class BaseTest {

    public WebDriver driver;
    protected int TIME_OUT = 10;
    protected String URL = "https://demo.owasp-juice.shop";

    protected HomePage homePage;
    protected RegisterPage registerPage;
    protected LoginPage loginPage;
    protected ProductPage productPage;
    protected CartPage cartPage;
    protected CheckoutPage checkoutPage;
    protected ForgotPasswordPage forgotPasswordPage;
    protected DBValidation dbValidation;

    @Parameters({"browser", "execution"})
    @BeforeMethod(alwaysRun = true)
    public void setup(@Optional("chrome") String browser, @Optional("local") String execution) throws MalformedURLException {

        if (execution.equalsIgnoreCase("remote")) {
            java.net.URL gridUrl = new java.net.URL("http://localhost:4444/wd/hub");
            switch (browser.toLowerCase()) {
                case "chrome":
                    driver = new RemoteWebDriver(gridUrl, getChromeOptions());
                    break;
                case "edge":
                    driver = new RemoteWebDriver(gridUrl, new EdgeOptions());
                    break;
                case "firefox":
                    driver = new RemoteWebDriver(gridUrl, new FirefoxOptions());
                    break;
                default:
                    throw new RuntimeException("Browser not supported: " + browser);
            }
        } else {
            switch (browser.toLowerCase()) {
                case "chrome":
                    driver = new ChromeDriver(getChromeOptions());
                    break;
                case "edge":
                    driver = new EdgeDriver(new EdgeOptions());
                    break;
                case "firefox":
                    driver = new FirefoxDriver(new FirefoxOptions());
                    break;
                default:
                    throw new RuntimeException("Browser not supported: " + browser);
            }
        }

        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(TIME_OUT));
        driver.get(URL);

        // Cerrar popups de bienvenida y cookies de Juice Shop
        dismissJuiceShopPopups();

        homePage = new HomePage(driver);
        registerPage = new RegisterPage(driver);
        loginPage = new LoginPage(driver);
        productPage = new ProductPage(driver);
        cartPage = new CartPage(driver);
        checkoutPage = new CheckoutPage(driver);
        forgotPasswordPage = new ForgotPasswordPage(driver);
        dbValidation = new DBValidation();
    }

    private ChromeOptions getChromeOptions() {
        ChromeOptions options = new ChromeOptions();
        options.setExperimentalOption("excludeSwitches", new String[]{"enable-automation"});
        options.setExperimentalOption("useAutomationExtension", false);
        options.addArguments("--disable-blink-features=AutomationControlled");
        options.addArguments("--disable-extensions");
        options.addArguments("--disable-infobars");
        options.addArguments("--disable-popup-blocking");
        options.addArguments("--remote-allow-origins=*");

        // Deshabilitar popup de "Guardar contraseña"
        java.util.Map<String, Object> prefs = new java.util.HashMap<>();
        prefs.put("credentials_enable_service", false);
        prefs.put("profile.password_manager_enabled", false);
        options.setExperimentalOption("prefs", prefs);

        java.util.logging.Logger.getLogger("org.openqa.selenium.devtools")
                .setLevel(java.util.logging.Level.OFF);

        return options;
    }

    /**
     * Juice Shop muestra 2 popups al entrar por primera vez:
     * 1. Welcome Banner ("Welcome to OWASP Juice Shop!")
     * 2. Cookie consent banner
     * Este metodo los cierra automaticamente.
     */
    private void dismissJuiceShopPopups() {
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

            // 1. Cerrar Welcome Banner
            try {
                WebElement dismissBtn = wait.until(
                    ExpectedConditions.elementToBeClickable(
                        By.cssSelector("button[aria-label='Close Welcome Banner']")
                    )
                );
                dismissBtn.click();
                System.out.println("[Juice Shop] Welcome banner cerrado.");
            } catch (Exception e) {
                System.out.println("[Juice Shop] Welcome banner no encontrado, continuando...");
            }

            // 2. Cerrar Cookie consent
            try {
                WebElement cookieBtn = wait.until(
                    ExpectedConditions.elementToBeClickable(
                        By.cssSelector("a.cc-dismiss")
                    )
                );
                cookieBtn.click();
                System.out.println("[Juice Shop] Cookie consent cerrado.");
            } catch (Exception e) {
                System.out.println("[Juice Shop] Cookie consent no encontrado, continuando...");
            }

        } catch (Exception e) {
            System.out.println("[Juice Shop] Error al cerrar popups: " + e.getMessage());
        }
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        if (driver != null) {
            driver.manage().deleteAllCookies();
            driver.quit();
        }
    }
}
