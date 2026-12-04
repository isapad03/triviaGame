public class Game {

    private Client network;


    public Game (){


    }

public void sendMessage(String message){
 if(network!=null) {
     network.sendMessage(message);
 }else{
     System.out.println("Not connected");
 }
}

    public void sendMessage(String message, String data){
        if(network!=null) {
            network.sendMessage(message,data);
        }else{
            System.out.println("Not connected");
        }
    }


public void connectServer(String ip,gameUI ui){

        this.network = new Client(ip,ui);



}

    public void disconnectServer() {

        if (network != null) {
            network.disconnect();
            network = null;
        }
    }

}
