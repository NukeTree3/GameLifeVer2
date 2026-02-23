package com.nuketree3.example.gamelifever2;

import javafx.animation.AnimationTimer;
import javafx.application.Platform;
import javafx.geometry.Orientation;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.control.ToolBar;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;

public class LifeGameWindow {
    private int cellSize;
    private Plane plane;
    private Canvas canvas;
    private Color cellColor;
    private Color backgroundColor;
    private GraphicsContext gc;
    private boolean isWork = true;

    private int planeWidth, planeHeight;

    private static int width;
    private static int height;
    private final MainApplication application;
    private AnimationTimer timer;

    private Thread gameThread;

    public LifeGameWindow(int width, int height, MainApplication application) {
        this.width = width;
        this.height = height;
        this.application = application;
    }

    public BorderPane start() {
        if(planeWidth>planeHeight) {
            cellSize = width/planeHeight;
        }else {
            cellSize = height/planeWidth;
        }


        plane = new Plane(planeWidth, planeHeight);

        canvas = new Canvas(planeWidth * cellSize, planeHeight * cellSize);
        gc = canvas.getGraphicsContext2D();

        BorderPane root = new BorderPane(canvas);

        root.setTop(createTopMenu());

        gameThread = new Thread(() -> {
            try {
                plane.start();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        });
        gameThread.setDaemon(true);
        gameThread.start();

        startVisualizationLoop();

        return root;
    }

    private void stopAll() throws InterruptedException {
        timer.stop();
        plane.stop();
        gameThread.interrupt();
    }

    private void startVisualizationLoop() {
        timer = new javafx.animation.AnimationTimer() {
            @Override
            public void handle(long now) {
                drawPlane();
            }
        };
        timer.start();
    }

    private Node createTopMenu() {
        ToolBar toolBar = new ToolBar();
        toolBar.setStyle("-fx-background-color: #f0f0f0;");

        Button controlButton = createButton();

        Label iterationLabel = new Label("Generation: 0");

        if(plane != null) {
            plane.getIntegerProperty().addListener((observable, oldValue, newValue) -> {
                Platform.runLater(() -> iterationLabel.setText("Generation: " +String.valueOf(newValue)));
            });
        }

        Separator sep1 = new Separator();
        sep1.setOrientation(Orientation.VERTICAL);

        Separator sep2 = new Separator();
        sep2.setOrientation(Orientation.VERTICAL);

        toolBar.getItems().addAll(
                controlButton,
                sep1,
                iterationLabel,
                sep2
        );

        return toolBar;
    }

    private Button createButton() {
        Button button = new Button();

        button.setText("stop");


        button.setOnAction(event -> {
            if(isWork) {
                isWork = false;
                button.setText("start");
                try {
                    plane.pause();
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
                timer.stop();
            }else {
                isWork = true;
                button.setText("stop");
                try {
                    plane.resume();
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
                timer.start();
            }
        });
        return button;
    }

    private void drawPlane() {
        gc.setFill(backgroundColor);
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());

        gc.setFill(cellColor);
        for (Cell cell : plane.getCells()) {
            if (cell.isAlive()) {
                gc.fillRect(cell.getXPosition() * cellSize,
                        cell.getYPosition() * cellSize,
                        cellSize, cellSize);
            }
        }

        gc.setStroke(backgroundColor);
        for (int i = 0; i <= plane.getX(); i++) {
            gc.strokeLine(i * cellSize, 0, i * cellSize, plane.getY() * cellSize);
        }
        for (int i = 0; i <= plane.getY(); i++) {
            gc.strokeLine(0, i * cellSize, plane.getX() * cellSize, i * cellSize);
        }
    }


    public Scene getScene(int planeWidth, int planeHeight, Color cell, Color backgroundColor) {
        this.planeWidth = planeWidth;
        this.planeHeight = planeHeight;
        this.cellColor = cell;
        this.backgroundColor = backgroundColor;

        Scene scene = new Scene(start(), width, height);

        if(scene.getWindow() != null) {
            scene.getWindow().setOnCloseRequest(event -> {
                try {
                    stopAll();
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            });
        }

        return scene;
    }
}