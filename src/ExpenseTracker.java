import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

import java.io.*;

public class ExpenseTracker extends Application {

    private TextField categoryField;
    private TextField amountField;
    private TextField noteField;
    private Label statusLabel;
    private TextArea summaryArea;

    @Override
    public void start(Stage window) {
        window.setTitle("Expense Tracker");

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(12);
        form.setPadding(new Insets(20));

        categoryField = new TextField();
        amountField   = new TextField();
        noteField     = new TextField();

        form.add(new Label("Category:"), 0, 0); form.add(categoryField, 1, 0);
        form.add(new Label("Amount:"),   0, 1); form.add(amountField,   1, 1);
        form.add(new Label("Note:"),     0, 2); form.add(noteField,     1, 2);

        Button addButton     = new Button("Add Expense");
        Button summaryButton = new Button("Show Summary");
        Button clearButton   = new Button("Clear Fields");

        statusLabel  = new Label("");
        summaryArea  = new TextArea();
        summaryArea.setEditable(false);
        summaryArea.setPrefHeight(160);

        HBox buttonRow = new HBox(10, addButton, summaryButton, clearButton);

        VBox root = new VBox(12, form, buttonRow, statusLabel, summaryArea);
        root.setPadding(new Insets(20));

        addButton.setOnAction(e -> saveExpense());
        summaryButton.setOnAction(e -> showSummary());
        clearButton.setOnAction(e -> clearFields());

        window.setScene(new Scene(root, 460, 420));
        window.show();
    }

    private void saveExpense() {
        String category = categoryField.getText().trim();
        String amountText = amountField.getText().trim();
        String note = noteField.getText().trim();

        if (category.isEmpty() || amountText.isEmpty()) {
            showError("Category and Amount cannot be empty.");
            return;
        }

        try {
            double amount = Double.parseDouble(amountText);
            BufferedWriter writer = new BufferedWriter(new FileWriter("expenses.txt", true));
            writer.write(category + "|" + amount + "|" + note);
            writer.newLine();
            writer.close();
            statusLabel.setTextFill(Color.GREEN);
            statusLabel.setText("Saved!");
        } catch (NumberFormatException e) {
            showError("Amount must be a valid number.");
        } catch (IOException e) {
            showError("Could not save to file.");
        }
    }

    private void showSummary() {
        StringBuilder display = new StringBuilder();
        double runningTotal = 0;

        try {
            BufferedReader reader = new BufferedReader(new FileReader("expenses.txt"));
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length < 2) continue;
                String category = parts[0];
                double amount   = Double.parseDouble(parts[1]);
                String note     = parts.length == 3 ? parts[2] : "";
                runningTotal += amount;
                display.append(category)
                        .append(" --- $")
                        .append(String.format("%.2f", amount));
                if (!note.isEmpty()) display.append(" (").append(note).append(")");
                display.append("\n");
            }
            reader.close();
            display.append("\nTotal: $").append(String.format("%.2f", runningTotal));
            summaryArea.setText(display.toString());
        } catch (FileNotFoundException e) {
            summaryArea.setText("No expenses recorded yet.");
        } catch (IOException e) {
            showError("Could not read expenses file.");
        }
    }

    private void clearFields() {
        categoryField.clear();
        amountField.clear();
        noteField.clear();
        statusLabel.setText("");
    }

    private void showError(String message) {
        statusLabel.setTextFill(Color.RED);
        statusLabel.setText(message);
    }

    public static void main(String[] args) {
        launch(args);
    }
}