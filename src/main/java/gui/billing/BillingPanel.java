package gui.billing;

import exception.HospitalException;
import exception.PaymentException;
import gui.core.MainFrame;
import gui.core.Refreshable;
import gui.core.Theme;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Window;
import model.billing.Bill;
import model.billing.BillItem;
import model.billing.Payment;
import model.staff.Worker;
import pattern.payment.CardPayment;
import pattern.payment.CashPayment;
import pattern.payment.IPaymentStrategy;
import pattern.payment.InsurancePayment;
import service.billing.BillingService;
import service.people.AuthService;
import util.Validator;

import java.util.List;
import java.util.Locale;

// screen for viewing patient bills, applying discounts, processing payments, and printing receipts
public class BillingPanel extends BorderPane implements Refreshable {
    private final MainFrame frame;
    private final BillingService bs;
    private final AuthService auth;

    private final TableView<Bill> billTable = new TableView<>();
    private final TableView<BillItem> itemsTable = new TableView<>();

    private final ComboBox<String> methodCombo = new ComboBox<>();
    private final TextField amountField = new TextField();
    private final TextField discountField = new TextField();
    private final TextField cardField = new TextField();
    private final TextField insuranceField = new TextField();
    private final TextField coverageField = new TextField();

    private final Label totalLabel = new Label("Total: 0.00 EGP");
    private final Label balanceLabel = new Label("Balance: 0.00 EGP");

    private final Button payButton = new Button("Record Payment");
    private final Button discountButton = new Button("Apply Discount");
    private final Button receiptButton = new Button("Print Receipt");
    private final Button cancelBillButton = new Button("Cancel Bill");

    private VBox cardBox;
    private VBox insuranceBox;

    public BillingPanel(MainFrame frame, BillingService bs, AuthService auth) {
        this.frame = frame;
        this.bs = bs;
        this.auth = auth;
        initUI();
    }

