import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
public class TriviaServer {

    private static final int PORT = 5000;

    private ServerSocket serverSocket;
    private ClientHandler player1Handler;
    private ClientHandler player2Handler;
    private volatile boolean running;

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
            processMessage();

        }
    }


    public void newConnection(Socket socket) throws IOException {
        if(player1Handler == null) {
            player1Handler = new ClientHandler(socket,0);
            Thread p1Thread = new Thread(player1Handler);
            p1Thread.start();
            player1Handler.send("Welcome player 1!");
            System.out.println("New connection established!");
        } else if(player2Handler == null) {
            player2Handler = new ClientHandler(socket,1);
            Thread p2Thread = new Thread(player2Handler);
            p2Thread.start();
            player2Handler.send("Welcome player 2!");
            System.out.println("New connection established!");
        }else{
            System.out.println("Connection already established!");
            socket.close();
        }


    }




    void processMessage( ) throws IOException {
        String message = player1Handler.getMessage();
        if(message != null) {
            message = message.toLowerCase().trim();

            String[] packetData = message.split(",",3);
            String command = packetData[0];

            System.out.println("Message: " + message);

            switch (command) {
                case "hello":
                    System.out.println("hello");
                    break;

                case "nwq":
                    System.out.println("nwq");
                    player1Handler.sendNewQuestion();
                    player2Handler.sendNewQuestion();
                    break;

                case "ans":
                    System.out.println("ans");

                    switch(packetData[1]) {
                        case "a":
                            checkAnswer(0);
                            break;
                        case "b":
                            checkAnswer(1);
                            break;
                        case "c":
                            checkAnswer(2);
                            break;
                        case "d":
                            checkAnswer(3);
                            break;
                    }
                    break;

                default:
                    break;

            }

        }


    }



    public void checkAnswer(int choice){
        try {
            System.out.println("check answer");
            if (questionBank.getCurrentQuestion().checkAnswer(choice)) {
                player1Handler.send("Correct");
                player1Handler.send("Correct");
            } else {
                player1Handler.send("False");
                player1Handler.send("False");
            }

        }catch (Exception e){

        }


    }

}


