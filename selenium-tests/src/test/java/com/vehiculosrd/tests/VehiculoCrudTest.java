
package com.vehiculosrd.tests;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;

import org.junit.jupiter.api.*;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class VehiculoCrudTest {

    private static ExtentReports report;
    private ExtentTest test;

    private WebDriver driver;
    private WebDriverWait wait;
    private boolean passed = false;

    private static final String URL =
            "http://localhost:8080/index.html";

    @BeforeAll
    static void iniciarReporte() {
        new File("target/screenshots").mkdirs();

        ExtentSparkReporter spark =
                new ExtentSparkReporter("target/ExtentCrudReport.html");

        report = new ExtentReports();
        report.attachReporter(spark);

        report.setSystemInfo("Proyecto", "Vehículos RD");
        report.setSystemInfo("Herramienta", "Selenium WebDriver");
        report.setSystemInfo("Lenguaje", "Java");
    }

    @BeforeEach
    void iniciarNavegador(TestInfo info) {
        passed = false;
        test = report.createTest(info.getDisplayName());

        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-maximized");

        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));

        driver.get(URL);
        iniciarSesion();
    }

    private void iniciarSesion() {
        String email = System.getenv("TEST_EMAIL");
        String password = System.getenv("TEST_PASSWORD");

        assertNotNull(email, "Falta configurar TEST_EMAIL");
        assertNotNull(password, "Falta configurar TEST_PASSWORD");

        driver.findElement(By.id("btnLogin")).click();

        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.id("authSection")));

        driver.findElement(By.id("email")).sendKeys(email);
        driver.findElement(By.id("password")).sendKeys(password);

        driver.findElement(
                By.cssSelector("#authForm button[type='submit']")
        ).click();

        wait.until(ExpectedConditions.textToBe(
                By.id("catalogMessage"),
                "Inicio de sesión exitoso."
        ));

        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.id("btnPublish")));
    }

    private void llenarFormulario(
            String marca,
            String modelo,
            String anio,
            String kilometraje,
            String precio) {

        driver.findElement(By.id("marca")).sendKeys(marca);
        driver.findElement(By.id("modelo")).sendKeys(modelo);
        driver.findElement(By.id("anio")).sendKeys(anio);
        driver.findElement(By.id("kilometraje")).sendKeys(kilometraje);
        driver.findElement(By.id("precio")).sendKeys(precio);

        new Select(driver.findElement(By.id("provincia")))
                .selectByVisibleText("LA_ALTAGRACIA");

        new Select(driver.findElement(By.id("condicion")))
                .selectByValue("USADO");

        new Select(driver.findElement(By.id("transmision")))
                .selectByValue("AUTOMATICA");

        new Select(driver.findElement(By.id("combustible")))
                .selectByValue("GASOLINA");

        driver.findElement(By.id("descripcion"))
                .sendKeys(
                        "Vehículo creado mediante prueba automatizada Selenium."
                );
    }

    private WebElement buscarVehiculo(String titulo) {
        List<WebElement> tarjetas = driver.findElements(
                By.cssSelector(
                        "#myVehicleList article.vehicle-card"
                )
        );

        return tarjetas.stream()
                .filter(t -> t.findElement(By.tagName("h3"))
                        .getText().equals(titulo))
                .findFirst()
                .orElseThrow(() -> new AssertionError(
                        "No se encontró el vehículo: " + titulo
                ));
    }

    private boolean noEstaEnLista(String titulo) {
        return (Boolean) ((JavascriptExecutor) driver).executeScript(
                "return !Array.from(document.querySelectorAll(" +
                "'#myVehicleList article.vehicle-card h3'))" +
                ".some(e => e.textContent.trim() === arguments[0]);",
                titulo
        );
    }

    @Test
    @Order(1)
    @DisplayName("CRUD completo: crear, editar y eliminar vehículo")
    void crudCompleto() {

        String marca = "Toyota";
        String modelo = "Selenium" + System.currentTimeMillis();

        String tituloInicial = marca + " " + modelo;
        String tituloEditado = marca + " SeleniumEditado";

        // CREAR VEHÍCULO

        driver.findElement(By.id("btnPublish")).click();

        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.id("vehicleSection")));

        llenarFormulario(
                marca,
                modelo,
                "2020",
                "10000",
                "500000"
        );

        driver.findElement(
                By.cssSelector("#vehicleForm button[type='submit']")
        ).click();

        wait.until(ExpectedConditions.textToBe(
                By.id("vehicleMessage"),
                "Vehículo registrado. Quedó pendiente de revisión."
        ));

        wait.until(d -> {
            try {
                return buscarVehiculo(tituloInicial).isDisplayed();
            } catch (Exception e) {
                return false;
            }
        });

        test.info(
                "Creación: el vehículo aparece en Mis publicaciones."
        );

        // EDITAR VEHÍCULO

        wait.until(ExpectedConditions.invisibilityOfElementLocated(
                By.id("vehicleSection")));

        WebElement tarjeta = buscarVehiculo(tituloInicial);

        tarjeta.findElement(
                By.cssSelector("button[data-action='edit']")
        ).click();

        wait.until(ExpectedConditions.textToBe(
                By.id("vehicleFormTitle"),
                "Editar vehículo"
        ));

        WebElement modeloInput = driver.findElement(By.id("modelo"));

        modeloInput.clear();
        modeloInput.sendKeys("SeleniumEditado");

        driver.findElement(
                By.cssSelector("#vehicleForm button[type='submit']")
        ).click();

        wait.until(ExpectedConditions.textToBe(
                By.id("vehicleMessage"),
                "Vehículo actualizado correctamente."
        ));

        wait.until(d -> {
            try {
                return buscarVehiculo(tituloEditado).isDisplayed();
            } catch (Exception e) {
                return false;
            }
        });

        test.info(
                "Edición: se comprobó el nuevo modelo del vehículo."
        );

        // ELIMINAR VEHÍCULO

        tarjeta = buscarVehiculo(tituloEditado);

        String idEliminar = tarjeta.findElement(
                By.cssSelector("button[data-action='delete']")
        ).getAttribute("data-id");

        System.out.println(
                "ID QUE SELENIUM INTENTA ELIMINAR: " + idEliminar
        );

        tarjeta.findElement(
                By.cssSelector("button[data-action='delete']")
        ).click();

        // Esperar la confirmación del navegador.

        wait.until(ExpectedConditions.alertIsPresent());

        driver.switchTo().alert().accept();

        // Esperar a que desaparezca la tarjeta.

   By vehiculoEliminado = By.cssSelector(
        "#myVehicleList button[data-action='delete'][data-id='" + idEliminar + "']"
);

