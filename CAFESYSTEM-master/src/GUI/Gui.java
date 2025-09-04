package GUI;

import Core.Admin;
import Core.Order;
import Core.Student;
import Services.*;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.image.Image;
import javafx.stage.Stage;

public class Gui extends Application {

    // ====== Services Layer ======
    private SystemService systemService;    // مسؤول عن الداتابيس والسيستم كله
    private StudentService studentService;  // مسؤول عن عمليات الطالب
    private AdminManager adminManager;      // مسؤول عن تسجيل دخول الأدمن
    private MenuManager menuManager;        // مسؤول عن المنيو (إدارة الأصناف)
    private OrderProcessor orderProcessor;  // مسؤول عن الطلبات (إنشاء/تحديث)

    // ====== Stage & Scenes ======
    private Stage primaryStage;             // نافذة البرنامج الرئيسية
    private Scene loginScene, studentDashboardScene, adminDashboardScene;

    // ====== Current User ======
    private Student currentStudent;         // الطالب اللي عامل Login دلوقتي
    private Admin currentAdmin;             // الأدمن اللي عامل Login دلوقتي

    // ====== Controllers ======
    private LoginController loginController;                // شاشة تسجيل الدخول
    private StudentDashboardController studentController;   // شاشة الطالب
    private AdminDashboardController adminController;       // شاشة الأدمن

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;   // نخزن الـ Stage الأساسي
        initializeServices();               // نجهز الـ Services
        initializeControllers();            // نجهز الـ Controllers
        setupStage();                       // إعداد خصائص الـ Stage (العنوان - الحجم)

        // نتأكد إن فيه اتصال مع الداتابيس
        if (systemService.testDatabaseConnection()) {
            systemService.initializeSampleData(); // نضيف بيانات تجريبية
            showLoginScreen(); // نفتح شاشة تسجيل الدخول
        } else {
            showErrorDialog("Database Connection Failed",
                    "Could not connect to database. Please check MySQL server.");
        }
    }

    // ====== Services Initialization ======
    private void initializeServices() {
        this.systemService = new SystemService();
        this.studentService = new StudentService();
        this.adminManager = new AdminManager();
        this.menuManager = new MenuManager();
        this.orderProcessor = new OrderProcessor();
    }

    // ====== Controllers Initialization ======
    private void initializeControllers() {
        this.loginController = new LoginController(this);
        this.studentController = new StudentDashboardController(this);
        // AdminController بيتعمل Initialize لما الأدمن يدخل
    }

    // ====== Stage Setup ======
    private void setupStage() {
        primaryStage.setTitle("Code & Coffee"); // عنوان النافذة
        primaryStage.setWidth(1000);            // العرض
        primaryStage.setHeight(700);            // الطول
        primaryStage.setResizable(false);       // ممنوع تكبير/تصغير
        primaryStage.centerOnScreen();          // يفتح في النص

        // تحميل لوجو البرنامج
        try {
            Image logo = new Image(getClass().getResourceAsStream("\"D:\\course-temp-removebg-preview.png\""));
            if (logo != null) {
                primaryStage.getIcons().add(logo); // لو اتحمل، نضيفه كأيقونة
            } else {
                System.out.println("Warning: College logo not found in resources!");
            }
        } catch (Exception e) {
            System.out.println("Warning: Failed to load college logo: " + e.getMessage());
        }
    }

    // ====== Screens Navigation ======
    public void showLoginScreen() {
        loginScene = loginController.createScene();
        primaryStage.setScene(loginScene);
        primaryStage.show();
    }

    public void showStudentDashboard(Student student) {
        this.currentStudent = student; // نحفظ الطالب الحالي
        studentDashboardScene = studentController.createScene();
        primaryStage.setScene(studentDashboardScene);
    }

    public void showAdminDashboard(Admin admin) {
        this.currentAdmin = admin; // نحفظ الأدمن الحالي
        adminController = new AdminDashboardController(this);
        adminDashboardScene = adminController.createScene();
        primaryStage.setScene(adminDashboardScene);
    }

    // ====== Dialogs ======
    public void showErrorDialog(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public void showSuccessDialog(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public boolean showConfirmDialog(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        return alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK;
    }

    public void showInfoDialog(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // عرض تفاصيل طالب
    public void showStudentDetails(Student student) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Student Details");
        alert.setHeaderText("Student Information");
        String details = String.format(
                "Name: %s\nStudent Code: %s\nLoyalty Points: %d\nID: %d",
                student.getName(),
                student.getStudentCode(),
                student.getLoyaltyAccount().balance(),
                student.getId()
        );
        alert.setContentText(details);
        alert.showAndWait();
    }

    // عرض تفاصيل طلب
    public void showOrderDetails(Order order) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Order Details");
        alert.setHeaderText("Order Information");
        String details = String.format(
                "Order ID: %d\nStudent ID: %d\nTotal: %s\nStatus: %s\nDate: %s",
                order.getId(),
                order.getStudentId(),
                order.total() != null ? order.total().getAmount() + " " + order.total().getCurrency() : "0.00 EGP",
                order.getStatus(),
                order.getOrderDate()
        );
        alert.setContentText(details);
        alert.showAndWait();
    }

    // إشعار للطالب إن الطلب خلص
    public void notifyStudentOrderCompleted(Order order) {
        if (currentStudent != null && order.getStudentId() == currentStudent.getId()) {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Order Completed ✅");
            alert.setHeaderText(null);
            alert.setContentText("Your order #" + order.getId() + " is now ready for pickup!");
            alert.showAndWait();

            // // TODO: Add an update here to refresh the StudentDashboard view with the latest order status// TODO: Add an update here to refresh the StudentDashboard view with the latest order status// TODO: Add an update here to refresh the StudentDashboard view with the latest order status// TODO: Add an update here to refresh the StudentDashboard view with the latest order status// TODO: Add an update here to refresh the StudentDashboard view with the latest order status// TODO: Add an update here to refresh the StudentDashboard view with the latest order status// TODO: Add an update here to refresh the StudentDashboard view with the latest order status: ممكن نضيف هنا تحديث يظهر في StudentDashboard
        }
    }

    // ====== Getters ======
    public SystemService getSystemService() { return systemService; }
    public StudentService getStudentService() { return studentService; }
    public AdminManager getAdminManager() { return adminManager; }
    public MenuManager getMenuManager() { return menuManager; }
    public OrderProcessor getOrderProcessor() { return orderProcessor; }
    public Student getCurrentStudent() { return currentStudent; }
    public Admin getCurrentAdmin() { return currentAdmin; }
    public StudentManager getStudentManager() { return new StudentManager(); }

    // ====== Entry Point ======
    public static void main(String[] args) {
        launch(args); // تشغيل JavaFX Application
    }
}
