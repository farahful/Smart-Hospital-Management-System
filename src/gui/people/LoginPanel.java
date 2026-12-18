package gui.people;

import exception.HospitalException;
import gui.core.MainFrame;
import gui.core.Theme;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import model.staff.Worker;
import service.people.AuthService;
import util.Validator;

// Temporary minimal LoginPanel until [A] pushes gui/people panels
public class LoginPanel extends StackPane {
    private final MainFrame frame;
    private final AuthService auth;
    private final TextField usernameField = new TextField("admin");
    private final PasswordField passwordField = new PasswordField();
    private final Label errorLabel = new Label();

    public LoginPanel(MainFrame frame, AuthService auth) {
        this.frame = frame;
        this.auth = auth;
        passwordField.setText("admin123");
        initUI();
    }

    private void initUI() {
        Label title = new Label("Smart Hospital");
        title.getStyleClass().add("page-title");

        Label sub = new Label("Default admin login: admin / admin123");
        sub.getStyleClass().add("muted-text");

        usernameField.setPromptText("Username");
        passwordField.setPromptText("Password");
        Theme.styleField(usernameField);
        Theme.styleField(passwordField);

        errorLabel.setTextFill(Theme.DANGER);

        Button loginButton = new Button("Sign In");
        loginButton.setMaxWidth(Double.MAX_VALUE);
        Theme.styleButton(loginButton);
        loginButton.setOnAction(e -> onLogin());
        passwordField.setOnAction(e -> onLogin());

        VBox card = new VBox(12, title, sub, new Label("Username"), usernameField,
                new Label("Password"), passwordField, errorLabel, loginButton);
        card.setMaxWidth(400);
        card.setPadding(new Insets(32));
        card.getStyleClass().add("card");

        setAlignment(Pos.CENTER);
        getChildren().add(card);
    }

    private void onLogin() {
        errorLabel.setText("");
        try {
            Validator.validateCredentials(usernameField.getText(), passwordField.getText());
            Worker w = auth.login(usernameField.getText().trim(), passwordField.getText());
            frame.onLoginSuccess(w);
        } catch (HospitalException | RuntimeException e) {
            errorLabel.setText(e.getMessage());
        }
    }
}
