package gui.people;

import gui.core.MainFrame;
import gui.core.Refreshable;
import gui.core.Theme;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import service.people.WorkerService;

// Temporary placeholder until [A] pushes WorkerPanel
public class WorkerPanel extends VBox implements Refreshable {
    public WorkerPanel(MainFrame frame, WorkerService ws) {
        super(12);
        getStyleClass().add("card");
        Label note = new Label("Waiting for Amr's WorkerPanel implementation.");
        note.getStyleClass().add("muted-text");
        getChildren().addAll(Theme.createHeader("Staff & Workers"), note);
    }

    @Override
    public void refresh() {}
}
