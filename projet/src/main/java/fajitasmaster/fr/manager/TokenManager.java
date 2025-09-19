package fajitasmaster.fr.manager;

import java.util.concurrent.Semaphore;

import com.google.common.eventbus.Subscribe;

import fajitasmaster.fr.Com;
import fajitasmaster.fr.EventBusService;
import fajitasmaster.fr.States;
import fajitasmaster.fr.message.Token;

public class TokenManager implements Runnable {
    private EventBusService bus;
    private Com com;
    private Semaphore scLock;

    public TokenManager(EventBusService bus, Com com, Semaphore scLock) {
        this.bus = bus;
        this.com = com;
        this.scLock = scLock;
        this.bus.registerSubscriber(this);
    }

    public void sendToken() {
        Token token = new Token(com.getId(), com.getSize());
        bus.postEvent(token);
    }

    @Override
    public void run() {
        
    }

    @Subscribe
    private void onToken(Token token) {
        if (token.getCurrentId() != com.getId()) {
            return;
        }

        if (com.getState() == States.Request && token.getLockedId() == -1) {
            scLock.release();
            token.setLockedId(com.getId());
        }


        if (com.getState() == States.Release && token.getLockedId() == com.getId()) {
            try {
                scLock.acquire();
            } catch (Exception e) {
            }
            token.setLockedId(-1);
            com.resetSC();
        }

        token.incrementId();
        bus.postEvent(token);
    }
}