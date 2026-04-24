import javafx.animation.*;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.util.Duration;

public class CountdownTimer extends Application {

    private int remainingSeconds = 0;
    private Timeline countdown;
    private FadeTransition pulsingEffect;

    private Label timeDisplayLabel;
    private Label errorLabel;
    private TextField minutesInput;
    private Button pauseResumeButton;

    @Override
    public void start(Stage window) {
        window.setTitle("Countdown Timer");

        minutesInput = new TextField();
        minutesInput.setPromptText("Enter minutes...");
        minutesInput.setMaxWidth(160);

        timeDisplayLabel = new Label("00:00");
        timeDisplayLabel.setFont(Font.font("Courier New", FontWeight.BOLD, 52));

        errorLabel = new Label("");
        errorLabel.setStyle("-fx-text-fill: red;");

        Button startButton     = new Button("Start");
        pauseResumeButton      = new Button("Pause");
        Button resetButton     = new Button("Reset");

        pauseResumeButton.setDisable(true);

        HBox buttonRow = new HBox(16, startButton, pauseResumeButton, resetButton);
        buttonRow.setAlignment(Pos.CENTER);

        VBox root = new VBox(16, minutesInput, timeDisplayLabel, errorLabel, buttonRow);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(30));

        startButton.setOnAction(e -> startCountdown());
        pauseResumeButton.setOnAction(e -> togglePauseResume());
        resetButton.setOnAction(e -> resetTimer());

        window.setScene(new Scene(root, 340, 260));
        window.show();
    }

    private void startCountdown() {
        String input = minutesInput.getText().trim();

        try {
            int minutes = Integer.parseInt(input);
            if (minutes <= 0) {
                errorLabel.setText("Please enter a number greater than 0.");
                return;
            }

            errorLabel.setText("");
            remainingSeconds = minutes * 60;
            updateTimeDisplay();

            if (countdown != null) {
                countdown.stop();
            }
            if (pulsingEffect != null) {
                pulsingEffect.stop();
                timeDisplayLabel.setOpacity(1.0);
                timeDisplayLabel.setStyle("-fx-font-family: 'Courier New'; -fx-font-size: 52; -fx-font-weight: bold;");
            }

            countdown = new Timeline(new KeyFrame(Duration.seconds(1), e -> tickOneSecond()));
            countdown.setCycleCount(Timeline.INDEFINITE);
            countdown.play();

            pauseResumeButton.setDisable(false);
            pauseResumeButton.setText("Pause");

        } catch (NumberFormatException e) {
            errorLabel.setText("Invalid input. Please enter a whole number.");
        }
    }

    private void tickOneSecond() {
        remainingSeconds--;
        updateTimeDisplay();

        if (remainingSeconds <= 0) {
            countdown.stop();
            pauseResumeButton.setDisable(true);
            timeDisplayLabel.setStyle(
                    "-fx-font-family: 'Courier New'; -fx-font-size: 52; -fx-font-weight: bold; -fx-text-fill: red;"
            );
            startPulsingEffect();
        }
    }

    private void updateTimeDisplay() {
        int minutes = remainingSeconds / 60;
        int seconds = remainingSeconds % 60;
        timeDisplayLabel.setText(String.format("%02d:%02d", minutes, seconds));
    }

    private void togglePauseResume() {
        if (countdown.getStatus() == Animation.Status.RUNNING) {
            countdown.pause();
            pauseResumeButton.setText("Resume");
        } else {
            countdown.play();
            pauseResumeButton.setText("Pause");
        }
    }

    private void resetTimer() {
        if (countdown != null) countdown.stop();
        if (pulsingEffect != null) {
            pulsingEffect.stop();
            timeDisplayLabel.setOpacity(1.0);
        }

        remainingSeconds = 0;
        timeDisplayLabel.setText("00:00");
        timeDisplayLabel.setStyle(
                "-fx-font-family: 'Courier New'; -fx-font-size: 52; -fx-font-weight: bold; -fx-text-fill: black;"
        );
        pauseResumeButton.setDisable(true);
        pauseResumeButton.setText("Pause");
        errorLabel.setText("");
    }