package fajitasmaster.fr.message;

public class BroadcastSyncMessage extends SyncMessage {

    public BroadcastSyncMessage(int clock, Object payload, int sender) {
        super(clock, payload, sender);
    }
    
}
