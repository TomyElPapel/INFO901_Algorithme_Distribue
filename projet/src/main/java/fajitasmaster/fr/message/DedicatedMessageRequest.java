package fajitasmaster.fr.message;

public class DedicatedMessageRequest {
    private int from;
    private int to;
    public int getFrom() {
        return from;
    }
    public int getTo() {
        return to;
    }
    public DedicatedMessageRequest(int from, int to) {
        this.from = from;
        this.to = to;
    }
}
