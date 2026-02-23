package com.nuketree3.example.gamelifever2;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

public class MainApplication extends Application {

    private Stage primaryStage;
    private int width;
    private int height;
    private SettingWindow settingWindow;
    private LifeGameWindow lifeGameWindow;

    @Override
    public void start(Stage stage) throws Exception {
        this.primaryStage = stage;
        width = ScreenHelper.getScreenWidth()/2;
        height = ScreenHelper.getScreenHeight()/2;

        settingWindow = new SettingWindow(width, height, this);
        lifeGameWindow = new LifeGameWindow(width, height, this);

        primaryStage.setOnCloseRequest(event -> {
            Platform.exit();
            System.exit(0);
        });

        showSettingWindow();
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch();
    }

    public void showSettingWindow() {
        primaryStage.setScene(settingWindow.getScene());
    }

    public void showLifeGameWindow(int width, int height, Color cell, Color background) {
        System.out.println(width + "x" + height);
        primaryStage.setScene(lifeGameWindow.getScene(width, height, cell, background));
    }
}
