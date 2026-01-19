module speedtest.fx {
    requires transitive javafx.graphics;
    requires javafx.controls;
    requires javafx.fxml;
    requires com.google.gson;
    
    opens com.speedtest.fx to javafx.fxml, com.google.gson;
    exports com.speedtest.fx;
}
