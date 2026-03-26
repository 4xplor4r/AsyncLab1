package org.example.philosophersv2;

public class Philosopher extends Thread {
    private Status status = Status.THINK; // Начинаем с THINK, а не HUNGRY
    private Fork left = null;
    private Fork right = null;
    private int id;
    private static int counter = 0;

    public Philosopher() {
        this.id = ++counter;
        this.setName("Philosopher-" + id);
    }

    public void setLeft(Fork left) {
        this.left = left;
    }

    public void setRight(Fork right) {
        this.right = right;
    }

    public Status getStatus() {
        return status;
    }

    private void think() throws InterruptedException {
        status = Status.THINK;
//        System.out.println(getName() + ": thinking...");
        Thread.sleep(1000); // Думаем 1 секунду
    }

    private void eat() throws InterruptedException {
        status = Status.EAT;
//        System.out.println(getName() + ": eating...");
        Thread.sleep(2000); // Едим 2 секунды
    }

    private void takeForks() throws InterruptedException {
        status = Status.HUNGRY;
//        System.out.println(getName() + ": hungry, waiting for forks...");

        // Используем synchronized блоки для атомарного захвата вилок
        // Чтобы избежать deadlock, философы с нечетным ID сначала берут левую вилку,
        // а с четным - правую
        if (id % 2 == 0) {
            synchronized (left) {
//                System.out.println(getName() + ": took left fork");
                synchronized (right) {
//                    System.out.println(getName() + ": took right fork");
                    eat();
                }
            }
        } else {
            synchronized (right) {
//                System.out.println(getName() + ": took right fork");
                synchronized (left) {
//                    System.out.println(getName() + ": took left fork");
                    eat();
                }
            }
        }
    }

    private void putForks() {
        left.put();
        right.put();
//        System.out.println(getName() + ": put down both forks");
    }

    @Override
    public void run() {
        try {
            while (true) {
                think();
                takeForks();
                putForks();
            }
        } catch (InterruptedException e) {
            System.out.println(getName() + " was interrupted");
            Thread.currentThread().interrupt();
        }
    }
}