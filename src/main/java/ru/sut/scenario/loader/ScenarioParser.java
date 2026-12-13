package ru.sut.scenario.loader;

import ru.sut.scenario.core.Choice;
import ru.sut.scenario.core.EndingType;
import ru.sut.scenario.core.Scenario;
import ru.sut.scenario.core.ScenarioNode;

import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Парсер файлов сценариев.
 * <p>
 * Читает текстовый файл в собственном формате и строит объект {@link Scenario}.
 * </p>
 * <p>
 * Формат файла:
 * </p>
 * <pre>
 * # Комментарий
 * title: Заголовок сценария
 * description: Краткое описание
 * author: Имя автора
 * start: start_node_id
 *
 * [start_node_id]
 * TEXT: Текст, который видит пользователь.
 * CHOICE: Текст выбора -&gt; target_node
 * CHOICE_IF: item | Текст выбора -&gt; target_node
 * GIVE: item
 * END: win
 * </pre>
 * <p>
 * Поддерживаемые директивы в узле:
 * </p>
 * <ul>
 *   <li>{@code TEXT:} — текст узла</li>
 *   <li>{@code CHOICE:} — безусловный выбор, формат "текст -&gt; узел"</li>
 *   <li>{@code CHOICE_IF:} — условный выбор, формат "item | текст -&gt; узел"</li>
 *   <li>{@code GIVE:} — предмет, выдаваемый при входе в узел</li>
 *   <li>{@code END:} — концовка, значение win / lose / neutral</li>
 * </ul>
 *
 * @author Student
 */
public class ScenarioParser {

    private static final Logger LOG = LogManager.getLogger(ScenarioParser.class);

    /** Кодировка по умолчанию для чтения файлов. */
    private final Charset charset;

    /**
     * Создаёт парсер с кодировкой UTF-8.
     */
    public ScenarioParser() {
        this(StandardCharsets.UTF_8);
    }

    /**
     * Создаёт парсер с указанной кодировкой.
     *
     * @param charset кодировка чтения файлов
     */
    public ScenarioParser(Charset charset) {
        this.charset = charset;
    }

    /**
     * Разбирает файл сценария и возвращает объект {@link Scenario}.
     *
     * @param file путь к файлу сценария
     * @return объект сценария
     * @throws ScenarioParseException при ошибке формата
     * @throws IOException            при ошибке чтения файла
     */
    public Scenario parse(Path file) throws IOException {
        List<String> lines = Files.readAllLines(file, charset);
        return parseLines(lines, file.toString());
    }

    /**
     * Разбирает список строк как содержимое сценария.
     *
     * @param lines     строки файла
     * @param sourceName имя источника (для сообщений об ошибках)
     * @return объект сценария
     * @throws ScenarioParseException при ошибке формата
     */
    Scenario parseLines(List<String> lines, String sourceName) {
        ParseContext ctx = new ParseContext(sourceName);
        for (int i = 0; i < lines.size(); i++) {
            ctx.lineNumber = i + 1;
            String raw = lines.get(i);
            String line = raw.trim();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            if (isNodeHeader(line)) {
                ctx.startNode(line);
            } else if (ctx.isInNode()) {
                ctx.parseDirective(line);
            } else {
                ctx.parseMetadata(line);
            }
        }
        return ctx.build();
    }

    /**
     * Проверяет, является ли строка заголовком узла.
     *
     * @param line строка
     * @return {@code true}, если строка имеет формат [id]
     */
    private boolean isNodeHeader(String line) {
        return line.startsWith("[") && line.endsWith("]") && line.length() > 2;
    }

    /**
     * Извлекает идентификатор узла из заголовка.
     *
     * @param header строка вида [id]
     * @return идентификатор
     */
    private String extractNodeId(String header) {
        return header.substring(1, header.length() - 1).trim();
    }

    /**
     * Внутренний контекст парсера для хранения промежуточного состояния.
     */
    private final class ParseContext {
        final String source;
        int lineNumber;
        String title;
        String description = "";
        String author = "Неизвестен";
        String startNodeId;
        final Map<String, ScenarioNode> nodes = new HashMap<>();
        String currentNodeId;
        String currentText;
        List<Choice> currentChoices;
        List<String> currentItems;
        EndingType currentEnding = EndingType.NONE;

        ParseContext(String source) {
            this.source = source;
        }

        boolean isInNode() {
            return currentNodeId != null;
        }

        void startNode(String header) {
            finalizeNode();
            currentNodeId = extractNodeId(header);
            if (nodes.containsKey(currentNodeId)) {
                throw new ScenarioParseException(
                    "Повторяющийся идентификатор узла '" + currentNodeId + "'",
                    lineNumber);
            }
            currentText = null;
            currentChoices = new ArrayList<>();
            currentItems = new ArrayList<>();
            currentEnding = EndingType.NONE;
            if (startNodeId == null) {
                startNodeId = currentNodeId;
            }
        }

