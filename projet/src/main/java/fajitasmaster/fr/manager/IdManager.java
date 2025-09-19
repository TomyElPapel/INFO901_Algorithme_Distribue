package fajitasmaster.fr.manager;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.Semaphore;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

import com.google.common.eventbus.Subscribe;

import fajitasmaster.fr.EventBusService;
import fajitasmaster.fr.message.NumberMessage;

public class IdManager implements Runnable {
    private EventBusService bus;
    private List<Integer> numbers = new ArrayList<>();
    private int number;

    private final Lock numbersLock = new ReentrantLock();

    private final Semaphore lockTimeout = new Semaphore(0);

    private boolean timeout = false;

    private int id;
    private int size;

    public int getId() {
        return id;
    }

    public int getSize() {
        return size;
    }

    public IdManager() {
        this.bus = EventBusService.getInstance();
        this.bus.registerSubscriber(this);

        this.number = new Random().nextInt(1_000_000);
        
        fileNumberList();


        this.id = numbers.indexOf(number);
        this.size = numbers.size();
    }

    private void fileNumberList() {
        new Thread(() -> {
            try {
                Thread.sleep(100);
                lockTimeout.release();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }).start();

        try {
            lockTimeout.acquire();
        } catch (Exception e) {
            // TODO: handle exception
        }
        bus.postEvent(new NumberMessage(number));

        new Thread(() -> {
            try {
                Thread.sleep(100);
                lockTimeout.release();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }).start();

        try {
            lockTimeout.acquire();
        } catch (Exception e) {
            // TODO: handle exception
        }

        timeout = true;

        numbers.sort(Integer::compareTo);
    }


    @Subscribe
    private void onNumberMessage(NumberMessage message) {
        if (timeout) return;
        numbers.add(message.getNumber());
    }

    @Override
    public void run() {
    }
}
