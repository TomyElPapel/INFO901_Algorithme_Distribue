package fajitasmaster.fr.message;

public class BroadcastMessage extends Message {

    public BroadcastMessage(int clock, Object payload, int sender) {
        super(clock, payload, sender);
    }
}
