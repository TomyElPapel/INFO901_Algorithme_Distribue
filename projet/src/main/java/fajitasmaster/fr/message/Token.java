package fajitasmaster.fr.message;

import fajitasmaster.fr.Com;

public class Token {
    private int currentId = 0;
    private int lockedId = -1;


    public int getLockedId() {
        return lockedId;
    }

    public void setLockedId(int lockedId) {
        this.lockedId = lockedId;
    }

    public Token(int senderId) {
        this.currentId = (senderId + 1) % Com.size; 
    }

    public int getCurrentId() {
        return currentId;
    }

    public void incrementId() {
        currentId = (currentId + 1) % Com.size;
    }

}
