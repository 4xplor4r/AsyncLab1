package org.example.philosophersv2;

public class Fork {
    private boolean status = false;

    public boolean isPicked() { return status; }

    public synchronized void put()  { status = false; }
    public synchronized void take() { status = true; }
}
