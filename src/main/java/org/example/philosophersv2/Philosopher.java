package org.example.philosophersv2;

public class Philosopher extends Thread{
    private Status status = Status.THINK;
    private Fork left = null;
    private Fork right = null;

    public void setLeft (Fork left)   { this.left = left; }
    public void setRight (Fork right) { this.right = right; }

    public Status getStatus() { return status; }

    @Override
    public void run() {
        try {

            while (true) {
                if (status == Status.HUNGRY) {
                    if(!left.isPicked() && !right.isPicked()) {
                        synchronized (left)  { left.take(); }
                        synchronized (right) { right.take(); }
                        status = Status.EAT;
                    }
                }
                if (status == Status.EAT) {
//                    System.out.println(Thread.currentThread().getName() + ": status=" + status);
                    sleep(700);
                    synchronized (left)  { left.put(); }
                    synchronized (right) { right.put(); }
                    status = Status.THINK;
                }
                if (status == Status.THINK){
//                    System.out.println(Thread.currentThread().getName() + ": status=" + status);
                    sleep(1000);
                    status = Status.HUNGRY;
                }
            }

        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

    }
}
