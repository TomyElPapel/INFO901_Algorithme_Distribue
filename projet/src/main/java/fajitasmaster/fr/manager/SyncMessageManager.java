package fajitasmaster.fr.manager;

import java.util.concurrent.Semaphore;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

import com.google.common.eventbus.Subscribe;

import fajitasmaster.fr.Com;
import fajitasmaster.fr.EventBusService;
import fajitasmaster.fr.Pair;
import fajitasmaster.fr.message.sync.BroadcastSyncMessage;
import fajitasmaster.fr.message.sync.DedicatedMessageRequest;
import fajitasmaster.fr.message.sync.DedicatedSyncMessage;
import fajitasmaster.fr.message.sync.SyncMessage;
import fajitasmaster.fr.message.sync.WaitBroadcastMessage;

public class SyncMessageManager implements Runnable {

    private SyncMessage[] syncMessages;

    private int[] broadcastSyncCount;
    private int[] exchangeStates;

    private final Semaphore msgSyncLock = new Semaphore(0);
    private EventBusService bus;
    private final Lock lock = new ReentrantLock();
    private Com com;


    public SyncMessageManager(Com com) {
        this.bus = EventBusService.getInstance();
        this.bus.registerSubscriber(this);
        this.com = com;
        syncMessages = new SyncMessage[com.getSize()];
        broadcastSyncCount = new int[com.getSize()];
        exchangeStates = new int[com.getSize()];
    }

    @Override
    public void run() {
    }


    public void sendBroadcast(Object o) {
        BroadcastSyncMessage syncMessage = new BroadcastSyncMessage(com.getClock(), o, com.getId());
        bus.postEvent(syncMessage);

        try {
            msgSyncLock.acquire();
        } catch (Exception e) {
            // TODO: handle exception
        }
    }
    
    public Pair<Object, Integer> recevBroadcast(int from) {
        bus.postEvent(new WaitBroadcastMessage(from));
        try {
            msgSyncLock.acquire();
        } catch (Exception e) {
            // TODO: handle exception
        }

        return new Pair<>(syncMessages[from].getPayload(), syncMessages[from].getClock());
    }


    public void sendTo(Object o, int to) {
        DedicatedSyncMessage syncMessage = new DedicatedSyncMessage(com.getClock(), o, com.getId(), to);
        bus.postEvent(syncMessage);

        try {
            msgSyncLock.acquire();
        } catch (Exception e) {
            // TODO: handle exception
        }
    }

    public Pair<Object, Integer> recevFrom(int from) {
        bus.postEvent(new DedicatedMessageRequest(from, com.getId()));
        try {
            msgSyncLock.acquire();
        } catch (Exception e) {
            // TODO: handle exception
        }

        return new Pair<>(syncMessages[from].getPayload(), syncMessages[from].getClock());
    }

    @Subscribe
    private void onDedicatedSyncMessage(DedicatedSyncMessage dedicatedSyncMessage) {
        if (dedicatedSyncMessage.getTarget() != com.getId() && dedicatedSyncMessage.getSender() != com.getId()) return;

        lock.lock();
        exchangeStates[dedicatedSyncMessage.getSender()] ++;
        lock.unlock();

        syncMessages[dedicatedSyncMessage.getSender()] = dedicatedSyncMessage;

        if (exchangeStates[dedicatedSyncMessage.getSender()] >= 2) {
            msgSyncLock.release();
            lock.lock();
            exchangeStates[dedicatedSyncMessage.getSender()] = 0;
            lock.unlock();
        }
    }

    @Subscribe
    private void onDedicatedMessageRequest(DedicatedMessageRequest dedicatedMessageRequest) {
        if (dedicatedMessageRequest.getFrom() != com.getId() && dedicatedMessageRequest.getTo() != com.getId()) return;

        lock.lock();
        exchangeStates[dedicatedMessageRequest.getFrom()]++;
        lock.unlock();

        if (exchangeStates[dedicatedMessageRequest.getFrom()] >= 2) {
            msgSyncLock.release();
            lock.lock();
            exchangeStates[dedicatedMessageRequest.getFrom()] = 0;
            lock.unlock();
        }
    }

    @Subscribe
    private void onBroadcastSyncMessage(BroadcastSyncMessage broadcastSyncMessage) {
        lock.lock();
        broadcastSyncCount[broadcastSyncMessage.getSender()]++;
        lock.unlock();

        syncMessages[broadcastSyncMessage.getSender()] = broadcastSyncMessage;

        if (broadcastSyncCount[broadcastSyncMessage.getSender()] >= com.getSize()) {
            msgSyncLock.release();
            lock.lock();
            broadcastSyncCount[broadcastSyncMessage.getSender()] = 0;
            lock.unlock();
        }
    }

    @Subscribe
    private void onWaitBroadcastSyncMessage(WaitBroadcastMessage broadcastMessage) {
        lock.lock();
        broadcastSyncCount[broadcastMessage.getSender()]++;
        lock.unlock();

        if (broadcastSyncCount[broadcastMessage.getSender()] >= com.getSize()) {
            msgSyncLock.release();
            lock.lock();
            broadcastSyncCount[broadcastMessage.getSender()] = 0;
            lock.unlock();
        }
    }
}
