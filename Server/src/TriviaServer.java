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


    public synchronized void newConnection(Socket socket) throws IOException {
        if(player1Handler == null) {
            player1Handler = new ClientHandler(socket,0,this);
            Thread p1Thread = new Thread(player1Handler);
            p1Thread.start();
            player1Handler.send("Welcome player 1!");
            System.out.println("New connection established!");
        } else if(player2Handler == null) {
            player2Handler = new ClientHandler(socket,1,this);
            Thread p2Thread = new Thread(player2Handler);
            p2Thread.start();
            player2Handler.send("Welcome player 2!");
            System.out.println("New connection established!");
        }else{
            System.out.println("Connection already established!");
            socket.close();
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
                System.out.println("nwq");
                sendNewQuestion();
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



    public void checkAnswer(int choice, ClientHandler sender) throws IOException {


        if(currentQuestion == null) {
            sender.send("no question");
            return;
        }



        if(questionsAnswered >= 3) {choseWinner();
        return;
        }

            Packet p = new Packet("ans",questionBank.getCurrentQuestion().getAnswer());
            System.out.println("check answer:" + questionsAnswered);
            if (questionBank.getCurrentQuestion().checkAnswer(choice)) {
                sender.send(p.getPacketData());
                sender.addPoints(10);
            } else {
                sender.send(p.getPacketData());
            }

        questionsAnswered++;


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

    public void choseWinner() throws IOException {
       if(player1Handler == null || player2Handler == null) {
           if(player1Handler.getPoints() > player2Handler.getPoints()) {
               Packet packet = new Packet("win","Player 1 won!");
               sendtoBoth(packet.getPacketData());
           }else{
               Packet packet = new Packet("win","Player 2 won!");
               sendtoBoth(packet.getPacketData());
           }
       }

    }




    public void sendNewQuestion() throws IOException {
       currentQuestion =  questionBank.getNewQuestion();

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
        player1Handler.send(message);
        player2Handler.send(message);
    }

}


