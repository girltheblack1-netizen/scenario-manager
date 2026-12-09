package ru.sut.scenario.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Узел сценария — один шаг интерактивного повествования.
 * <p>
 * Содержит текст, который отображается пользователю при входе в узел,
 * список вариантов выбора, а также побочные эффекты: выдаваемые предметы
 * и признак концовки.
 * </p>
 * <p>
 * Узел является неизменяемым после создания: все коллекции возвращаются
 * в виде нередактируемых представлений.
 * </p>
 *
 * @author Student
 */
public class ScenarioNode {

    /** Идентификатор узла, уникальный в рамках сценария. */
    private final String id;

    /** Текст узла, отображаемый пользователю. */
    private final String text;

    /** Варианты выбора, доступные из узла. */
    private final List<Choice> choices;

    /** Предметы, выдаваемые пользователю при входе в узел. */
    private final List<String> itemsGiven;

    /** Тип концовки. {@link EndingType#NONE} — если узел не завершает игру. */
    private final EndingType endingType;

    /**
     * Создаёт узел сценария.
     *
     * @param id          идентификатор узла
     * @param text        текст узла
     * @param choices     список вариантов выбора
     * @param itemsGiven  список выдаваемых предметов
     * @param endingType  тип концовки
     */
    public ScenarioNode(String id, String text, List<Choice> choices,
                        List<String> itemsGiven, EndingType endingType) {
        this.id = Objects.requireNonNull(id, "Идентификатор узла не может быть null");
        this.text = Objects.requireNonNull(text, "Текст узла не может быть null");
        this.endingType = Objects.requireNonNull(endingType, "Тип концовки не может быть null");
        this.choices = List.copyOf(choices);
        this.itemsGiven = itemsGiven == null ? List.of() : List.copyOf(itemsGiven);
    }

    /**
     * Возвращает идентификатор узла.
     *
     * @return идентификатор
     */
    public String getId() {
        return id;
    }

    /**
     * Возвращает текст узла.
     *
     * @return текст
     */
    public String getText() {
        return text;
    }

    /**
     * Возвращает нередактируемый список вариантов выбора.
     *
     * @return список выборов
     */
    public List<Choice> getChoices() {
        return choices;
    }

    /**
     * Возвращает нередактируемый список выдаваемых предметов.
     *
     * @return список предметов
     */
    public List<String> getItemsGiven() {
        return itemsGiven;
    }

    /**
     * Возвращает тип концовки узла.
     *
     * @return тип концовки
     */
    public EndingType getEndingType() {
        return endingType;
    }

    /**
     * Проверяет, является ли узел концовкой.
     *
     * @return {@code true}, если узел завершает игру
     */
    public boolean isEnding() {
        return endingType != EndingType.NONE;
    }

    /**
     * Возвращает только те выборы, которые доступны при заданном инвентаре.
     * Использует Stream API — требование 4.6.
     *
     * @param inventory текущий инвентарь пользователя
     * @return отфильтрованный список выборов
     */
    public List<Choice> getAvailableChoices(List<String> inventory) {
        return choices.stream()
            .filter(c -> !c.isConditional() || inventory.contains(c.getRequiredItem()))
            .toList();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ScenarioNode node)) return false;
        return id.equals(node.id)
            && text.equals(node.text)
            && choices.equals(node.choices)
            && itemsGiven.equals(node.itemsGiven)
            && endingType == node.endingType;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, text, choices, itemsGiven, endingType);
    }

    @Override
    public String toString() {
        return "ScenarioNode[id=" + id + ", choices=" + choices.size()
            + ", ending=" + endingType + "]";
    }
}
