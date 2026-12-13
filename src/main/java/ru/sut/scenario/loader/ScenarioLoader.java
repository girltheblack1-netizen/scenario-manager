package ru.sut.scenario.loader;

import ru.sut.scenario.core.Scenario;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

/**
 * Загружает сценарии из файловой системы.
 * <p>
 * При запуске сканирует указанную папку (по умолчанию — {@code scenarios/}
 * рядом с приложением), обходит все поддиректории и отдельные файлы {@code .txt},
 * и для каждого найденного сценария строит объект {@link LoadedScenario},
 * включающий сам сценарий и его аннотацию.
 * </p>
 * <p>
 * Структура ожидаемой папки:
 * </p>
 * <pre>
 * scenarios/
 *   forest_quest/
 *     scenario.txt
 *     description.meta
 *   space_odyssey/
 *     scenario.txt
 *     description.meta
 * </pre>
 * <p>
 * Использует Stream API для обхода каталогов и фильтрации — требование 4.6.
 * Размер загружаемых файлов ограничен константой {@link #MAX_FILE_SIZE}
 * для предотвращения исчерпания памяти при загрузке специально подготовленных файлов.
 * </p>
 *
 * @author Student
 */
public class ScenarioLoader {

    private static final Logger LOG = LogManager.getLogger(ScenarioLoader.class);

    /** Имя основного файла сценария в поддиректории. */
    public static final String SCENARIO_FILE_NAME = "scenario.txt";

    /** Расширение файлов сценариев. */
    public static final String SCENARIO_EXTENSION = ".txt";

    /** Максимальный допустимый размер файла сценария (1 МБ). */
    public static final long MAX_FILE_SIZE = 1_048_576L;

    private final ScenarioParser parser;

    /**
     * Создаёт загрузчик с парсером по умолчанию.
     */
    public ScenarioLoader() {
        this(new ScenarioParser());
    }

    /**
     * Создаёт загрузчик с указанным парсером.
     *
     * @param parser парсер файлов сценариев
     */
    public ScenarioLoader(ScenarioParser parser) {
        this.parser = Objects.requireNonNull(parser, "Парсер не может быть null");
    }

    /**
     * Загружает все сценарии из указанной папки.
     * <p>
     * Обходит поддиректории и отдельные {@code .txt}-файлы. Ошибки загрузки
     * отдельных сценариев не прерывают общий процесс: вместо них в лог
     * выводится предупреждение.
     * </p>
     *
     * @param folder папка со сценариями
     * @return список загруженных сценариев с аннотациями
     * @throws IOException если папка не существует или недоступна
     */
    public List<LoadedScenario> loadAll(Path folder) throws IOException {
        Objects.requireNonNull(folder, "Папка не может быть null");
        if (!Files.isDirectory(folder)) {
            throw new IOException("Папка сценариев не существует: " + folder);
        }
        LOG.info("Сканирование папки сценариев: {}", folder.toAbsolutePath());
        try (Stream<Path> entries = Files.list(folder)) {
            return entries
                .filter(this::isScenarioEntry)
                .map(this::tryLoad)
                .filter(Objects::nonNull)
                .sorted((a, b) -> a.getScenario().getTitle()
                    .compareToIgnoreCase(b.getScenario().getTitle()))
                .toList();
        }
    }

    /**
     * Проверяет, является ли путь кандидатом на сценарий.
     * <p>
     * Кандидатом считается поддиректория, содержащая {@code scenario.txt},
     * либо отдельный файл с расширением {@code .txt}.
     * </p>
     *
     * @param path путь
     * @return {@code true}, если путь является кандидатом
     */
    private boolean isScenarioEntry(Path path) {
        if (Files.isDirectory(path)) {
            return Files.exists(path.resolve(SCENARIO_FILE_NAME));
        }
        String name = path.getFileName().toString().toLowerCase();
        return name.endsWith(SCENARIO_EXTENSION) && !name.equals(SCENARIO_FILE_NAME);
    }

    /**
     * Пытается загрузить один сценарий, при ошибке логирует и возвращает {@code null}.
     *
     * @param entry путь к кандидату
     * @return загруженный сценарий или {@code null}
     */
    private LoadedScenario tryLoad(Path entry) {
        try {
            return loadOne(entry);
        } catch (ScenarioParseException e) {
            LOG.warn("Ошибка разбора сценария {}: {}", entry, e.getMessage());
            return null;
        } catch (IOException e) {
            LOG.warn("Ошибка чтения сценария {}: {}", entry, e.getMessage());
            return null;
        }
    }

    /**
     * Загружает один сценарий из файла или директории.
     * <p>
     * Перед разбором проверяет размер файла: если он превышает
     * {@link #MAX_FILE_SIZE}, выбрасывает {@link IOException}.
     * </p>
     *
     * @param entry путь к файлу или директории
     * @return загруженный сценарий с аннотацией
     * @throws IOException при ошибке чтения или превышении размера
     * @throws ScenarioParseException при ошибке разбора
     */
    private LoadedScenario loadOne(Path entry) throws IOException {
        Path scenarioFile;
        Path annotationFile;
        if (Files.isDirectory(entry)) {
            scenarioFile = entry.resolve(SCENARIO_FILE_NAME);
            annotationFile = entry.resolve(ScenarioAnnotation.FILE_NAME);
        } else {
            scenarioFile = entry;
            annotationFile = scenarioFile.resolveSibling(
                stripExtension(scenarioFile) + ".meta");
        }
        checkFileSize(scenarioFile);
        Scenario scenario = parser.parse(scenarioFile);
        ScenarioAnnotation annotation = ScenarioAnnotation.readOrDefault(annotationFile);
        LOG.info("Загружен сценарий: {} ({} узлов)",
            scenario.getTitle(), scenario.getNodeCount());
        return new LoadedScenario(scenario, annotation, scenarioFile);
    }

    /**
     * Проверяет, что размер файла не превышает допустимый лимит.
     *
     * @param file путь к файлу
     * @throws IOException если размер файла превышает {@link #MAX_FILE_SIZE}
     */
    private void checkFileSize(Path file) throws IOException {
        long size = Files.size(file);
        if (size > MAX_FILE_SIZE) {
            throw new IOException(
                "Файл сценария '" + file.getFileName() + "' превышает максимальный размер "
                + (MAX_FILE_SIZE / 1_048_576) + " МБ (текущий размер: "
                + (size / 1_048_576) + " МБ)");
        }
    }

    /**
     * Убирает расширение из имени файла.
     *
     * @param file путь к файлу
     * @return имя без расширения
     */
    private String stripExtension(Path file) {
        String name = file.getFileName().toString();
        int dot = name.lastIndexOf('.');
        return dot < 0 ? name : name.substring(0, dot);
    }

    /**
     * Находит папку сценариев по умолчанию.
     * <p>
     * Возвращает путь {@code ./scenarios} относительно текущей рабочей директории.
     * </p>
     *
     * @return путь к папке сценариев по умолчанию
     */
    public static Path defaultScenariosFolder() {
        return Path.of("scenarios");
    }
}