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






}


