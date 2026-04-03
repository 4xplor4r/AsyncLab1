package org.example.philosophersv2;

import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

/* === Класс философа, наследник класса Потока === */
public class Philosopher extends Thread{

    private int id;
    private Status status = Status.THINK;
    // Вилки в левой и правой руке
    private Fork left = null;
    private Fork right = null;
    // Круг - отражение состояния философа в графическом интерфейсе
    private Circle circle = null;

    public void setLeft (Fork left)   { this.left = left; }
    public void setRight (Fork right) { this.right = right; }
    public void setCircle (Circle circle) { this.circle = circle; }

    public Status getStatus() { return status; }
    public long getId() { return id; }

    Philosopher (int id) { this.id = id; }

    // Обновление цвета философа в зависимости от статуса, вызывается в основном методе
    public void updateCircleColor() {
        if (circle != null) {
            switch (status) {
                case HUNGRY -> circle.setFill(Color.RED);
                case EAT -> circle.setFill(Color.GREEN);
                case THINK -> circle.setFill(Color.AQUA);
            }
        }
    }

    /* === Основная функция запуска объекта философа как потока === */
    @Override
    public void run() {
        Thread.currentThread().setName("Philosopher" + id);

        try {
            // Пока приложение запущено поток будет активен
            while (true) {

                // Философ - когда голодный
                if (status == Status.HUNGRY) {
                    // !!! Синхронизированная проверка: если правую и левую вилку не взяли
                    if(!left.isPicked() && !right.isPicked()) {
                        boolean left_res, right_res;
                        // Попытка взять вилки
                        left_res = left.take();    // Возвращается результат попытки сменить статус левой вилки
                        right_res = right.take();  // Возвращается результат попытки сменить статус правой вилки

                        // Если получилось взять обе - философ ест
                        if (left_res && right_res) {
                            status = Status.EAT;
                        } // Иначе он отпускает вилки, которые он Возможно взял
                        else {
                            // Защита от того, что бы философ отпустил левую вилку за другого философа
                            if (left_res) left.put();
                            // Защита от того, что бы философ отпустил правую вилку за другого философа
                            if (right_res) right.put();
                        }
                    }
                }

                // Философ - когда ест
                if (status == Status.EAT) {
                    sleep(2000);  // Имитация еды
                    // Филосов кладет вилки - принудительно меняет их статус на false, так как ранее
                    // уже осуществлялась проверка на то, что это действительно он взял действительно обе вилки
                    left.put();
                    right.put();
                    status = Status.THINK;
                }

                // Философ - когда думает
                if (status == Status.THINK){
                    sleep(2000);  // Имитация раздумий
                    status = Status.HUNGRY;
                }
            }
        // Ошибка прерывания потока
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

    }
}
