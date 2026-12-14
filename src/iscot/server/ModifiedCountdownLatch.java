package iscot.server;

public class ModifiedCountdownLatch {
    private int count;


    public ModifiedCountdownLatch(int count){
        this.count = count;
    }

    public synchronized void countdown() {
        if(count >0){
            count--;
        }
        if(count == 0){
            notifyAll();
        }

    }
    public synchronized void await(int waitPeriod)  throws InterruptedException {
        long startTime = System.currentTimeMillis();
        long spentTime = System.currentTimeMillis() - startTime;
        long timeoutTime = waitPeriod - spentTime;

        while(count > 0 && timeoutTime >0){
            wait(timeoutTime);
            spentTime = System.currentTimeMillis() - startTime;
            timeoutTime = waitPeriod - spentTime;
        }

    }

}
