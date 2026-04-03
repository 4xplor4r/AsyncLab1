package org.example.philosophersv2;

public class Fork {
    private boolean status = false;

    // !!! Синхронизированная выдача статуса вилки, в руке она или нет
    public synchronized boolean isPicked() { return status; }

    // Синхронизированная смена статуса вилки, возвращает результат попытки
    public synchronized boolean take() {
        if (!status) {  // Если вилка не была взята, то вилку можно взять
            status = true;
            return true;
        }
        return false;
    }

    // Синхронизированный метод, для смены статуса вилки.
    // Тождественно тому, что она лежит на столе
    public synchronized void put()  {
        status = false;
    }
}
