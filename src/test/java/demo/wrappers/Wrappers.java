package demo.wrappers;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.Assert;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.File;
import java.io.IOException;
import java.time.Duration;

public class Wrappers {
    /*
     * Write your selenium wrappers here
     */
    static ChromeDriver driver;

    public static void initDriver(ChromeDriver driverInstance) {
        driver = driverInstance;
    }

    public static void navigateToUrl(ChromeDriver driverInstance, String url, String option) {
        if (driver == null) {
            initDriver(driverInstance);
        }
        driver.get(url);
        JavascriptExecutor js = (JavascriptExecutor) driver;
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(webDriver -> js.executeScript("return document.readyState").equals("complete"));
        Assert.assertTrue(driver.getTitle().contains("Scrape This Site"), "Page title does not contain 'Scrape This Site'");
        WebElement optionSelect = driver.findElement(By.xpath("//a[text()='"+option+"']"));
        Click(optionSelect);
    }

    public static void Click(WebElement element) {
        if (element != null && element.isDisplayed() && element.isEnabled()) {
            ChromeDriver currentDriver = driver;
            if (currentDriver != null) {
                JavascriptExecutor js = (JavascriptExecutor) currentDriver;
                js.executeScript("arguments[0].scrollIntoView(true);", element);
                element.click();
            } else {
                throw new IllegalStateException("Driver is not initialized");
            }
        } else {
            throw new IllegalArgumentException("Element not clickable or not found");
        }
    }

    public static void SendKeys(WebElement element, String text) {
        if (element != null && element.isDisplayed() && element.isEnabled()) {
            element.clear();
            element.sendKeys(text);
        } else {
            throw new IllegalArgumentException("Element not interactable or not found");
        }
    }

    public static void scrapeData(String yearParam, ChromeDriver driverInstance) {
        if (driver == null) {
            initDriver(driverInstance);
        }
        WebElement yearLinkText = driver.findElement(By.id(yearParam));
        String year = yearLinkText.getText();
        Wrappers.Click(yearLinkText);
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//table[@class='table']")));
        ArrayList<HashMap<String,Object>> filmDetails = new ArrayList<>();
        List<WebElement> films = driver.findElements(By.xpath("//tr[@class='film']"));
        int count = 1;
        for (WebElement film : films) {
            String title = film.findElement(By.xpath("./td[contains(@class,'title')]")).getText().trim();
            String nominations = film.findElement(By.xpath("./td[contains(@class,'nominations')]")).getText().trim();
            String awards = film.findElement(By.xpath("./td[contains(@class,'awards')]")).getText().trim();
            boolean isWinner = (count == 1);
            long epochTime = System.currentTimeMillis() / 1000;
            HashMap<String, Object> filmData = new HashMap<>();
            filmData.put("epochTime", epochTime);                
            filmData.put("year", year);
            filmData.put("title", title);
            filmData.put("nominations", nominations);      
            filmData.put("awards", awards);
            filmData.put("isWinner", isWinner);
            filmDetails.add(filmData);
            count++;
        }
        for(HashMap<String,Object> data : filmDetails){
            System.out.println("Epoch Time: " + data.get("epochTime") + 
                             ", Title: " + data.get("title") + 
                             ", Year: " + data.get("year") + 
                             ", Nominations: " + data.get("nominations") + 
                             ", Awards: " + data.get("awards") + 
                             ", Is Winner: " + data.get("isWinner"));
        }
        ObjectMapper mapper = new ObjectMapper();
        try {
            String userDir = System.getProperty("user.dir");
            File jsonFile = new File(userDir, "/src/test/resources/"+year + "-oscar-winner-data.json");
            mapper.writerWithDefaultPrettyPrinter().writeValue(jsonFile, filmDetails);
            System.out.println("Data successfully written to: " + jsonFile.getAbsolutePath());
            Assert.assertTrue(jsonFile.exists(), 
               String.format("JSON file for year %s does not exist at path: %s", year, jsonFile.getAbsolutePath()));
           
           // Assert file is not empty
           Assert.assertTrue(jsonFile.length() > 0, 
               String.format("JSON file for year %s is empty at path: %s", year, jsonFile.getAbsolutePath()));
        } catch (IOException e) {
            e.printStackTrace();
        }      
    }
}
