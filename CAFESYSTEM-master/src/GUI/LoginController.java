package GUI;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.paint.Color;
import javafx.scene.effect.DropShadow;

import Core.Student;
import Core.Admin;
import Services.StudentManager;

public class LoginController {

    private final Gui mainApp;
    private TextField nameField;
    private PasswordField adminPasswordField;
    private TabPane tabPane;

    public LoginController(Gui mainApp) {
        this.mainApp = mainApp;
    }

    public Scene createScene() {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background: linear-gradient(to bottom right, #cb112d, #2575fc);");

        VBox centerBox = new VBox(30);
        centerBox.setAlignment(Pos.CENTER);
        centerBox.setPadding(new Insets(50));

        Label titleLabel = new Label("❌ Code & Coffee ☕");
        titleLabel.setFont(Font.font("Verdana", FontWeight.BOLD, 40));
        titleLabel.setTextFill(Color.WHITE);
        titleLabel.setEffect(new DropShadow(5, Color.BLACK));

        Label subtitleLabel = new Label("Order & Loyalty System");
        subtitleLabel.setFont(Font.font("Verdana", FontWeight.NORMAL, 18));
        subtitleLabel.setTextFill(Color.LIGHTGRAY);

        tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabPane.setStyle("-fx-background-color: #ffffff; -fx-background-radius: 15; -fx-padding: 20;");

        tabPane.getTabs().addAll(
                createStudentLoginTab(),
                createStudentRegisterTab(),
                createAdminLoginTab()
        );

        centerBox.getChildren().addAll(titleLabel, subtitleLabel, tabPane);
        root.setCenter(centerBox);

        return new Scene(root, 1000, 700);
    }

    private Tab createStudentLoginTab() {
        Tab tab = new Tab("Student Login");

        VBox box = new VBox(20);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(30));

        TextField studentCodeField = new TextField();
        studentCodeField.setPromptText("Enter your student code");
        studentCodeField.setStyle(getRoundedFieldStyle());

        Button loginBtn = new Button("Login");
        loginBtn.setStyle(getGradientButtonStyle("#11998e", "#38ef7d"));
        loginBtn.setOnAction(e -> handleStudentLogin(studentCodeField.getText().trim()));

        box.getChildren().addAll(studentCodeField, loginBtn);
        tab.setContent(box);
        return tab;
    }

    private Tab createStudentRegisterTab() {
        Tab tab = new Tab("Student Register");

        VBox box = new VBox(20);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(30));

        nameField = new TextField();
        nameField.setPromptText("Enter full name");
        nameField.setStyle(getRoundedFieldStyle());

        Button registerBtn = new Button("Register");
        registerBtn.setStyle(getGradientButtonStyle("#f7971e", "#ffd200"));
        registerBtn.setOnAction(e -> handleStudentRegistration(nameField.getText().trim()));

        box.getChildren().addAll(nameField, registerBtn);
        tab.setContent(box);
        return tab;
    }

    private Tab createAdminLoginTab() {
        Tab tab = new Tab("Admin Login");

        VBox box = new VBox(20);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(30));

        adminPasswordField = new PasswordField();
        adminPasswordField.setPromptText("Enter admin password");
        adminPasswordField.setStyle(getRoundedFieldStyle());

        Button loginBtn = new Button("Admin Login");
        loginBtn.setStyle(getGradientButtonStyle("#ff416c", "#ff4b2b"));
        loginBtn.setOnAction(e -> handleAdminLogin());

        box.getChildren().addAll(adminPasswordField, loginBtn);
        tab.setContent(box);
        return tab;
    }

    private void handleStudentLogin(String code) {
        if (code.isEmpty()) {
            mainApp.showErrorDialog("Input Error", "Enter your student code!");
            return;
        }

        try {
            Student student = new StudentManager().login(code);
            if (student != null) mainApp.showStudentDashboard(student);
            else mainApp.showErrorDialog("Login Failed", "Student code not found!");
        } catch (Exception e) {
            mainApp.showErrorDialog("Login Error", e.getMessage());
        }
    }

    private void handleStudentRegistration(String name) {
        if (name.isEmpty()) {
            mainApp.showErrorDialog("Input Error", "Enter your full name!");
            return;
        }

        try {
            Student student = new StudentManager().register(name);
            if (student != null) {
                mainApp.showSuccessDialog("Registered!", "Welcome " + student.getName() +
                        "! Your code: " + student.getStudentCode());
                tabPane.getSelectionModel().select(0);
                nameField.clear();
            } else mainApp.showErrorDialog("Registration Failed", "Try again!");
        } catch (Exception e) {
            mainApp.showErrorDialog("Error", e.getMessage());
        }
    }

    private void handleAdminLogin() {
        String password = adminPasswordField.getText();
        if (password.isEmpty()) {
            mainApp.showErrorDialog("Input Error", "Enter password!");
            return;
        }

        try {
            Admin admin = mainApp.getAdminManager().login("admin", password);
            if (admin != null) mainApp.showAdminDashboard(admin);
            else mainApp.showErrorDialog("Login Failed", "Wrong password!");
        } catch (Exception e) {
            mainApp.showErrorDialog("Error", e.getMessage());
        }
    }

    private String getRoundedFieldStyle() {
        return "-fx-background-radius: 25; -fx-padding: 10; -fx-border-radius: 25; -fx-border-color: #ccc;";
    }

    private String getGradientButtonStyle(String startColor, String endColor) {
        return "-fx-background-radius: 25; -fx-background-color: linear-gradient(to right, " +
                startColor + ", " + endColor + "); -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 30;";
    }
}