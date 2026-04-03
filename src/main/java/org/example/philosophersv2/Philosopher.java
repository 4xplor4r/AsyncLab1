package org.example.philosophersv2;

import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

public class Philosopher extends Thread{
    private int id;

    private Status status = Status.THINK;

    private Fork left = null;
    private Fork right = null;

    private Circle circle = null;

    public void setLeft (Fork left)   { this.left = left; }
    public void setRight (Fork right) { this.right = right; }
    public void setCircle (Circle circle) { this.circle = circle; }

    public Status getStatus() { return status; }
    public long getId() { return id; }

    Philosopher (int id) { this.id = id; }

    public void updateCircleColor() {
        switch (status) {
            case HUNGRY -> circle.setFill(Color.RED);
            case EAT -> circle.setFill(Color.GREEN);
            case THINK -> circle.setFill(Color.AQUA);
        }
    }

    @Override
    public void run() {
        Thread.currentThread().setName("Philosopher" + id);

        try {
            while (true) {
                if (status == Status.HUNGRY) {
                    if(!left.isPicked() && !right.isPicked()) {
                        boolean left_res, right_res;
                        // пытаемся взять вилки
                        left_res = left.take();
                        right_res = right.take();

                        if (left_res) {
                            System.out.println(Thread.currentThread().getName() + ": поднял левую.");
                        }
                        if (right_res) {
                            System.out.println(Thread.currentThread().getName() + ": поднял правую.");
                        }


                        // если получилось едим
                        if (left_res && right_res) {
                            status = Status.EAT;
                        }
                        else {
                            // иначе отпускаем вилки которые мы возможно взяли
                            if (left_res) {
                                left.put();
                                System.out.println(Thread.currentThread().getName() + ": опустил левую.");
                            }
                            if (right_res) {
                                right.put();
                                System.out.println(Thread.currentThread().getName() + ": отпустил правую.");
                            }
                        }
                        circle.setFill(Color.RED);
                    }
                }
                if (status == Status.EAT) {
//                    System.out.println(Thread.currentThread().getName() + ": status=" + status);
                    sleep(1000);
                    left.put();
                    right.put();
                    status = Status.THINK;
                }
                if (status == Status.THINK){
//                    System.out.println(Thread.currentThread().getName() + ": status=" + status);
                    sleep(5000);
                    status = Status.HUNGRY;
                }
            }

        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

    }
}
