package ru.sut.scenario;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.sut.scenario.loader.ScenarioLoader;

import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Точка входа в приложение «Менеджер сценариев».
 * <p>
 * Запускает JavaFX-приложение, загружает FXML-разметку из {@code quest.fxml},
 * применяет таблицу стилей {@code style.css} и отображает главное окно.
 * </p>
 * <p>
 * Перед запуском проверяет наличие папки {@code scenarios/} и создаёт её
 * при отсутствии, чтобы пользователь мог добавлять собственные сценарии.
 * </p>
 *
 * @author Student
 */
public class Main extends Application {

    private static final Logger LOG = LogManager.getLogger(Main.class);

    /** Заголовок главного окна. */
    private static final String WINDOW_TITLE = "Менеджер сценариев — Text Quest Engine";

    /** Начальная ширина окна. */
    private static final int WIDTH = 900;

    /** Начальная высота окна. */
    private static final int HEIGHT = 650;

    /**
     * Создаёт приложение «Менеджер сценариев».
     */
    public Main() {
    }

    /**
     * Точка входа для запуска из командной строки.
     *
     * @param args аргументы командной строки
     */
    public static void main(String[] args) {
        LOG.info("Запуск приложения Менеджер сценариев");
        ensureScenariosFolder();
        launch(args);
    }

    /**
     * Создаёт папку сценариев, если она не существует.
     */
    private static void ensureScenariosFolder() {
        Path folder = ScenarioLoader.defaultScenariosFolder();
        try {
            if (Files.notExists(folder)) {
                Files.createDirectories(folder);
                LOG.info("Создана папка сценариев: {}", folder.toAbsolutePath());
            }
        } catch (IOException e) {
            LOG.warn("Не удалось создать папку сценариев: {}", e.getMessage());
        }
    }

    @Override
    public void start(Stage primaryStage) {
        try {
            URL fxmlUrl = getClass().getResource("/quest.fxml");
            if (fxmlUrl == null) {
                throw new IOException("Не найден FXML-файл quest.fxml в ресурсах");
            }
            Parent root = FXMLLoader.load(fxmlUrl);
            Scene scene = new Scene(root, WIDTH, HEIGHT);
            URL cssUrl = getClass().getResource("/style.css");
            if (cssUrl != null) {
                scene.getStylesheets().add(cssUrl.toExternalForm());
            }
            primaryStage.setTitle(WINDOW_TITLE);
            primaryStage.setScene(scene);
            primaryStage.setMinWidth(700);
            primaryStage.setMinHeight(500);
            primaryStage.show();
            LOG.info("Главное окно отображено");
        } catch (IOException e) {
            LOG.fatal("Ошибка запуска приложения: {}", e.getMessage(), e);
            showErrorAndExit(e);
        }
    }

    /**
     * Выводит ошибку и завершает приложение.
     *
     * @param e исключение
     */
    private void showErrorAndExit(IOException e) {
        System.err.println("Не удалось запустить приложение: " + e.getMessage());
        e.printStackTrace();
        System.exit(1);
    }
}