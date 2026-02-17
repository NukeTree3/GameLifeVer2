module com.nuketree3.example.gamelifever2 {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.nuketree3.example.gamelifever2 to javafx.fxml;
    exports com.nuketree3.example.gamelifever2;
}