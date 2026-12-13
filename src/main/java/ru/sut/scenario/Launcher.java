package ru.sut.scenario;

import javafx.application.Application;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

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
 * <p>
 * Все исключения на уровне запуска логируются и преобразуются
 * в понятное сообщение пользователю — требование обработки исключений.
 * </p>
 *
 * @author Student
 */
public final class Launcher {

    private static final Logger LOG = LogManager.getLogger(Launcher.class);

    private Launcher() {
    }

    /**
     * Точка входа для запуска из командной строки и из jar.
     * <p>
     * Обёрнут в try-catch для перехвата непредвиденных ошибок
     * инициализации JavaFX (отсутствие нативных библиотек,
     * несовместимая версия JDK и т.п.).
     * </p>
     *
     * @param args аргументы командной строки
     */
    public static void main(String[] args) {
        try {
            LOG.info("Запуск приложения через Launcher");
            Application.launch(Main.class, args);
        } catch (Exception e) {
            LOG.fatal("Критическая ошибка запуска приложения: {}", e.getMessage(), e);
            System.err.println("Не удалось запустить приложение: " + e.getMessage());
            System.err.println("Убедитесь, что установлена JDK 17 или выше.");
            System.exit(1);
        }
    }
}