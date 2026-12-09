package ru.sut.scenario.loader;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import ru.sut.scenario.core.Scenario;


import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Модульные тесты для {@link ScenarioLoader}.
 * <p>
 * Проверяют загрузку сценариев из временной директории, обработку
 * невалидных файлов и поведение при пустой папке.
 * </p>
 *
 * @author Student
 */
@DisplayName("Тесты загрузчика сценариев")
class ScenarioLoaderTest {

    @TempDir
    Path tempDir;

    private void writeScenario(Path folder, String name, String content) throws IOException {
        Path scenarioDir = folder.resolve(name);
        Files.createDirectories(scenarioDir);
        Files.writeString(scenarioDir.resolve("scenario.txt"), content);
    }

    @Test
    @DisplayName("Загрузка одного сценария из поддиректории")
    void loadSingleScenario() throws IOException {
        writeScenario(tempDir, "quest1", """
            title: Квест 1
            description: Первый
            start: start

            [start]
            TEXT: Начало.
            END: neutral
            """);

        ScenarioLoader loader = new ScenarioLoader();
        List<LoadedScenario> result = loader.loadAll(tempDir);

        assertEquals(1, result.size());
        assertEquals("Квест 1", result.get(0).getScenario().getTitle());
    }

    @Test
    @DisplayName("Загрузка нескольких сценариев с сортировкой по заголовку")
    void loadMultipleSorted() throws IOException {
        writeScenario(tempDir, "b_quest", """
            title: Берёзовый квест
            start: s
            [s]
            TEXT: x
            END: neutral
            """);
        writeScenario(tempDir, "a_quest", """
            title: Абрикосовый квест
            start: s
            [s]
            TEXT: x
            END: neutral
            """);

        ScenarioLoader loader = new ScenarioLoader();
        List<LoadedScenario> result = loader.loadAll(tempDir);

        assertEquals(2, result.size());
        assertEquals("Абрикосовый квест", result.get(0).getScenario().getTitle());
        assertEquals("Берёзовый квест", result.get(1).getScenario().getTitle());
    }

    @Test
    @DisplayName("Невалидный сценарий пропускается, остальные загружаются")
    void loadSkipsInvalid() throws IOException {
        writeScenario(tempDir, "good", """
            title: Хороший
            start: s
            [s]
            TEXT: ok
            END: neutral
            """);
        writeScenario(tempDir, "bad", """
            start: missing
            """);

        ScenarioLoader loader = new ScenarioLoader();
        List<LoadedScenario> result = loader.loadAll(tempDir);

        assertEquals(1, result.size());
        assertEquals("Хороший", result.get(0).getScenario().getTitle());
    }

    @Test
    @DisplayName("Пустая папка возвращает пустой список")
    void loadEmpty() throws IOException {
        ScenarioLoader loader = new ScenarioLoader();
        List<LoadedScenario> result = loader.loadAll(tempDir);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("Ошибка при отсутствии папки")
    void loadMissingFolder() {
        ScenarioLoader loader = new ScenarioLoader();
        Path missing = tempDir.resolve("nonexistent");
        assertThrows(IOException.class, () -> loader.loadAll(missing));
    }

    @Test
    @DisplayName("Загрузка отдельного .txt файла")
    void loadStandaloneFile() throws IOException {
        Files.writeString(tempDir.resolve("standalone.txt"), """
            title: Отдельный
            start: s
            [s]
            TEXT: один
            END: neutral
            """);

        ScenarioLoader loader = new ScenarioLoader();
        List<LoadedScenario> result = loader.loadAll(tempDir);

        assertEquals(1, result.size());
        assertEquals("Отдельный", result.get(0).getScenario().getTitle());
    }

    @Test
    @DisplayName("Аннотация загружается из description.meta")
    void loadAnnotation() throws IOException {
        Path dir = tempDir.resolve("with_meta");
        Files.createDirectories(dir);
        Files.writeString(dir.resolve("scenario.txt"), """
            title: С аннотацией
            start: s
            [s]
            TEXT: x
            END: neutral
            """);
        Files.writeString(dir.resolve("description.meta"), """
            short_desc: Краткое описание
            genre: Фэнтези
            difficulty: Средняя
            estimated_time: 10 мин
            """);

        ScenarioLoader loader = new ScenarioLoader();
        List<LoadedScenario> result = loader.loadAll(tempDir);

        assertEquals(1, result.size());
        assertEquals("Фэнтези", result.get(0).getAnnotation().getGenre());
        assertEquals("Средняя", result.get(0).getAnnotation().getDifficulty());
    }

    @Test
    @DisplayName("Отсутствие аннотации не вызывает ошибку")
    void loadWithoutAnnotation() throws IOException {
        writeScenario(tempDir, "no_meta", """
            title: Без аннотации
            start: s
            [s]
            TEXT: x
            END: neutral
            """);

        ScenarioLoader loader = new ScenarioLoader();
        List<LoadedScenario> result = loader.loadAll(tempDir);

        assertEquals(1, result.size());
        LoadedScenario loaded = result.get(0);
        assertNotNull(loaded.getAnnotation());
        assertEquals("Не указан", loaded.getAnnotation().getGenre());
    }
}
