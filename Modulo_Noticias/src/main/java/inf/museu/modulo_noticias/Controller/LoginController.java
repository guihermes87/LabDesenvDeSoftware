package inf.museu.modulo_noticias.Controller;

import inf.museu.modulo_noticias.DAO.UsuarioDAO;
import inf.museu.modulo_noticias.Model.Usuario;
import inf.museu.modulo_noticias.Sessao;
import javafx.event.ActionEvent;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.control.*;

import inf.museu.modulo_noticias.Mensagem;


public class LoginController {

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    // gera e confere o hash BCrypt da senha (Spring Security Crypto)
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();



    @FXML
    private void btnEntrarActionPerformed(ActionEvent evt) {

        String email = txtEmailLogin.getText().trim();
        String senha = pwdSenhaLogin.getText();

        if (email.isEmpty()) {
            Mensagem.showMessageDialog(null, "Informe o e-mail.", "Atenção", Mensagem.WARNING_MESSAGE);
            txtEmailLogin.requestFocus();
            return;
        }
        if (senha.isEmpty()) {
            Mensagem.showMessageDialog(null, "Informe a senha.", "Atenção", Mensagem.WARNING_MESSAGE);
            pwdSenhaLogin.requestFocus();
            return;
        }


        Usuario usuario = usuarioDAO.getUsuarioEmail(email);

        // matches compara a senha digitada com o hash salvo no banco
        if (usuario == null || !encoder.matches(senha, usuario.getSenha())) {
            Mensagem.showMessageDialog(null, "E-mail ou senha inválidos.", "Atenção", Mensagem.WARNING_MESSAGE);
            pwdSenhaLogin.clear();
            pwdSenhaLogin.requestFocus();
            return;
        }
        if (!usuario.isAtivo()) {
            Mensagem.showMessageDialog(null, "Usuário desativado. Procure a equipe do museu.", "Atenção", Mensagem.WARNING_MESSAGE);
            return;
        }

        // Guarda quem entrou e abre o Módulo de Notícias com os menus do perfil
        Sessao.usuarioLogado = usuario;

        try {
            Parent tela = FXMLLoader.load(getClass().getResource("/inf/museu/modulo_noticias/View/ModuloDeNoticias.fxml"));
            Stage novaJanela = new Stage();
            novaJanela.setTitle("Museu Treze de Maio - Módulo de Notícias");
            novaJanela.setScene(new Scene(tela, 1100, 720));
            novaJanela.show();

            Stage janelaAtual = (Stage) btnEntrar.getScene().getWindow();
            janelaAtual.close();   // fecha o Login
        } catch (Exception ex) {
            Mensagem.showMessageDialog(null, "Erro ao abrir o módulo: " + ex.getMessage(), "Erro", Mensagem.ERROR_MESSAGE);
        }
    }

    @FXML
    private void btnCriarContaActionPerformed(ActionEvent evt) {

        // abre a tela de cadastro numa janela separada
        try {
            Parent tela = FXMLLoader.load(getClass().getResource("/inf/museu/modulo_noticias/View/CadastroUsuario.fxml"));
            Stage janela = new Stage();
            janela.setTitle("Museu Treze de Maio - Criar conta");
            janela.setScene(new Scene(tela));
            janela.show();
        } catch (Exception ex) {
            Mensagem.showMessageDialog(null, "Erro ao abrir o cadastro: " + ex.getMessage(), "Erro", Mensagem.ERROR_MESSAGE);
        }
    }

    @FXML
    private void btnVoltarActionPerformed(ActionEvent evt) {
        // volta para o Módulo de Notícias como visitante
        try {
            Parent tela = FXMLLoader.load(getClass().getResource("/inf/museu/modulo_noticias/View/ModuloDeNoticias.fxml"));
            Stage novaJanela = new Stage();
            novaJanela.setTitle("Museu Treze de Maio - Módulo de Notícias");
            novaJanela.setScene(new Scene(tela, 1100, 720));
            novaJanela.show();

            Stage janelaAtual = (Stage) btnEntrar.getScene().getWindow();
            janelaAtual.close();   // fecha o Login
        } catch (Exception ex) {
            Mensagem.showMessageDialog(null, "Erro ao abrir o módulo: " + ex.getMessage(), "Erro", Mensagem.ERROR_MESSAGE);
        }
    }


    @FXML private Label lblTituloLogin;
    @FXML private Label lblSubtituloLogin;
    @FXML private TextField txtEmailLogin;
    @FXML private PasswordField pwdSenhaLogin;
    @FXML private Label lblMensagemLogin;
    @FXML private Button btnEntrar;
    @FXML private Hyperlink lnkCriarConta;

}
