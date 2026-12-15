package cl.duoc.socketcero;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class App extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource("view/inicio-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 1200, 960);
        stage.setTitle("SocketCero");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();
    }
}
