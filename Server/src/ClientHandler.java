import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.security.cert.TrustAnchor;

public class ClientHandler implements Runnable {

    private final Socket socket;
    private final int playerID;
    private final TriviaServer server;
    private BufferedReader in;
    private PrintWriter out;
    private volatile boolean connected;
    private volatile String message;
    private int points;

    public ClientHandler(Socket socket, int playerID, TriviaServer server) throws IOException {
        this.socket = socket;
        this.playerID = playerID;
        this.server = server;
        InputStreamReader isr = new InputStreamReader(socket.getInputStream());
        in = new BufferedReader(isr);
        out = new PrintWriter(socket.getOutputStream(), true);
        connected = true;

    }


    public void run() {
        String message = null;
        try {
            while (connected) {
                message = in.readLine();

                if(message == null){
                    break;
                }

                processMessage(message);
            }


        }catch (IOException e) {
            System.out.println("Disconnected");
        }

        finally{

            disconnect();
        }
    }


    public String getMessage() {
        return this.message;
    }

public void addPoints(int points){
        this.points += points;
}

public int getPoints(){
        return this.points;
}
    void processMessage(String message) throws IOException {
        this.message = message.toLowerCase().trim();
        System.out.println("Received message: " + message);

        server.processMessage(this.message,this);
/*
        String[] packetData = message.split(",",3);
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

 */
    }



    void send(String message) throws IOException {
        if(connected) {
            out.println(message);
        }
    }


    public void disconnect() {
        if(!connected) {
            return;
        }

        try{

            socket.close();
        }catch (IOException e) {

        }finally{
            server.removePlayer(this);
        }
        connected = false;
        System.out.println("Disconnected");
        out.println("disconnected");
    }


public int getPlayerID(){
        return playerID;
}


/*
    public void checkAnswer(int choice){
        System.out.println("check answer");
        if (questionBank.getCurrentQuestion().checkAnswer(choice)) {
            out.println("Correct");
        }else{
            out.println("False");
        }




    }
*/
}
