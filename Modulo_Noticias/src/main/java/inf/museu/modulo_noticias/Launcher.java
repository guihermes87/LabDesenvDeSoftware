package inf.museu.modulo_noticias;

import javafx.application.Application;

/**
 * Ponto de entrada do sistema (rode esta classe no IntelliJ).
 * Fica numa classe separada (que não estende Application) para evitar o erro
 * "JavaFX runtime components are missing".
 */
public class Launcher {

    public static void main(String[] args) {
        Application.launch(ModuloNoticiasApp.class, args);
    }
}
