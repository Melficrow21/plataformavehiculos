package com.vehiculosrd.tests;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import org.junit.jupiter.api.*;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class LoginTest {

    private static ExtentReports report;
    private ExtentTest test;

    private WebDriver driver;
    private WebDriverWait wait;

    private static final String URL = "http://localhost:8080/index.html";

    @BeforeAll
    static void iniciarReporte() {
        new File("target/screenshots").mkdirs();

        ExtentSparkReporter spark =
                new ExtentSparkReporter("target/ExtentReport.html");

        report = new ExtentReports();
        report.attachReporter(spark);
        report.setSystemInfo("Proyecto", "Vehículos RD");
        report.setSystemInfo("Herramienta", "Selenium WebDriver");
        report.setSystemInfo("Lenguaje", "Java");
    }

    @BeforeEach
    void iniciarNavegador(TestInfo info) {
        test = report.createTest(info.getDisplayName());

        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-maximized");

        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));

        driver.get(URL);
    }

    @Test
    @Order(1)
    @DisplayName("Inicio de sesión exitoso")
    void loginExitoso() {
        String email = System.getenv("TEST_EMAIL");
        String password = System.getenv("TEST_PASSWORD");

        assertNotNull(email, "Falta configurar TEST_EMAIL");
        assertNotNull(password, "Falta configurar TEST_PASSWORD");

        driver.findElement(By.id("btnLogin")).click();

        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.id("authSection")));

        driver.findElement(By.id("email")).sendKeys(email);
        driver.findElement(By.id("password")).sendKeys(password);
        driver.findElement(By.cssSelector("#authForm button[type='submit']")).click();

        wait.until(ExpectedConditions.textToBe(
                By.id("catalogMessage"), "Inicio de sesión exitoso."));

        assertTrue(driver.findElement(By.id("welcomeMessage"))
                .getText().contains("Bienvenido"));

        test.pass("El usuario inició sesión correctamente.");
    }

    @Test
    @Order(2)
    @DisplayName("Inicio de sesión con contraseña incorrecta")
    void loginIncorrecto() {
        driver.findElement(By.id("btnLogin")).click();

        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.id("authSection")));

        driver.findElement(By.id("email"))
                .sendKeys("prueba-invalida@vehiculosrd.com");

        driver.findElement(By.id("password"))
                .sendKeys("ClaveIncorrecta123");

        driver.findElement(By.cssSelector("#authForm button[type='submit']")).click();

        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.id("authMessage")));

        String mensaje = driver.findElement(By.id("authMessage")).getText();

        assertFalse(mensaje.isBlank(),
                "Debe mostrarse un mensaje de error.");

        assertTrue(driver.findElement(By.id("authSection")).isDisplayed(),
                "El formulario debe permanecer visible.");

        test.pass("El sistema rechazó las credenciales incorrectas.");
    }

    @AfterEach
    void tomarCapturaYCerrar(TestInfo info) throws Exception {
        try {
            String nombre = info.getDisplayName()
                    .replaceAll("[^a-zA-Z0-9]", "_");

            Path captura = Path.of(
                    "target", "screenshots",
                    nombre + "_" + System.currentTimeMillis() + ".png"
            );

            Files.createDirectories(captura.getParent());

            if (driver != null) {
                byte[] imagen = ((org.openqa.selenium.TakesScreenshot) driver)
                        .getScreenshotAs(
                                org.openqa.selenium.OutputType.BYTES);

                Files.write(captura, imagen);

                if (test != null) {
                    test.addScreenCaptureFromPath(captura.toString());
                }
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
