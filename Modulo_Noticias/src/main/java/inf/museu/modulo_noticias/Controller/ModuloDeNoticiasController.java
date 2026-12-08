package inf.museu.modulo_noticias.Controller;

import inf.museu.modulo_noticias.Model.Usuario;
import inf.museu.modulo_noticias.Sessao;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import java.io.IOException;


public class ModuloDeNoticiasController {


    // if parq o controle do acesso, separa visitante, editor e adm.
    @FXML
    private void initialize() {

        Usuario u = Sessao.usuarioLogado;

        if (u == null) {
            lblUsuarioLogado.setText("Visitante");
            lblPerfilLogado.setVisible(false);
            menuInicio.setVisible(false);
            menuNoticias.setVisible(false);
            menuAdministracao.setVisible(false);
            menuMinhaConta.setVisible(false);
            btnLogout.setText("Entrar");
            lblInstrucaoBoasVindas.setText("Clique em Entrar para acompanhar as notícias do Museu Treze de Maio.");
            return;
        }

        lblUsuarioLogado.setText("Usuário: " + u.getNome());
        lblPerfilLogado.setText(u.getPerfil());

        // Notícias: Editor e Administrador

        if (u.getPerfil().equals("Editor") || u.getPerfil().equals("Administrador")) {
            menuNoticias.setVisible(true);
        } else {
            menuNoticias.setVisible(false);
        }

        // Administração: só Administrador

        if (u.getPerfil().equals("Administrador")) {
            menuAdministracao.setVisible(true);
        } else {
            menuAdministracao.setVisible(false);
        }
    }

    // Carrega uma tela (arquivo .fxml da pasta View)

    private Parent abrirTela(String arquivo, String titulo) {
        try {
            Parent tela = FXMLLoader.load(getClass().getResource("/inf/museu/modulo_noticias/View/" + arquivo));
            areaConteudo.getChildren().setAll(tela);   // tira a tela anterior e coloca a nova
            lblStatus.setText(titulo);
            return tela;
        } catch (IOException ex) {
            new Alert(Alert.AlertType.ERROR, "Erro ao abrir a tela " + arquivo + ":\n" + ex.getMessage()).showAndWait();
            return null;
        }
    }

    //** Abre a tela de notícias deslogado

    private void abrirAbaNoticias(int aba, String titulo) {
        Parent tela = abrirTela("CadastroNoticia.fxml", titulo);
        if (tela != null) {
            TabPane abas = (TabPane) tela;   // tabela de noticia
            abas.getSelectionModel().select(aba);
        }
    }

    // abrir tela e abrir notícias de cada botão do menu.

    @FXML
    private void btnAbrirFeedActionPerformed(ActionEvent evt) {
        abrirTela("FeedNoticias.fxml", "Feed de notícias");
    }

    @FXML
    private void btnAbrirCadastrarNoticiaActionPerformed(ActionEvent evt) {

        abrirAbaNoticias(0, "Cadastrar notícia");       // aba Notícia
    }

    @FXML
    private void btnAbrirGerenciarNoticiasActionPerformed(ActionEvent evt) {

        abrirAbaNoticias(1, "Gerenciar notícias");      // aba Notícias cadastradas
    }

    @FXML
    private void btnAbrirCadastrarUsuarioActionPerformed(ActionEvent evt) {

        abrirTela("CadastroUsuario.fxml", "Cadastrar usuário");
    }

    @FXML
    private void btnAbrirGerenciarUsuariosActionPerformed(ActionEvent evt) {
        abrirTela("GerenciarUsuarios.fxml", "Gerenciar usuários");
    }

    @FXML
    private void btnAbrirGerenciarCategoriasActionPerformed(ActionEvent evt) {

        abrirAbaNoticias(2, "Gerenciar categorias");    // aba Categorias
    }

    @FXML
    private void btnAbrirEditarPerfilActionPerformed(ActionEvent evt) {

        abrirTela("EditarPerfil.fxml", "Editar meus dados");
    }

    @FXML
    private void btnLogoutActionPerformed(ActionEvent evt) {

        if (Sessao.usuarioLogado == null) {   // visitante: o botão é "Entrar"

            // abre a janela de Login e fecha esta

            try {
                Parent tela = FXMLLoader.load(getClass().getResource("/inf/museu/modulo_noticias/View/Login.fxml"));
                Stage novaJanela = new Stage();
                novaJanela.setTitle("Museu Treze de Maio - Login");
                novaJanela.setScene(new Scene(tela));
                novaJanela.show();

                Stage janelaAtual = (Stage) btnLogout.getScene().getWindow();
                janelaAtual.close();
            } catch (IOException ex) {
                new Alert(Alert.AlertType.ERROR, "Erro ao abrir o login: " + ex.getMessage()).showAndWait();
            }
            return;
        }

        ButtonType resposta = new Alert(Alert.AlertType.CONFIRMATION, "Deseja realmente sair?", ButtonType.YES, ButtonType.NO).showAndWait().orElse(ButtonType.NO);

        if (resposta == ButtonType.YES) {
            Sessao.usuarioLogado = null;

            // abre o Módulo de Notícias de novo, agora como visitante, e fecha esta janela
            try {
                Parent tela = FXMLLoader.load(getClass().getResource("/inf/museu/modulo_noticias/View/ModuloDeNoticias.fxml"));
                Stage novaJanela = new Stage();
                novaJanela.setTitle("Museu Treze de Maio - Módulo de Notícias");
                novaJanela.setScene(new Scene(tela, 1280, 800));
                novaJanela.show();

                Stage janelaAtual = (Stage) btnLogout.getScene().getWindow();
                janelaAtual.close();
            } catch (IOException ex) {
                new Alert(Alert.AlertType.ERROR, "Erro ao abrir o módulo: " + ex.getMessage()).showAndWait();
            }
        }
    }


    @FXML private Menu menuInicio;
    @FXML private MenuItem itemFeed;
    @FXML private Menu menuNoticias;
    @FXML private MenuItem itemCadastrarNoticia;
    @FXML private MenuItem itemGerenciarNoticias;
    @FXML private Menu menuAdministracao;
    @FXML private MenuItem itemCadastrarUsuario;
    @FXML private MenuItem itemGerenciarUsuarios;
    @FXML private MenuItem itemGerenciarCategorias;
    @FXML private Menu menuMinhaConta;
    @FXML private MenuItem itemEditarPerfil;
    @FXML private MenuItem itemLogout;
    @FXML private Label lblTituloApp;
    @FXML private Label lblUsuarioLogado;
    @FXML private Label lblPerfilLogado;
    @FXML private Button btnLogout;
    @FXML private StackPane areaConteudo;
    @FXML private VBox painelBoasVindas;
    @FXML private Label lblBoasVindas;
    @FXML private Label lblInstrucaoBoasVindas;
    @FXML private Label lblStatus;

}