        void parseMetadata(String line) {
            int colon = line.indexOf(':');
            if (colon < 0) {
                throw new ScenarioParseException(
                    "Ожидалась директива метаданных 'ключ: значение', получено: " + line,
                    lineNumber);
            }
            String key = line.substring(0, colon).trim().toLowerCase();
            String value = line.substring(colon + 1).trim();
            switch (key) {
                case "title" -> title = value;
                case "description" -> description = value;
                case "author" -> author = value;
                case "start" -> startNodeId = value;
                default -> LOG.debug(() ->
                    "Неизвестная метаданная '" + key + "' в " + source + ":" + lineNumber);
            }
        }

        void parseDirective(String line) {
            int colon = line.indexOf(':');
            if (colon < 0) {
                throw new ScenarioParseException(
                    "Ожидалась директива 'KEY: value', получено: " + line, lineNumber);
            }
            String key = line.substring(0, colon).trim().toUpperCase();
            String value = line.substring(colon + 1).trim();
            switch (key) {
                case "TEXT" -> currentText = value;
                case "CHOICE" -> currentChoices.add(parseChoice(value, null));
                case "CHOICE_IF" -> {
                    ParsedChoice pc = parseConditionalChoice(value);
                    currentChoices.add(parseChoice(pc.text(), pc.requiredItem()));
                }
                case "GIVE" -> currentItems.add(value);
                case "END" -> currentEnding = parseEnding(value);
                default -> throw new ScenarioParseException(
                    "Неизвестная директива '" + key + "' в узле", lineNumber);
            }
        }

        private Choice parseChoice(String value, String requiredItem) {
            int arrow = value.indexOf("->");
            if (arrow < 0) {
                throw new ScenarioParseException(
                    "Выбор должен содержать '->': " + value, lineNumber);
            }
            String choiceText = value.substring(0, arrow).trim();
            String target = value.substring(arrow + 2).trim();
            if (choiceText.isEmpty()) {
                throw new ScenarioParseException("Текст выбора пуст: " + value, lineNumber);
            }
            if (target.isEmpty()) {
                throw new ScenarioParseException("Целевой узел пуст: " + value, lineNumber);
            }
            return new Choice(choiceText, target, requiredItem);
        }

        private ParsedChoice parseConditionalChoice(String value) {
            int pipe = value.indexOf('|');
            if (pipe < 0) {
                throw new ScenarioParseException(
                    "CHOICE_IF должен содержать '|': " + value, lineNumber);
            }
            String item = value.substring(0, pipe).trim();
            String rest = value.substring(pipe + 1).trim();
            return new ParsedChoice(item, rest);
        }

        private EndingType parseEnding(String value) {
            return switch (value.toLowerCase()) {
                case "win" -> EndingType.WIN;
                case "lose" -> EndingType.LOSE;
                case "neutral" -> EndingType.NEUTRAL;
                default -> throw new ScenarioParseException(
                    "Неизвестный тип концовки '" + value
                        + "'. Допустимо: win, lose, neutral", lineNumber);
            };
        }

        void finalizeNode() {
            if (currentNodeId == null) {
                return;
            }
            if (currentText == null) {
                throw new ScenarioParseException(
                    "Узел '" + currentNodeId + "' не содержит TEXT", lineNumber);
            }
            if (currentEnding == EndingType.NONE && currentChoices.isEmpty()) {
                throw new ScenarioParseException(
                    "Узел '" + currentNodeId + "' не содержит выборов и не является концовкой",
                    lineNumber);
            }
            nodes.put(currentNodeId, new ScenarioNode(
                currentNodeId, currentText, currentChoices, currentItems, currentEnding));
        }

        Scenario build() {
            finalizeNode();
            if (title == null || title.isBlank()) {
                throw new ScenarioParseException(
                    "Сценарий не содержит метаданных title", lineNumber);
            }
            if (startNodeId == null) {
                throw new ScenarioParseException("Сценарий не содержит стартового узла", lineNumber);
            }
            if (!nodes.containsKey(startNodeId)) {
                throw new ScenarioParseException(
                    "Стартовый узел '" + startNodeId + "' не существует", lineNumber);
            }
            validateReferences();
            LOG.debug("Сценарий '{}' разобран: {} узлов", title, nodes.size());
            return new Scenario(title, description, author, startNodeId, nodes);
        }

        private void validateReferences() {
            nodes.forEach((id, node) -> {
                for (Choice choice : node.getChoices()) {
                    String target = choice.getTargetNodeId();
                    if (!nodes.containsKey(target)) {
                        throw new ScenarioParseException(
                            "Узел '" + id + "' ссылается на несуществующий узел '" + target + "'",
                            lineNumber);
                    }
                }
            });
        }
    }

    /** Промежуточное значение разобранного условного выбора. */
    private record ParsedChoice(String requiredItem, String text) {}
}