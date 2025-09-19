package fajitasmaster.fr;

import java.util.concurrent.Semaphore;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

import com.google.common.eventbus.Subscribe;

import fajitasmaster.fr.message.BroadcastMessage;
import fajitasmaster.fr.message.DedicatedMessage;

public class Com {
    public static int size = 0;

    private int id;
    private int clock;

    private TokenManager tokenManager;
    private Synchronizer synchronizer;
    private SyncMessageManager syncMessageManager;

    private final Semaphore scLock = new Semaphore(0);

    private final Lock clockLock = new ReentrantLock();

    private EventBusService bus;

    public MailBox mailBox = new MailBox();

    private States state = States.Null;

    public States getState() {
        return state;
    }


    public Com() {
        clock = 0;
        id = size++;

        this.bus = EventBusService.getInstance();
		this.bus.registerSubscriber(this);

        tokenManager = new TokenManager(bus, this, scLock);
        synchronizer = new Synchronizer(this);
        syncMessageManager = new SyncMessageManager(this);

        new Thread(new DebugState(this)).start();

        if (id == Launcher.maxNbProcess-1) {
            tokenManager.sendToken();
        }
    }

    public void broadcast(Object o) {
        inc_clock();
        bus.postEvent(new BroadcastMessage(clock, o, id));
    }

    public void sendTo(Object o, int to) {
        inc_clock();
        bus.postEvent(new DedicatedMessage(clock, o, id, to));
    }

    public void sendBroadcastSync(Object o) {
        state = States.WaitForRecev;
        inc_clock();
        syncMessageManager.sendBroadcast(o);
        state = States.Null;
    }

    public Object recevBroadcastSync(int from) {
        state = States.WaitForMessage;
        Pair<Object, Integer> payloadClock = syncMessageManager.recevBroadcast(from);
        updateClock(payloadClock.b);
        state = States.Null;
        return payloadClock.a;
    }



    public void sendToSync(Object o, int to) {
        state = States.WaitForRecev;
        inc_clock();
        syncMessageManager.sendTo(o, to);
        state = States.Null;
    }

    public Object recevFromSync(int from) {
        state = States.WaitForMessage;
        Pair<Object, Integer> payloadClock = syncMessageManager.recevFrom(from);
        updateClock(payloadClock.b);
        state = States.Null;
        return payloadClock.a;
    }


    public void requestSC() {
        state = States.Request;
        try {
            scLock.acquire();
        } catch (Exception e) {
        }
        state = States.Critical;
    }

    public void releaseSC() {
        scLock.release();
        state = States.Release;
    }

    public void resetSC() {
        if (state == States.Request || state == States.Critical) {
            scLock.release();
        }
        state = States.Null;
    }

    public void synchronize() {
        state = States.WaitForSyncro;
        synchronizer.synchronize();
        state = States.Null;
    }

    @Subscribe
    private void onBroadcast(BroadcastMessage broadcastMessage) {
        if (broadcastMessage.getSender() == id) return;
        updateClock(broadcastMessage.getClock());
        mailBox.add(broadcastMessage);
    }

    @Subscribe
    private void onReceive(DedicatedMessage dedicatedMessage) {
        if (dedicatedMessage.getTarget() != id) return;
        updateClock(dedicatedMessage.getClock());
        mailBox.add(dedicatedMessage);
    } 



    public void inc_clock() {
        clockLock.lock();
        clock ++;
        clockLock.unlock();
    }

    public void setClock(int clock) {
        clockLock.lock();
        this.clock = clock;
        clockLock.unlock();
    }

    public void updateClock(int clock) {
        if (this.clock < clock) {
            setClock(clock);
        }

        inc_clock();
    }

    public int getClock() {
        return clock;
    }

    public int getId() {
        return id;
    }
}
