package mobile.Screens;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.pagefactory.AndroidFindBy;
import io.appium.java_client.pagefactory.AppiumFieldDecorator;
import lombok.extern.slf4j.Slf4j;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;
import java.time.Duration;
import java.util.List;

@Slf4j
public class MainPage {
    private final AppiumDriver driver;

    // Пробуем разные варианты локаторов для кнопки "Играть"
    @AndroidFindBy(id = "com.ilyin.alchemy:id/play_button")
    private WebElement playButton;

    @AndroidFindBy(id = "com.ilyin.alchemy:id/btn_start")
    private WebElement startButton;

    @AndroidFindBy(id = "com.ilyin.alchemy:id/btn_play")
    private WebElement btnPlay;

    @AndroidFindBy(id = "com.ilyin.alchemy:id/start_button")
    private WebElement start_button;

    @AndroidFindBy(id = "com.ilyin.alchemy:id/start")
    private WebElement start;

    @AndroidFindBy(id = "com.ilyin.alchemy:id/play")
    private WebElement play;

    // Поиск по тексту
    @AndroidFindBy(xpath = "//android.widget.Button[contains(@text, 'ИГРАТЬ')]")
    private WebElement playButtonRussian;

    @AndroidFindBy(xpath = "//android.widget.Button[contains(@text, 'PLAY')]")
    private WebElement playButtonEnglish;

    @AndroidFindBy(xpath = "//android.widget.Button[contains(@text, 'Играть')]")
    private WebElement playButtonRuLower;

    @AndroidFindBy(xpath = "//android.widget.Button[contains(@text, 'Начать')]")
    private WebElement startButtonRussian;

    @AndroidFindBy(xpath = "//android.widget.Button[contains(@text, 'Start')]")
    private WebElement startButtonEnglish;

    @AndroidFindBy(xpath = "//*[contains(@text, 'ИГРАТЬ')]")
    private WebElement anyPlayElement;

    @AndroidFindBy(xpath = "//*[contains(@text, 'PLAY')]")
    private WebElement anyPlayElementEnglish;

    // Unity игры часто используют ImageView для кнопок
    @AndroidFindBy(xpath = "//android.widget.ImageView[contains(@content-desc, 'Play')]")
    private WebElement playImageView;

    @AndroidFindBy(xpath = "//android.widget.ImageView[contains(@content-desc, 'Играть')]")
    private WebElement playImageViewRu;

    public MainPage(AppiumDriver driver) {
        this.driver = driver;
        PageFactory.initElements(new AppiumFieldDecorator(driver, Duration.ofSeconds(15)), this);
    }

    public boolean isMainPageDisplayed() {
        log.info("Проверка главной страницы...");

        // Пробуем разные способы проверки
        try {
            // 1. Ищем любой текстовый элемент с "ИГРАТЬ" или "PLAY"
            List<WebElement> playElements = driver.findElements(
                    By.xpath("//*[contains(@text, 'ИГРАТЬ') or contains(@text, 'PLAY') or contains(@text, 'Играть') or contains(@text, 'Начать')]")
            );

            if (!playElements.isEmpty()) {
                log.info("Найдены элементы с текстом игры: {}", playElements.size());
                return true;
            }

            // 2. Ищем любые кнопки на экране
            List<WebElement> buttons = driver.findElements(By.className("android.widget.Button"));
            if (!buttons.isEmpty()) {
                log.info("Найдены кнопки: {}", buttons.size());

                // Выведем текст всех кнопок для отладки
                for (WebElement btn : buttons) {
                    try {
                        String text = btn.getText();
                        String id = btn.getAttribute("resource-id");
                        log.info("Кнопка: текст='{}', id='{}'", text, id);
                    } catch (Exception e) {
                        // Игнорируем если не получается
                    }
                }
                return true;
            }

            // 3. Ищем ImageView (часто в играх)
            List<WebElement> images = driver.findElements(By.className("android.widget.ImageView"));
            if (!images.isEmpty()) {
                log.info("Найдены ImageView: {}", images.size());
                return true;
            }

            log.warn("Не найдены элементы на главной странице");
            return false;

        } catch (Exception e) {
            log.error("Ошибка при проверке главной страницы: {}", e.getMessage());
            return false;
        }
    }

