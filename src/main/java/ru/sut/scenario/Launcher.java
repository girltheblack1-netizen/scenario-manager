package ru.sut.scenario;

import javafx.application.Application;

/**
 * Класс-лаунчер для запуска приложения из fat-jar.
 * <p>
 * Не наследует {@link Application}, чтобы обойти проверку модулей JavaFX
 * при запуске через {@code java -jar}. Когда главный класс не является
 * подклассом {@code Application}, JVM не требует, чтобы JavaFX находился
 * на модулем пути, и использует классы JavaFX из classpath.
 * </p>
 * <p>
 * Вызов {@link Application#launch(Class, String...)} делегирует управление
 * в {@link Main}, который реализует {@code start()}.
 * </p>
 *
 * @author Student
 */
public final class Launcher {

    private Launcher() {
    }

    /**
     * Точка входа для запуска из командной строки и из jar.
     *
     * @param args аргументы командной строки
     */
    public static void main(String[] args) {
        Application.launch(Main.class, args);
    }
}
