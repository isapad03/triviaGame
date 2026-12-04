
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
private String[] packetData;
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
        packetData = message.split(",",3);
            System.out.println(packetData[0]);
   if(packetData[0].equals("nwq") && packetData.length > 1){
       System.out.println("Question recieved");
       Platform.runLater(()->{ ui.setQuestion(packetData[1]);
       });
   }else if(packetData[0].equals("win")){
       ui.showWinner(packetData[1]);

   }else if(packetData[0].equals("ans")){

       Platform.runLater(()->{ui.displayResult(packetData[1]);});


   }else if (packetData[0].equals("state")) {

       String data = packetData[1];

       // Remove the trailing player ID from the packet
       data = data.substring(0, data.lastIndexOf(","));

       String[] state = data.split("\\|");

       Platform.runLater(() -> {
           ui.restoreGameState(state);
       });
   }




    }





}
