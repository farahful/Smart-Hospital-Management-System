package gui.pharmacy;

import exception.HospitalException;
import exception.StorageException;
import exception.ValidationException;
import gui.core.MainFrame;
import gui.core.Refreshable;
import gui.core.Theme;
import service.pharmacy.ReportService;
import util.Validator;

import java.io.File;
import java.time.LocalDate;
import java.util.List;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.stage.FileChooser;
import javafx.stage.Window;

public class ReportsPanel extends VBox implements Refreshable {

    private final MainFrame frame;
    private final ReportService reportService;

    private ComboBox<String> reportCombo;
    private TextField fromField;
    private TextField toField;
    private TextArea previewArea;
    private Button generateButton;
    private Button exportButton;

    // The inputs after parsing and validation, so Generate and Export read them the same way.
    private record Request(String name, LocalDate from, LocalDate to) {}

    public ReportsPanel(MainFrame frame, ReportService rs) {
        this.frame = frame;
        this.reportService = rs;
        initUI();
    }

    private void initUI() {
        setSpacing(15);
        setPadding(new Insets(20));
        setBackground(new Background(new BackgroundFill(Theme.BACKGROUND, CornerRadii.EMPTY, Insets.EMPTY)));

        reportCombo = new ComboBox<>();
        reportCombo.setPromptText("Choose a report");
        reportCombo.setAccessibleText("Report");
        Theme.styleField(reportCombo);

        fromField = new TextField();
        fromField.setPromptText("yyyy-MM-dd");
        fromField.setPrefWidth(130);
        fromField.setAccessibleText("From date");
        Theme.styleField(fromField);

        toField = new TextField();
        toField.setPromptText("yyyy-MM-dd");
        toField.setPrefWidth(130);
        toField.setAccessibleText("To date");
        Theme.styleField(toField);

        generateButton = new Button("Generate");
        Theme.styleButton(generateButton);
        generateButton.setOnAction(e -> onGenerate());

        previewArea = new TextArea();
        previewArea.setEditable(false);
        previewArea.setFont(Font.font("Monospaced", 14));
        previewArea.setPromptText("Choose a report and a period, then press Generate.");
        VBox.setVgrow(previewArea, Priority.ALWAYS);

        exportButton = new Button("Export...");
        Theme.styleButton(exportButton);
        exportButton.setOnAction(e -> onExport());
        // Nothing to export until a preview exists.
        exportButton.disableProperty().bind(previewArea.textProperty().isEmpty());

        HBox controls = new HBox(10,
                label("Report"), reportCombo,
                label("From"), fromField,
                label("To"), toField,
                generateButton, exportButton);
        controls.setAlignment(Pos.CENTER_LEFT);

        getChildren().addAll(Theme.createHeader("Reports"), controls, previewArea);
    }

    private static Label label(String text) {
        Label label = new Label(text);
        label.setFont(Theme.LABEL_FONT);
        return label;
    }

    @Override
    public void refresh() {
        List<String> names = reportService.getAvailableReports();
        reportCombo.getItems().setAll(names);
        if (!names.contains(reportCombo.getValue())) {
            reportCombo.getSelectionModel().selectFirst();
        }
        generateButton.setDisable(names.isEmpty());

        // Dates default to the current month; a period the user typed is kept.
        LocalDate today = LocalDate.now();
        if (fromField.getText().isBlank()) {
            fromField.setText(today.withDayOfMonth(1).toString());
        }
        if (toField.getText().isBlank()) {
            toField.setText(today.withDayOfMonth(today.lengthOfMonth()).toString());
        }
    }

    private void onGenerate() {
        try {
            Request r = readRequest();
            previewArea.setText(reportService.generate(r.name(), r.from(), r.to()));
        } catch (HospitalException e) {
            previewArea.clear(); // do not leave an old preview on screen next to an error
            Theme.showError(owner(), e.getMessage());
        }
    }

    private void onExport() {
        try {
            Request r = readRequest();

            FileChooser chooser = new FileChooser();
            chooser.setTitle("Save report");
            chooser.setInitialFileName(fileNameFor(r));
            chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Text files", "*.txt"));
            File file = chooser.showSaveDialog(owner());
            if (file == null) {
                return; // user cancelled the dialog
            }

            reportService.export(r.name(), r.from(), r.to(), file.getAbsolutePath());
            Theme.showInfo(owner(), "Report saved successfully!");
        } catch (HospitalException e) {
            // Includes StorageException when the chosen path cannot be written.
            Theme.showError(owner(), e.getMessage());
        }
    }

    // Reads and validates the form. Throws a HospitalException subclass with a readable sentence.
    private Request readRequest() throws HospitalException {
        String name = reportCombo.getValue();
        if (name == null) {
            throw new ValidationException("Please choose a report");
        }
        LocalDate from = Validator.parseDate(fromField.getText().strip());
        LocalDate to = Validator.parseDate(toField.getText().strip());
        Validator.validateDateRange(from, to);
        return new Request(name, from, to);
    }

    private static String fileNameFor(Request r) {
        return r.name().replaceAll("[^A-Za-z0-9]+", "_") + "_" + r.from() + "_" + r.to() + ".txt";
    }

    private Window owner() {
        return frame.getScene().getWindow();
    }
}
