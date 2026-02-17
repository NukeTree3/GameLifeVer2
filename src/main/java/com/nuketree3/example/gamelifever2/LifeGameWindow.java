package com.nuketree3.example.gamelifever2;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.BorderPane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

import java.io.IOException;

public class HelloApplication extends Application {
    private static final int CELL_SIZE = 15;
    private Plane plane;
    private Canvas canvas;
    private GraphicsContext gc;

    @Override
    public void start(Stage primaryStage) {
        // Создаем игровое поле (например, 50x50)
        int width = 50;
        int height = 50;
        plane = new Plane(width, height);

        // Инициализация Canvas для отрисовки
        canvas = new Canvas(width * CELL_SIZE, height * CELL_SIZE);
        gc = canvas.getGraphicsContext2D();

        // Настройка интерфейса
        BorderPane root = new BorderPane(canvas);
        Scene scene = new Scene(root);

        primaryStage.setTitle("Game of Life");
        primaryStage.setScene(scene);
        primaryStage.show();

        // Запуск игрового цикла в отдельном потоке
        new Thread(() -> {
            try {
                plane.start();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }).start();

        // Обновление визуализации
        startVisualizationLoop();
    }

    private void startVisualizationLoop() {
        // Таймер для обновления отображения
        javafx.animation.AnimationTimer timer = new javafx.animation.AnimationTimer() {
            @Override
            public void handle(long now) {
                drawPlane();
            }
        };
        timer.start();
    }

    private void drawPlane() {
        // Очищаем canvas
        gc.setFill(Color.BLACK);
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());

        // Рисуем живые клетки
        gc.setFill(Color.RED);
        for (Cell cell : plane.getCells()) {
            if (cell.isAlive()) {
                gc.fillRect(cell.getXPosition() * CELL_SIZE,
                        cell.getYPosition() * CELL_SIZE,
                        CELL_SIZE, CELL_SIZE);
            }
        }

        // Рисуем сетку
        gc.setStroke(Color.BLACK);
        for (int i = 0; i <= plane.getX(); i++) {
            gc.strokeLine(i * CELL_SIZE, 0, i * CELL_SIZE, plane.getY() * CELL_SIZE);
        }
        for (int i = 0; i <= plane.getY(); i++) {
            gc.strokeLine(0, i * CELL_SIZE, plane.getX() * CELL_SIZE, i * CELL_SIZE);
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}