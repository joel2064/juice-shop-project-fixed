package com.store.tests;

import com.store.utils.BaseTest;
import io.qameta.allure.*;
import org.testng.Assert;
import org.testng.annotations.Test;

public class OrderTest2 extends BaseTest {

    private static final String VALID_EMAIL = "admin@juice-sh.op";
    private static final String VALID_PASSWORD = "admin123";

    private void doLogin() {
        homePage.clickLogin();
        loginPage.fillOutForm(VALID_EMAIL, VALID_PASSWORD);
        loginPage.clickLogin();
        try { Thread.sleep(2000); } catch (Exception ignored) {}
        String currentUrl = driver.getCurrentUrl();
        Assert.assertTrue(currentUrl.contains("search") || homePage.isUserLoggedIn(),
                "User must be logged in. Current URL: " + currentUrl);
    }

    private void addProductToCart(int index) {
        productPage.navigateToProducts();
        try { Thread.sleep(1500); } catch (Exception ignored) {}
        productPage.addToBasketByIndex(index);
        try { Thread.sleep(1500); } catch (Exception ignored) {}
    }

    @Test(groups = {"functional"})
    @Severity(SeverityLevel.CRITICAL)
    @Description("TC-Order-01: Verificar que el usuario logueado pueda agregar productos al carrito")
    @Epic("Ecommerce App")
    @Feature("Orders")
    @Story("Anadir productos al carrito de compras")
    public void TC_Order_01_VerifyAddProductToCart() {
        doLogin();

        productPage.navigateToProducts();
        try { Thread.sleep(2000); } catch (Exception ignored) {}
        productPage.addFirstProductToBasket();
        try { Thread.sleep(2000); } catch (Exception ignored) {}

        // Ir al carrito y verificar que tiene items
        homePage.clickShoppingCart();
        try { Thread.sleep(2000); } catch (Exception ignored) {}
        Assert.assertTrue(cartPage.getCartItemCount() > 0,
                "Cart should have at least 1 item after adding a product");
    }

    @Test(groups = {"functional"})
    @Severity(SeverityLevel.BLOCKER)
    @Description("TC-Order-02: Verificar que el usuario logueado pueda eliminar productos del carrito")
    @Epic("Ecommerce App")
    @Feature("Orders")
    @Story("Eliminar productos del carrito de compras")
    public void TC_Order_02_VerifyRemoveProductFromCart() {
        doLogin();
        addProductToCart(0);

        // Navegar directamente al basket por URL (mas rapido y confiable)
        cartPage.navigateToCart();
        int initialCount = cartPage.getCartItemCount();
        Assert.assertTrue(initialCount > 0, "Cart should have items before removal");

        //cartPage.removeFirstItem();
        // Refrescar el basket
        cartPage.navigateToCart();

        int finalCount = cartPage.getCartItemCount();
        Assert.assertTrue(finalCount < initialCount,
                "Cart count should decrease. Before: " + initialCount + " After: " + finalCount);
    }

    @Test(groups = {"functional", "regression"})
    @Severity(SeverityLevel.NORMAL)
    @Description("TC-Order-03: Verificar que el usuario pueda modificar la cantidad de productos en el carrito")
    @Epic("Ecommerce App")
    @Feature("Orders")
    @Story("Modificar cantidad de productos en el carrito de compras")
    public void TC_Order_03_VerifyModifyProductQuantityInCart() {
        doLogin();
        addProductToCart(0);

        // Navegar directamente al basket
        cartPage.navigateToCart();
        Assert.assertTrue(cartPage.getCartItemCount() > 0, "Cart should have items");

        String initialQty = cartPage.getFirstItemQuantity();
        //cartPage.increaseFirstItemQuantity();

        // Refrescar basket
        cartPage.navigateToCart();
        String updatedQty = cartPage.getFirstItemQuantity();
        int initial = Integer.parseInt(initialQty);
        int updated = Integer.parseInt(updatedQty);
        Assert.assertTrue(updated > initial,
                "Quantity should increase. Initial: " + initial + " Updated: " + updated);
    }

    @Test(groups = {"integration"})
    @Severity(SeverityLevel.CRITICAL)
    @Description("TC-Order-04: Verificar creacion de orden exitosa con checkout completo")
    @Epic("Ecommerce App")
    @Feature("Orders")
    @Story("Creacion de orden exitosa con multiples productos")
    public void TC_Order_04_VerifySuccessfulOrderCreation() {
        doLogin();

        productPage.navigateToProducts();
        try { Thread.sleep(2000); } catch (Exception ignored) {}

        productPage.addFirstProductToBasket();
        try { Thread.sleep(1500); } catch (Exception ignored) {}
        productPage.addSecondProductToBasket();
        try { Thread.sleep(1500); } catch (Exception ignored) {}
        productPage.addThirdProductToBasket();
        try { Thread.sleep(1500); } catch (Exception ignored) {}

        homePage.clickShoppingCart();
        try { Thread.sleep(2000); } catch (Exception ignored) {}
        Assert.assertTrue(cartPage.getCartItemCount() >= 3, "Cart should have at least 3 products");

        cartPage.clickCheckout();
        try { Thread.sleep(2000); } catch (Exception ignored) {}

        checkoutPage.completeFullCheckout();

        Assert.assertTrue(checkoutPage.isOrderCompleted(),
                "Order should be completed successfully");
    }
}
