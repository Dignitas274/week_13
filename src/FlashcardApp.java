import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.io.*;
import java.util.ArrayList;

public class FlashcardApp extends Application {

    private ArrayList<String[]> allCards = new ArrayList<>();
    private int currentIndex = 0;
    private boolean showingQuestion = true;

    private Label counterLabel;
    private Label cardContentLabel;
    private Button flipButton;
    private Button nextButton;
    private Button previousButton;

    @Override
    public void start(Stage window) {
        window.setTitle("Flashcard Study App");

        loadCardsFromFile();

        counterLabel = new Label();
        counterLabel.setFont(Font.font("Arial", 13));

        cardContentLabel = new Label();
        cardContentLabel.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        cardContentLabel.setWrapText(true);
        cardContentLabel.setAlignment(Pos.CENTER);
        cardContentLabel.setMaxWidth(400);
        cardContentLabel.setPadding(new Insets(20));
        cardContentLabel.setStyle("-fx-background-color: lightblue; -fx-background-radius: 8;");

        flipButton     = new Button("Flip");
        nextButton     = new Button("Next");
        previousButton = new Button("Previous");

        HBox buttonRow = new HBox(16, previousButton, flipButton, nextButton);
        buttonRow.setAlignment(Pos.CENTER);

        VBox root = new VBox(16, counterLabel, cardContentLabel, buttonRow);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(30));

        flipButton.setOnAction(e -> flipCard());
        nextButton.setOnAction(e -> goToNextCard());
        previousButton.setOnAction(e -> goToPreviousCard());

        if (allCards.isEmpty()) {
            cardContentLabel.setText("No cards found. Add cards to cards.txt and restart.");
            flipButton.setDisable(true);
            nextButton.setDisable(true);
            previousButton.setDisable(true);
        } else {
            showCurrentCard();
        }

        window.setScene(new Scene(root, 480, 300));
        window.show();
    }

    private void loadCardsFromFile() {
        try {
            BufferedReader reader = new BufferedReader(new FileReader("cards.txt"));
            String line;
            while ((line = reader.readLine()) != null) {
                String[] sides = line.split("\\|");
                if (sides.length == 2) {
                    allCards.add(sides);
                }
            }
            reader.close();
        } catch (FileNotFoundException e) {
            // file missing — handled in start()
        } catch (IOException e) {
            System.out.println("Error reading cards file.");
        }
    }

    private void showCurrentCard() {
        showingQuestion = true;
        counterLabel.setText("Card " + (currentIndex + 1) + " / " + allCards.size());
        cardContentLabel.setText(allCards.get(currentIndex)[0]);
        cardContentLabel.setStyle("-fx-background-color: lightblue; -fx-background-radius: 8;");
    }

    private void flipCard() {
        if (showingQuestion) {
            cardContentLabel.setText(allCards.get(currentIndex)[1]);
            cardContentLabel.setStyle("-fx-background-color: lightgreen; -fx-background-radius: 8;");
            showingQuestion = false;
        } else {
            cardContentLabel.setText(allCards.get(currentIndex)[0]);
            cardContentLabel.setStyle("-fx-background-color: lightblue; -fx-background-radius: 8;");
            showingQuestion = true;
        }
    }

    private void goToNextCard() {
        currentIndex = (currentIndex + 1) % allCards.size();
        showCurrentCard();
    }

    private void goToPreviousCard() {
        currentIndex = (currentIndex - 1 + allCards.size()) % allCards.size();
        showCurrentCard();
    }

    public static void main(String[] args) {
        launch(args);
    }
}