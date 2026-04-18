package com.store.pages;

import com.store.utils.BaseTest;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class BasePage extends BaseTest {

    protected WebDriver driver;
    protected WebDriverWait wait;

    public BasePage(WebDriver driver) {
        this.driver = driver;
        wait = new WebDriverWait(driver, Duration.ofSeconds(TIME_OUT));
    }

    public WebElement find(By element) {
        return driver.findElement(element);
    }

    public void click(By element) {
        wait.until(ExpectedConditions.elementToBeClickable(element));
        find(element).click();
    }

    public void clickJS(By element) {
        WebElement el = wait.until(ExpectedConditions.presenceOfElementLocated(element));
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", el);
    }

    public void submit(By element) {
        find(element).submit();
    }

    public void type(By element, String text) {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(element));
        el.clear();
        el.sendKeys(text);
    }

    public String text(By element) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(element));
        return find(element).getText();
    }

    public boolean isDisplayedElement(By locator) {
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isElementPresent(By locator) {
        try {
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(2));
            boolean present = !driver.findElements(locator).isEmpty();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(TIME_OUT));
            return present;
        } catch (Exception e) {
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(TIME_OUT));
            return false;
        }
    }

    public String getAttribute(By element, String attribute) {
        return find(element).getAttribute(attribute);
    }

    public void navigateTo(String path) {
        driver.get("https://demo.owasp-juice.shop/#" + path);
    }
}
