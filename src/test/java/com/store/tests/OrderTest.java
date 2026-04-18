package com.store.tests;

import com.store.utils.BaseTest;
import io.qameta.allure.*;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.lang.reflect.Method;
import java.util.Set;

public class OrderTest extends BaseTest {

    private static final String VALID_EMAIL = "admin@juice-sh.op";
    private static final String VALID_PASSWORD = "admin123";

    /**
     * Tests que REQUIEREN un carrito con al menos un producto antes de ejecutarse.
     * Para estos, el @BeforeMethod 'seedCartIfNeeded' deja el carrito poblado
     * (login + agregar producto + abrir carrito) antes de devolver el control al test.
     *
     * Tests fuera de este set (TC_Order_01 y TC_Order_04) hacen su propio setup
     * interno y NO reciben seed automatico.
     */
    private static final Set<String> TESTS_THAT_NEED_CART_WITH_ITEM = Set.of(
            "TC_Order_02_VerifyRemoveProductFromCart",
            "TC_Order_03_VerifyModifyProductQuantityInCart"
    );

    /**
     * Opcion A: precondicion via @BeforeMethod.
     * Se ejecuta DESPUES del setup() de BaseTest (que abre Chrome y navega a la URL).
     * Solo siembra el carrito si el test actual lo necesita.
     */
    @BeforeMethod(alwaysRun = true)
    public void seedCartIfNeeded(Method method) {
        if (!TESTS_THAT_NEED_CART_WITH_ITEM.contains(method.getName())) {
            return; // el resto de tests no necesitan precondicion
        }

        System.out.println("[Seed] Preparando carrito para: " + method.getName());

        // 1) Login con usuario fijo
        doLogin();

        // 2) Agregar un producto al carrito desde la pagina de productos
        productPage.navigateToProducts();
        try { Thread.sleep(1500); } catch (InterruptedException ignored) {}
        productPage.addFirstProductToBasket();
        try { Thread.sleep(1500); } catch (InterruptedException ignored) {}

        // 3) Abrir el carrito y esperar explicitamente a que tenga >= 1 item
        cartPage.navigateToCart();
        int items = cartPage.waitForAtLeastOneItem();
        System.out.println("[Seed] Carrito listo con " + items + " item(s).");
    }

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
        // Precondicion ya garantizada por @BeforeMethod seedCartIfNeeded:
        //   - usuario logueado
        //   - producto agregado al carrito
        //   - navegado a la vista /basket con >= 1 item

        int initialCount = cartPage.getCartItemCount();
        Assert.assertTrue(initialCount > 0, "Cart should have items before removal");

        cartPage.removeFirstItemAndWait(initialCount);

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
        // Precondicion ya garantizada por @BeforeMethod seedCartIfNeeded.

        Assert.assertTrue(cartPage.getCartItemCount() > 0, "Cart should have items");

        int initial = Integer.parseInt(cartPage.getFirstItemQuantity());

        cartPage.increaseFirstItemQuantityAndWait(initial);

        int updated = Integer.parseInt(cartPage.getFirstItemQuantity());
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
