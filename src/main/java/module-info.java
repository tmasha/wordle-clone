module csce314.wordle {
    requires javafx.controls;
    requires javafx.fxml;

    opens csce314.wordle to javafx.fxml;
    exports csce314.wordle;
}
