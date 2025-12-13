package es.comepiedras.retosprogramacion.sudoku;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class SudokuApp extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("view.fxml"));
        Parent root = loader.load();
        // Hacer la ventana más ancha por defecto
        Scene scene = new Scene(root, 1100, 700);
        stage.setTitle("Sudoku Pro - JavaFX v.1.0");
        stage.setScene(scene);
        // Establecer tamaño mínimo para evitar que la ventana quede demasiado pequeña
        stage.setMinWidth(900);
        stage.setMinHeight(600);
        stage.show();

        // Solicitar foco para el grid
        ((SudokuController) loader.getController()).requestFocus();
    }

    public static void main(String[] args) {
        launch();
    }
}