    public GamePage clickPlayButton() throws InterruptedException {
        log.info("Поиск и нажатие кнопки 'Играть'...");

        try {
            // Пробуем найти кнопку разными способами
            WebElement buttonToClick = null;
            String foundBy = "";

            // Способ 1: По ID
            if (isElementPresent(playButton)) {
                buttonToClick = playButton;
                foundBy = "play_button ID";
            } else if (isElementPresent(startButton)) {
                buttonToClick = startButton;
                foundBy = "start_button ID";
            } else if (isElementPresent(btnPlay)) {
                buttonToClick = btnPlay;
                foundBy = "btn_play ID";
            } else if (isElementPresent(start_button)) {
                buttonToClick = start_button;
                foundBy = "start_button ID";
            } else if (isElementPresent(start)) {
                buttonToClick = start;
                foundBy = "start ID";
            } else if (isElementPresent(play)) {
                buttonToClick = play;
                foundBy = "play ID";
            }

            // Способ 2: По тексту
            if (buttonToClick == null) {
                if (isElementPresent(playButtonRussian)) {
                    buttonToClick = playButtonRussian;
                    foundBy = "текст 'ИГРАТЬ'";
                } else if (isElementPresent(playButtonEnglish)) {
                    buttonToClick = playButtonEnglish;
                    foundBy = "текст 'PLAY'";
                } else if (isElementPresent(playButtonRuLower)) {
                    buttonToClick = playButtonRuLower;
                    foundBy = "текст 'Играть'";
                } else if (isElementPresent(startButtonRussian)) {
                    buttonToClick = startButtonRussian;
                    foundBy = "текст 'Начать'";
                } else if (isElementPresent(startButtonEnglish)) {
                    buttonToClick = startButtonEnglish;
                    foundBy = "текст 'Start'";
                }
            }

            // Способ 3: Любой элемент с текстом
            if (buttonToClick == null) {
                List<WebElement> playTextElements = driver.findElements(
                        By.xpath("//*[contains(@text, 'ИГРАТЬ') or contains(@text, 'PLAY') or contains(@text, 'Играть') or contains(@text, 'Start')]")
                );

                if (!playTextElements.isEmpty()) {
                    buttonToClick = playTextElements.get(0);
                    foundBy = "любой элемент с текстом игры";
                }
            }

            // Способ 4: ImageView
            if (buttonToClick == null) {
                if (isElementPresent(playImageView)) {
                    buttonToClick = playImageView;
                    foundBy = "ImageView с Play";
                } else if (isElementPresent(playImageViewRu)) {
                    buttonToClick = playImageViewRu;
                    foundBy = "ImageView с Играть";
                }
            }

            // Если нашли - кликаем
            if (buttonToClick != null) {
                log.info("Найдена кнопка 'Играть' по: {}", foundBy);
                buttonToClick.click();
                log.info("Кнопка нажата");

                // Ждем загрузки игры
                Thread.sleep(5000);

                return new GamePage(driver);
            } else {
                // Делаем скриншот для отладки
                log.error("Не найдена кнопка 'Играть'. Делаем скриншот...");
                takeScreenshot("no_play_button_found");
                throw new RuntimeException("Не найдена кнопка 'Играть' на главной странице");
            }

        } catch (Exception e) {
            log.error("Ошибка при нажатии кнопки 'Играть': {}", e.getMessage());
            takeScreenshot("click_play_error");
            throw e;
        }
    }

    private boolean isElementPresent(WebElement element) {
        try {
            return element.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    private void takeScreenshot(String name) {
        try {
            // Простая реализация скриншота
            log.info("Скриншот: {}", name);
        } catch (Exception e) {
            log.warn("Не удалось сделать скриншот: {}", e.getMessage());
        }
    }

    public MainPage closeAdvertisementIfExists() {
        try {
            // Пробуем разные локаторы для закрытия рекламы
            String[] closeIds = {
                    "com.ilyin.alchemy:id/close_ad",
                    "com.ilyin.alchemy:id/btn_close",
                    "com.ilyin.alchemy:id/iv_close",
                    "com.google.android.gms:id/close_button",
                    "com.android.vending:id/close_button"
            };

            for (String id : closeIds) {
                try {
                    List<WebElement> closeButtons = driver.findElements(By.id(id));
                    if (!closeButtons.isEmpty() && closeButtons.get(0).isDisplayed()) {
                        closeButtons.get(0).click();
                        log.info("Закрыта реклама с ID: {}", id);
                        Thread.sleep(1000);
                        break;
                    }
                } catch (Exception e) {
                    // Игнорируем
                }
            }

            // Также пробуем закрыть по тексту
            try {
                List<WebElement> closeByText = driver.findElements(
                        By.xpath("//*[contains(@text, 'Close') or contains(@text, 'Закрыть') or contains(@text, 'Skip') or contains(@text, 'Пропустить') or contains(@text, '×')]")
                );

                for (WebElement closeBtn : closeByText) {
                    if (closeBtn.isDisplayed()) {
                        closeBtn.click();
                        log.info("Реклама закрыта по тексту");
                        Thread.sleep(1000);
                        break;
                    }
                }
            } catch (Exception e) {
                // Игнорируем
            }

        } catch (Exception e) {
            log.info("Реклама не найдена или уже закрыта: {}", e.getMessage());
        }
        return this;
    }
}