// Esperar a que desaparezca específicamente el vehículo eliminado.
wait.until(ExpectedConditions.numberOfElementsToBe(vehiculoEliminado, 0));

assertEquals(
        0,
        driver.findElements(vehiculoEliminado).size(),
        "El vehículo eliminado todavía aparece en Mis publicaciones."
);
        // Comprobar que ya no aparece en Mis publicaciones.

        assertTrue(
                noEstaEnLista(tituloEditado),
                "El vehículo eliminado todavía aparece en Mis publicaciones."
        );

        System.out.println(
                "VEHICULOS EN LISTA: " +
                driver.findElement(By.id("myVehicleList")).getText()
        );

        test.info(
                "Eliminación: el vehículo desapareció de Mis publicaciones."
        );

        test.pass(
                "El flujo CRUD completo se ejecutó correctamente."
        );

        passed = true;
    }

    @Test
    @Order(2)
    @DisplayName(
            "Validación negativa de campos obligatorios y valores inválidos"
    )
    void validarDatosInvalidos() {

        driver.findElement(By.id("btnPublish")).click();

        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.id("vehicleSection")));

        // Comprobar formulario vacío.

        boolean formularioVacioValido = (Boolean)
                ((JavascriptExecutor) driver).executeScript(
                        "return document.getElementById('vehicleForm').checkValidity();"
                );

        assertFalse(
                formularioVacioValido,
                "El formulario vacío no debe ser válido."
        );

        // Introducir datos de prueba.

        driver.findElement(By.id("marca")).sendKeys("Toyota");
        driver.findElement(By.id("modelo")).sendKeys("Prueba negativa");

        driver.findElement(By.id("anio")).sendKeys("1949");
        driver.findElement(By.id("kilometraje")).sendKeys("0");
        driver.findElement(By.id("precio")).sendKeys("100");

        new Select(driver.findElement(By.id("provincia")))
                .selectByVisibleText("LA_ALTAGRACIA");

        new Select(driver.findElement(By.id("condicion")))
                .selectByValue("USADO");

        // Comprobar año inválido.

        boolean anioInvalido = (Boolean)
                ((JavascriptExecutor) driver).executeScript(
                        "return document.getElementById('anio').checkValidity();"
                );

        assertFalse(
                anioInvalido,
                "El año 1949 debe ser rechazado."
        );

        // Corregir año y comprobar precio inválido.

        WebElement anio = driver.findElement(By.id("anio"));

        anio.clear();
        anio.sendKeys("2020");

        WebElement precio = driver.findElement(By.id("precio"));

        precio.clear();
        precio.sendKeys("0");

        boolean precioInvalido = (Boolean)
                ((JavascriptExecutor) driver).executeScript(
                        "return document.getElementById('precio').checkValidity();"
                );

        assertFalse(
                precioInvalido,
                "El precio cero debe ser rechazado."
        );

        test.pass(
                "El sistema rechazó los campos obligatorios vacíos y los valores inválidos."
        );

        passed = true;
    }

    @Test
    @Order(3)
    @DisplayName(
            "Valores límite válidos: año 1950, kilometraje 0 y precio mínimo"
    )
    void validarValoresLimite() {

        String modelo = "Limite" + System.currentTimeMillis();
        String titulo = "Toyota " + modelo;

        // Abrir formulario.

        driver.findElement(By.id("btnPublish")).click();

        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.id("vehicleSection")));

        // Introducir valores límite.

        llenarFormulario(
                "Toyota",
                modelo,
                "1950",
                "0",
                "0.01"
        );

        boolean formularioValido = (Boolean)
                ((JavascriptExecutor) driver).executeScript(
                        "return document.getElementById('vehicleForm').checkValidity();"
                );

        assertTrue(
                formularioValido,
                "Los valores límite permitidos deben ser válidos."
        );

        // Registrar vehículo.

        driver.findElement(
                By.cssSelector("#vehicleForm button[type='submit']")
        ).click();

        wait.until(ExpectedConditions.textToBe(
                By.id("vehicleMessage"),
                "Vehículo registrado. Quedó pendiente de revisión."
        ));

        wait.until(d -> {
            try {
                return buscarVehiculo(titulo).isDisplayed();
            } catch (Exception e) {
                return false;
            }
        });

        // Eliminar vehículo de prueba.

        WebElement tarjeta = buscarVehiculo(titulo);

        tarjeta.findElement(
                By.cssSelector("button[data-action='delete']")
        ).click();

        wait.until(ExpectedConditions.alertIsPresent());

        driver.switchTo().alert().accept();

        wait.until(d -> noEstaEnLista(titulo));

        assertTrue(
                noEstaEnLista(titulo),
                "El vehículo de valores límite todavía aparece en Mis publicaciones."
        );

        test.pass(
                "El sistema aceptó los valores límite y permitió eliminar el vehículo."
        );

        passed = true;
    }

    @AfterEach
    void tomarCapturaYCerrar(TestInfo info) throws Exception {

        try {
            String nombre = info.getDisplayName()
                    .replaceAll("[^a-zA-Z0-9]", "_");

            Path captura = Path.of(
                    "target",
                    "screenshots",
                    nombre + "_" + System.currentTimeMillis() + ".png"
            );

            Files.createDirectories(captura.getParent());

            if (driver != null) {

                byte[] imagen = ((TakesScreenshot) driver)
                        .getScreenshotAs(OutputType.BYTES);

                Files.write(captura, imagen);

                if (test != null) {
                    test.addScreenCaptureFromPath(captura.toString());
                }
            }

            if (test != null && !passed) {
                test.fail("La prueba no finalizó correctamente.");
            }

        } finally {

            if (driver != null) {
                driver.quit();
            }
        }
    }

    @AfterAll
    static void finalizarReporte() {

        if (report != null) {
            report.flush();
        }
    }
}
