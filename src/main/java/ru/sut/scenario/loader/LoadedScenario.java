package ru.sut.scenario.loader;

import ru.sut.scenario.core.Scenario;

import java.nio.file.Path;
import java.util.Objects;

/**
 * Результат загрузки сценария: объект сценария + аннотация + путь к файлу.
 * <p>
 * Используется в UI для отображения списка доступных сценариев
 * с дополнительной информацией (жанр, сложность).
 * </p>
 *
 * @author Student
 */
public class LoadedScenario {

    private final Scenario scenario;
    private final ScenarioAnnotation annotation;
    private final Path sourceFile;

    /**
     * Создаёт результат загрузки.
     *
     * @param scenario   объект сценария
     * @param annotation аннотация
     * @param sourceFile путь к исходному файлу
     */
    public LoadedScenario(Scenario scenario, ScenarioAnnotation annotation, Path sourceFile) {
        this.scenario = Objects.requireNonNull(scenario, "Сценарий не может быть null");
        this.annotation = annotation == null
            ? ScenarioAnnotation.defaultAnnotation() : annotation;
        this.sourceFile = sourceFile;
    }

    /**
     * Возвращает объект сценария.
     *
     * @return сценарий
     */
    public Scenario getScenario() {
        return scenario;
    }

    /**
     * Возвращает аннотацию сценария.
     *
     * @return аннотация
     */
    public ScenarioAnnotation getAnnotation() {
        return annotation;
    }

    /**
     * Возвращает путь к файлу сценария.
     *
     * @return путь
     */
    public Path getSourceFile() {
        return sourceFile;
    }

    @Override
    public String toString() {
        return scenario.getTitle() + " — " + annotation.getGenre();
    }
}
