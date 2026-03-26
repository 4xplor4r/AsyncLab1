package org.example.philosophersv2;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;

import javafx.animation.AnimationTimer;

public class Main extends Application {
    double centerX = 400;
    double centerY = 250;
    double distance = 200;
    private List<Circle> circles = new ArrayList<>(); // Храним круги для обновления
    private List<Object> table;

    public static void main(String[] args) {
        launch(args);
    }

    public double[] calculateCenter(int i) {
        double angle = 2 * Math.PI * i / 5 + (5 / Math.PI);
        double x = centerX + distance * Math.cos(angle);
        double y = centerY + distance * Math.sin(angle);
        return new double[] {x, y};
    }

    @Override
    public void start(Stage primaryStage) {
        table = new ArrayList<>(10);

        // Создание стола
        // [P, F, P, F, P, F, P, F, P, F]
        for (int i = 0; i < 10; i++) {
            if (i % 2 == 0) table.add(new Philosopher());
            else table.add(new Fork());
        }

        // Связь философов и вилок
        for (int i = 0; i < table.size(); i += 2) {
            if (i == 0) {
                int last = table.size() - 1;
                ((Philosopher) table.get(0)).setLeft((Fork) table.get(last));
                ((Philosopher) table.get(0)).setRight((Fork) table.get(1));
            } else {
                ((Philosopher) table.get(i)).setLeft((Fork) table.get(i - 1));
                ((Philosopher) table.get(i)).setRight((Fork) table.get(i + 1));
            }
        }

        // Запуск потоков философов
        for (int i = 0; i < table.size(); i += 2) {
            ((Philosopher) table.get(i)).start();
        }

        /* Отрисовка кругов */
        Pane root = new Pane();
        double radius = 40;

        // Создаем круги и сохраняем их в список
        for (int i = 0; i < table.size(); i += 2) {
            double[] coords = calculateCenter(i);
            Circle circle = new Circle(coords[0], coords[1], radius);
            updateCircleColor(circle, ((Philosopher) table.get(i)).getStatus());
            circles.add(circle);
            root.getChildren().add(circle);
        }

        Scene scene = new Scene(root, 800, 500);
        primaryStage.setTitle("Philosophers");
        primaryStage.setScene(scene);
        primaryStage.show();

        // Анимация для обновления цветов кругов
        AnimationTimer timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                // Обновляем цвета всех кругов
                for (int i = 0; i < circles.size(); i++) {
                    Philosopher philosopher = (Philosopher) table.get(i * 2);
                    updateCircleColor(circles.get(i), philosopher.getStatus());
                }
            }
        };
        timer.start();
    }

    private void updateCircleColor(Circle circle, Status status) {
        switch (status) {
            case HUNGRY -> circle.setFill(Color.RED);
            case EAT -> circle.setFill(Color.GREEN);
            case THINK -> circle.setFill(Color.AQUA);
        }
    }
}