package mypackage;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import java.io.*;

public class ExpenseFX extends Application {
    private ExpenseManager manager = new ExpenseManager();
    private TableView<Expense> expenseTable;
    private ObservableList<Expense> expenseData = FXCollections.observableArrayList();
    private TextField paycheckField, categoryField, amountField;
    private Label balanceLabel, statusLabel;

    @Override
    public void start(Stage stage) {
        loadUserData();
        showSetupScreen(stage);
    }

    private void showSetupScreen(Stage stage) {
        VBox setupLayout = new VBox(20);
        setupLayout.setPadding(new Insets(40));
        setupLayout.setAlignment(Pos.CENTER);

        Label title = new Label("💰 Expense Manager 2025");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        paycheckField = new TextField();
        paycheckField.setPromptText("Enter paycheck amount");
        TextField dateField = new TextField();
        dateField.setPromptText("Paycheck date (dd-mm-yyyy)");
        TextField monthField = new TextField();
        monthField.setPromptText("Current month");

        Button startBtn = new Button("🚀 Start Managing");
        startBtn.setOnAction(e -> {
            try {
                manager.setPaycheck(Double.parseDouble(paycheckField.getText()));
                manager.setPaycheckDate(dateField.getText());
                manager.setCurrentMonth(monthField.getText());
                showMainScreen(stage);
            } catch (NumberFormatException ex) {
                showAlert("Error", "Invalid paycheck amount!");
            }
        });

        setupLayout.getChildren().addAll(title, paycheckField, dateField, monthField, startBtn);
        stage.setScene(new Scene(setupLayout, 400, 400));
        stage.setTitle("Expense Manager Setup");
        stage.show();
    }

    private void showMainScreen(Stage stage) {
        VBox mainLayout = new VBox(15);
        mainLayout.setPadding(new Insets(20));
        mainLayout.setAlignment(Pos.CENTER);

        // Header
        Label title = new Label("📊 " + manager.getCurrentMonth() + " Expenses");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        
        balanceLabel = new Label();
        updateBalanceDisplay();
        balanceLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        // Expense Table
        expenseTable = new TableView<>(expenseData);
        TableColumn<Expense, String> catCol = new TableColumn<>("Category");
        catCol.setCellValueFactory(new PropertyValueFactory<>("category"));
        TableColumn<Expense, Double> amtCol = new TableColumn<>("Amount");
        amtCol.setCellValueFactory(new PropertyValueFactory<>("amount"));
        expenseTable.getColumns().addAll(catCol, amtCol);

        // Input Controls
        categoryField = new TextField();
        categoryField.setPromptText("Category (Food, Rent, etc.)");
        amountField = new TextField();
        amountField.setPromptText("Amount");

        HBox inputBox = new HBox(10, categoryField, amountField);
        Button addBtn = new Button("➕ Add Expense");
        Button deleteBtn = new Button("🗑️ Delete Selected");
        Button editBtn = new Button("✏️ Edit Selected");
        Button reportBtn = new Button("📈 Report");

        addBtn.setOnAction(e -> handleAddExpense());
        deleteBtn.setOnAction(e -> handleDeleteExpense());
        editBtn.setOnAction(e -> handleEditExpense());
        reportBtn.setOnAction(e -> showReport());

        HBox buttons = new HBox(10, addBtn, deleteBtn, editBtn, reportBtn);
        statusLabel = new Label("Ready");
        statusLabel.setTextFill(Color.BLUE);

        mainLayout.getChildren().addAll(title, balanceLabel, expenseTable, 
            inputBox, buttons, statusLabel);

        stage.setScene(new Scene(mainLayout, 700, 600));
        stage.setTitle("Expense Manager - " + manager.getCurrentMonth());
    }

    private void handleAddExpense() {
        String cat = categoryField.getText().trim();
        String amtStr = amountField.getText().trim();
        
        if (cat.isEmpty() || amtStr.isEmpty()) {
            showAlert("Error", "Please enter category and amount!");
            return;
        }

        try {
            double amount = Double.parseDouble(amtStr);
            if (manager.addExpense(cat, amount)) {
                expenseData.setAll(manager.getExpenses());
                updateBalanceDisplay();
                statusLabel.setText("✅ Added: " + cat);
                statusLabel.setTextFill(Color.GREEN);
                clearInputs();
            } else {
                showAlert("Limit Reached", "Max 10 categories allowed!");
            }
        } catch (NumberFormatException e) {
            showAlert("Error", "Invalid amount!");
        }
    }

    private void handleDeleteExpense() {
        Expense selected = expenseTable.getSelectionModel().getSelectedItem();
        if (selected != null && manager.deleteExpense(selected.getCategory())) {
            expenseData.setAll(manager.getExpenses());
            updateBalanceDisplay();
            statusLabel.setText("🗑️ Deleted: " + selected.getCategory());
            statusLabel.setTextFill(Color.ORANGE);
        }
    }

    private void handleEditExpense() {
        Expense selected = expenseTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            String newCat = categoryField.getText().trim();
            String newAmtStr = amountField.getText().trim();
            
            if (!newAmtStr.isEmpty()) {
                try {
                    double newAmt = Double.parseDouble(newAmtStr);
                    if (manager.editExpense(selected.getCategory(), newAmt)) {
                        expenseData.setAll(manager.getExpenses());
                        updateBalanceDisplay();
                        statusLabel.setText("✏️ Updated: " + selected.getCategory());
                        statusLabel.setTextFill(Color.BLUE);
                        clearInputs();
                    }
                } catch (NumberFormatException e) {
                    showAlert("Error", "Invalid amount!");
                }
            }
        }
    }

    private void updateBalanceDisplay() {
        double balance = manager.getBalance();
        String status = balance >= 0 ? 
            String.format("💰 Balance: $%.2f", balance) : 
            String.format("⚠️ Deficit: $%.2f", -balance);
        balanceLabel.setText(status);
        balanceLabel.setTextFill(balance >= 0 ? Color.GREEN : Color.RED);
    }

    private void showReport() {
        double totalExp = manager.getTotalExpenses();
        String report = String.format(
            "📈 MONTHLY REPORT\nPaycheck: $%.2f\nTotal Expenses: $%.2f\nBalance: $%.2f",
            manager.getPaycheck(), totalExp, manager.getBalance()
        );
        showAlert("Expense Report", report);
    }

    private void clearInputs() {
        categoryField.clear();
        amountField.clear();
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    private void loadUserData() {
        try (BufferedReader reader = new BufferedReader(new FileReader("username.txt"))) {
            String name = reader.readLine();
            System.out.println("Welcome back, " + name + "!");
        } catch (IOException e) {
            TextInputDialog dialog = new TextInputDialog();
            dialog.setTitle("Welcome!");
            dialog.setHeaderText("Enter your name:");
            dialog.showAndWait().ifPresent(name -> {
                try (PrintWriter writer = new PrintWriter("username.txt")) {
                    writer.println(name);
                } catch (IOException ex) {
                    System.err.println("Could not save name.");
                }
            });
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}