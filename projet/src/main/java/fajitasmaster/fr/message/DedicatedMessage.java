package fajitasmaster.fr.message;

public class DedicatedMessage extends Message {
    private int target;

    public int getTarget() {
        return target;
    }

    public DedicatedMessage(int clock, Object payload, int sender, int target) {
        super(clock, payload, sender);
        this.target = target;
    }
    
}
