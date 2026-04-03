package org.example.philosophersv2;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;

import javafx.animation.AnimationTimer;

public class Main extends Application {
    double centerX = 400;
    double centerY = 250;
    double distance = 200;
    double angle = 2 * Math.PI / 5;  // 72 градуса

    private List<Object> table = new ArrayList<>(10);

    public static void main(String[] args) {
        launch(args);
    }

    public double[] calculateCenter(int i) {
        double x = centerX - distance * Math.cos(i * angle);
        double y = centerY - distance * Math.sin(i * angle);
        return new double[] {x, y};
    }

    @Override
    public void start(Stage primaryStage) {

        // Создание стола
        // [P, F, P, F, P, F, P, F, P, F]
        for (int i = 0; i < 10; i++) {
            if (i % 2 == 0) table.add(new Philosopher(i / 2));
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

        /* Отрисовка кругов и надписей */
        Pane root = new Pane();
        double radius = 40;

        // Создаем круги и сохраняем их в список
        for (int i = 0; i < table.size(); i += 2) {
            double[] coords = calculateCenter(i / 2);

            Circle circle = new Circle(coords[0], coords[1], radius);
            Philosopher philosopher = ((Philosopher) table.get(i));

            Text text = new Text(String.valueOf(philosopher.getId()));
            // Центрируем текст относительно круга
            text.setX(coords[0] - text.getLayoutBounds().getWidth() / 2);
            text.setY(coords[1] + text.getLayoutBounds().getHeight() / 4);
            text.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

            philosopher.setCircle(circle);
            philosopher.updateCircleColor();

            root.getChildren().addAll(circle, text);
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
                for (int i = 0; i < 5; i++) {
                    Philosopher philosopher = (Philosopher) table.get(i * 2);
                    philosopher.updateCircleColor();
                }
            }
        };
        timer.start();
    }
}