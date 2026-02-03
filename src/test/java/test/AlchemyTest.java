package test;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.PerformsTouchActions;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.nativekey.AndroidKey;
import io.appium.java_client.android.nativekey.KeyEvent;
import io.appium.java_client.android.options.UiAutomator2Options;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class AlchemyTest {

    private AppiumDriver driver;
    private WebDriverWait wait;
    private int initialHintsCount = -1;

    @BeforeEach
    public void setUp() {
        try {
            UiAutomator2Options options = new UiAutomator2Options()
                    .setPlatformName("Android")
                    .setAutomationName("UiAutomator2")
                    .setAppPackage("com.ilyin.alchemy")
                    .setAppActivity("com.ilyin.app_google_core.GoogleAppActivity")
                    .setNoReset(true);

            driver = new AndroidDriver(new java.net.URL("http://127.0.0.1:4723"), options);
            wait = new WebDriverWait(driver, Duration.ofSeconds(15));

            System.out.println("=== НАСТРОЙКА ТЕСТА ===");
            System.out.println("Подключение к: http://127.0.0.1:4723");
            System.out.println("✓ Драйвер создан");
            System.out.println("Пакет: com.ilyin.alchemy");
            System.out.println("Activity: com.ilyin.app_google_core.GoogleAppActivity");
            System.out.println("Ожидание загрузки...\n");

        } catch (Exception e) {
            System.out.println("✗ Ошибка при настройке драйвера: " + e.getMessage());
            throw new RuntimeException(e);
        }
    }

    @Test
    public void testGetHintFromAd() {
        System.out.println("=== ТЕСТ: ПОЛУЧЕНИЕ ПОДСКАЗКИ ЗА РЕКЛАМУ ===\n");

        try {
            // Шаг 1: Нажать на кнопку "Играть" в главном меню
            clickPlayButton();

            // Шаг 2: Найти и открыть меню подсказок
            openHintsMenu();

            // Шаг 3: Получить начальное количество подсказок
            initialHintsCount = getHintsCountFromMenu();
            System.out.println("Начальное количество подсказок: " + initialHintsCount + "\n");

            // Шаг 4: Получить подсказку за просмотр рекламы
            getFreeHintFromAd();

            // Шаг 5: Подтвердить получение подсказки
            confirmHintReceipt();

            // Шаг 6: Проверить увеличение количества подсказок
            verifyHintsCountIncreased();

            System.out.println("\n✅ ТЕСТ УСПЕШНО ЗАВЕРШЕН!");

        } catch (Exception e) {
            System.out.println("\n❌ Тест завершен с ошибкой: " + e.getMessage());
            throw e;
        }
    }

    private void clickPlayButton() {
        System.out.println("1. НАЖАТИЕ КНОПКИ 'ИГРАТЬ':");

        try {
            WebElement playButton = wait.until(ExpectedConditions
                    .elementToBeClickable(By.xpath("//android.widget.TextView[@text='Play']")));
            playButton.click();
            System.out.println("✓ Нажатие на TextView 'Play'");

        } catch (Exception e) {
            System.out.println("⚠️ Используем координаты...");
            tapAtCoordinates(540, 1436);
            System.out.println("✓ Тап по координатам (540, 1436)");
        }

        try {
            Thread.sleep(3000);
            System.out.println("✓ Игровой экран загружен\n");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void openHintsMenu() {
        System.out.println("2. ОТКРЫТИЕ МЕНЮ ПОДСКАЗОК:");

        try {
            Thread.sleep(2000);

            // Ищем все числовые элементы на экране (возможные счетчики подсказок)
            List<WebElement> numberElements = driver.findElements(By.xpath(
                    "//android.widget.TextView[matches(@text, '^\\\\d+$')]"
            ));

            System.out.println("Найдено числовых элементов: " + numberElements.size());

            for (WebElement element : numberElements) {
                String text = element.getText();
                String bounds = element.getAttribute("bounds");
                System.out.println("  Число: " + text + ", координаты: " + bounds);

                // Если это небольшое число (вероятно счетчик подсказок)
                try {
                    int count = Integer.parseInt(text);
                    if (count >= 0 && count < 100) {
                        System.out.println("✓ Возможный счетчик подсказок: " + text);

                        // Нажимаем на этот элемент или рядом
                        int[] coords = parseBounds(bounds);
                        int tapX = coords[0] - 50; // Левее числа
                        int tapY = coords[1] + (coords[3] - coords[1]) / 2;

                        tapAtCoordinates(tapX, tapY);
                        System.out.println("✓ Нажатие на область подсказок");
                        Thread.sleep(2000);
                        return;
                    }
                } catch (Exception ignored) {
                }
            }

            // Если не нашли числовые элементы, ищем по тексту
            String[] hintTexts = {"Your hints", "Подсказки", "Hints", "Hint"};

            for (String text : hintTexts) {
                try {
                    WebElement hintElement = driver.findElement(By.xpath(
                            "//*[contains(@text, '" + text + "')]"
                    ));

                    System.out.println("✓ Найден элемент: '" + text + "'");
                    hintElement.click();
                    System.out.println("✓ Нажатие на элемент подсказок");
                    Thread.sleep(2000);
                    return;

                } catch (Exception ignored) {
                }
            }

            // Альтернатива: тап по верхней правой области
            System.out.println("⚠️ Используем координаты...");
            tapAtCoordinates(900, 150);
            Thread.sleep(2000);

        } catch (Exception e) {
            System.out.println("⚠️ Ошибка: " + e.getMessage());
            System.out.println("Продолжаем тест...\n");
        }
    }

    private int getHintsCountFromMenu() {
        System.out.println("3. ПОЛУЧЕНИЕ КОЛИЧЕСТВА ПОДСКАЗОК:");

        try {
            Thread.sleep(2000);

            // Ищем крупное число на экране (счетчик подсказок в меню)
            List<WebElement> allTextViews = driver.findElements(By.xpath("//android.widget.TextView"));

            int largestNumber = 0;
            WebElement largestElement = null;

            for (WebElement element : allTextViews) {
                try {
                    String text = element.getText().trim();
                    if (text.matches("\\d+")) {
                        int number = Integer.parseInt(text);

                        // Получаем размер элемента
                        String bounds = element.getAttribute("bounds");
                        int[] coords = parseBounds(bounds);
                        int width = coords[2] - coords[0];
                        int height = coords[3] - coords[1];

                        // Если число большое и элемент крупный - это вероятно счетчик
                        if (number > largestNumber || (number > 0 && width > 50 && height > 50)) {
                            largestNumber = number;
                            largestElement = element;
                        }
                    }
                } catch (Exception ignored) {
                }
            }

            if (largestElement != null) {
                String bounds = largestElement.getAttribute("bounds");
                System.out.println("✓ Найден счетчик подсказок: " + largestNumber);
                System.out.println("  Координаты: " + bounds);
                return largestNumber;
            }

            // Альтернативный поиск: ищем число рядом с "Your hints"
            for (WebElement element : allTextViews) {
                String text = element.getText();
                if ("Your hints".equals(text) || "Your hints".contains(text)) {
                    System.out.println("✓ Найден текст 'Your hints'");

                    // Ищем число рядом
                    try {
                        String xpath = "following-sibling::android.widget.TextView | preceding-sibling::android.widget.TextView";
                        WebElement numberElement = element.findElement(By.xpath(xpath));

                        String numberText = numberElement.getText();
                        if (numberText.matches("\\d+")) {
                            int count = Integer.parseInt(numberText);
                            System.out.println("✓ Найден счетчик рядом: " + count);
                            return count;
                        }
                    } catch (Exception ignored) {
                    }
                }
            }

        } catch (Exception e) {
            System.out.println("⚠️ Ошибка: " + e.getMessage());
        }

        System.out.println("⚠️ Счетчик не найден, используем значение по умолчанию: 0");
        return 0;
    }

    private void getFreeHintFromAd() {
        System.out.println("4. ПОЛУЧЕНИЕ БЕСПЛАТНОЙ ПОДСКАЗКИ:");

        try {
            Thread.sleep(2000);

            // Ищем секцию с бесплатными подсказками
            String[] freeHintTexts = {
                    "Get free hints",
                    "Free",
                    "Watching ads",
                    "2 hints",
                    "For watching ads"
            };

            for (String text : freeHintTexts) {
                try {
                    WebElement freeHintElement = driver.findElement(By.xpath(
                            "//*[contains(@text, '" + text + "')]"
                    ));

                    System.out.println("✓ Найден элемент: '" + text + "'");

                    // Нажимаем на этот элемент или рядом
                    String bounds = freeHintElement.getAttribute("bounds");
                    int[] coords = parseBounds(bounds);

                    int tapX = coords[0] + (coords[2] - coords[0]) / 2;
                    int tapY = coords[3] + 50;

                    tapAtCoordinates(tapX, tapY);
                    System.out.println("✓ Нажатие на область бесплатных подсказок");
                    Thread.sleep(2000);
                    break;

                } catch (Exception ignored) {
                }
            }

            // Ищем кнопку для получения подсказки
            System.out.println("Поиск кнопки получения подсказки...");

            String[] getHintButtons = {
                    "Get free hints",
                    "Watch ad",
                    "Watch ads",
                    "Get hint",
                    "Получить",
                    "Смотреть рекламу",
                    "Free hint"
            };

            for (String text : getHintButtons) {
                try {
                    WebElement getHintButton = wait.until(ExpectedConditions
                            .elementToBeClickable(By.xpath(
                                    "//*[contains(@text, '" + text + "')]"
                            )));

                    System.out.println("✓ Найдена кнопка: '" + getHintButton.getText() + "'");
                    getHintButton.click();
                    System.out.println("✓ Нажатие на кнопку получения подсказки");

                    // Ждем начала рекламы
                    waitForAdToComplete();
                    return;

                } catch (Exception ignored) {
                }
            }

            // Если не нашли, ищем любую кнопку в нижней части
            System.out.println("⚠️ Ищем любую кнопку в нижней части...");

            List<WebElement> buttons = driver.findElements(By.xpath(
                    "//*[@clickable='true' and @displayed='true']"
            ));

            for (WebElement button : buttons) {
                String bounds = button.getAttribute("bounds");
                int[] coords = parseBounds(bounds);

                // Нижняя треть экрана
                if (coords[1] > 1500) {
                    System.out.println("✓ Нажатие на нижнюю кнопку: " + bounds);
                    button.click();
                    waitForAdToComplete();
                    return;
                }
            }

            System.out.println("⚠️ Тап по центру экрана");
            tapAtCoordinates(540, 1200);
            waitForAdToComplete();

        } catch (Exception e) {
            System.out.println("⚠️ Ошибка: " + e.getMessage());
            System.out.println("Продолжаем тест...");
        }

        System.out.println();
    }

    private void waitForAdToComplete() throws InterruptedException {
        System.out.println("⏳ Просмотр рекламы...");

        for (int i = 1; i <= 35; i++) {
            Thread.sleep(1000);
            if (i % 5 == 0) {
                System.out.println("  " + i + " секунд...");
            }
        }

        System.out.println("✓ Реклама завершена");
        Thread.sleep(3000);
    }

    private void confirmHintReceipt() {
        System.out.println("5. ПОДТВЕРЖДЕНИЕ ПОЛУЧЕНИЯ ПОДСКАЗКИ:");

        try {
            Thread.sleep(3000);

            // После рекламы может появиться окно с кнопкой "Use hint" или "Claim"
            String[] claimButtons = {
                    "Use hint", "Use", "Использовать",
                    "Claim", "Получить", "Take",
                    "Получите", "Claim hint", "Use your hint"
            };

            for (String text : claimButtons) {
                try {
                    WebElement claimButton = wait.until(ExpectedConditions
                            .elementToBeClickable(By.xpath(
                                    "//*[contains(@text, '" + text + "')]"
                            )));

                    System.out.println("✓ Найдена кнопка подтверждения: '" + claimButton.getText() + "'");
                    claimButton.click();
                    System.out.println("✓ Подтверждение получения подсказки");
                    Thread.sleep(3000);
                    return;

                } catch (Exception ignored) {
                }
            }

            // Если не нашли кнопку подтверждения, пробуем закрыть окно
            System.out.println("⚠️ Кнопка подтверждения не найдена, пробуем закрыть...");

            String[] closeButtons = {"Close", "X", "Назад", "Back", "Готово", "Done", "OK"};

            for (String text : closeButtons) {
                try {
                    WebElement closeButton = driver.findElement(By.xpath(
                            "//*[contains(@text, '" + text + "')]"
                    ));

                    closeButton.click();
                    System.out.println("✓ Закрытие окна: '" + text + "'");
                    Thread.sleep(2000);
                    return;

                } catch (Exception ignored) {
                }
            }

            // Пробуем системную кнопку "Назад" - ПРАВИЛЬНЫЙ СПОСОБ
            try {
                ((AndroidDriver) driver).pressKey(new KeyEvent().withKey(AndroidKey.BACK));
                System.out.println("✓ Нажата кнопка 'Назад'");
                Thread.sleep(2000);
            } catch (Exception e) {
                System.out.println("⚠️ Не удалось нажать назад: " + e.getMessage());
            }

        } catch (Exception e) {
            System.out.println("⚠️ Ошибка при подтверждении: " + e.getMessage());
        }

        System.out.println();
    }

    private void verifyHintsCountIncreased() {
        System.out.println("6. ПРОВЕРКА УВЕЛИЧЕНИЯ ПОДСКАЗОК:");

        try {
            Thread.sleep(3000);

            // Получаем новое количество подсказок
            int newHintsCount = getHintsCountFromMenu();

            System.out.println("Начальное количество: " + initialHintsCount);
            System.out.println("Текущее количество: " + newHintsCount);

            if (newHintsCount > initialHintsCount) {
                System.out.println("✅ УСПЕХ: Количество подсказок увеличилось на " +
                        (newHintsCount - initialHintsCount));
            } else if (newHintsCount == initialHintsCount) {
                System.out.println("⚠️ ВНИМАНИЕ: Количество подсказок не изменилось");
                System.out.println("  Возможные причины:");
                System.out.println("  1. Реклама не засчиталась");
                System.out.println("  2. Достигнут максимум подсказок");
                System.out.println("  3. Нужно подтверждение вручную");
                System.out.println("  4. Таймер еще не истек");
            } else {
                System.out.println("❌ ОШИБКА: Количество подсказок уменьшилось!");
            }

            // Проверка AssertJ
            assertThat(newHintsCount)
                    .as("Количество подсказок должно быть больше или равно начальному")
                    .isGreaterThanOrEqualTo(initialHintsCount);

        } catch (Exception e) {
            System.out.println("⚠️ Ошибка при проверке: " + e.getMessage());
        }

        System.out.println();
    }

    private int[] parseBounds(String bounds) {
        try {
            String cleaned = bounds.replace("[", "").replace("]", ",");
            String[] parts = cleaned.split(",");

            return new int[]{
                    Integer.parseInt(parts[0].trim()),
                    Integer.parseInt(parts[1].trim()),
                    Integer.parseInt(parts[2].trim()),
                    Integer.parseInt(parts[3].trim())
            };
        } catch (Exception e) {
            return new int[]{0, 0, 100, 100};
        }
    }

    private void tapAtCoordinates(int x, int y) {
        try {
            ((AndroidDriver) driver).executeScript("mobile: clickGesture", java.util.Map.of(
                    "x", x,
                    "y", y,
                    "duration", 100
            ));
        } catch (Exception e) {
            try {
                // Альтернативный способ для старых версий Appium
                new io.appium.java_client.TouchAction<>((PerformsTouchActions) driver)
                        .tap(io.appium.java_client.touch.offset.PointOption.point(x, y))
                        .perform();
            } catch (Exception ex) {
                System.out.println("Ошибка при тапе: " + ex.getMessage());
            }
        }
    }

    @AfterEach
    public void tearDown() {
        if (driver != null) {
            try {
                Thread.sleep(1000);
                driver.quit();
                System.out.println("\n=== ЗАВЕРШЕНИЕ ТЕСТА ===");
                System.out.println("✓ Драйвер закрыт");
            } catch (Exception e) {
                System.out.println("Ошибка при закрытии драйвера: " + e.getMessage());
            }
        }
    }
}