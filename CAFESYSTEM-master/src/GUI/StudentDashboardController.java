package GUI;

import javafx.animation.PauseTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.paint.Color;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.util.Duration;

import Core.MenuItem;
import Core.Order;
import Core.Student;
import Enums.*;
import Values.*;

import java.util.List;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

public class StudentDashboardController {

    private final Gui mainApp;
    private ListView<MenuItem> menuListView;
    private ListView<String> cartListView;
    private Label totalLabel;
    private Label loyaltyPointsLabel;
    private Label notificationLabel; //
    private ComboBox<PaymentMethod> paymentMethodCombo;
    private final Map<Integer, Integer> cart; // MenuItem ID -> Quantity
    private TableView<Order> ordersTable;
    private double appliedDiscount = 0.0;
    private int appliedPoints = 0;

    public StudentDashboardController(Gui mainApp) {
        this.mainApp = mainApp;
        this.cart = new HashMap<>();
    }

    public Scene createScene() {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #121212;"); // Dark Background

        VBox header = createHeader();
        root.setTop(header);

        HBox mainContent = createMainContent();
        root.setCenter(mainContent);

        VBox orderActions = createOrderActions();
        root.setBottom(orderActions);

        return new Scene(root, 1000, 700);
    }

    private VBox createHeader() {
        VBox header = new VBox(10);
        header.setPadding(new Insets(20));
        header.setStyle("-fx-background-color: #1f1f1f;"); // Header dark

        HBox topRow = new HBox();
        topRow.setAlignment(Pos.CENTER_LEFT);

        Button backButton = new Button("← Back to Login");
        backButton.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        backButton.setTextFill(Color.WHITE);
        backButton.setStyle(
                "-fx-background-color: #495057;" +
                        "-fx-background-radius: 8;" +
                        "-fx-padding: 8 15;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 5,0,0,2);"
        );
        backButton.setOnAction(e -> mainApp.showLoginScreen());

        Label welcomeLabel = new Label(" Welcome,  " + mainApp.getCurrentStudent().getName() + "! 👋");
        welcomeLabel.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        welcomeLabel.setTextFill(Color.web("#ffffff"));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        loyaltyPointsLabel = new Label("🎁 Loyalty Points: " +
                mainApp.getCurrentStudent().getLoyaltyAccount().getPoints());
        loyaltyPointsLabel.setFont(Font.font("Arial", FontWeight.MEDIUM, 16));
        loyaltyPointsLabel.setTextFill(Color.web("#00ff7f"));

        Button logoutButton = new Button("🚪 Logout");
        logoutButton.setStyle(getSecondaryButtonStyle());
        logoutButton.setOnAction(e -> mainApp.showLoginScreen());

//        Button deleteAccountButton = new Button("🗑️ Delete Account");
//        deleteAccountButton.setStyle(getDangerButtonStyle());
//        deleteAccountButton.setOnAction(e -> deleteStudentAccount());

        topRow.getChildren().addAll(backButton, welcomeLabel, spacer, loyaltyPointsLabel, logoutButton);

        Label studentCodeLabel = new Label("Student Code: " + mainApp.getCurrentStudent().getStudentCode());
        studentCodeLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 14));
        studentCodeLabel.setTextFill(Color.LIGHTGRAY);

        // 🔔 إشعار الأوردر
        notificationLabel = new Label();
        notificationLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        notificationLabel.setTextFill(Color.LIGHTGREEN);
        notificationLabel.setVisible(false);

        header.getChildren().addAll(topRow, studentCodeLabel, notificationLabel);
        return header;
    }

    private HBox createMainContent() {
        HBox mainContent = new HBox(20);
        mainContent.setPadding(new Insets(20));

        VBox menuSection = createMenuSection();
        HBox.setHgrow(menuSection, Priority.ALWAYS);

        VBox cartSection = createCartSection();
        cartSection.setPrefWidth(350);

        mainContent.getChildren().addAll(menuSection, cartSection);
        return mainContent;
    }

    private VBox createMenuSection() {
        VBox menuSection = new VBox(15);
        menuSection.setPadding(new Insets(15));
        menuSection.setStyle("-fx-background-color: #f5f5f5;");

        VBox frameContainer = new VBox(10);
        frameContainer.setPadding(new Insets(15));
        frameContainer.setStyle(
                "-fx-background-color: white;" +
                        "-fx-border-color: #cccccc;" +
                        "-fx-border-radius: 10;" +
                        "-fx-background-radius: 10;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 10,0,0,2);"
        );

        Label menuTitle = new Label("🍽️ Cafeteria Menu");
        menuTitle.setFont(Font.font("Arial", FontWeight.BOLD, 22));
        menuTitle.setTextFill(Color.web("#333333"));
        menuTitle.setStyle("-fx-border-color: #1e90ff; -fx-border-width: 0 0 2 0; -fx-border-style: solid; -fx-padding: 5 0 5 0;");

        HBox filterBox = new HBox(10);
        filterBox.setAlignment(Pos.CENTER_LEFT);

        Label filterLabel = new Label("Filter by Category:");
        filterLabel.setTextFill(Color.BLACK);
        ComboBox<Category> categoryFilter = new ComboBox<>();
        categoryFilter.getItems().add(null);
        categoryFilter.getItems().addAll(Category.values());
        categoryFilter.setValue(null);
        categoryFilter.setOnAction(e -> filterMenuItems(categoryFilter.getValue()));


        filterBox.getChildren().addAll(filterLabel, categoryFilter);

        menuListView = new ListView<>();
        menuListView.setPrefHeight(400);
        menuListView.setStyle("-fx-control-inner-background: #86c05c; -fx-background-color: GREEN;");
        menuListView.setCellFactory(listView -> new MenuItemCell());
        loadMenuItems();

        frameContainer.getChildren().addAll(menuTitle, filterBox, menuListView);
        menuSection.getChildren().add(frameContainer);

        return menuSection;
    }


    // 🔽 جوه StudentDashboardController

    private VBox createCartSection() {
        VBox cartSection = new VBox(15);
        cartSection.setStyle("-fx-background-color: #1f1f1f; -fx-padding: 15; -fx-border-radius: 5;");

        Label cartTitle = new Label("🛒 Your Cart");
        cartTitle.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        cartTitle.setTextFill(Color.web("#ffb347"));

        cartListView = new ListView<>();
        cartListView.setPrefHeight(200);

        HBox cartActions = new HBox(10);
        Button clearCartButton = new Button("🗑️ Clear Cart");
        clearCartButton.setStyle(getWarningButtonStyle());
        clearCartButton.setOnAction(e -> clearCart());

        Button redeemButton = new Button("💎 Redeem Points");
        redeemButton.setStyle(getSuccessButtonStyle());
        redeemButton.setOnAction(e -> redeemPoints());

        cartActions.getChildren().addAll(clearCartButton, redeemButton);

        VBox totalSection = new VBox(10);
        totalSection.setStyle("-fx-background-color: #1e1e1e; -fx-padding: 15; -fx-border-color: #333; -fx-border-radius: 5;");
        totalLabel = new Label("Total: 0.00 EGP");
        totalLabel.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        totalLabel.setTextFill(Color.web("#87cefa"));
        totalSection.getChildren().addAll(totalLabel);

        // 🆕 جدول الأوردرات
        Label ordersTitle = new Label("📋 Your Orders");
        ordersTitle.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        ordersTitle.setTextFill(Color.LIGHTGREEN);

        ordersTable = new TableView<>(); // ✅ Global
        ordersTable.setPrefHeight(200);

        TableColumn<Order, Number> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(data -> new javafx.beans.property.SimpleIntegerProperty(data.getValue().getId()));

        TableColumn<Order, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getStatus().toString()));

        TableColumn<Order, String> totalCol = new TableColumn<>("Total");
        totalCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(
                data.getValue().total() != null ?
                        data.getValue().total().getAmount() + " " + data.getValue().total().getCurrency() :
                        "0.00 EGP"));

        TableColumn<Order, String> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(
                data.getValue().getOrderDate() != null ? data.getValue().getOrderDate().toString() : "N/A"));

        ordersTable.getColumns().addAll(idCol, statusCol, totalCol, dateCol);

        // تحميل الأوردرات الخاصة بالطالب
        loadStudentOrders(ordersTable);

        // 🆕 Timeline يعمل Refresh كل 5 ثواني
        javafx.animation.Timeline timeline = new javafx.animation.Timeline(
                new javafx.animation.KeyFrame(javafx.util.Duration.seconds(5), e -> refreshOrders())
        );
        timeline.setCycleCount(javafx.animation.Animation.INDEFINITE);
        timeline.play();

        cartSection.getChildren().addAll(cartTitle, cartListView, cartActions, totalSection, ordersTitle, ordersTable);
        return cartSection;
    }

    // 🆕 دالة تحميل الأوردرات
    private void loadStudentOrders(TableView<Order> ordersTable) {
        Student student = mainApp.getCurrentStudent();
        if (student == null) return;

        try {
            // Use OrderDAO directly or through a helper method in OrderProcessor
            List<Order> studentOrders = mainApp.getOrderProcessor().getOrdersByStudent(student.getId());
            ordersTable.setItems(FXCollections.observableArrayList(studentOrders));
        } catch (Exception e) {
            mainApp.showErrorDialog("Error", "Failed to load student orders: " + e.getMessage());
        }
    }


    // 🆕 Refresh Orders Table
    private void refreshOrders() {
        Student student = mainApp.getCurrentStudent();
        if (student == null) return;
        try {
            List<Order> studentOrders = mainApp.getOrderProcessor().getOrdersByStudent(student.getId());
            ordersTable.setItems(FXCollections.observableArrayList(studentOrders));
        } catch (Exception e) {
            mainApp.showErrorDialog("Error", "Failed to load student orders: " + e.getMessage());
        }
    }





    private VBox createOrderActions() {
        VBox orderActions = new VBox(15);
        orderActions.setPadding(new Insets(20));
        orderActions.setStyle("-fx-background-color: #1f1f1f;");

        Label orderTitle = new Label("💳 Complete Your Order");
        orderTitle.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        orderTitle.setTextFill(Color.WHITE);

        HBox paymentBox = new HBox(15);
        paymentBox.setAlignment(Pos.CENTER_LEFT);

        Label paymentLabel = new Label("Payment Method:");
        paymentLabel.setTextFill(Color.LIGHTGRAY);
        paymentMethodCombo = new ComboBox<>();
        paymentMethodCombo.getItems().addAll(PaymentMethod.values());
        paymentMethodCombo.setValue(PaymentMethod.CASH);

        Button placeOrderButton = new Button("🛍️ Place Order");
        placeOrderButton.setStyle(getPrimaryButtonStyle());
        placeOrderButton.setOnAction(e -> placeOrder());

        paymentBox.getChildren().addAll(paymentLabel, paymentMethodCombo, placeOrderButton);
        orderActions.getChildren().addAll(orderTitle, paymentBox);
        return orderActions;
    }

    private void loadMenuItems() {
        try {
            List<MenuItem> menuItems = mainApp.getMenuManager().listItems();
            ObservableList<MenuItem> items = FXCollections.observableArrayList(menuItems);
            menuListView.setItems(items);
        } catch (Exception e) {
            mainApp.showErrorDialog("Error", "Failed to load menu items: " + e.getMessage());
        }
    }

    private void filterMenuItems(Category category) {
        try {
            // جلب كل العناصر من المينيو
            List<MenuItem> allItems = mainApp.getMenuManager().listItems();
            List<MenuItem> filteredItems;

            if (category == null) {
                // لو ما فيش فلتر، عرض كل العناصر
                filteredItems = allItems;
            } else {
                // فلترة العناصر حسب الكاتيجوري المختار
                filteredItems = allItems.stream()
                        .filter(item -> item.getCategory() == category)
                        .collect(Collectors.toList());
            }

            // تحديث الـ ListView مباشرة
            menuListView.setItems(FXCollections.observableArrayList(filteredItems));
        } catch (Exception e) {
            mainApp.showErrorDialog("Error", "Failed to filter menu items: " + e.getMessage());
        }
    }

    private double calculateTotal() {
        try {
            List<MenuItem> items = mainApp.getMenuManager().listItems();
            double sum = 0.0;
            for (Map.Entry<Integer, Integer> entry : cart.entrySet()) {
                MenuItem item = items.stream().filter(mi -> mi.getId() == entry.getKey()).findFirst().orElse(null);
                if (item != null) {
                    sum += item.getPrice().getAmount().doubleValue() * entry.getValue();
                }
            }
            return sum - appliedDiscount;
        } catch (Exception e) {
            return 0.0;
        }
    }

    private void updateCartDisplay() {
        List<String> cartItems = new ArrayList<>();
        try {
            List<MenuItem> menuItems = mainApp.getMenuManager().listItems();
            for (Map.Entry<Integer, Integer> entry : cart.entrySet()) {
                MenuItem item = menuItems.stream()
                        .filter(menuItem -> menuItem.getId() == entry.getKey())
                        .findFirst().orElse(null);
                if (item != null) {
                    double itemTotal = item.getPrice().getAmount().doubleValue() * entry.getValue();
                    cartItems.add(String.format("%s x%d - %.2f EGP", item.getName(), entry.getValue(), itemTotal));
                }
            }
        } catch (Exception ignored) {}

        cartListView.setItems(FXCollections.observableArrayList(cartItems));
        totalLabel.setText(String.format("Total: %.2f EGP", calculateTotal()));
    }

    private void addToCart(MenuItem item) {
        cart.put(item.getId(), cart.getOrDefault(item.getId(), 0) + 1);
        updateCartDisplay();
        updateLoyaltyPoints();
    }

    private void clearCart() {
        cart.clear();
        appliedDiscount = 0.0;
        appliedPoints = 0;
        updateCartDisplay();
    }

    private void placeOrder() {
        if (cart.isEmpty()) {
            mainApp.showErrorDialog("Empty Cart", "Please add items to your cart before placing an order.");
            return;
        }
        try {
            List<Selection> selections = new ArrayList<>();
            for (Map.Entry<Integer, Integer> entry : cart.entrySet()) {
                selections.add(new Selection(entry.getKey(), entry.getValue()));
            }

            double totalAmount = calculateTotal();
            boolean orderSuccess = mainApp.getOrderProcessor().placeOrderWithPayment(
                    mainApp.getCurrentStudent(), selections, paymentMethodCombo.getValue());

            if (orderSuccess) {
                int earnedPoints = (int) (totalAmount / 10);
                if (earnedPoints > 0) {
                    mainApp.getCurrentStudent().getLoyaltyAccount().addPoints(earnedPoints);
                }

                mainApp.showSuccessDialog("Order Placed!",
                        String.format("Your order has been placed successfully!\nTotal: %.2f EGP\nPayment Method: %s\nLoyalty Points Earned: %d",
                                totalAmount, paymentMethodCombo.getValue(), earnedPoints));

                clearCart();
                updateLoyaltyPoints();

                // الحصول على آخر أوردر للطالب
                Order latestOrder = mainApp.getOrderProcessor().getLastOrderForStudent(mainApp.getCurrentStudent().getId());

                // تحديث الجدول فوراً ليظهر الأوردر كـ NEW
                refreshOrders();

                // تحويل الأوردر من NEW → PREPARING بعد 15 ثانية
                javafx.animation.Timeline timelinePreparing = new javafx.animation.Timeline(
                        new javafx.animation.KeyFrame(javafx.util.Duration.seconds(10), e -> {
                            latestOrder.setStatus(OrderStatus.PREPARING);
                            refreshOrders(); // تحديث الجدول
                            showNotification("Your order is PREPARING, please wait!");
                        })
                );
                timelinePreparing.setCycleCount(1);
                timelinePreparing.play();

                // تحويل الأوردر من PREPARING → READY بعد 30 ثانية إضافية (إجمالي 45 ثانية من البداية)
//                javafx.animation.Timeline timelineReady = new javafx.animation.Timeline(
//                        new javafx.animation.KeyFrame(javafx.util.Duration.seconds(45), e -> {
//                            latestOrder.setStatus(OrderStatus.READY);
//                            refreshOrders(); // تحديث الجدول
//                            showNotification("Your order #" + latestOrder.getId() + " is READY for pickup!");
//                        })
//                );
//                timelineReady.setCycleCount(1);
//                timelineReady.play();

            } else {
                mainApp.showErrorDialog("Order Failed", "Failed to process your order. Please try again.");
            }
        } catch (Exception e) {
            mainApp.showErrorDialog("Order Failed", "Failed to place order: " + e.getMessage());
        }
    }







    // 🔔 استدعِ دي من الأدمن/Gui لما الأوردر يتحول READY
    public void onOrderStatusUpdated(Order order) {
        if (order == null || mainApp.getCurrentStudent() == null) return;

        if (order.getStudentId() == mainApp.getCurrentStudent().getId()) {
            String message;
            if (order.getStatus() == OrderStatus.PREPARING) {
                message = "Your order #" + order.getId() + " is now PREPARING. Please wait!";
                showNotification(message);
            } else if (order.getStatus() == OrderStatus.READY) {
                message = "Your order #" + order.getId() + " is READY for pickup!";
                showNotification(message);

                // إرسال إيميل تلقائي
                String studentEmail = mainApp.getCurrentStudent().getEmail(); // لازم يكون محفوظ
                if (studentEmail != null && !studentEmail.isEmpty()) {
                    Utils.EmailSender.sendEmail(studentEmail, "Order Ready!", message);
                }
            }
        }
    }


    // 🔔 Notification for student
    public void showNotification(String message) {
        notificationLabel.setText("🔔 " + message);
        notificationLabel.setVisible(true);

        PauseTransition hide = new PauseTransition(Duration.seconds(5));
        hide.setOnFinished(ev -> notificationLabel.setVisible(false));
        hide.play();
    }

    // ===================== REDEEM POINTS =====================
    private void redeemPoints() {
        ChoiceDialog<String> redeemDialog = new ChoiceDialog<>(
                "10% Discount",
                "10% Discount",
                "FREE Coffee",
                "Buy 1 Get 1 Invisible Burger 🍔👻",
                "Mystery Snack Box 🎁"
        );
        redeemDialog.setTitle("Redeem Options");
        redeemDialog.setHeaderText("Choose how to redeem your points (Funny Offers Included!)");
        redeemDialog.setContentText("Options:");

        redeemDialog.showAndWait().ifPresent(choice -> {
            Student student = mainApp.getCurrentStudent();
            switch (choice) {
                case "10% Discount" -> {
                    if (student.getLoyaltyAccount().getPoints() < 100) {
                        mainApp.showErrorDialog("Insufficient Points", "You need at least 100 points for 10% discount.");
                        return;
                    }
                    appliedDiscount = calculateTotal() * 0.1;
                    appliedPoints = 100;
                    student.getLoyaltyAccount().deductPoints(100);
                    mainApp.showSuccessDialog("Discount Applied", "10% discount applied! 100 points deducted.");
                }
                case "FREE Coffee" -> {
                    if (student.getLoyaltyAccount().getPoints() < 200) {
                        mainApp.showErrorDialog("Insufficient Points", "You need at least 200 points for a free coffee.");
                        return;
                    }
                    appliedPoints = 200;
                    student.getLoyaltyAccount().deductPoints(200);
                    try {
                        MenuItem coffeeItem = mainApp.getMenuManager().listItems().stream()
                                .filter(it -> it.getName().equalsIgnoreCase("Coffee"))
                                .findFirst().orElse(null);
                        if (coffeeItem != null) {
                            cart.put(coffeeItem.getId(), cart.getOrDefault(coffeeItem.getId(), 0) + 1);
                        }
                    } catch (Exception ex) {
                        mainApp.showErrorDialog("Error", "Failed to add FREE Coffee: " + ex.getMessage());
                    }
                    mainApp.showSuccessDialog("Free Coffee", "FREE Coffee added to your cart! 100 points deducted.");
                }
                case "Buy 1 Get 1 Invisible Burger 🍔👻" -> {
                    if (student.getLoyaltyAccount().getPoints() < 150) {
                        mainApp.showErrorDialog("Insufficient Points", "You need at least 150 points for this invisible offer.");
                        return;
                    }
                    student.getLoyaltyAccount().deductPoints(150);
                    mainApp.showSuccessDialog("Invisible Burger", "You got 1 invisible burger for free! 🍔👻");
                }
                case "Mystery Snack Box 🎁" -> {
                    if (student.getLoyaltyAccount().getPoints() < 140) {
                        mainApp.showErrorDialog("Insufficient Points", "You need at least 140 points for the Mystery Snack Box.");
                        return;
                    }
                    student.getLoyaltyAccount().deductPoints(140);
                    mainApp.showSuccessDialog("Mystery Snack Box", "A surprise snack box added to your cart! 🎁");
                }
            }
            updateCartDisplay();
            updateLoyaltyPoints();
        });
    }

    private void updateLoyaltyPoints() {
        loyaltyPointsLabel.setText("🎁 Loyalty Points: " +
                mainApp.getCurrentStudent().getLoyaltyAccount().getPoints());
    }

    // ===================== STYLES =====================
    private String getPrimaryButtonStyle() {
        return "-fx-background-color: #1e90ff; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 20; -fx-background-radius: 5;";
    }
    private String getSecondaryButtonStyle() {
        return "-fx-background-color: #6c757d; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 20; -fx-background-radius: 5;";
    }
    private String getSuccessButtonStyle() {
        return "-fx-background-color: #28a745; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 20; -fx-background-radius: 5;";
    }
    private String getDangerButtonStyle() {
        return "-fx-background-color: #dc3545; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 20; -fx-background-radius: 5;";
    }
    private String getWarningButtonStyle() {
        return "-fx-background-color: #ffc107; -fx-text-fill: black; -fx-font-weight: bold; -fx-padding: 10 20; -fx-background-radius: 5;";
    }
    private String getBackButtonStyle() {
        return "-fx-background-color: transparent; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14;";
    }

    // ===================== MENU ITEM CELL =====================
    private class MenuItemCell extends ListCell<MenuItem> {
        private final HBox content;
        private final Label nameLabel;
        private final Label priceLabel;
        private final Button addButton;

        public MenuItemCell() {
            super();
            nameLabel = new Label();
            nameLabel.setTextFill(Color.BLACK);
            nameLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));

            priceLabel = new Label();
            priceLabel.setTextFill(Color.BLACK);
            priceLabel.setFont(Font.font("Arial", 12));

            addButton = new Button("➕");
            addButton.setStyle(getPrimaryButtonStyle());
            addButton.setOnAction(e -> {
                MenuItem item = getItem();
                if (item != null) addToCart(item);
            });

            VBox vBox = new VBox(nameLabel, priceLabel);
            vBox.setAlignment(Pos.CENTER_LEFT);
            vBox.setSpacing(5);

            content = new HBox(vBox, addButton);
            content.setAlignment(Pos.CENTER_LEFT);
            content.setSpacing(10);
        }



        @Override
        protected void updateItem(MenuItem item, boolean empty) {
            super.updateItem(item, empty);
            if (item != null && !empty) {
                nameLabel.setText(item.getName());
                priceLabel.setText(String.format("%.2f EGP", item.getPrice().getAmount().doubleValue()));
                setGraphic(content);
            } else {
                setGraphic(null);
            }
        }
    }
}
