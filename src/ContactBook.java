import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.io.*;
import java.util.ArrayList;

public class ContactBook extends Application {

    private Stage window;
    private Scene contactListScene;
    private Scene addContactScene;

    private ListView<String> contactListView;
    private Label listErrorLabel;

    private TextField nameField;
    private TextField phoneField;
    private TextField emailField;
    private Label formErrorLabel;

    @Override
    public void start(Stage window) {
        this.window = window;
        window.setTitle("Contact Book");

        contactListScene = buildContactListScene();
        addContactScene  = buildAddContactScene();

        window.setScene(contactListScene);
        window.show();
    }

    private Scene buildContactListScene() {
        contactListView = new ListView<>();
        listErrorLabel  = new Label("");
        listErrorLabel.setStyle("-fx-text-fill: red;");

        loadContactsIntoList();

        Button addNewButton      = new Button("Add New");
        Button deleteButton      = new Button("Delete Selected");
        Button refreshButton     = new Button("Refresh");

        HBox buttonRow = new HBox(12, addNewButton, deleteButton, refreshButton);
        buttonRow.setAlignment(Pos.CENTER);

        VBox root = new VBox(12, new Label("Your Contacts"), contactListView, buttonRow, listErrorLabel);
        root.setPadding(new Insets(20));

        addNewButton.setOnAction(e -> {
            clearFormFields();
            window.setScene(addContactScene);
        });

        deleteButton.setOnAction(e -> deleteSelectedContact());
        refreshButton.setOnAction(e -> loadContactsIntoList());

        return new Scene(root, 480, 380);
    }

    private Scene buildAddContactScene() {
        nameField      = new TextField();
        phoneField     = new TextField();
        emailField     = new TextField();
        formErrorLabel = new Label("");
        formErrorLabel.setStyle("-fx-text-fill: red;");

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(12);
        form.setPadding(new Insets(20));

        form.add(new Label("Name:"),  0, 0); form.add(nameField,  1, 0);
        form.add(new Label("Phone:"), 0, 1); form.add(phoneField, 1, 1);
        form.add(new Label("Email:"), 0, 2); form.add(emailField, 1, 2);

        Button saveButton   = new Button("Save");
        Button cancelButton = new Button("Cancel");

        HBox buttonRow = new HBox(12, saveButton, cancelButton);
        buttonRow.setAlignment(Pos.CENTER);

        VBox root = new VBox(16, new Label("Add New Contact"), form, buttonRow, formErrorLabel);
        root.setPadding(new Insets(20));

        saveButton.setOnAction(e -> saveNewContact());
        cancelButton.setOnAction(e -> window.setScene(contactListScene));

        return new Scene(root, 480, 380);
    }

    private void loadContactsIntoList() {
        contactListView.getItems().clear();
        listErrorLabel.setText("");

        try {
            BufferedReader reader = new BufferedReader(new FileReader("contacts.txt"));
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length == 3) {
                    String displayText = parts[0] + " --- " + parts[1] + " @ " + parts[2];
                    contactListView.getItems().add(displayText);
                }
            }
            reader.close();
        } catch (FileNotFoundException e) {
            listErrorLabel.setText("No contacts file found yet. Add a contact to create it.");
        } catch (IOException e) {
            listErrorLabel.setText("Could not read contacts file.");
        }
    }

    private void saveNewContact() {
        String name  = nameField.getText().trim();
        String phone = phoneField.getText().trim();
        String email = emailField.getText().trim();

        if (name.isEmpty() || phone.isEmpty() || email.isEmpty()) {
            formErrorLabel.setText("All fields are required.");
            return;
        }

        try {
            BufferedWriter writer = new BufferedWriter(new FileWriter("contacts.txt", true));
            writer.write(name + "|" + phone + "|" + email);
            writer.newLine();
            writer.close();

            loadContactsIntoList();
            window.setScene(contactListScene);
        } catch (IOException e) {
            formErrorLabel.setText("Could not save contact.");
        }
    }

    private void deleteSelectedContact() {
        int selectedIndex = contactListView.getSelectionModel().getSelectedIndex();

        if (selectedIndex < 0) {
            listErrorLabel.setText("Please select a contact to delete.");
            return;
        }

        ArrayList<String> remainingLines = new ArrayList<>();

        try {
            BufferedReader reader = new BufferedReader(new FileReader("contacts.txt"));
            String line;
            int lineIndex = 0;
            while ((line = reader.readLine()) != null) {
                if (lineIndex != selectedIndex) {
                    remainingLines.add(line);
                }
                lineIndex++;
            }
            reader.close();

            BufferedWriter writer = new BufferedWriter(new FileWriter("contacts.txt", false));
            for (String remaining : remainingLines) {
                writer.write(remaining);
                writer.newLine();
            }
            writer.close();

            loadContactsIntoList();
        } catch (IOException e) {
            listErrorLabel.setText("Could not delete contact.");
        }
    }

    private void clearFormFields() {
        nameField.clear();
        phoneField.clear();
        emailField.clear();
        formErrorLabel.setText("");
    }

    public static void main(String[] args) {
        launch(args);
    }
}