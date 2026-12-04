import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
public class TriviaServer {

    private static final int PORT = 5000;

    private ServerSocket serverSocket;
    private ClientHandler player1Handler;
    private ClientHandler player2Handler;
    private volatile boolean running;
    private int questionsAnswered = 0;
    private Question currentQuestion;
    private questionBank questionBank = new questionBank();
    private int[] scores = {0, 0};
    private int[] answers = {-1, -1};
    private boolean[] answered = {false, false};

    private int round = 0;
    private boolean roundEnded = false;



    public static void main(String[] args) {
        TriviaServer server = new TriviaServer();
        try {
            server.startServer();
        } catch (IOException e) {

            e.printStackTrace();

        }
    }


    public void startServer() throws IOException {
        running = true;
        serverSocket = new ServerSocket(PORT);
        System.out.println("Trivia Server Started on port " + PORT);
        Thread connection = new Thread(() -> {
            try {
                connectClients();


            } catch (IOException e) {
                e.printStackTrace();

            }
        });
        connection.start();


    }


    public void connectClients() throws IOException {
        while (running) {

            Socket socket = serverSocket.accept();
            newConnection(socket);


        }
    }


    public synchronized void newConnection(Socket socket)
            throws IOException {

        if (player1Handler == null) {

            player1Handler = new ClientHandler(socket, 0, this);


            Thread p1Thread = new Thread(player1Handler);
            p1Thread.start();


            restoreGameState(player1Handler, 0);
            if(player2Handler == null && !roundEnded) {
                Packet p = new Packet("wai");
                player1Handler.send(p.getPacketData());
            }

        } else if (player2Handler == null) {

            player2Handler = new ClientHandler(socket, 1, this);

            Thread p2Thread = new Thread(player2Handler);
            p2Thread.start();

            restoreGameState(player2Handler, 1);

        } else {
            socket.close();
        }

        if (player1Handler != null && player2Handler != null
                && currentQuestion == null && !roundEnded) {

            sendNewQuestion();
        }
    }




    public synchronized void processMessage(
            String message, ClientHandler sender) throws IOException {

        message = message.toLowerCase().trim();

        String[] packetData = message.split(",", 3);
        String command = packetData[0];

        System.out.println("Message: " + message);

        switch (command) {

            case "hello":
                System.out.println("hello");
                break;

            case "nwq":
                if (!roundEnded && (currentQuestion == null ||
                        (answered[0] && answered[1]))) {

                    sendNewQuestion();
                }
                break;

            case "ans":
                System.out.println("ans");

                if (packetData.length < 2) {
                    break;
                }

                switch (packetData[1]) {
                    case "a":
                        checkAnswer(0, sender);
                        break;

                    case "b":
                        checkAnswer(1, sender);
                        break;

                    case "c":
                        checkAnswer(2, sender);
                        break;

                    case "d":
                        checkAnswer(3, sender);
                        break;
                }
                break;

            default:
                break;
        }
    }



    public synchronized void checkAnswer(int choice, ClientHandler sender)
            throws IOException {

        int playerID = sender.getPlayerID();

        if (currentQuestion == null || roundEnded ||
                answered[playerID] || choice < 0 || choice > 3) {
            return;
        }

        answered[playerID] = true;
        answers[playerID] = choice;

        if (currentQuestion.checkAnswer(choice)) {
            scores[playerID] += 10;
        }

        Packet packet = new Packet(
                "ans", currentQuestion.getAnswer()
        );

        sender.send(packet.getPacketData());



        if (answered[0] && answered[1]) {
            questionsAnswered++;

            if (questionsAnswered >= 3) {
                choseWinner();
            }
        }
    }


    public synchronized void removePlayer(ClientHandler player) {

        if(player1Handler == player) {
            player1Handler = null;
            System.out.println("Removing player 1");
        }else if(player2Handler == player) {
            player2Handler = null;
            System.out.println("Removing player 2");
        }
    }

    public synchronized void choseWinner() throws IOException {

        String winner;

        if (scores[0] > scores[1]) {
            winner = "Player 1 won!";
        } else if (scores[1] > scores[0]) {
            winner = "Player 2 won!";
        } else {
            winner = "Tie!";
        }

        roundEnded = true;

        Packet packet = new Packet("win", winner);
        sendtoBoth(packet.getPacketData());
    }




    public void sendNewQuestion() throws IOException {
       currentQuestion =  questionBank.getNewQuestion();

       round ++;
       roundEnded = false;
       answered[0] = false;
       answered[1] = false;
       answers[0] = -1;
       answers[1] = -1;

        String questionData = questionBank.getCurrentQuestion().getQuestionData();

        Packet packet = new Packet("nwq",questionData);
        if(player1Handler != null) {
            player1Handler.send(packet.getPacketData());
        }
        if(player2Handler != null) {
            player2Handler.send(packet.getPacketData());
        }




    }


    public void sendtoBoth(String message) throws IOException {
        if(player1Handler != null) {
            player1Handler.send(message);
        }
        if(player2Handler != null) {
            player2Handler.send(message);
        }

    }

    public synchronized void restoreGameState(ClientHandler player, int playerID) throws IOException {
        if (roundEnded) {

            String winner;

            if (scores[0] > scores[1]) {
                winner = "Player 1 won!";
            } else if (scores[1] > scores[0]) {
                winner = "Player 2 won!";
            } else {
                winner = "Tie!";
            }

            Packet packet = new Packet("win", winner);
            player.send(packet.getPacketData());

            return;
        }

        if (currentQuestion != null) {
            Packet questionPacket = new Packet(
                    "nwq", currentQuestion.getQuestionData()
            );

            player.send(questionPacket.getPacketData());
        }

        String stateData =
                scores[0] + "|" +
                        scores[1] + "|" +
                        answers[playerID] + "|" +
                        answered[playerID] + "|" +
                        round + "|" +
                        roundEnded;

        Packet statePacket = new Packet("sta", stateData);

        player.send(statePacket.getPacketData());
    }

}


