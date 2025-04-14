package UI.Window;

import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.stage.Window;
import javafx.scene.layout.HBox;
import UI.Config.UIConfig;
import UI.Style.BackgroundFactory;


public class WindowManager {
    private final Stage stage;
    private final HBox root;
    private Scene scene;

    public WindowManager(Stage stage){
        this.stage = stage;
        this.root = new HBox();
        initializeWindow();
    }

    private void initializeWindow(){
        configureRoot();
        createScene();
        configureStage();
    }

    private void configureRoot(){
        root.setBackground(BackgroundFactory.createGradientBackground());
        root.setPrefSize(UIConfig.WINDOW_WIDTH, UIConfig.WINDOW_HEIGHT);
    }
    
    private void createScene(){
        scene = new Scene(root);
    }

    private void configureStage(){
        stage.setTitle(UIConfig.WINDOW_TITLE);
        stage.setScene(scene);
    }

    public void show(){
        stage.show();
    }

    public HBox getRoot(){
        return root;
    }
}
