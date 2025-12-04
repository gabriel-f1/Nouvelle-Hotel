package tela.main;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        Parent root = FXMLLoader.load(getClass().getResource("/telas/view/TelaLogin.fxml"));
        
        Scene scene = new Scene(root, 400, 500); // Tamanho menor e mais adequado
        
        try {
            scene.getStylesheets().add(getClass().getResource("/css/main.css").toExternalForm());
        } catch (Exception e) {
            System.out.println("CSS não encontrado, continuando sem estilos...");
        }

        primaryStage.setTitle("Nouvelle Hotel");
        primaryStage.setScene(scene);
        primaryStage.setResizable(true);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}