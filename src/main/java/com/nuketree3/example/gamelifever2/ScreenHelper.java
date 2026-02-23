package com.nuketree3.example.gamelifever2;

import javafx.stage.Screen;

public class ScreenHelper {

    public static int getScreenWidth() {
        return (int) Screen.getPrimary().getBounds().getWidth();
    }

    public static int getScreenHeight() {
        return (int) Screen.getPrimary().getBounds().getHeight();
    }
}
