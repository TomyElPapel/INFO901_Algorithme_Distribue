package fajitasmaster.fr.message;

public class Token {
    private int currentId = 0;
    private int lockedId = -1;
    private int size;


    public int getLockedId() {
        return lockedId;
    }

    public void setLockedId(int lockedId) {
        this.lockedId = lockedId;
    }

    public Token(int senderId, int size) {
        this.size = size;
        this.currentId = (senderId + 1) % size; 
    }

    public int getCurrentId() {
        return currentId;
    }

    public void incrementId() {
        currentId = (currentId + 1) % size;
    }

}
