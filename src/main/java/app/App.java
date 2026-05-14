package app;

import Controlleur.Controlleur;
import javafx.application.Application;
import javafx.stage.Stage;


public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        Controlleur c = new Controlleur();
        c.gameController();
    }

    public static void main(String[] args) {
        launch(args);
    }
    
}