package ru.sut.scenario.core;

import java.util.Objects;

/**
 * Вариант выбора в узле сценария.
 * <p>
 * Представляет один вариант ответа, который пользователь может выбрать
 * на текущем шаге сценария. Каждый выбор ведёт к целевому узлу.
 * </p>
 * <p>
 * Выбор может быть условным: если поле {@link #requiredItem} не равно {@code null},
 * данный вариант отображается только если у пользователя есть указанный предмет
 * в инвентаре.
 * </p>
 *
 * @author Student
 */
public class Choice {

    /** Текст варианта выбора, отображаемый пользователю. */
    private final String text;

    /** Идентификатор целевого узла, к которому ведёт выбор. */
    private final String targetNodeId;

    /**
     * Предмет, необходимый для отображения варианта.
     * {@code null}, если выбор доступен всегда.
     */
    private final String requiredItem;

    /**
     * Создаёт безусловный выбор.
     *
     * @param text         текст варианта, не {@code null}
     * @param targetNodeId идентификатор целевого узла, не {@code null}
     */
    public Choice(String text, String targetNodeId) {
        this(text, targetNodeId, null);
    }

    /**
     * Создаёт выбор с возможным условием наличия предмета.
     *
     * @param text         текст варианта, не {@code null}
     * @param targetNodeId идентификатор целевого узла, не {@code null}
     * @param requiredItem предмет, нужный для отображения, или {@code null}
     */
    public Choice(String text, String targetNodeId, String requiredItem) {
        this.text = Objects.requireNonNull(text, "Текст выбора не может быть null");
        this.targetNodeId = Objects.requireNonNull(targetNodeId, "Целевой узел не может быть null");
        this.requiredItem = requiredItem;
    }

    /**
     * Возвращает текст варианта выбора.
     *
     * @return текст варианта
     */
    public String getText() {
        return text;
    }

    /**
     * Возвращает идентификатор целевого узла.
     *
     * @return идентификатор узла
     */
    public String getTargetNodeId() {
        return targetNodeId;
    }

    /**
     * Возвращает предмет, требуемый для отображения выбора.
     *
     * @return предмет или {@code null}, если выбор безусловный
     */
    public String getRequiredItem() {
        return requiredItem;
    }

    /**
     * Проверяет, является ли выбор условным.
     *
     * @return {@code true}, если для выбора нужен предмет
     */
    public boolean isConditional() {
        return requiredItem != null;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Choice choice)) return false;
        return text.equals(choice.text)
            && targetNodeId.equals(choice.targetNodeId)
            && Objects.equals(requiredItem, choice.requiredItem);
    }

    @Override
    public int hashCode() {
        return Objects.hash(text, targetNodeId, requiredItem);
    }

    @Override
    public String toString() {
        return requiredItem == null
            ? "Choice[text='" + text + "', -> " + targetNodeId + "]"
            : "Choice[text='" + text + "', -> " + targetNodeId + ", needs=" + requiredItem + "]";
    }
}
