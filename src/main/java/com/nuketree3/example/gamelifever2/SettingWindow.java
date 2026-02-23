package com.nuketree3.example.gamelifever2;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ColorPicker;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;

public class SettingWindow {

    private static int width;
    private static int height;
    private final MainApplication application;

    public SettingWindow(int width, int height, MainApplication application) {
        this.width = width;
        this.height = height;
        this.application = application;
    }


    public Scene getScene() {
        return new Scene(getMainWindow(), width, height);
    }

    public Group getMainWindow() {
        Group root = new Group();

        VBox mainContainer = new VBox(20);
        mainContainer.setAlignment(Pos.CENTER);
        mainContainer.setPadding(new Insets(30, 50, 50, 50));
        mainContainer.setPrefSize(width, height);

        Text mainText = new Text("Game of Life");
        mainText.setFont(Font.font( 32));

        GridPane settingsGrid = new GridPane();
        settingsGrid.setAlignment(Pos.CENTER);
        settingsGrid.setHgap(15);
        settingsGrid.setVgap(15);
        settingsGrid.setPadding(new Insets(20));

        Text widthText = new Text("Width:");
        TextField widthField = new TextField();
        widthField.setPromptText("Enter width");
        widthField.setMaxWidth(150);

        Text heightText = new Text("Height:");
        TextField heightField = new TextField();
        heightField.setPromptText("Enter height");
        heightField.setMaxWidth(150);

        Text textForColorPickerCell = new Text("Cell Color:");
        ColorPicker colorPickerForCell = new ColorPicker(Color.RED);
        colorPickerForCell.setMaxWidth(150);

        Text textForColorPickerBackground = new Text("Background Color:");
        ColorPicker colorPickerForBackground = new ColorPicker(Color.BLACK);
        colorPickerForBackground.setMaxWidth(150);

        settingsGrid.add(widthText, 0, 0);
        settingsGrid.add(widthField, 1, 0);
        settingsGrid.add(heightText, 0, 1);
        settingsGrid.add(heightField, 1, 1);
        settingsGrid.add(textForColorPickerCell, 0, 2);
        settingsGrid.add(colorPickerForCell, 1, 2);
        settingsGrid.add(textForColorPickerBackground, 0, 3);
        settingsGrid.add(colorPickerForBackground, 1, 3);

        Button startButton = new Button("Create Plane");
        startButton.setStyle("-fx-font-size: 16px; -fx-padding: 10 30;");
        startButton.setMaxWidth(200);

        startButton.setOnAction(event -> {
            try {
                int w = Integer.parseInt(widthField.getText());
                int h = Integer.parseInt(heightField.getText());

                Color cellColor = colorPickerForCell.getValue();
                Color bgColor = colorPickerForBackground.getValue();

                if (w > 0 && h > 0) {
                    application.showLifeGameWindow(w, h, cellColor, bgColor);
                } else {
                    showErrorAlert("The fields cannot be less than 1");
                }
            } catch (NumberFormatException e) {
                showErrorAlert("Please enter the correct numbers");
            } catch (Exception e) {
                showErrorAlert(e.getMessage());
            }
        });

        mainContainer.getChildren().addAll(mainText, settingsGrid, startButton);

        root.getChildren().add(mainContainer);

        return root;
    }

    private void showErrorAlert(String message) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();
        });
    }
}
