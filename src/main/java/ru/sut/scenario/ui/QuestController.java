package ru.sut.scenario.ui;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.layout.VBox;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.sut.scenario.core.Choice;
import ru.sut.scenario.core.EndingType;
import ru.sut.scenario.core.GameEngine;
import ru.sut.scenario.core.ScenarioNode;
import ru.sut.scenario.loader.LoadedScenario;
import ru.sut.scenario.loader.ScenarioLoader;

import java.io.IOException;
import java.net.URL;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.ResourceBundle;

/**
 * Контроллер главного окна приложения.
 * <p>
 * Управляет переключением между экраном выбора сценария и экраном игры,
 * отображает список сценариев, текст текущего узла и варианты выбора,
 * обрабатывает выбор пользователя и переходы между узлами.
 * </p>
 * <p>
 * Все значимые действия логируются через log4j2.
 * </p>
 *
 * @author Student
 */
public class QuestController implements Initializable {

    private static final Logger LOG = LogManager.getLogger(QuestController.class);

    @FXML private ListView<LoadedScenario> scenarioListView;
    @FXML private Label scenarioDetailLabel;
    @FXML private Label statusLabel;
    @FXML private VBox selectionView;
    @FXML private VBox gameView;
    @FXML private Label scenarioTitleLabel;
    @FXML private Label inventoryLabel;
    @FXML private TextArea storyTextArea;
    @FXML private VBox choicesBox;

    /** Загрузчик сценариев. */
    private final ScenarioLoader loader = new ScenarioLoader();

    /** Движок игры. */
    private final GameEngine engine = new GameEngine();

    /** Список загруженных сценариев. */
    private List<LoadedScenario> loadedScenarios = List.of();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        LOG.info("Инициализация контроллера UI");
        scenarioListView.setCellFactory(list -> new ScenarioListCell());
        scenarioListView.getSelectionModel().selectedItemProperty()
            .addListener((obs, oldVal, newVal) -> showScenarioDetails(newVal));
        reloadScenarios();
    }

    /**
     * Перезагружает список сценариев из папки.
     */
    private void reloadScenarios() {
        Path folder = ScenarioLoader.defaultScenariosFolder();
        try {
            loadedScenarios = loader.loadAll(folder);
            scenarioListView.setItems(FXCollections.observableArrayList(loadedScenarios));
            statusLabel.setText("Загружено сценариев: " + loadedScenarios.size());
            LOG.info("Загружено сценариев: {}", loadedScenarios.size());
            if (loadedScenarios.isEmpty()) {
                statusLabel.setText("Сценарии не найдены. Добавьте файлы в папку: "
                    + folder.toAbsolutePath());
            }
        } catch (IOException e) {
            LOG.error("Ошибка загрузки сценариев из {}: {}", folder, e.getMessage());
            statusLabel.setText("Ошибка: " + e.getMessage());
            loadedScenarios = List.of();
            scenarioListView.setItems(FXCollections.observableArrayList());
        }
    }

    /**
     * Отображает детали выбранного сценария.
     *
     * @param scenario выбранный сценарий
     */
    private void showScenarioDetails(LoadedScenario scenario) {
        if (scenario == null) {
            scenarioDetailLabel.setText("");
            return;
        }
        String text = String.format("Жанр: %s | Сложность: %s | Время: %s%n%s",
            scenario.getAnnotation().getGenre(),
            scenario.getAnnotation().getDifficulty(),
            scenario.getAnnotation().getEstimatedTime(),
            scenario.getAnnotation().getShortDescription());
        scenarioDetailLabel.setText(text);
    }

    /**
     * Обработчик кнопки "Начать сценарий".
     */
    @FXML
    void onStartScenario() {
        LoadedScenario selected = scenarioListView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            statusLabel.setText("Выберите сценарий из списка");
            return;
        }
        startGame(selected);
    }

    /**
     * Обработчик кнопки "Обновить список".
     */
    @FXML
    void onRefreshScenarios() {
        reloadScenarios();
    }

    /**
     * Обработчик кнопки "Выйти в меню".
     */
    @FXML
    void onBackToMenu() {
        showSelectionView();
    }

    /**
     * Запускает выбранный сценарий.
     *
     * @param loaded загруженный сценарий
     */
    private void startGame(LoadedScenario loaded) {
        Objects.requireNonNull(loaded, "Сценарий не может быть null");
        LOG.info("Запуск сценария: {}", loaded.getScenario().getTitle());
        engine.start(loaded.getScenario());
        scenarioTitleLabel.setText(loaded.getScenario().getTitle());
        showGameView();
        renderCurrentNode();
    }

    /**
     * Отображает текущий узел: текст, инвентарь, варианты выбора.
     */
    private void renderCurrentNode() {
        ScenarioNode node = engine.getCurrentNode();
        storyTextArea.setText(node.getText());
        inventoryLabel.setText("Инвентарь: " + engine.getInventoryDisplay());
        choicesBox.getChildren().clear();
        if (engine.isFinished()) {
            renderEnding();
            return;
        }
        List<Choice> choices = engine.getAvailableChoices();
        if (choices.isEmpty()) {
            storyTextArea.appendText("\n\n(Нет доступных выборов)");
            return;
        }
        for (Choice choice : choices) {
            choicesBox.getChildren().add(createChoiceButton(choice));
        }
    }

    /**
     * Создаёт кнопку для варианта выбора.
     *
     * @param choice вариант
     * @return кнопка
     */
    private Button createChoiceButton(Choice choice) {
        Button btn = new Button(choice.getText());
        btn.getStyleClass().add("choice-button");
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setWrapText(true);
        btn.setOnAction(e -> handleChoice(choice));
        return btn;
    }

    /**
     * Обрабатывает выбор пользователя.
     *
     * @param choice выбранный вариант
     */
    private void handleChoice(Choice choice) {
        try {
            engine.makeChoice(choice);
            renderCurrentNode();
        } catch (IllegalArgumentException e) {
            LOG.warn("Недопустимый выбор: {}", e.getMessage());
            statusLabel.setText("Ошибка: " + e.getMessage());
        }
    }

    /**
     * Отображает сообщение о концовке.
     */
    private void renderEnding() {
        EndingType type = engine.getEndingType();
        String message = switch (type) {
            case WIN -> "\n\n=== ПОБЕДА! Вы успешно завершили сценарий. ===";
            case LOSE -> "\n\n=== ПОРАЖЕНИЕ. Попробуйте снова! ===";
            case NEUTRAL -> "\n\n=== Сценарий завершён. ===";
            default -> "";
        };
        storyTextArea.appendText(message);
        Button restart = new Button("Вернуться к списку сценариев");
        restart.getStyleClass().add("btn-primary");
        restart.setOnAction(e -> showSelectionView());
        choicesBox.getChildren().add(restart);
    }

    /**
     * Переключается на экран выбора сценария.
     */
    private void showSelectionView() {
        selectionView.setVisible(true);
        gameView.setVisible(false);
        statusLabel.setText("Готов к работе");
    }

    /**
     * Переключается на экран игры.
     */
    private void showGameView() {
        selectionView.setVisible(false);
        gameView.setVisible(true);
    }
}
