package fajitasmaster.fr;

public class DebugState implements Runnable {

    private Com com;
    private int debugInterval = 200;
    
    public DebugState(Com com) {
        this.com = com;
    }

    @Override
    public void run() {
        // TODO gerer quand com dead
        while (true) {
            try {
                Thread.sleep(debugInterval);
                System.out.println(com.getId() + " state : " + com.getState() + " clock : " + com.getClock());
            } catch (Exception e) {
                // TODO: handle exception
            }
        }
    }
    
}
