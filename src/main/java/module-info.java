module org.example.philosophersv2 {
    requires javafx.controls;
    requires javafx.fxml;


    opens org.example.philosophersv2 to javafx.fxml;
    exports org.example.philosophersv2;
}