package mobile.utils;

import io.appium.java_client.AppiumDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import java.util.List;

public class ElementFinder {

    public static WebElement findById(AppiumDriver driver, String id) {
        return driver.findElement(By.id(id));
    }

    public static WebElement findByXpath(AppiumDriver driver, String xpath) {
        return driver.findElement(By.xpath(xpath));
    }

    public static WebElement findByAccessibilityId(AppiumDriver driver, String accessibilityId) {
        return driver.findElement(By.xpath("//*[@content-desc='" + accessibilityId + "']"));
        // Или если используете AppiumBy:
        // return driver.findElement(MobileBy.AccessibilityId(accessibilityId));
    }

    public static List<WebElement> findAllById(AppiumDriver driver, String id) {
        return driver.findElements(By.id(id));
    }

    public static List<WebElement> findAllByXpath(AppiumDriver driver, String xpath) {
        return driver.findElements(By.xpath(xpath));
    }
}