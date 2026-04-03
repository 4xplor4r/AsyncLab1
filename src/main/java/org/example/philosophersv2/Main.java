package org.example.philosophersv2;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Circle;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;

import javafx.animation.AnimationTimer;
import javafx.stage.WindowEvent;

/***
 Задача с философами и вилками.
 Вариация с бесконечно голодающими философами.
 ***/

public class Main extends Application {
    // Размеры окна в пикселях
    final double WIDTH = 800;
    final double HEIGHT = 500;

    double centerX = WIDTH / 2;
    double centerY = HEIGHT / 2;
    // Радиус окружности по которой расположены другие круги - философы
    double distance = 200;
    double angle = 2 * Math.PI / 5;  // 72 градуса

    // Стол с философами и вилками - линейная структура
    private List<Object> table = new ArrayList<>(10);

    public static void main(String[] args) {
        launch(args);
    }

    // Вычисление центра для каждого круга, расположенного по окружности
    public double[] calculateCenter(int i) {
        // Проекция смещения по x
        double x = centerX - distance * Math.cos(i * angle);
        // Проекция смещения по y
        double y = centerY - distance * Math.sin(i * angle);
        return new double[] {x, y};
    }

    /* === Основная функция старта оконного приложения === */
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
                // Первому философу устанавливаются вилки с индексами 1 и 9 (последний объект списка)
                int last = table.size() - 1;
                ((Philosopher) table.get(0)).setLeft((Fork) table.get(last));
                ((Philosopher) table.get(0)).setRight((Fork) table.get(1));
            } else {
                // Присвоение правой и левой вилки философу
                ((Philosopher) table.get(i)).setLeft((Fork) table.get(i - 1));
                ((Philosopher) table.get(i)).setRight((Fork) table.get(i + 1));
            }
        }

        // Запуск потоков философов
        for (int i = 0; i < table.size(); i += 2) {
            ((Philosopher) table.get(i)).start();
        }

        /* === Отрисовка кругов и надписей === */
        Pane root = new Pane();
        double radius = 40;

        // Создание кругов
        for (int i = 0; i < table.size(); i += 2) {
            double[] coords = calculateCenter(i / 2);

            // Создание круга
            Circle circle = new Circle(coords[0], coords[1], radius);

            Philosopher philosopher = ((Philosopher) table.get(i));

            // Надпись с id философа, для каждого круга представляющего философа
            Text text = new Text(String.valueOf(philosopher.getId()));
            text.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
            // Центрирование текста относительно круга
            text.setX(coords[0] - text.getLayoutBounds().getWidth() / 2 - 10);
            text.setY(coords[1] + text.getLayoutBounds().getHeight() / 4 - 10);

            // Привязка кругов к философу
            philosopher.setCircle(circle);
            philosopher.updateCircleColor();

            // Отображение кругов и надписей на плоскости
            root.getChildren().addAll(circle, text);
        }

        // Запуск окна
        Scene scene = new Scene(root, WIDTH, HEIGHT);
        primaryStage.setTitle("Philosophers");
        primaryStage.setScene(scene);
        primaryStage.show();

        // Обработчик закрытия окна
        primaryStage.setOnCloseRequest((WindowEvent event) -> {
            Platform.exit();  // Завершается JavaFX приложение
            System.exit(0);   // Гарантированно завершается JVM
        });

        // Анимация для обновления цветов кругов
        AnimationTimer timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                // Обновляются цвета всех кругов
                for (int i = 0; i < 5; i++) {
                    Philosopher philosopher = (Philosopher) table.get(i * 2);
                    philosopher.updateCircleColor();  // Обновление философа в зависимости от статуса
                }
            }
        };
        timer.start();
    }
}