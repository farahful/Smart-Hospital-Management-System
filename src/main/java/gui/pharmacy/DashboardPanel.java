package gui.pharmacy;

import gui.core.MainFrame;
import gui.core.Refreshable;
import gui.core.Theme;
import model.clinic.Appointment;
import model.people.Patient;
import model.staff.Doctor;
import service.people.AuthService;
import service.pharmacy.DashboardService;

import java.util.Map;
import java.util.function.Function;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.util.Duration;

public class DashboardPanel extends VBox implements Refreshable {

    private static final int REFRESH_SECONDS = 30;
    private static final int UPCOMING_LIMIT = 10;
    private static final int LOW_STOCK_INDEX = 4;

    // Keys must match the keys returned by DashboardService.getStats()
    private static final String[] CARD_KEYS = {
        "todayPatients", "todayAppointments", "waitingCount",
        "revenueToday", "lowStockCount", "doctorsOnDuty"
    };
    private static final String[] CARD_TITLES = {
        "Patients Today", "Appointments", "Waiting", "Revenue", "Low Stock", "Doctors On Duty"
    };
    private static final Color[] CARD_COLORS = {
        Theme.PRIMARY, Theme.ACCENT, Theme.ACCENT, Theme.SUCCESS, Theme.WARNING, Theme.PRIMARY
    };

    private final MainFrame frame;
    private final DashboardService dashboardService;
    private final AuthService auth;

    private final Label[] cardValueLabels = new Label[CARD_KEYS.length];
    private Label welcomeLabel;
    private TableView<Appointment> upcomingTable;
    private Timeline autoRefresh;

    public DashboardPanel(MainFrame frame, DashboardService ds, AuthService auth) {
        this.frame = frame;
        this.dashboardService = ds;
        this.auth = auth;
        initUI();

        // Queue changes can arrive on any thread; move the update onto the JavaFX thread.
        dashboardService.setRefreshListener(() ->
                Platform.runLater(() -> {
                    if (isVisible()) {
                        refresh();
                    }
                }));

        // The panel is shown and hidden through MainFrame's StackPane, so timer control follows visibility.
        visibleProperty().addListener((obs, wasVisible, nowVisible) -> {
            if (nowVisible) {
                startAutoRefresh();
            } else {
                stopAutoRefresh();
            }
        });
    }

    private void initUI() {
        setSpacing(20);
        setPadding(new Insets(20));
        setBackground(new Background(new BackgroundFill(Theme.BACKGROUND, CornerRadii.EMPTY, Insets.EMPTY)));

        welcomeLabel = new Label();
        welcomeLabel.setFont(Theme.BODY_FONT);
        welcomeLabel.setTextFill(Theme.TEXT);

        HBox cards = new HBox(10);
        for (int i = 0; i < CARD_KEYS.length; i++) {
            VBox card = buildCard(CARD_TITLES[i], "-", CARD_COLORS[i]);
            // The value label is the second child of each card (title is the first).
            cardValueLabels[i] = (Label) card.getChildren().get(1);
            cards.getChildren().add(card);
        }

        Label upcomingTitle = new Label("Upcoming Appointments");
        upcomingTitle.setFont(Theme.LABEL_FONT);

        upcomingTable = new TableView<>();
        Theme.styleTable(upcomingTable);
        upcomingTable.setPlaceholder(new Label("No upcoming appointments in the next 7 days"));
        upcomingTable.getColumns().add(column("Date", a -> a.getDate().toString()));
        upcomingTable.getColumns().add(column("Time", a -> a.getTime().toString()));
        upcomingTable.getColumns().add(column("Patient", Appointment::getPatientId));
        upcomingTable.getColumns().add(column("Doctor", Appointment::getDoctorId));
        upcomingTable.getColumns().add(column("Status", a -> String.valueOf(a.getStatus())));
        VBox.setVgrow(upcomingTable, Priority.ALWAYS);

        getChildren().addAll(Theme.createHeader("Dashboard"), welcomeLabel, cards, upcomingTitle, upcomingTable);
    }

    private VBox buildCard(String title, String value, Color color) {
        Label titleLabel = new Label(title);
        titleLabel.setFont(Theme.LABEL_FONT);
        titleLabel.setTextFill(Theme.TEXT);

        Label valueLabel = new Label(value);
        valueLabel.setFont(Theme.TITLE_FONT);
        valueLabel.setTextFill(color);

        VBox card = new VBox(6, titleLabel, valueLabel);
        card.setPadding(new Insets(20));
        card.setMinWidth(150);
        card.setBackground(new Background(new BackgroundFill(Theme.SURFACE, new CornerRadii(8), Insets.EMPTY)));
        card.setEffect(new DropShadow(6, Color.rgb(0, 0, 0, 0.12)));
        HBox.setHgrow(card, Priority.ALWAYS);
        return card;
    }

    private TableColumn<Appointment, String> column(String title, Function<Appointment, String> value) {
        TableColumn<Appointment, String> col = new TableColumn<>(title);
        col.setCellValueFactory(cell -> new SimpleStringProperty(value.apply(cell.getValue())));
        return col;
    }

    @Override
    public void refresh() {
        if (auth.getCurrentWorker() != null) {
            welcomeLabel.setText("Welcome, " + auth.getCurrentWorker().getFullName());
        }

        try {
            Map<String, Object> stats = dashboardService.getStats();
            for (int i = 0; i < CARD_KEYS.length; i++) {
                cardValueLabels[i].setText(format(CARD_KEYS[i], stats.get(CARD_KEYS[i])));
            }
            Object low = stats.get("lowStockCount");
            cardValueLabels[LOW_STOCK_INDEX].setTextFill(
                    low instanceof Number n && n.intValue() > 0 ? Theme.DANGER : Theme.SUCCESS);
        } catch (RuntimeException e) {
            // Only the cards are reset; the rest of the screen keeps working.
            for (Label label : cardValueLabels) {
                label.setText("-");
            }
        }
        loadUpcoming();
    }

    private void loadUpcoming() {
        try {
            upcomingTable.getItems().setAll(dashboardService.getUpcomingAppointments(UPCOMING_LIMIT));
        } catch (RuntimeException e) {
            upcomingTable.getItems().clear();
            upcomingTable.setPlaceholder(new Label("Could not load appointments"));
        }
    }

    // A failed or missing value shows "-" instead of crashing the screen.
    private static String format(String key, Object value) {
        if (value == null || "-".equals(value)) {
            return "-";
        }
        if (value instanceof Number n && key.equals("revenueToday")) {
            return String.format("%.2f EGP", n.doubleValue());
        }
        return value.toString();
    }

    private void startAutoRefresh() {
        if (autoRefresh == null) {
            autoRefresh = new Timeline(new KeyFrame(Duration.seconds(REFRESH_SECONDS), e -> refresh()));
            autoRefresh.setCycleCount(Timeline.INDEFINITE);
        }
        autoRefresh.play();
    }

    private void stopAutoRefresh() {
        if (autoRefresh != null) {
            autoRefresh.stop();
        }
    }
}
