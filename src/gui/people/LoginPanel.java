package gui.people;

import gui.core.*;
import model.staff.Worker;
import service.people.AuthService;

import java.lang.classfile.Label;

import Employee
import Employee Management System.src.main.java.lab7.gui.Theme;
import exception.AuthenticationException;
import javafx.application.Platform;
import javafx.geometry.*;
import javafx.scene.*;
public class LoginPanel extends BorderPane{
    
    private MainFrame mainFrame;
    private AuthService auth;
    private TextField usernameField;
    private PasswordField passwordField;

    public LoginPanel(MainFrame mainFrame, AuthService auth) {
        this.mainFrame = mainFrame;
        this.auth = auth;

        initUI();
    }

    private void initUI() {

        setStyle("-fx-background-color: #F8F6FC;");

        Label icon = new Label("+");
        icon.setStyle(
            "-fx-background-color: #7C3AED;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 30px;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 8 18 8 18;" +
            "-fx-background-radius: 12;"
        );

        Label title = new Label("Smart Hospital");
        title.setFont(Theme.TITLE_FONT);
        title.setTextFill(Theme.PRIMARY);

        Label subtitle = new Label("MANAGEMENT SYSTEM");
        subtitle.setStyle(
            "-fx-text-fill: #7C3AED;" +
            "-fx-font-size: 11px;" +
            "-fx-font-weight: bold;"
        );

        Label welcome = new Label("Welcome Back");
        welcome.setStyle(
            "-fx-font-size: 22px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #1F1633;"
        );

        Label description = new Label("Sign in to continue to your account");
        description.setFont(Theme.BODY_FONT);
        description.setTextFill(Theme.TEXT);

        Label usernameLabel = new Label("Username");
        usernameLabel.setFont(Theme.LABEL_FONT);

        usernameField = new TextField();
        usernameField.setPromptText("Enter your username");
        usernameField.setPrefHeight(42);
        Theme.styleField(usernameField);

        Label passwordLabel = new Label("Password");
        passwordLabel.setFont(Theme.LABEL_FONT);

        passwordField = new PasswordField();
        passwordField.setPromptText("Enter your password");
        passwordField.setPrefHeight(42);
        Theme.styleField(passwordField);

        Button loginButton = new Button("Login");
        loginButton.setMaxWidth(Double.MAX_VALUE);
        loginButton.setPrefHeight(42);
        Theme.styleButton(loginButton);
        loginButton.setOnAction(e -> login());

        Button exitButton = new Button("Exit");
        exitButton.setMaxWidth(Double.MAX_VALUE);
        exitButton.setPrefHeight(38);
        Theme.styleDangerButton(exitButton);
        exitButton.setOnAction(e -> Platform.exit());

        Label footer = new Label("Smart Hospital Management System");
        footer.setStyle("-fx-text-fill: #77718A; -fx-font-size: 11px;");

        VBox form = new VBox(10,
            usernameLabel, usernameField,
            passwordLabel, passwordField,
            loginButton, exitButton
        );

        VBox card = new VBox(16,
            icon,
            title,
            subtitle,
            welcome,
            description,
            form,
            footer
        );

        card.setAlignment(Pos.CENTER_LEFT);
        card.setPadding(new Insets(35));
        card.setMaxWidth(420);
        card.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 18;" +
            "-fx-border-color: #E8E1F2;" +
            "-fx-border-radius: 18;"
        );

        setCenter(card);
        setPadding(new Insets(30));

        usernameField.setOnAction(e -> passwordField.requestFocus());
        passwordField.setOnAction(e -> login());
    }
    
    private void login() {

        String username = usernameField.getText();
        String password = passwordField.getText();

        try {
            Worker worker = auth.login(username, password);

            mainFrame.onLoginSuccess(worker);

        } 
        catch (AuthenticationException e) {
            Theme.showError(
                getScene() != null ? getScene().getWindow() : null,
                e.getMessage()
            );

            passwordField.clear();
            passwordField.requestFocus();
        }
    }
}
