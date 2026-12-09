package ru.sut.scenario.loader;

/**
 * Исключение, выбрасываемое при ошибках разбора файла сценария.
 * <p>
 * Содержит информацию о номере строки, на которой произошла ошибка,
 * что упрощает диагностику пользователю при написании собственных сценариев.
 * </p>
 *
 * @author Student
 */
public class ScenarioParseException extends RuntimeException {

    /** Номер строки с ошибкой, отсчёт с 1. {@code -1} если неизвестен. */
    private final int lineNumber;

    /**
     * Создает исключение с сообщением и номером строки.
     *
     * @param message    описание ошибки
     * @param lineNumber номер строки
     */
    public ScenarioParseException(String message, int lineNumber) {
        super("[строка " + lineNumber + "] " + message);
        this.lineNumber = lineNumber;
    }

    /**
     * Создает исключение с сообщением, причиной и номером строки.
     *
     * @param message    описание ошибки
     * @param cause      причина
     * @param lineNumber номер строки
     */
    public ScenarioParseException(String message, Throwable cause, int lineNumber) {
        super("[строка " + lineNumber + "] " + message, cause);
        this.lineNumber = lineNumber;
    }

    /**
     * Возвращает номер строки с ошибкой.
     *
     * @return номер строки или {@code -1}
     */
    public int getLineNumber() {
        return lineNumber;
    }
}
