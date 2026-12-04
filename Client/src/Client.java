
import java.io.*;
import java.net.Socket;
import java.util.Scanner;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import javafx.application.Platform;
import static java.lang.System.in;
import static java.lang.System.out;


public class Client  {
private BufferedReader in;
private PrintWriter out;
    private Socket socket;

private volatile String message;
private gameUI ui;
   // public static void main(String[] args) {
   public Client(String ip, gameUI ui) {
       this.ui = ui;

       try {
           socket = new Socket(ip, 5000);

           in = new BufferedReader(
                   new InputStreamReader(socket.getInputStream())
           );

           out = new PrintWriter(socket.getOutputStream(), true);

           Thread receiver = new Thread(() -> {
               try {
                   String message;

                   while ((message = in.readLine()) != null) {
                       processMessage(message);
                   }

               } catch (IOException e) {
                   System.out.println("Disconnected");
               }
           });

           receiver.setDaemon(true);
           receiver.start();

       } catch (IOException e) {
           throw new RuntimeException("Could not connect to server", e);
       }
   }


    public void sendMessage(String command){
        Packet packet = new Packet(command);
        out.println(packet.getPacketData());

    }


    public void sendMessage(String command,String data){
       Packet packet = new Packet(command,data);
       out.println(packet.getPacketData());

    }



    public String getMessage(){
        return message;
    }




    public void processMessage(String message) {

        System.out.println(message);

        int firstComma = message.indexOf(",");
        int lastComma = message.lastIndexOf(",");

        if (firstComma == -1 || firstComma == lastComma) {
            return;
        }

        String command = message.substring(0, firstComma);
        String data = message.substring(firstComma + 1, lastComma);


        if(command.equals("wai")){
            System.out.println("Wait message");
            Platform.runLater(() -> {ui.showWaitMessage();
            });
        }
        Platform.runLater(() -> {

            switch (command) {
                case "nwq":
                    ui.setQuestion(data);
                    break;

                case "win":
                    ui.showWinner(data);
                    break;

                case "ans":
                    ui.displayResult(data);
                    break;

                case "sta":
                    ui.restoreGameState(data.split("\\|"));
                    break;
                case "wai":
                    System.out.println("Wait message");
                    ui.showWaitMessage();
                    break;

            }

        });
    }


    public void disconnect() {
        try {
            socket.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


}
