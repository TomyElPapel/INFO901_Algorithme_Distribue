package fajitasmaster.fr.message;

public abstract class SyncMessage extends Message {

    public SyncMessage(int clock, Object payload, int sender) {
        super(clock, payload, sender);
    }
     
}
