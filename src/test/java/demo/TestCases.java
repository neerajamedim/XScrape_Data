package demo;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeDriverService;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.logging.LogType;
import org.openqa.selenium.logging.LoggingPreferences;
import org.testng.annotations.AfterTest;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Test;
import org.testng.Assert;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.io.File;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.File;
import java.io.IOException;
import java.time.Instant;
import java.util.*;
import java.time.Duration;
// import io.github.bonigarcia.wdm.WebDriverManager;
import demo.wrappers.Wrappers;

public class TestCases {
    ChromeDriver driver;

    /*
     * TODO: Write your tests here with testng @Test annotation. 
     * Follow `testCase01` `testCase02`... format or what is provided in instructions
     */
    @Test
    public void testCase01() {
        Wrappers.initDriver(driver);
        Wrappers.navigateToUrl(driver, "https://www.scrapethissite.com/pages/","Hockey Teams: Forms, Searching and Pagination");
        ArrayList<HashMap<String,Object>> teamDetails = new ArrayList<>();
        WebElement clickOnPage = driver.findElement(By.xpath("(//ul[@class='pagination']/li/a)[1]"));
        Wrappers.Click(clickOnPage);
        for (int page = 1; page <= 4; page++) {
          List<WebElement> rows = driver.findElements(By.xpath("//tr[@class='team']"));
          for (WebElement row : rows) {
              String teamName = row.findElement(By.xpath("./td[contains(@class,'name')]")).getText();
              int year = Integer.parseInt(row.findElement(By.xpath("./td[contains(@class,'year')]")).getText());
              double winpercent = Double.parseDouble(row.findElement(By.xpath("./td[contains(@class,'pct')]")).getText());
              long epoch = System.currentTimeMillis() / 1000;
              String epochTime = String.valueOf(epoch);
              if(winpercent < 0.4){ 
                  HashMap<String, Object> teamData = new HashMap<>();
                  teamData.put("epochTime", epochTime);
                  teamData.put("teamName", teamName);
                  teamData.put("year", year);
                  teamData.put("winPercentage", winpercent);               
                  teamDetails.add(teamData);
              }
            }
            if(page < 4){
                WebElement nextPage = driver.findElement(By.xpath("//a[@aria-label='Next']"));
                Wrappers.Click(nextPage);
                WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
                wait.until(ExpectedConditions.urlContains(String.valueOf(page+1)));
            }
        }
        for(HashMap<String,Object> team : teamDetails){
            System.out.println("Epoch Time: " + team.get("epochTime")+", Team Name: " + team.get("teamName") + ", Year: " + team.get("year") + ", Win Percentage: " + team.get("winPercentage"));
        }
        ObjectMapper mapper = new ObjectMapper();
        try {
            String userDir = System.getProperty("user.dir");
            File jsonFile = new File(userDir + "/src/test/resources/hockey-team-data.json");
            mapper.writerWithDefaultPrettyPrinter().writeValue(jsonFile, teamDetails);
            System.out.println("Data successfully written to:"+ jsonFile.getAbsolutePath());
            Assert.assertTrue(jsonFile.length()!=0);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Test
    public void testCase02() {
       Wrappers.initDriver(driver);
       Wrappers.navigateToUrl(driver, "https://www.scrapethissite.com/pages/","Oscar Winning Films: AJAX and Javascript");
       String[] years = {"2015", "2014", "2013", "2012", "2011", "2010"};
       
       for (String year : years) {
           Wrappers.scrapeData(year, driver);
       }
    }
     
    /*
     * Do not change the provided methods unless necessary, they will help in automation and assessment
     */
    @BeforeTest
    public void startBrowser()
    {
        System.setProperty("java.util.logging.config.file", "logging.properties");

        // NOT NEEDED FOR SELENIUM MANAGER
        // WebDriverManager.chromedriver().timeout(30).setup();

        ChromeOptions options = new ChromeOptions();
        LoggingPreferences logs = new LoggingPreferences();

        logs.enable(LogType.BROWSER, Level.ALL);
        logs.enable(LogType.DRIVER, Level.ALL);
        options.setCapability("goog:loggingPrefs", logs);
        options.addArguments("--remote-allow-origins=*");

        System.setProperty(ChromeDriverService.CHROME_DRIVER_LOG_PROPERTY, "build/chromedriver.log"); 

        driver = new ChromeDriver(options);
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(30, TimeUnit.SECONDS);
    }

    @AfterTest
    public void endTest()
    {
        driver.close();
        driver.quit();
    }
}