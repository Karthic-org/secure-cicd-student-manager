
package com.student.manager;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static spark.Spark.awaitInitialization;
import static spark.Spark.stop;

public class AppSeleniumTest {

    static WebDriver driver;

    @BeforeAll
    static void setup() {
        App.main(new String[0]);
        awaitInitialization();

        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless=new");
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");

        driver = new ChromeDriver(options);
    }

    @Test
    void shouldAddTaskSuccessfully() {

        driver.get("http://localhost:4567");

        String taskName = "Complete DevOps Assignment";

        WebElement input = driver.findElement(By.id("task"));
        input.sendKeys(taskName);

        driver.findElement(
            By.xpath("//button[text()='Add Task']")
        ).click();

        WebDriverWait wait = new WebDriverWait(
            driver, Duration.ofSeconds(10)
        );

        boolean taskDisplayed = wait.until(
            d -> d.findElement(By.id("tasks"))
                  .getText()
                  .contains(taskName)
        );

        assertTrue(taskDisplayed,
            "Task should appear in the task list");
    }

    @AfterAll
    static void tearDown() {
        if (driver != null) {
            driver.quit();
        }
        stop();
    }
}
