package fajitasmaster.fr;

import java.util.LinkedList;
import java.util.Queue;

import fajitasmaster.fr.message.Message;

public class MailBox {
    private Queue<Message> queue = new LinkedList<>();

    public void add(Message o) {
        queue.add(o);
    }

    public Message getMsg() {
        return queue.poll();
    }

    public boolean isEmpty() {
        return queue.isEmpty();
    }
}
