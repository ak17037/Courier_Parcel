import java.util.ArrayList;

// producer-consumer queue:
// the menus put messages in (producer), the NotificationWorker thread takes them out (consumer)
public class NotificationQueue {
    private ArrayList<Notification> waiting = new ArrayList<>();
    private int added = 0;
    private int sent = 0;

    public synchronized void add(Notification n) {
        waiting.add(n);
        added++;
        notifyAll();    // wake up the worker if it is waiting for work
    }

    // the worker calls this, it waits (sleeps) until there is a message
    public synchronized Notification take() throws InterruptedException {
        while (waiting.isEmpty()) {
            wait();
        }
        return waiting.remove(0);
    }

    public synchronized void markSent() {
        sent++;
        notifyAll();    // wake up waitUntilAllSent() if someone is waiting there
    }

    public synchronized int getSent() { return sent; }
    public synchronized int getPending() { return added - sent; }

    // used when the program closes, gives the worker some time to send what is left
    public synchronized void waitUntilAllSent(long maxMillis) throws InterruptedException {
        long endTime = System.currentTimeMillis() + maxMillis;
        while (added > sent) {
            long timeLeft = endTime - System.currentTimeMillis();
            if (timeLeft <= 0) return;
            wait(timeLeft);
        }
    }
}
