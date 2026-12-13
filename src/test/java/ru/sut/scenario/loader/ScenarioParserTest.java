package ru.sut.scenario.loader;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import ru.sut.scenario.core.Choice;
import ru.sut.scenario.core.EndingType;
import ru.sut.scenario.core.Scenario;
import ru.sut.scenario.core.ScenarioNode;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Модульные тесты для {@link ScenarioParser}.
 * <p>
 * Проверяют корректный разбор валидного сценария, обработку ошибок
 * при невалидных файлах и поведение парсера на граничных случаях.
 * </p>
 *
 * @author Student
 */
@DisplayName("Тесты парсера сценариев")
class ScenarioParserTest {

    private ScenarioParser parser = new ScenarioParser();

    private Path resource(String name) throws URISyntaxException {
        return Paths.get(getClass().getResource(name).toURI());
    }

    @Test
    @DisplayName("Корректный разбор валидного сценария")
    void parseValidScenario() throws IOException, URISyntaxException {
        Scenario scenario = parser.parse(resource("/test_scenarios/valid/scenario.txt"));

        assertAll("Проверка метаданных",
            () -> assertEquals("Тестовый квест", scenario.getTitle()),
            () -> assertEquals("Сценарий для проверки парсера", scenario.getDescription()),
            () -> assertEquals("Тестировщик", scenario.getAuthor())
        );
        assertEquals(6, scenario.getNodeCount(), "Должно быть 6 узлов");
    }

    @Test
    @DisplayName("Стартовый узел определяется правильно")
    void parseStartNode() throws IOException, URISyntaxException {
        Scenario scenario = parser.parse(resource("/test_scenarios/valid/scenario.txt"));
        ScenarioNode start = scenario.getStartNode();
        assertEquals("start", start.getId());
        assertFalse(start.isEnding());
        assertEquals(2, start.getChoices().size());
    }

    @Test
    @DisplayName("Узлы с выдачей предметов разбираются корректно")
    void parseNodeWithItem() throws IOException, URISyntaxException {
        Scenario scenario = parser.parse(resource("/test_scenarios/valid/scenario.txt"));
        ScenarioNode right = scenario.getNode("right");
        assertEquals(List.of("sword"), right.getItemsGiven());
    }

    @Test
    @DisplayName("Условный выбор разбирается корректно")
    void parseConditionalChoice() throws IOException, URISyntaxException {
        Scenario scenario = parser.parse(resource("/test_scenarios/valid/scenario.txt"));
        ScenarioNode left = scenario.getNode("left");
        List<Choice> choices = left.getChoices();
        assertEquals(2, choices.size());
        Choice conditional = choices.stream()
            .filter(Choice::isConditional)
            .findFirst()
            .orElseThrow();
        assertEquals("sword", conditional.getRequiredItem());
        assertEquals("treasure", conditional.getTargetNodeId());
    }

    @Test
    @DisplayName("Концовки разбираются корректно")
    void parseEnding() throws IOException, URISyntaxException {
        Scenario scenario = parser.parse(resource("/test_scenarios/valid/scenario.txt"));
        ScenarioNode treasure = scenario.getNode("treasure");
        assertTrue(treasure.isEnding());
        assertEquals(EndingType.WIN, treasure.getEndingType());
        assertTrue(treasure.getChoices().isEmpty());
    }

    @Test
    @DisplayName("Ошибка при отсутствии title")
    void parseNoTitle() {
        ScenarioParseException ex = assertThrows(ScenarioParseException.class, () -> {
            parser.parse(Path.of("src/test/resources/test_scenarios/invalid_no_title.txt"));
        });
        assertTrue(ex.getMessage().contains("title"));
    }

    @Test
    @DisplayName("Ошибка при ссылке на несуществующий узел")
    void parseBrokenReference() {
        ScenarioParseException ex = assertThrows(ScenarioParseException.class, () -> {
            parser.parse(Path.of("src/test/resources/test_scenarios/invalid_broken_ref.txt"));
        });
        assertTrue(ex.getMessage().contains("несуществующий"));
    }

    @Test
    @DisplayName("Ошибка при пустом тексте выбора")
    void parseEmptyChoiceText() {
        List<String> lines = List.of(
            "title: T",
            "start: a",
            "[a]",
            "TEXT: текст",
            "CHOICE: -> b",
            "[b]",
            "TEXT: b",
            "END: neutral"
        );
        ScenarioParseException ex = assertThrows(
            ScenarioParseException.class,
            () -> parser.parseLines(lines, "test")
        );
        assertTrue(ex.getMessage().contains("Текст выбора пуст"));
    }

    @Test
    @DisplayName("Ошибка при неизвестном типе концовки")
    void parseUnknownEnding() {
        List<String> lines = List.of(
            "title: T",
            "start: a",
            "[a]",
            "TEXT: текст",
            "END: unknown"
        );
        ScenarioParseException ex = assertThrows(
            ScenarioParseException.class,
            () -> parser.parseLines(lines, "test")
        );
        assertTrue(ex.getMessage().contains("Неизвестный тип концовки"));
    }

    @Test
    @DisplayName("Парсер допускает комментарии и пустые строки")
    void parseWithComments() {
        List<String> lines = List.of(
            "# Это комментарий",
            "",
            "title: С комментариями",
            "# Ещё комментарий",
            "start: begin",
            "",
            "[begin]",
            "TEXT: Начало.",
            "END: neutral"
        );
        Scenario scenario = parser.parseLines(lines, "test");
        assertEquals("С комментариями", scenario.getTitle());
        assertEquals(1, scenario.getNodeCount());
    }

    @Test
    @DisplayName("Ошибка при дублирующемся идентификаторе узла")
    void parseDuplicateNodeId() {
        List<String> lines = List.of(
            "title: T",
            "start: a",
            "[a]",
            "TEXT: первый узел",
            "CHOICE: дальше -> b",
            "[b]",
            "TEXT: второй узел",
            "END: neutral",
            "[a]",
            "TEXT: дубликат"
        );
        ScenarioParseException ex = assertThrows(
            ScenarioParseException.class,
            () -> parser.parseLines(lines, "test")
        );
        assertTrue(ex.getMessage().contains("Повторяющийся идентификатор"));
    }
}