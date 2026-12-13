package ru.sut.scenario.ui;

import javafx.scene.control.ListCell;
import ru.sut.scenario.loader.LoadedScenario;

/**
 * Ячейка списка сценариев с кастомным отображением.
 * <p>
 * Показывает заголовок сценария и его жанр в две строки.
 * </p>
 *
 * @author Student
 */
public class ScenarioListCell extends ListCell<LoadedScenario> {

    /**
     * Создаёт ячейку списка сценариев.
     */
    public ScenarioListCell() {
    }

    @Override
    protected void updateItem(LoadedScenario item, boolean empty) {
        super.updateItem(item, empty);
        if (empty || item == null) {
            setText(null);
            setGraphic(null);
        } else {
            String display = String.format("%s\n  жанр: %s · сложность: %s",
                item.getScenario().getTitle(),
                item.getAnnotation().getGenre(),
                item.getAnnotation().getDifficulty());
            setText(display);
        }
    }
}