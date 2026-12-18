package gui.people;

import gui.core.MainFrame;
import gui.core.Refreshable;
import gui.core.Theme;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import service.people.DepartmentService;
import service.people.DoctorService;

// Temporary placeholder until [A] pushes DoctorDepartmentPanel
public class DoctorDepartmentPanel extends VBox implements Refreshable {
    public DoctorDepartmentPanel(MainFrame frame, DoctorService dos, DepartmentService des) {
        super(12);
        getStyleClass().add("card");
        Label note = new Label("Waiting for Amr's DoctorDepartmentPanel implementation.");
        note.getStyleClass().add("muted-text");
        getChildren().addAll(Theme.createHeader("Doctors & Departments"), note);
    }

    @Override
    public void refresh() {}
}
