package com.store.tests;

import com.store.pages.RegisterPage;
import com.store.utils.BaseTest;
import io.qameta.allure.*;
import org.testng.Assert;
import org.testng.annotations.Test;

public class RegisterTest extends BaseTest {

    @Test(groups = {"functional"})
    @Severity(SeverityLevel.CRITICAL)
    @Description("TC-Register-01: Verificar que el usuario puede registrarse exitosamente con datos validos")
    @Epic("Ecommerce App")
    @Feature("Register")
    @Story("Registro exitoso con datos validos y completos")
    public void TC_Register_01_VerifySuccessfulRegistration() {
        homePage.clickRegister();
        registerPage.fillOutFormWithFakeData();
        registerPage.clickRegister();
        // Juice Shop redirige a /login despues del registro exitoso
        try { Thread.sleep(3000); } catch (Exception ignored) {}
        String currentUrl = driver.getCurrentUrl();
        Assert.assertTrue(currentUrl.contains("login"),
                "After successful registration, should redirect to login page. URL: " + currentUrl);
    }

    @Test(groups = {"functional", "regression"})
    @Severity(SeverityLevel.NORMAL)
    @Description("TC-Register-02: Verificar que el sistema valida campos obligatorios faltantes")
    @Epic("Ecommerce App")
    @Feature("Register")
    @Story("Registro con campos obligatorios faltantes muestra errores de validacion")
    public void TC_Register_02_VerifyRegistrationWithMissingRequiredFields() {
        homePage.clickRegister();
        registerPage.fillOutFormWithMissingRequiredFields();
        Assert.assertFalse(registerPage.isRegisterButtonEnabled(),
                "Register button should be disabled when required fields are missing");
    }

    @Test(groups = {"functional", "regression"})
    @Severity(SeverityLevel.NORMAL)
    @Description("TC-Register-03: Verificar validacion de formato de correo electronico")
    @Epic("Ecommerce App")
    @Feature("Register")
    @Story("Registro con formato de correo electronico invalido muestra error de validacion")
    public void TC_Register_03_VerifyInvalidEmailFormat() {
        homePage.clickRegister();
        registerPage.fillOutFormWithInvalidEmail();
        Assert.assertTrue(registerPage.isAnyErrorDisplayed(),
                "Email validation error should be displayed for invalid format");
    }

    @Test(groups = {"regression"})
    @Severity(SeverityLevel.NORMAL)
    @Description("TC-Register-04: Verificar que el sistema rechaza contrasenas debiles")
    @Epic("Ecommerce App")
    @Feature("Register")
    @Story("Registro con contrasena debil muestra error de validacion")
    public void TC_Register_04_VerifyWeakPasswordRejected() {
        homePage.clickRegister();
        registerPage.fillOutFormWithWeakPassword();
        Assert.assertTrue(registerPage.isPasswordErrorDisplayed(),
                "Password strength error should be displayed for weak password");
    }

    @Test(groups = {"regression", "integration"})
    @Severity(SeverityLevel.NORMAL)
    @Description("TC-Register-05: Verificar que contrasenas deben coincidir")
    @Epic("Ecommerce App")
    @Feature("Register")
    @Story("Registro con contrasenas que no coinciden muestra error de validacion")
    public void TC_Register_05_VerifyPasswordConfirmationMismatch() {
        homePage.clickRegister();
        registerPage.fillOutFormMisMatchPassword();
        Assert.assertTrue(registerPage.isRepeatPasswordErrorDisplayed(),
                "Password mismatch error should be displayed");
    }

    @Test(groups = {"integration"})
    @Severity(SeverityLevel.CRITICAL)
    @Description("TC-Register-06: Verificar que no se permite registro con email duplicado")
    @Epic("Ecommerce App")
    @Feature("Register")
    @Story("Registro con correo electronico duplicado muestra error de validacion")
    public void TC_Register_06_VerifyDuplicateEmailRejected() {
        homePage.clickRegister();
        registerPage.fillOutFormWithDuplicateEmail("admin@juice-sh.op");
        registerPage.clickRegister();
        try { Thread.sleep(2000); } catch (Exception ignored) {}
        // Debe permanecer en la pagina de registro (no redirigir a login)
        String currentUrl = driver.getCurrentUrl();
        Assert.assertTrue(currentUrl.contains("register"),
                "Should stay on register page for duplicate email. URL: " + currentUrl);
    }
}
