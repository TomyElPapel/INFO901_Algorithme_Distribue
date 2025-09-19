package fajitasmaster.fr.message.sync;

public class DedicatedSyncMessage extends SyncMessage {
    private int target;

    public int getTarget() {
        return target;
    }

    public DedicatedSyncMessage(int clock, Object payload, int sender, int target) {
        super(clock, payload, sender);
        this.target = target;
    }
    
}
