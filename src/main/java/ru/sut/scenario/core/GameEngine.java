package ru.sut.scenario.core;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Движок выполнения сценария.
 * <p>
 * Управляет текущим состоянием игры: текущим узлом, инвентарём пользователя,
 * признаком завершения. Обрабатывает выбор пользователя, переходит к целевому
 * узлу, выдаёт предметы и определяет концовку.
 * </p>
 * <p>
 * Все ключевые действия логируются через log4j2 — требование 4.1.
 * </p>
 *
 * @author Student
 */
public class GameEngine {

    private static final Logger LOG = LogManager.getLogger(GameEngine.class);

    /** Текущий исполняемый сценарий. */
    private Scenario scenario;

    /** Текущий узел. */
    private ScenarioNode currentNode;

    /** Инвентарь пользователя. */
    private final List<String> inventory = new ArrayList<>();

    /** Признак завершения игры. */
    private boolean finished;

    /**
     * Создаёт движок игры.
     * Начальное состояние: сценарий не запущен, инвентарь пуст.
     */
    public GameEngine() {
    }

    /**
     * Запускает указанный сценарий.
     * <p>
     * Сбрасывает инвентарь, переходит к стартовому узлу, выдаёт стартовые
     * предметы и проверяет, не является ли стартовый узел концовкой.
     * </p>
     *
     * @param scenario сценарий для запуска
     */
    public void start(Scenario scenario) {
        this.scenario = Objects.requireNonNull(scenario, "Сценарий не может быть null");
        this.inventory.clear();
        this.finished = false;
        ScenarioNode start = scenario.getStartNode();
        enterNode(start);
        LOG.info("Сценарий '{}' запущен. Стартовый узел: '{}'",
            scenario.getTitle(), start.getId());
    }

    /**
     * Обрабатывает выбор пользователя.
     * <p>
     * Проверяет, что выбор доступен (если условный — что предмет есть),
     * переходит к целевому узлу.
     * </p>
     *
     * @param choice выбранный вариант
     * @throws IllegalStateException если игра уже завершена
     * @throws IllegalArgumentException если выбор недоступен
     */
    public void makeChoice(Choice choice) {
        if (finished) {
            throw new IllegalStateException("Игра уже завершена, выбор невозможен");
        }
        Objects.requireNonNull(choice, "Выбор не может быть null");
        List<Choice> available = currentNode.getAvailableChoices(inventory);
        if (!available.contains(choice)) {
            throw new IllegalArgumentException(
                "Выбор недоступен: " + choice.getText());
        }
        LOG.debug("Выбор пользователя: '{}' -> узел '{}'",
            choice.getText(), choice.getTargetNodeId());
        ScenarioNode target = scenario.getNode(choice.getTargetNodeId());
        enterNode(target);
    }

    /**
     * Вход в узел: выдаёт предметы, проверяет концовку.
     *
     * @param node целевой узел
     */
    private void enterNode(ScenarioNode node) {
        this.currentNode = node;
        if (!node.getItemsGiven().isEmpty()) {
            inventory.addAll(node.getItemsGiven());
            LOG.info("Получены предметы: {} (инвентарь: {})",
                node.getItemsGiven(), inventory);
        }
        if (node.isEnding()) {
            finished = true;
            LOG.info("Сценарий завершён. Концовка: {}", node.getEndingType());
        }
    }

    /**
     * Возвращает текущий узел.
     *
     * @return текущий узел
     * @throws IllegalStateException если сценарий не запущен
     */
    public ScenarioNode getCurrentNode() {
        if (currentNode == null) {
            throw new IllegalStateException("Сценарий не запущен");
        }
        return currentNode;
    }

    /**
     * Возвращает варианты выбора, доступные на текущем узле с учётом инвентаря.
     *
     * @return список доступных выборов
     */
    public List<Choice> getAvailableChoices() {
        if (currentNode == null) {
            return List.of();
        }
        return currentNode.getAvailableChoices(inventory);
    }

    /**
     * Возвращает нередактируемый инвентарь пользователя.
     *
     * @return список предметов
     */
    public List<String> getInventory() {
        return Collections.unmodifiableList(inventory);
    }

    /**
     * Проверяет, завершена ли игра.
     *
     * @return {@code true}, если достигнута концовка
     */
    public boolean isFinished() {
        return finished;
    }

    /**
     * Возвращает тип концовки текущего узла.
     *
     * @return тип концовки или {@link EndingType#NONE}, если игра не завершена
     */
    public EndingType getEndingType() {
        return currentNode == null ? EndingType.NONE : currentNode.getEndingType();
    }

    /**
     * Возвращает текущий сценарий.
     *
     * @return сценарий или {@code null}, если не запущен
     */
    public Scenario getScenario() {
        return scenario;
    }

    /**
     * Возвращает строковое представление инвентаря для отображения.
     * Использует Stream API — требование 4.6.
     *
     * @return строка инвентаря
     */
    public String getInventoryDisplay() {
        if (inventory.isEmpty()) {
            return "пусто";
        }
        return String.join(", ", inventory.stream().distinct().toList());
    }
}