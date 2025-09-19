package fajitasmaster.fr.manager;

import java.util.concurrent.Semaphore;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

import com.google.common.eventbus.Subscribe;

import fajitasmaster.fr.Com;
import fajitasmaster.fr.EventBusService;
import fajitasmaster.fr.Launcher;
import fajitasmaster.fr.message.SynchronizationMessage;

public class Synchronizer implements Runnable {
    
    private int count = 0;
    private final Lock countLock = new ReentrantLock();
    private Com com;


    private EventBusService bus;
    private Semaphore synchroLock;

    public Synchronizer(Com com) {
        this.bus = EventBusService.getInstance();
        this.synchroLock = new Semaphore(0);
        this.bus.registerSubscriber(this);
        this.com = com;
    }

    public void synchronize() {
        bus.postEvent(new SynchronizationMessage(com.getClock()));
        try {
            synchroLock.acquire();
        } catch (Exception e) {
        }
    }


    @Subscribe
    private void onSynchronize(SynchronizationMessage synchronizationMessage) {
        countLock.lock();
        count++;
        countLock.unlock();

        com.updateClock(synchronizationMessage.getClock());

        if (count >= com.getSize()) {
            synchroLock.release();

            countLock.lock();
            count = 0;
            countLock.unlock();
        }
    }

    @Override
    public void run() {
    }
}
