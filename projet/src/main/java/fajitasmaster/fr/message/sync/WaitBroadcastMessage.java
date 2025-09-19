package fajitasmaster.fr.message.sync;


public class WaitBroadcastMessage {
    private int sender;

    public WaitBroadcastMessage(int sender) {
        this.sender = sender;
    }

    public int getSender() {
        return sender;
    }
}