package org.example.philosophersv2;

public class Fork {
    private boolean status = false;

    public boolean isPicked() { return status; }

    // notify await()
    // Или если status не совпадает с тем что я собираюсь присвоить

    public synchronized boolean take() {
        if (!status) {
            status = true;
            return true;
        }
        return false;
    }

    public synchronized void put()  {
        status = false;
    }
}
