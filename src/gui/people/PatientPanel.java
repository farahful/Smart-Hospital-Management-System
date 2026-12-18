package gui.people;

import gui.core.MainFrame;
import gui.core.Refreshable;
import gui.core.Theme;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import service.people.PatientService;

// Temporary placeholder until [A] pushes PatientPanel
public class PatientPanel extends VBox implements Refreshable {
    public PatientPanel(MainFrame frame, PatientService ps) {
        super(12);
        getStyleClass().add("card");
        Label note = new Label("Waiting for Amr's PatientPanel implementation.");
        note.getStyleClass().add("muted-text");
        getChildren().addAll(Theme.createHeader("Patients"), note);
    }

    @Override
    public void refresh() {}
}
