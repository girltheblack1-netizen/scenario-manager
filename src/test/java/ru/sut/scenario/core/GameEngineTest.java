package ru.sut.scenario.core;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Модульные тесты для {@link GameEngine}.
 * <p>
 * Проверяют запуск сценария, переходы между узлами, выдачу предметов,
 * условные выборы и обработку концовок.
 * </p>
 *
 * @author Student
 */
@DisplayName("Тесты движка игры")
class GameEngineTest {

    private Scenario buildTestScenario() {
        Map<String, ScenarioNode> nodes = Map.of(
            "start", new ScenarioNode("start", "Начало", List.of(
                new Choice("Идти в лес", "forest"),
                new Choice("Взять меч", "sword_room")
            ), List.of(), EndingType.NONE),
            "sword_room", new ScenarioNode("sword_room", "Вы нашли меч",
                List.of(new Choice("Назад", "start")),
                List.of("sword"), EndingType.NONE),
            "forest", new ScenarioNode("forest", "Перед вами дракон", List.of(
                new Choice("Сражаться", "fight", "sword"),
                new Choice("Бежать", "start")
            ), List.of(), EndingType.NONE),
            "fight", new ScenarioNode("fight", "Вы победили!",
                List.of(), List.of(), EndingType.WIN)
        );
        return new Scenario("Тест", "Описание", "Автор", "start", nodes);
    }

    @Test
    @DisplayName("Запуск сценария устанавливает стартовый узел")
    void startSetsStartNode() {
        GameEngine engine = new GameEngine();
        Scenario scenario = buildTestScenario();
        engine.start(scenario);

        assertEquals("start", engine.getCurrentNode().getId());
        assertFalse(engine.isFinished());
        assertEquals(EndingType.NONE, engine.getEndingType());
    }

    @Test
    @DisplayName("Выбор переводит к целевому узлу")
    void choiceTransitions() {
        GameEngine engine = new GameEngine();
        engine.start(buildTestScenario());

        Choice goForest = engine.getAvailableChoices().stream()
            .filter(c -> c.getText().equals("Идти в лес"))
            .findFirst().orElseThrow();
        engine.makeChoice(goForest);

        assertEquals("forest", engine.getCurrentNode().getId());
    }

    @Test
    @DisplayName("Предмет выдаётся при входе в узел")
    void itemGivenOnEnter() {
        GameEngine engine = new GameEngine();
        engine.start(buildTestScenario());

        Choice takeSword = engine.getAvailableChoices().stream()
            .filter(c -> c.getText().equals("Взять меч"))
            .findFirst().orElseThrow();
        engine.makeChoice(takeSword);

        assertTrue(engine.getInventory().contains("sword"));
    }

    @Test
    @DisplayName("Условный выбор недоступен без нужного предмета")
    void conditionalChoiceHiddenWithoutItem() {
        GameEngine engine = new GameEngine();
        engine.start(buildTestScenario());

        Choice goForest = engine.getAvailableChoices().stream()
            .filter(c -> c.getText().equals("Идти в лес"))
            .findFirst().orElseThrow();
        engine.makeChoice(goForest);

        List<Choice> available = engine.getAvailableChoices();
        assertFalse(available.stream().anyMatch(Choice::isConditional),
            "Без меча условный выбор 'Сражаться' не должен быть доступен");
    }

    @Test
    @DisplayName("Условный выбор доступен с нужным предметом")
    void conditionalChoiceAvailableWithItem() {
        GameEngine engine = new GameEngine();
        engine.start(buildTestScenario());

        engine.makeChoice(engine.getAvailableChoices().stream()
            .filter(c -> c.getText().equals("Взять меч"))
            .findFirst().orElseThrow());
        engine.makeChoice(engine.getAvailableChoices().stream()
            .filter(c -> c.getText().equals("Назад"))
            .findFirst().orElseThrow());
        engine.makeChoice(engine.getAvailableChoices().stream()
            .filter(c -> c.getText().equals("Идти в лес"))
            .findFirst().orElseThrow());

        List<Choice> available = engine.getAvailableChoices();
        assertTrue(available.stream().anyMatch(Choice::isConditional),
            "С мечом условный выбор должен быть доступен");
    }

    @Test
    @DisplayName("Победная концовка завершает игру")
    void winEndingFinishesGame() {
        GameEngine engine = new GameEngine();
        engine.start(buildTestScenario());

        engine.makeChoice(engine.getAvailableChoices().stream()
            .filter(c -> c.getText().equals("Взять меч"))
            .findFirst().orElseThrow());
        engine.makeChoice(engine.getAvailableChoices().stream()
            .filter(c -> c.getText().equals("Назад"))
            .findFirst().orElseThrow());
        engine.makeChoice(engine.getAvailableChoices().stream()
            .filter(c -> c.getText().equals("Идти в лес"))
            .findFirst().orElseThrow());
        engine.makeChoice(engine.getAvailableChoices().stream()
            .filter(c -> c.getText().equals("Сражаться"))
            .findFirst().orElseThrow());

        assertTrue(engine.isFinished());
        assertEquals(EndingType.WIN, engine.getEndingType());
    }

    @Test
    @DisplayName("Выброс исключения при выборе после завершения игры")
    void choiceAfterFinishThrows() {
        GameEngine engine = new GameEngine();
        engine.start(buildTestScenario());

        engine.makeChoice(engine.getAvailableChoices().stream()
            .filter(c -> c.getText().equals("Взять меч"))
            .findFirst().orElseThrow());
        engine.makeChoice(engine.getAvailableChoices().stream()
            .filter(c -> c.getText().equals("Назад"))
            .findFirst().orElseThrow());
        engine.makeChoice(engine.getAvailableChoices().stream()
            .filter(c -> c.getText().equals("Идти в лес"))
            .findFirst().orElseThrow());
        engine.makeChoice(engine.getAvailableChoices().stream()
            .filter(c -> c.getText().equals("Сражаться"))
            .findFirst().orElseThrow());

        assertThrows(IllegalStateException.class,
            () -> engine.makeChoice(new Choice("Что-то", "start")));
    }

    @Test
    @DisplayName("Отображение инвентаря корректно для пустого и непустого")
    void inventoryDisplay() {
        GameEngine engine = new GameEngine();
        engine.start(buildTestScenario());

        assertEquals("пусто", engine.getInventoryDisplay());

        engine.makeChoice(engine.getAvailableChoices().stream()
            .filter(c -> c.getText().equals("Взять меч"))
            .findFirst().orElseThrow());

        assertEquals("sword", engine.getInventoryDisplay());
    }

    @Test
    @DisplayName("Исключение при доступе к узлу до запуска сценария")
    void getNodeBeforeStartThrows() {
        GameEngine engine = new GameEngine();
        assertThrows(IllegalStateException.class, engine::getCurrentNode);
    }
}
