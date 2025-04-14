package UI;

import javafx.application.Application;
import javafx.stage.Stage;
import UI.Window.WindowManager;

public class MainPage extends Application {

    @Override
    public void start(Stage primaryStage){
        WindowManager windowManager = new WindowManager(primaryStage);
        windowManager.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
