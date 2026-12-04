
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.stage.Stage;

import java.awt.*;

public class gameUI extends Application {

    protected Stage stage;
    protected Scene scene;

    protected VBox panel;
    protected VBox answerBox;
    protected Game game;

    protected Label question;
    protected Button optionA;
    protected Button optionB;
    protected Button optionC;
    protected Button optionD;
    protected Button answerButton;
    protected TextArea serverIPBox;


    protected Question q;
    protected int response;
    protected String serverIP;
    protected String currentGuess;


    @Override
    public void start(Stage stage) {
        this.stage = stage;
        game = new Game();

        scene = new Scene(buildMainScreen(), 800, 600);

        stage.setTitle("Trivia!");
        stage.setScene(scene);
        stage.show();
    }

    // Switch between screens
    public void showScreen(Parent screen) {
        scene.setRoot(screen);
    }

    // Main menu screen
    public Parent buildMainScreen() {
        VBox mainPanel = new VBox(20);

        Label title = new Label("Trivia!");

        Button startButton = new Button("Start Game");

        serverIPBox = new TextArea();

        serverIPBox.setMaxSize(200, 30);
        serverIPBox.setMinSize(10, 10);


        startButton.setOnAction(e -> connectToServer());

        mainPanel.getChildren().addAll(title, startButton, serverIPBox);
        mainPanel.setAlignment(Pos.CENTER);

        return mainPanel;
    }

    // Game screen
    public void showGameScreen() {
        showScreen(buildGameScreen());
    }

    public Parent buildGameScreen() {
        panel = new VBox(15);
        answerBox = new VBox(10);

        question = new Label();
        question.setWrapText(true);
        question.setMaxWidth(Double.MAX_VALUE);
        optionA = new Button("A: ");
        optionB = new Button("B: ");
        optionC = new Button("C: ");
        optionD = new Button("D: ");
        answerButton = new Button("Next Question");


        question.setWrapText(true);
        question.setPrefHeight(250);

        optionA.setMaxWidth(Double.MAX_VALUE);
        optionB.setMaxWidth(Double.MAX_VALUE);
        optionC.setMaxWidth(Double.MAX_VALUE);
        optionD.setMaxWidth(Double.MAX_VALUE);

        answerButton.setOnAction(e -> {
            if (q != null) {
                q.checkAnswer(response);
            }
        });

        optionA.setOnAction(e -> answerQuestion("A"));
        optionB.setOnAction(e -> answerQuestion("B"));
        optionC.setOnAction(e -> answerQuestion("C"));
        optionD.setOnAction(e -> answerQuestion("D"));
        answerButton.setOnAction(e -> {nextQuestion();});

        Button menuButton = new Button("Main Menu");
        menuButton.setOnAction(e -> {
            game.disconnectServer();
            showScreen(buildMainScreen());
        });
        answerBox.getChildren().addAll(
                optionA,
                optionB,
                optionC,
                optionD,
                answerButton
        );

        panel.getChildren().addAll(
                question,
                answerBox,
                menuButton
        );

        panel.setPadding(new Insets(20));

        if (q != null) {
            updateQuestion();
        }

        return panel;
    }

    // Set the current question
    public void setQuestion(String questionData) {


        resetButtons();




String[] questionDataArr = questionData.split("\\|",-1);
System.out.println("Processed");
            System.out.println(questionDataArr);
        if (questionDataArr != null) {
            question.setText(questionDataArr[0]);

            optionA.setText("A: " + questionDataArr[1]);
            optionB.setText("B: " + questionDataArr[2]);
            optionC.setText("C: " + questionDataArr[3]);
            optionD.setText("D: " + questionDataArr[4]);

        }
    }
public void showWaitMessage(){
        question.setText("Waiting for player 2");
}

    public void showWinner(String winner){
        resetButtons();
        optionA.setDisable(true);
        optionB.setDisable(true);
        optionC.setDisable(true);
        optionD.setDisable(true);
        answerButton.setDisable(true);
        optionA.setText("A:");
        optionB.setText("B:");
        optionC.setText("C:");
        optionD.setText("D:");
        question.setText(winner);

    }

    public void answerQuestion(String choice){

        optionA.setDisable(true);
        optionB.setDisable(true);
        optionC.setDisable(true);
        optionD.setDisable(true);

game.sendMessage("ans",choice);
currentGuess = choice;

    }


public void nextQuestion(){
        game.sendMessage("nwq");

}

    // Update question and answer choices
    private void updateQuestion() {
        question.setText(q.getQuestion());

        optionA.setText("A: " + q.getOptions()[0]);
        optionB.setText("B: " + q.getOptions()[1]);
        optionC.setText("C: " + q.getOptions()[2]);
        optionD.setText("D: " + q.getOptions()[3]);

        response = -1;
    }

    public static void main(String[] args) {
        launch(args);
    }



    public void connectToServer() {
        serverIP = serverIPBox.getText().trim();
        System.out.println("Server IP: " + serverIP);

        showGameScreen();

        Thread connectionThread = new Thread(() -> {
            try {
                game.connectServer(serverIP,this);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });

        connectionThread.setDaemon(true);
        connectionThread.start();
    }



public void displayResult(String response) {

        if(response.equals(currentGuess)){
            question.setText("Correct!");
        }else{
            question.setText("Incorrect");
        }


        switch(response){
            case "A":
                optionA.setStyle("-fx-background-color: green;");
                optionB.setStyle("-fx-background-color: red;");
                optionC.setStyle("-fx-background-color: red;");
                optionD.setStyle("-fx-background-color: red;");
                break;
                case "B":
                    optionA.setStyle("-fx-background-color: red;");
                    optionB.setStyle("-fx-background-color: green;");
                    optionC.setStyle("-fx-background-color: red;");
                    optionD.setStyle("-fx-background-color: red;");
                    break;
                    case "C":
                        optionA.setStyle("-fx-background-color: red;");
                        optionB.setStyle("-fx-background-color: red;");
                        optionC.setStyle("-fx-background-color: green;");
                        optionD.setStyle("-fx-background-color: red;");
                        break;
                        case "D":
                            optionA.setStyle("-fx-background-color: red;");
                            optionB.setStyle("-fx-background-color: red;");
                            optionC.setStyle("-fx-background-color: red;");
                            optionD.setStyle("-fx-background-color: green;");
                            break;
        }



}

    public void restoreGameState(String[] state) {

        int score1 = Integer.parseInt(state[0]);
        int score2 = Integer.parseInt(state[1]);
        int selectedAnswer = Integer.parseInt(state[2]);
        boolean answered = Boolean.parseBoolean(state[3]);
        int round = Integer.parseInt(state[4]);
        boolean roundEnded = Boolean.parseBoolean(state[5]);

        Button[] buttons = {
                optionA, optionB, optionC, optionD
        };

        for (Button button : buttons) {
            button.setStyle("");
            button.setDisable(answered || roundEnded);
        }

        if (selectedAnswer >= 0 && selectedAnswer < 4) {
            buttons[selectedAnswer].setStyle(
                    "-fx-background-color: yellow;"
            );

            currentGuess = String.valueOf((char) ('A' + selectedAnswer));

        } else {
            currentGuess = null;
        }


    }

    public void resetButtons() {

        Button[] buttons = {
                optionA, optionB, optionC, optionD
        };

        for (Button button : buttons) {
            button.setStyle("");
            button.setDisable(false);
        }

        currentGuess = null;
    }

    @Override
    public void stop() {
        if (game != null) {
            game.disconnectServer();
        }
    }
}