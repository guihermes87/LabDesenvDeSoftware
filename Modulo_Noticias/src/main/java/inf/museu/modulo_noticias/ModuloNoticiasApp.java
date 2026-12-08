package inf.museu.modulo_noticias;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;


public class ModuloNoticiasApp extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        Parent tela = FXMLLoader.load(ModuloNoticiasApp.class.getResource("/inf/museu/modulo_noticias/View/ModuloDeNoticias.fxml"));

        stage.setTitle("Museu Treze de Maio - Módulo de Notícias");
        stage.setScene(new Scene(tela, 1280, 800));
        stage.show();
    }
}
