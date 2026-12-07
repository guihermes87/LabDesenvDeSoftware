package inf.museu.modulo_noticias;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;

import java.util.Optional;

/**
 * Avisos na tela com o Alert do JavaFX, chamados do mesmo jeito que o Mensagem.
 *
 * Por que não o JOptionPane: ele é do Swing e, no macOS, divide a mesma thread
 * com a janela JavaFX; depois do OK a tela pode travar. O Alert é do próprio JavaFX.
 *
 * Uso:
 *   Mensagem.showMessageDialog(null, "Informe o título.", "Atenção", Mensagem.WARNING_MESSAGE);
 *   int resposta = Mensagem.showConfirmDialog(null, "Deseja realmente excluir?", "Exclusão", Mensagem.YES_NO_OPTION);
 *   if (resposta == Mensagem.YES_OPTION) { ... }
 */
public class Mensagem {

    // Tipos de mensagem (mesmos nomes do JOptionPane)
    public static final int ERROR_MESSAGE = 0;
    public static final int INFORMATION_MESSAGE = 1;
    public static final int WARNING_MESSAGE = 2;
    public static final int QUESTION_MESSAGE = 3;
    public static final int PLAIN_MESSAGE = -1;

    // Botões e respostas da confirmação
    public static final int YES_NO_OPTION = 0;
    public static final int YES_OPTION = 0;
    public static final int NO_OPTION = 1;

    /** Mostra um aviso com o botão OK. O primeiro parâmetro fica só para manter o formato do Mensagem. */
    public static void showMessageDialog(Object componente, String mensagem, String titulo, int tipo) {
        Alert alerta;
        if (tipo == ERROR_MESSAGE) {
            alerta = new Alert(Alert.AlertType.ERROR);
        } else if (tipo == WARNING_MESSAGE) {
            alerta = new Alert(Alert.AlertType.WARNING);
        } else if (tipo == INFORMATION_MESSAGE) {
            alerta = new Alert(Alert.AlertType.INFORMATION);
        } else {
            alerta = new Alert(Alert.AlertType.NONE, "", ButtonType.OK);
        }
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensagem);
        alerta.showAndWait();
    }

    /** Aviso simples, com o título "Mensagem". */
    public static void showMessageDialog(Object componente, String mensagem) {
        showMessageDialog(componente, mensagem, "Mensagem", INFORMATION_MESSAGE);
    }

    /** Pergunta Sim/Não. Devolve YES_OPTION ou NO_OPTION. */
    public static int showConfirmDialog(Object componente, String mensagem, String titulo, int opcoes) {
        ButtonType sim = new ButtonType("Sim", ButtonBar.ButtonData.YES);
        ButtonType nao = new ButtonType("Não", ButtonBar.ButtonData.NO);

        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION, mensagem, sim, nao);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);

        Optional<ButtonType> resposta = alerta.showAndWait();

        if (resposta.isPresent() && resposta.get() == sim) {
            return YES_OPTION;
        } else {
            return NO_OPTION;
        }
    }
}
