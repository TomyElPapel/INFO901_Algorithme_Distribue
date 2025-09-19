package fajitasmaster.fr.message;

public abstract class Message {
    private int clock;
    private Object payload;
    private int sender;

    public Message(int clock, Object payload, int sender) {
        this.clock = clock;
        this.payload = payload;
        this.sender = sender;
    }

    public int getClock() {
        return clock;
    }
    public Object getPayload() {
        return payload;
    }

    public int getSender() {
        return sender;
    }
}