    private void initUI() {
        setPadding(new Insets(0));
        setTop(Theme.createHeader("Billing & Payments"));

        setupBillTable();
        setupItemsTable();

        // Left side: bills list on top, selected bill's line items below
        Label itemsTitle = new Label("Bill Items");
        itemsTitle.setFont(Theme.LABEL_FONT);

        VBox tablesBox = new VBox(14, billTable, itemsTitle, itemsTable);
        VBox.setVgrow(billTable, Priority.ALWAYS);
        VBox.setVgrow(itemsTable, Priority.SOMETIMES);
        tablesBox.getStyleClass().add("card");

        // Right side: payment & discount form
        VBox formBox = buildActionPanel();

        HBox content = new HBox(18, tablesBox, formBox);
        content.setPadding(new Insets(16, 0, 0, 0));
        HBox.setHgrow(tablesBox, Priority.ALWAYS);
        setCenter(content);

        billTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> onBillSelected());
        onMethodChanged();
        onBillSelected();
    }

    private void setupBillTable() {
        TableColumn<Bill, String> idCol = col("ID", Bill::getId);
        TableColumn<Bill, String> patientCol = col("Patient", Bill::getPatientId);
        TableColumn<Bill, String> dateCol = col("Date", b -> b.getDate().toString());
        TableColumn<Bill, String> totalCol = col("Total", b -> formatMoney(b.getTotal()));
        TableColumn<Bill, String> paidCol = col("Paid", b -> formatMoney(b.getPaidAmount()));
        TableColumn<Bill, String> balanceCol = col("Balance", b -> formatMoney(b.getBalance()));
        TableColumn<Bill, String> statusCol = col("Status", b -> b.getStatus().getLabel());

        billTable.getColumns().setAll(List.of(idCol, patientCol, dateCol, totalCol, paidCol, balanceCol, statusCol));
        Theme.styleTable(billTable);
    }

    private void setupItemsTable() {
        TableColumn<BillItem, String> descCol = itemCol("Description", BillItem::getDescription);
        TableColumn<BillItem, String> typeCol = itemCol("Type", BillItem::getType);
        TableColumn<BillItem, String> qtyCol = itemCol("Qty", i -> String.valueOf(i.getQuantity()));
        TableColumn<BillItem, String> priceCol = itemCol("Unit Price", i -> formatMoney(i.getUnitPrice()));
        TableColumn<BillItem, String> subCol = itemCol("Subtotal", i -> formatMoney(i.getSubtotal()));

        itemsTable.getColumns().setAll(List.of(descCol, typeCol, qtyCol, priceCol, subCol));
        itemsTable.setPrefHeight(190);
        Theme.styleTable(itemsTable);
    }

    private VBox buildActionPanel() {
        totalLabel.setFont(Theme.LABEL_FONT);
        balanceLabel.setFont(Theme.LABEL_FONT);
        balanceLabel.setTextFill(Theme.ACCENT);

        methodCombo.setItems(FXCollections.observableArrayList("Cash", "Card", "Insurance"));
        methodCombo.setValue("Cash");
        methodCombo.setMaxWidth(Double.MAX_VALUE);
        methodCombo.setOnAction(e -> onMethodChanged());
        Theme.styleField(methodCombo);

        amountField.setPromptText("Amount (EGP)");
        discountField.setPromptText("Discount amount (EGP)");
        cardField.setPromptText("16-digit card number");
        insuranceField.setPromptText("Insurance policy number");
        coverageField.setPromptText("Coverage % (0 - 100)");

        Theme.styleField(amountField);
        Theme.styleField(discountField);
        Theme.styleField(cardField);
        Theme.styleField(insuranceField);
        Theme.styleField(coverageField);

        cardBox = new VBox(5, new Label("Card Number"), cardField);
        insuranceBox = new VBox(5, new Label("Insurance No"), insuranceField, new Label("Coverage (%)"), coverageField);

        Theme.styleButton(payButton);
        Theme.styleButton(discountButton);
        Theme.styleButton(receiptButton);
        Theme.styleDangerButton(cancelBillButton);

        payButton.setMaxWidth(Double.MAX_VALUE);
        discountButton.setMaxWidth(Double.MAX_VALUE);
        receiptButton.setMaxWidth(Double.MAX_VALUE);
        cancelBillButton.setMaxWidth(Double.MAX_VALUE);

        payButton.setOnAction(e -> onPay());
        discountButton.setOnAction(e -> onDiscount());
        receiptButton.setOnAction(e -> onPrintReceipt());
        cancelBillButton.setOnAction(e -> onCancelBill());

        VBox box = new VBox(10,
                totalLabel, balanceLabel,
                new Label("Payment Method"), methodCombo,
                cardBox, insuranceBox,
                new Label("Payment Amount"), amountField, payButton,
                new Label("Discount"), discountField, discountButton,
                receiptButton, cancelBillButton
        );
        box.setPrefWidth(300);
        box.setAlignment(Pos.TOP_LEFT);
        box.getStyleClass().add("card");
        return box;
    }

    @Override
    public void refresh() {
        Bill previous = billTable.getSelectionModel().getSelectedItem();
        String selectedId = previous != null ? previous.getId() : null;

        List<Bill> bills = bs.getAllBills();
        billTable.setItems(FXCollections.observableArrayList(bills));
        billTable.refresh();
        if (selectedId != null) {
            for (Bill b : bills) {
                if (selectedId.equals(b.getId())) {
                    billTable.getSelectionModel().select(b);
                    break;
                }
            }
        }
        onBillSelected();
    }

    private void onBillSelected() {
        Bill selected = billTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            itemsTable.getItems().clear();
            totalLabel.setText("Total: 0.00 EGP");
            balanceLabel.setText("Balance: 0.00 EGP");
            amountField.clear();
            payButton.setDisable(true);
            discountButton.setDisable(true);
            receiptButton.setDisable(true);
            cancelBillButton.setDisable(true);
            return;
        }

        itemsTable.setItems(FXCollections.observableArrayList(selected.getItems()));
        totalLabel.setText("Total: " + formatMoney(selected.getTotal()));
        balanceLabel.setText("Balance: " + formatMoney(selected.getBalance()));
        amountField.setText(String.format(Locale.US, "%.2f", selected.getBalance()));

        boolean closed = selected.getStatus().isFinal();
        payButton.setDisable(closed);
        discountButton.setDisable(closed);
        receiptButton.setDisable(selected.getPaidAmount() <= 0);
        cancelBillButton.setDisable(closed || selected.getPaidAmount() > 0);
    }

    // Show only the input fields required by the selected payment strategy
    private void onMethodChanged() {
        String method = methodCombo.getValue();
        boolean isCard = "Card".equals(method);
        boolean isInsurance = "Insurance".equals(method);

        cardBox.setVisible(isCard);
        cardBox.setManaged(isCard);
        insuranceBox.setVisible(isInsurance);
        insuranceBox.setManaged(isInsurance);
    }

    private IPaymentStrategy buildStrategy() throws HospitalException {
        String method = methodCombo.getValue();
        if ("Card".equals(method)) {
            return new CardPayment(cardField.getText());
        }
        if ("Insurance".equals(method)) {
            double coverage = Validator.parseDouble(coverageField.getText(), "Coverage percentage");
            return new InsurancePayment(insuranceField.getText(), coverage);
        }
        return new CashPayment();
    }

    private void onPay() {
        Bill selected = billTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Theme.showError(owner(), "Please select a bill first.");
            return;
        }
        try {
            double amount = Validator.parseDouble(amountField.getText(), "Payment amount");
            IPaymentStrategy strategy = buildStrategy();
            Worker current = auth.getCurrentWorker();
            String workerId = current != null ? current.getId() : "WRK-001";

            bs.pay(selected.getId(), strategy, amount, workerId);
            cardField.clear();
            refresh();
            Theme.showInfo(owner(), "Payment recorded successfully!");
        } catch (PaymentException e) {
            // Card decline or invalid amount leaves the bill untouched
            Theme.showError(owner(), e.getMessage());
        } catch (HospitalException e) {
            Theme.showError(owner(), e.getMessage());
        }
    }

    private void onDiscount() {
        Bill selected = billTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Theme.showError(owner(), "Please select a bill first.");
            return;
        }
        try {
            double discount = Validator.parseDouble(discountField.getText(), "Discount");
            bs.applyDiscount(selected.getId(), discount);
            discountField.clear();
            refresh();
            Theme.showInfo(owner(), "Discount applied successfully!");
        } catch (HospitalException e) {
            Theme.showError(owner(), e.getMessage());
        }
    }

    private void onPrintReceipt() {
        Bill selected = billTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Theme.showError(owner(), "Please select a bill first.");
            return;
        }
        List<Payment> payments = bs.getPaymentsByBill(selected.getId());
        if (payments.isEmpty()) {
            Theme.showWarning(owner(), "No payments have been recorded for this bill yet.");
            return;
        }

        // Display the most recent payment receipt in a clean monospaced preview dialog
        Payment latest = payments.get(payments.size() - 1);
        TextArea area = new TextArea(latest.getReceiptText());
        area.setEditable(false);
        area.setStyle("-fx-font-family: 'Consolas'; -fx-font-size: 13px;");
        area.setPrefSize(400, 220);

        Alert dialog = new Alert(Alert.AlertType.INFORMATION);
        if (owner() != null) {
            dialog.initOwner(owner());
        }
        dialog.setTitle("Payment Receipt");
        dialog.setHeaderText("Receipt for " + selected.getId());
        dialog.getDialogPane().setContent(area);
        dialog.showAndWait();
    }

    private void onCancelBill() {
        Bill selected = billTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Theme.showError(owner(), "Please select a bill first.");
            return;
        }
        if (!Theme.confirm(owner(), "Cancel bill " + selected.getId() + "?")) {
            return;
        }
        try {
            bs.cancelBill(selected.getId());
            refresh();
            Theme.showInfo(owner(), "Bill cancelled successfully.");
        } catch (HospitalException e) {
            Theme.showError(owner(), e.getMessage());
        }
    }

    private Window owner() {
        return getScene() != null ? getScene().getWindow() : null;
    }

    private static String formatMoney(double value) {
        return String.format(Locale.US, "%.2f EGP", value);
    }

    private static TableColumn<Bill, String> col(String title, java.util.function.Function<Bill, String> getter) {
        TableColumn<Bill, String> c = new TableColumn<>(title);
        c.setCellValueFactory(data -> new SimpleStringProperty(getter.apply(data.getValue())));
        return c;
    }

    private static TableColumn<BillItem, String> itemCol(String title, java.util.function.Function<BillItem, String> getter) {
        TableColumn<BillItem, String> c = new TableColumn<>(title);
        c.setCellValueFactory(data -> new SimpleStringProperty(getter.apply(data.getValue())));
        return c;
    }
}