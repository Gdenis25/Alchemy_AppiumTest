package mobile;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.service.local.AppiumDriverLocalService;
import io.appium.java_client.service.local.AppiumServiceBuilder;
import org.openqa.selenium.remote.DesiredCapabilities;
import java.net.URL;
import java.time.Duration;

public class Initializer {
    private static AppiumDriver driver;
    private static AppiumDriverLocalService service;

    public static void startAppiumServer() {
        try {
            if (service != null && service.isRunning()) {
                System.out.println("Appium сервер уже запущен");
                return;
            }

            AppiumServiceBuilder builder = new AppiumServiceBuilder()
                    .withIPAddress("127.0.0.1")
                    .usingPort(4723)
                    .withTimeout(Duration.ofSeconds(30));

            service = AppiumDriverLocalService.buildService(builder);
            service.start();

            // Ждем запуска сервера
            Thread.sleep(3000);
            System.out.println("Appium сервер запущен: " + service.getUrl());

        } catch (Exception e) {
            System.out.println("Ошибка запуска Appium сервера: " + e.getMessage());
            // Пробуем запустить без сервиса
        }
    }

    public static void stopAppiumServer() {
        if (service != null && service.isRunning()) {
            service.stop();
            System.out.println("Appium сервер остановлен");
        }
    }

    public static AppiumDriver getDriver() {
        if (driver == null) {
            try {
                DesiredCapabilities caps = new DesiredCapabilities();

                // Базовые настройки
                caps.setCapability("platformName", "Android");
                caps.setCapability("appium:platformVersion", "11");
                caps.setCapability("appium:deviceName", "Appium Emulator API 30");

                // НАЙДЕННЫЕ ПРАВИЛЬНЫЕ ЗНАЧЕНИЯ
                caps.setCapability("appium:appPackage", "com.ilyin.alchemy");
                caps.setCapability("appium:appActivity", "com.ilyin.app_google_core.GoogleAppActivity");

                caps.setCapability("appium:automationName", "UiAutomator2");
                caps.setCapability("appium:noReset", true); // Не сбрасывать данные
                caps.setCapability("appium:fullReset", false);
                caps.setCapability("appium:newCommandTimeout", 300);
                caps.setCapability("appium:autoGrantPermissions", true);
                caps.setCapability("appium:unicodeKeyboard", true);
                caps.setCapability("appium:resetKeyboard", true);

                // Дополнительные опции для стабильности
                caps.setCapability("appium:skipDeviceInitialization", false);
                caps.setCapability("appium:skipServerInstallation", false);
                caps.setCapability("appium:ignoreHiddenApiPolicyError", true);

                System.out.println("Подключаемся к Appium серверу...");
                System.out.println("Пакет: com.ilyin.alchemy");
                System.out.println("Activity: com.ilyin.app_google_core.GoogleAppActivity");

                // Даем время Appium серверу
                Thread.sleep(2000);

                URL appiumServerUrl = new URL("http://127.0.0.1:4723");
                driver = new AndroidDriver(appiumServerUrl, caps);

                // Устанавливаем ожидания
                driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(15));

                System.out.println("✓ Драйвер успешно создан!");
                System.out.println("✓ Приложение запущено");

                // Даем приложению время на полную загрузку
                Thread.sleep(8000);

            } catch (Exception e) {
                System.err.println("✗ Ошибка создания драйвера: " + e.getMessage());
                throw new RuntimeException("Ошибка создания драйвера: " + e.getMessage(), e);
            }
        }
        return driver;
    }

    public static void quitDriver() {
        if (driver != null) {
            try {
                driver.quit();
                System.out.println("Драйвер закрыт");
            } catch (Exception e) {
                System.out.println("Ошибка при закрытии драйвера: " + e.getMessage());
            }
            driver = null;
        }
    }
}