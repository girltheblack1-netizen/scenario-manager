package ru.sut.scenario.loader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

/**
 * Аннотация сценария — дополнительные метаданные для отображения в списке.
 * <p>
 * Читается из файла {@code description.meta}, который сопровождает файл
 * сценария. Содержит человекочитаемое краткое описание, жанр, сложность
 * и оценочное время прохождения.
 * </p>
 * <p>
 * Файл аннотации не является обязательным: если он отсутствует,
 * используются значения по умолчанию.
 * </p>
 *
 * @author Student
 */
public class ScenarioAnnotation {

    /** Имя файла аннотации. */
    public static final String FILE_NAME = "description.meta";

    private final String shortDescription;
    private final String genre;
    private final String difficulty;
    private final String estimatedTime;

    /**
     * Создаёт аннотацию с указанными значениями.
     *
     * @param shortDescription краткое описание
     * @param genre            жанр
     * @param difficulty       сложность
     * @param estimatedTime    оценочное время
     */
    public ScenarioAnnotation(String shortDescription, String genre,
                              String difficulty, String estimatedTime) {
        this.shortDescription = shortDescription == null ? "" : shortDescription;
        this.genre = genre == null ? "Не указан" : genre;
        this.difficulty = difficulty == null ? "Не указана" : difficulty;
        this.estimatedTime = estimatedTime == null ? "Не указано" : estimatedTime;
    }

    /**
     * Аннотация по умолчанию.
     *
     * @return аннотация с пустыми значениями
     */
    public static ScenarioAnnotation defaultAnnotation() {
        return new ScenarioAnnotation("", "Не указан", "Не указана", "Не указано");
    }

    /**
     * Читает аннотацию из файла.
     * <p>
     * Формат файла: строки вида "ключ: значение".
     * Поддерживаемые ключи: short_desc, genre, difficulty, estimated_time.
     * </p>
     *
     * @param file путь к файлу аннотации
     * @return объект аннотации
     * @throws IOException при ошибке чтения
     */
    public static ScenarioAnnotation read(Path file) throws IOException {
        String shortDesc = "";
        String genre = "Не указан";
        String difficulty = "Не указана";
        String estimatedTime = "Не указано";
        for (String raw : Files.readAllLines(file, StandardCharsets.UTF_8)) {
            String line = raw.trim();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            int colon = line.indexOf(':');
            if (colon < 0) {
                continue;
            }
            String key = line.substring(0, colon).trim().toLowerCase();
            String value = line.substring(colon + 1).trim();
            switch (key) {
                case "short_desc" -> shortDesc = value;
                case "genre" -> genre = value;
                case "difficulty" -> difficulty = value;
                case "estimated_time" -> estimatedTime = value;
                default -> { /* игнорируем неизвестные ключи */ }
            }
        }
        return new ScenarioAnnotation(shortDesc, genre, difficulty, estimatedTime);
    }

    /**
     * Пытается прочитать аннотацию из файла, при ошибке возвращает значение по умолчанию.
     *
     * @param file путь к файлу
     * @return аннотация (возможно, по умолчанию)
     */
    public static ScenarioAnnotation readOrDefault(Path file) {
        if (file == null || !Files.exists(file)) {
            return defaultAnnotation();
        }
        try {
            return read(file);
        } catch (IOException e) {
            return defaultAnnotation();
        }
    }

    /**
     * Возвращает краткое описание.
     *
     * @return краткое описание
     */
    public String getShortDescription() {
        return shortDescription;
    }

    /**
     * Возвращает жанр.
     *
     * @return жанр
     */
    public String getGenre() {
        return genre;
    }

    /**
     * Возвращает сложность.
     *
     * @return сложность
     */
    public String getDifficulty() {
        return difficulty;
    }

    /**
     * Возвращает оценочное время прохождения.
     *
     * @return оценочное время
     */
    public String getEstimatedTime() {
        return estimatedTime;
    }

    @Override
    public String toString() {
        return String.format("Аннотация[жанр=%s, сложность=%s, время=%s]",
            genre, difficulty, estimatedTime);
    }
}
