# OWASP Juice Shop - Selenium Test Automation

Proyecto de automatización de pruebas para la plataforma de comercio electrónico **OWASP Juice Shop** ([https://demo.owasp-juice.shop](https://demo.owasp-juice.shop)) utilizando **Selenium WebDriver** con **Java**, aplicando el patrón de diseño **Page Object Model (POM)**.

> **Nota:** Este proyecto también funciona con `https://juice-shop.herokuapp.com`. Cambiar la URL en `BaseTest.java` si se prefiere usar esa instancia.

---

## Descripción del Proyecto

Este proyecto automatiza **15 casos de prueba** agrupados en tres módulos funcionales:

| Módulo       | Casos | Cobertura |
|--------------|:-----:|-----------|
| **Register** | 6     | Registro exitoso, campos faltantes, email inválido, contraseña débil, mismatch, email duplicado |
| **Login**    | 5     | Login exitoso, credenciales incorrectas, campos vacíos, email no registrado, recuperación de contraseña |
| **Orders**   | 4     | Agregar al carrito, eliminar del carrito, modificar cantidad, checkout completo |

---

## Tecnologías y Dependencias

| Tecnología             | Versión  | Propósito                                |
|------------------------|----------|------------------------------------------|
| **Java (JDK)**         | 21       | Lenguaje de programación                 |
| **Maven**              | 3.9+     | Gestión de dependencias y build          |
| **Selenium WebDriver** | 4.41.0   | Automatización de navegador              |
| **TestNG**             | 7.12.0   | Framework de testing y ejecución         |
| **Allure**             | 2.33.0   | Generación de reportes                   |
| **JavaFaker**          | 1.0.2    | Generación de datos de prueba aleatorios |
| **Docker**             | 20.10+   | Contenerización del Selenium Grid        |

---

## Estructura del Proyecto

```
JuiceShop-Automation/
├── pom.xml
├── testng.xml                       # Suite completa
├── testng-functional.xml            # Grupo Functional
├── testng-regression.xml            # Grupo Regression
├── testng-integration.xml           # Grupo Integration
├── docker-compose-v3.yml            # Selenium Grid
│
└── src/test/
    ├── java/com/store/
    │   ├── pages/
    │   │   ├── BasePage.java         # Métodos base + navegación SPA
    │   │   ├── HomePage.java         # Account menu, login/logout
    │   │   ├── RegisterPage.java     # Formulario con security question
    │   │   ├── LoginPage.java        # Login con Angular Material
    │   │   ├── ForgotPasswordPage.java
    │   │   ├── ProductPage.java      # mat-card products, Add to Basket
    │   │   ├── CartPage.java         # Basket: increase/decrease/remove
    │   │   └── CheckoutPage.java     # Multi-step checkout
    │   │
    │   ├── tests/
    │   │   ├── RegisterTest.java     # TC-Register-01 al 06
    │   │   ├── LoginTest.java        # TC-Login-01 al 05
    │   │   └── OrderTest.java        # TC-Order-01 al 04
    │   │
    │   ├── utils/
    │   │   ├── BaseTest.java         # Setup + dismiss popups
    │   │   ├── AllureUtils.java
    │   │   ├── CsvData.java
    │   │   ├── DataProviders.java
    │   │   ├── DBValidation.java
    │   │   ├── MenuCategory.java
    │   │   └── Retry.java
    │   │
    │   └── listeners/
    │       └── TestListener.java
    │
    └── resources/
        ├── allure.properties
        └── users.csv
```

---

## Diferencias clave vs nopCommerce

| Aspecto | nopCommerce | Juice Shop |
|---------|-------------|------------|
| **Framework frontend** | ASP.NET MVC | Angular + Material UI |
| **Routing** | URLs normales | SPA con hash routes (`/#/login`) |
| **Cloudflare** | Sí (CAPTCHA) | **No** |
| **Popups iniciales** | Ninguno | Welcome banner + Cookie consent |
| **Registro** | Formulario simple | Incluye security question |
| **Login** | Form submit | API REST + Angular |
| **Carrito** | Tabla HTML | Material table con botones +/- |
| **Checkout** | One-page | Multi-step: Address → Delivery → Payment → Confirm |
| **Selectores** | IDs y CSS clásicos | Angular Material: `mat-card`, `mat-select`, `mat-radio-button` |

---

## Módulos del Proyecto

### Pages (Page Object Model)

| Clase | Descripción |
|-------|-------------|
| **BasePage** | Métodos base: `find()`, `click()`, `clickJS()`, `type()`, `text()`, `navigateTo()`. El método `navigateTo()` permite navegar a rutas hash de la SPA. |
| **HomePage** | Interacción con el menú de cuenta (Account → Login/Logout), carrito, logo. Usa el patrón de Material Menu (click Account → click opción). |
| **RegisterPage** | Formulario en `/#/register`: email (`#emailControl`), password (`#passwordControl`), repeat password (`#repeatPasswordControl`), security question (mat-select dropdown), security answer, y botón register (`#registerButton`). |
| **LoginPage** | Formulario en `/#/login`: email (`#email`), password (`#password`), botón login (`#loginButton`), link forgot password. |
| **ForgotPasswordPage** | Flujo de recuperación en `/#/forgot-password`: email, security answer, new password. |
| **ProductPage** | Productos como `mat-card` en `/#/search`. Botones "Add to Basket" por índice. Snackbar de confirmación. |
| **CartPage** | Basket en `/#/basket`. Botones increase/decrease quantity, delete item, checkout. |
| **CheckoutPage** | Flujo multi-step: crear dirección → seleccionar dirección → delivery → agregar tarjeta → pagar → confirmar orden. |

### Utils

| Clase | Descripción |
|-------|-------------|
| **BaseTest** | Setup con `@Optional` para browser y execution (local/remote). **Cierra automáticamente** el Welcome Banner y Cookie Consent de Juice Shop. Sin Cloudflare. |
| **AllureUtils** | Screenshots y attachments para reportes Allure. |
| **Retry** | Re-ejecuta tests fallidos hasta 2 veces. |
| **TestListener** | Captura screenshots en fallos, adjunta info de reintentos. |

---

## Matriz de Grupos TestNG

| Test ID          | Functional | Regression | Integration |
|------------------|:----------:|:----------:|:-----------:|
| TC-Register-01   |     ✅     |            |             |
| TC-Register-02   |     ✅     |     ✅     |             |
| TC-Register-03   |     ✅     |     ✅     |             |
| TC-Register-04   |            |     ✅     |             |
| TC-Register-05   |            |     ✅     |      ✅     |
| TC-Register-06   |            |            |      ✅     |
| TC-Login-01      |            |     ✅     |      ✅     |
| TC-Login-02      |     ✅     |            |             |
| TC-Login-03      |     ✅     |            |             |
| TC-Login-04      |     ✅     |            |             |
| TC-Login-05      |     ✅     |     ✅     |             |
| TC-Order-01      |     ✅     |            |             |
| TC-Order-02      |     ✅     |            |             |
| TC-Order-03      |     ✅     |     ✅     |             |
| TC-Order-04      |            |            |      ✅     |

---

## Requisitos Previos

```bash
java -version       # JDK 21
mvn -version        # Maven 3.9+
docker --version    # Docker 20.10+ (solo para ejecución remota)
```

---

## Configuración y Ejecución Local

```bash
# 1. Clonar/descomprimir el proyecto
cd JuiceShop-Automation

# 2. Instalar dependencias
mvn clean install -DskipTests

# 3. Ejecutar todos los tests
mvn clean test -DsuiteXmlFile=testng.xml

# 4. Ejecutar por grupo
mvn clean test -DsuiteXmlFile=testng-functional.xml
mvn clean test -DsuiteXmlFile=testng-regression.xml
mvn clean test -DsuiteXmlFile=testng-integration.xml

# 5. Ejecutar una clase específica
mvn clean test -Dtest=RegisterTest
mvn clean test -Dtest=LoginTest
mvn clean test -Dtest=OrderTest
```

---

## Ejecución con Docker (Selenium Grid)

```bash
# 1. Levantar Selenium Grid
docker compose -f docker-compose-v3.yml up -d

# 2. Verificar en http://localhost:4444/ui

# 3. Cambiar execution a "remote" en los testng*.xml
# <parameter name="execution" value="remote"></parameter>

# 4. Ejecutar tests
mvn clean test -DsuiteXmlFile=testng.xml

# 5. Detener Grid
docker compose -f docker-compose-v3.yml down
```

---

## Reportes Allure

```bash
# Generar reporte
mvn allure:report

# Servir reporte (abre navegador automáticamente)
mvn allure:serve
```

---

## Credenciales de Juice Shop

| Usuario | Email | Password | Notas |
|---------|-------|----------|-------|
| Admin | `admin@juice-sh.op` | `admin123` | Usuario pre-existente |

---

## Notas Importantes

- **Sin Cloudflare:** Juice Shop no tiene protección Cloudflare, los tests corren sin interrupciones
- **Popups automáticos:** `BaseTest` cierra automáticamente el Welcome Banner y Cookie Consent
- **SPA Angular:** La navegación usa rutas hash (`/#/login`, `/#/register`, etc.)
- **Retry automático:** Tests fallidos se re-ejecutan hasta 2 veces
- **Screenshots:** Se capturan automáticamente en cada fallo via TestListener
