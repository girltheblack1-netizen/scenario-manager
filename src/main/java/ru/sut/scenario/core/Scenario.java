package ru.sut.scenario.core;

import java.util.Collections;
import java.util.Map;
import java.util.Objects;

/**
 * Сценарий текстового квеста.
 * <p>
 * Содержит метаданные (заголовок, описание, автор), начальный узел
 * и карту всех узлов по их идентификаторам.
 * </p>
 * <p>
 * После создания объект неизменяем. Карта узлов возвращается в виде
 * нередактируемого представления.
 * </p>
 *
 * @author Student
 */
public class Scenario {

    /** Заголовок сценария. */
    private final String title;

    /** Краткое описание сценария. */
    private final String description;

    /** Автор сценария. */
    private final String author;

    /** Идентификатор стартового узла. */
    private final String startNodeId;

    /** Карта узлов сценария: идентификатор → узел. */
    private final Map<String, ScenarioNode> nodes;

    /**
     * Создаёт сценарий.
     *
     * @param title       заголовок
     * @param description описание
     * @param author      автор
     * @param startNodeId идентификатор стартового узла
     * @param nodes       карта узлов
     */
    public Scenario(String title, String description, String author,
                    String startNodeId, Map<String, ScenarioNode> nodes) {
        this.title = Objects.requireNonNull(title, "Заголовок не может быть null");
        this.description = description == null ? "" : description;
        this.author = author == null ? "Неизвестен" : author;
        this.startNodeId = Objects.requireNonNull(startNodeId, "Стартовый узел не может быть null");
        this.nodes = Map.copyOf(nodes);
    }

    /**
     * Возвращает заголовок сценария.
     *
     * @return заголовок
     */
    public String getTitle() {
        return title;
    }

    /**
     * Возвращает описание сценария.
     *
     * @return описание
     */
    public String getDescription() {
        return description;
    }

    /**
     * Возвращает автора сценария.
     *
     * @return имя автора
     */
    public String getAuthor() {
        return author;
    }

    /**
     * Возвращает стартовый узел сценария.
     *
     * @return стартовый узел
     * @throws IllegalStateException если стартовый узел отсутствует в карте
     */
    public ScenarioNode getStartNode() {
        ScenarioNode start = nodes.get(startNodeId);
        if (start == null) {
            throw new IllegalStateException(
                "Стартовый узел '" + startNodeId + "' не найден в сценарии '" + title + "'");
        }
        return start;
    }

    /**
     * Возвращает узел по идентификатору.
     *
     * @param nodeId идентификатор узла
     * @return узел
     * @throws IllegalArgumentException если узел не найден
     */
    public ScenarioNode getNode(String nodeId) {
        ScenarioNode node = nodes.get(nodeId);
        if (node == null) {
            throw new IllegalArgumentException(
                "Узел '" + nodeId + "' не найден в сценарии '" + title + "'");
        }
        return node;
    }

    /**
     * Возвращает количество узлов в сценарии.
     *
     * @return число узлов
     */
    public int getNodeCount() {
        return nodes.size();
    }

    /**
     * Возвращает нередактируемую карту узлов.
     *
     * @return карта узлов
     */
    public Map<String, ScenarioNode> getNodes() {
        return Collections.unmodifiableMap(nodes);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Scenario scenario)) return false;
        return title.equals(scenario.title)
            && description.equals(scenario.description)
            && author.equals(scenario.author)
            && startNodeId.equals(scenario.startNodeId)
            && nodes.equals(scenario.nodes);
    }

    @Override
    public int hashCode() {
        return Objects.hash(title, description, author, startNodeId, nodes);
    }

    @Override
    public String toString() {
        return "Scenario[title='" + title + "', nodes=" + nodes.size() + "]";
    }
}
