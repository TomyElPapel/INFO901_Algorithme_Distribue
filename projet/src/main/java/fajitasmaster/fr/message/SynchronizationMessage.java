package fajitasmaster.fr.message;

public class SynchronizationMessage {
    private int clock = 0;

    public SynchronizationMessage(int synchroCount) {
        this.clock = synchroCount;
    }

    public int getClock() {
        return clock;
    }
}
