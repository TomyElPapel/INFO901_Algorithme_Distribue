package fajitasmaster.fr.message.sync;

import fajitasmaster.fr.message.Message;

public abstract class SyncMessage extends Message {

    public SyncMessage(int clock, Object payload, int sender) {
        super(clock, payload, sender);
    }
     
}
