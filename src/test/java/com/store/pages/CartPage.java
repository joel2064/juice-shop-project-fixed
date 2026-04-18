package com.store.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class CartPage extends BasePage {

    WebDriver driver;
    WebDriverWait wait;

    // Timeout ampliado de 5s a 15s: las acciones del carrito en Juice Shop
    // disparan llamadas REST + re-render de Angular que pueden tardar mas de 5s.
    private static final int CART_TIMEOUT_SECONDS = 15;

    By cartRows = By.cssSelector("mat-row");
    By checkoutButton = By.id("checkoutButton");

    public CartPage(WebDriver driver) {
        super(driver);
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(CART_TIMEOUT_SECONDS));
    }

    @Step("Navigate to basket")
    public void navigateToCart() {
        navigateTo("/basket");
        // Si el carrito esta vacio no habra filas: aqui solo esperamos a que la
        // ruta haya cargado. La verificacion de contenido la hace getCartItemCount.
        try {
            wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(cartRows));
        } catch (Exception ignored) {
            // Carrito vacio: no hay filas. No es un error en este punto.
        }
    }

    @Step("Get number of items in cart")
    public int getCartItemCount() {
        return driver.findElements(cartRows).size();
    }

    /**
     * Espera hasta que el carrito tenga al menos un item visible.
     * Util como precondicion antes de remover/modificar productos.
     */
    @Step("Wait for at least one item in cart")
    public int waitForAtLeastOneItem() {
        return wait.until(d -> {
            int size = d.findElements(cartRows).size();
            return size > 0 ? size : null;
        });
    }

    @Step("Remove first item from cart and wait for update")
    public void removeFirstItemAndWait(int previousCount) {
        // Precondicion: no tiene sentido "remover el primero" si no hay items.
        if (previousCount <= 0) {
            throw new IllegalStateException(
                "Precondicion no cumplida: el carrito esta vacio. " +
                "No hay item para remover. Asegurate de agregar un producto antes."
            );
        }

        // Scope del JS acotado al PRIMER mat-row para evitar clickar un boton
        // 'delete' de otra parte de la pagina (ej. menu de administracion).
        Boolean clicked = (Boolean) ((JavascriptExecutor) driver).executeScript(
                "let row = document.querySelector('mat-row');" +
                        "if(!row) return false;" +
                        "let btns = row.querySelectorAll('button');" +
                        "for(let b of btns) {" +
                        "  let icon = b.querySelector('mat-icon, .mat-icon');" +
                        "  if(icon && icon.textContent.trim() === 'delete') {" +
                        "    b.click(); return true;" +
                        "  }" +
                        "}" +
                        "return false;"
        );

        if (clicked == null || !clicked) {
            throw new IllegalStateException(
                "No se encontro el boton 'delete' dentro del primer mat-row del carrito."
            );
        }

        wait.until(d -> getCartItemCount() < previousCount);
    }

    @Step("Increase quantity of first item and wait for update")
    public void increaseFirstItemQuantityAndWait(int previousQty) {
        // Precondicion: debe existir al menos un item para aumentar su cantidad.
        if (getCartItemCount() <= 0) {
            throw new IllegalStateException(
                "Precondicion no cumplida: el carrito esta vacio. " +
                "No hay item al cual aumentar la cantidad."
            );
        }

        // Scope acotado al primer mat-row (el boton '+' esta dentro de esa fila).
        Boolean clicked = (Boolean) ((JavascriptExecutor) driver).executeScript(
                "let row = document.querySelector('mat-row');" +
                        "if(!row) return false;" +
                        "let btns = row.querySelectorAll('button');" +
                        "for(let b of btns) {" +
                        "  let icon = b.querySelector('mat-icon, .mat-icon');" +
                        "  if(icon) {" +
                        "    let txt = icon.textContent.trim();" +
                        "    if(txt === 'add' || txt === 'add_circle' || txt === 'exposure_plus_1') {" +
                        "      b.click(); return true;" +
                        "    }" +
                        "  }" +
                        "}" +
                        "return false;"
        );

        if (clicked == null || !clicked) {
            throw new IllegalStateException(
                "No se encontro el boton '+' dentro del primer mat-row del carrito."
            );
        }

        wait.until(d -> Integer.parseInt(getFirstItemQuantity()) > previousQty);
    }

    @Step("Get quantity of first item")
    public String getFirstItemQuantity() {
        try {
            Object result = ((JavascriptExecutor) driver).executeScript(
                    "let rows = document.querySelectorAll('mat-row');" +
                            "if(rows.length > 0) {" +
                            "  let spans = rows[0].querySelectorAll('span');" +
                            "  for(let s of spans) {" +
                            "    let val = s.textContent.trim();" +
                            "    if(/^\\d+$/.test(val) && parseInt(val) < 100) return val;" +
                            "  }" +
                            "}" +
                            "return '1';"
            );
            return result != null ? result.toString() : "1";
        } catch (Exception e) {
            return "1";
        }
    }

    @Step("Click checkout button")
    public void clickCheckout() {
        click(checkoutButton);
    }
}
