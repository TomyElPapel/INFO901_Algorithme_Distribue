package fajitasmaster.fr;

import java.util.concurrent.Semaphore;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

import com.google.common.eventbus.Subscribe;

import fajitasmaster.fr.manager.IdManager;
import fajitasmaster.fr.manager.SyncMessageManager;
import fajitasmaster.fr.manager.Synchronizer;
import fajitasmaster.fr.manager.TokenManager;
import fajitasmaster.fr.message.BroadcastMessage;
import fajitasmaster.fr.message.DedicatedMessage;

/**
 * Classe de communication pour un processus distribué.
 * Gère l'identité, la synchronisation, la boîte aux lettres et la communication par messages.
 */
public class Com {
    private Integer size;
    private Integer id;
    private int clock;

    private TokenManager tokenManager;
    private Synchronizer synchronizer;
    private SyncMessageManager syncMessageManager;

    private final Semaphore scLock = new Semaphore(0);

    private final Lock clockLock = new ReentrantLock();

    private EventBusService bus;

    public MailBox mailBox = new MailBox();

    private States state = States.Null;

    public Com() {
        clock = 0;

        IdManager idManager = new IdManager();
        id = idManager.getId();
        size = idManager.getSize();

        this.bus = EventBusService.getInstance();
		this.bus.registerSubscriber(this);

        tokenManager = new TokenManager(bus, this, scLock);
        synchronizer = new Synchronizer(this);
        syncMessageManager = new SyncMessageManager(this);

        //new Thread(new DebugState(this)).start();
        if (id == size - 1) {
            tokenManager.sendToken();
        }
    }

    /**
     * Diffuse un message dans la mailBox de tout les processus.
     * @param o le contenu du message
     */
    public void broadcast(Object o) {
        inc_clock();
        bus.postEvent(new BroadcastMessage(clock, o, id));
    }

    /**
     * Envoie un message dans la mailBox du processus cible.
     * @param o le contenu du message
     * @param to l'identifiant du destinataire
     */
    public void sendTo(Object o, int to) {
        inc_clock();
        bus.postEvent(new DedicatedMessage(clock, o, id, to));
    }

    /**
     * Diffuse un message synchronisé à tous les processus. Bloque le processus jusqu'a reception par tout les autres processus.
     * @param o message
     */
    public void sendBroadcastSync(Object o) {
        state = States.WaitForRecev;
        inc_clock();
        syncMessageManager.sendBroadcast(o);
        state = States.Null;
    }

    /**
     * Bloque jusqu'a ce que tout les autres processus est recu le messages.
     * @param from émetteur
     * @return message reçu
     */
    public Object recevBroadcastSync(int from) {
        state = States.WaitForMessage;
        Pair<Object, Integer> payloadClock = syncMessageManager.recevBroadcast(from);
        updateClock(payloadClock.b);
        state = States.Null;
        return payloadClock.a;
    }


    /**
     * Envoie un message synchronisé à un processus cible. Bloque le processus jusqu'a la reception.
     * @param o message
     * @param to destinataire
     */
    public void sendToSync(Object o, int to) {
        state = States.WaitForRecev;
        inc_clock();
        syncMessageManager.sendTo(o, to);
        state = States.Null;
    }

    /**
     * Bloque le processus jusqu'a la reception d'un message synchrone venant de l'émetteur.
     * @param from l'identifiant de l'émetteur
     * @return le message reçu
     */
    public Object recevFromSync(int from) {
        state = States.WaitForMessage;
        Pair<Object, Integer> payloadClock = syncMessageManager.recevFrom(from);
        updateClock(payloadClock.b);
        state = States.Null;
        return payloadClock.a;
    }


    /**
     * Demande l'accès à la section critique.
     */
    public void requestSC() {
        state = States.Request;
        try {
            scLock.acquire();
        } catch (Exception e) {
        }
        state = States.Critical;
    }

    /**
     * Libère la section critique.
     */
    public void releaseSC() {
        scLock.release();
        state = States.Release;
    }

    /**
     * Réinitialise l'accès à la section critique.
     */
    public void resetSC() {
        if (state == States.Request || state == States.Critical) {
            scLock.release();
        }
        state = States.Null;
    }

    /**
     * Bloque le processus jusqu'a ce que tout les autres processus se synchronise.
     */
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

    /**
     * Incrémente l'horloge.
     */
    public void inc_clock() {
        clockLock.lock();
        clock ++;
        clockLock.unlock();
    }

    private void setClock(int clock) {
        clockLock.lock();
        this.clock = clock;
        clockLock.unlock();
    }

    /**
     * Met à jour l'horloge
     * @param clock nouvelle valeur
     */
    public void updateClock(int clock) {
        if (this.clock < clock) {
            setClock(clock);
        }

        inc_clock();
    }

    /**
     * Retourne la valeur courante de l'horloge logique.
     * @return la valeur de l'horloge
     */
    public int getClock() {
        return clock;
    }

    /**
     * Retourne l'identifiant du processus.
     * @return l'id du processus
     */
    public int getId() {
        return id;
    }

        /**
     * Retourne l'état courant du processus.
     * @return l'état du processus
     */
    public States getState() {
        return state;
    }

    /**
     * Retourne la taille du système (nombre de processus connus).
     * @return le nombre de processus
     */
    public int getSize() {
        return size;
    }

}
