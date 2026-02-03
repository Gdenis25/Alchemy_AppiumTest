package mobile.Screens;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.pagefactory.AppiumFieldDecorator;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;

import java.time.Duration;

public class GamePage {
    private AppiumDriver driver;

    // Конструктор
    public GamePage(AppiumDriver driver) {
        this.driver = driver;
        PageFactory.initElements(new AppiumFieldDecorator(driver, Duration.ofSeconds(10)), this);
    }

    // Метод проверки отображения страницы игры
    public boolean isGamePageDisplayed() {
        try {
            // Проверяем наличие нескольких элементов для надежности
            WebElement element1 = driver.findElement(By.id("com.ilyin.alchemy:id/game_container"));
            WebElement element2 = driver.findElement(By.className("android.widget.Button"));
            return element1.isDisplayed() || element2.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    // Метод получения количества подсказок
    public int getCurrentHintCount() {
        try {
            WebElement countElement = driver.findElement(By.id("com.ilyin.alchemy:id/hint_count"));
            String text = countElement.getText().trim();

            // Убираем все символы, кроме цифр
            String numbersOnly = text.replaceAll("[^0-9]", "");

            if (numbersOnly.isEmpty()) {
                return 0;
            }
            return Integer.parseInt(numbersOnly);
        } catch (Exception e) {
            System.err.println("Ошибка при получении количества подсказок: " + e.getMessage());
            return -1; // Возвращаем -1 при ошибке
        }
    }

    // Метод открытия меню подсказок
    public void openHintMenu() {
        try {
            WebElement hintButton = driver.findElement(By.id("com.ilyin.alchemy:id/hint_button"));
            hintButton.click();
            Thread.sleep(500); // Небольшая пауза для анимации
        } catch (Exception e) {
            System.err.println("Не удалось открыть меню подсказок: " + e.getMessage());
        }
    }
}