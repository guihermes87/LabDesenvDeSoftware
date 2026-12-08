package inf.museu.modulo_noticias.Controller;
import inf.museu.modulo_noticias.Model.Usuario;
import inf.museu.modulo_noticias.DAO.UsuarioDAO;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.util.List;


public class GerenciarUsuariosController {

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();


    @FXML
    private void initialize() {

        // Tabela recebe get do usuario
        colIdUsuario.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNomeUsuario.setCellValueFactory(new PropertyValueFactory<>("nome"));
        colEmailUsuario.setCellValueFactory(new PropertyValueFactory<>("email"));
        colPerfilUsuario.setCellValueFactory(new PropertyValueFactory<>("perfil"));
        colStatusUsuario.setCellValueFactory(new PropertyValueFactory<>("statusTexto"));                  // getStatusTexto()
        colDataCadastroUsuario.setCellValueFactory(new PropertyValueFactory<>("dataCadastroFormatada"));  // getDataCadastroFormatada()

        cbFiltroPerfil.setValue("Todos");

        preencheTabelaUsuarios(usuarioDAO.getUsuarios());
    }

    @FXML
    private void btnBuscarUsuarioActionPerformed(ActionEvent evt) {

        String nome = txtBuscaUsuario.getText().trim();
        String perfil = cbFiltroPerfil.getValue();

        if (perfil == null || perfil.equals("Todos")) {
            perfil = "";
        }

        List<Usuario> resultado = usuarioDAO.getUsuariosNome(nome, perfil);

        preencheTabelaUsuarios(resultado);

        if (resultado.isEmpty()) {
            new Alert(Alert.AlertType.INFORMATION, "Nenhum usuário encontrado.").showAndWait();
        }
    }

    @FXML
    private void btnLimparFiltrosActionPerformed(ActionEvent evt) {
        txtBuscaUsuario.setText("");
        cbFiltroPerfil.setValue("Todos");
        preencheTabelaUsuarios(usuarioDAO.getUsuarios());
    }

    @FXML
    private void btnNovoUsuarioActionPerformed(ActionEvent evt) {
        abrirCadastro(null);
    }

    @FXML
    private void btnEditarUsuarioActionPerformed(ActionEvent evt) {

        Usuario u = tblUsuarios.getSelectionModel().getSelectedItem();

        if (u == null) {
            new Alert(Alert.AlertType.INFORMATION, "Selecione um usuário na tabela.").showAndWait();
            return;
        }

        abrirCadastro(u);
    }

    @FXML
    private void btnAtivarUsuarioActionPerformed(ActionEvent evt) {

        Usuario u = tblUsuarios.getSelectionModel().getSelectedItem();

        if (u == null) {
            new Alert(Alert.AlertType.INFORMATION, "Selecione um usuário na tabela.").showAndWait();
            return;
        }
        if (u.isAtivo()) {
            new Alert(Alert.AlertType.INFORMATION, "Este usuário já está ativo.").showAndWait();
            return;
        }

        u.setAtivo(true);

        if (usuarioDAO.editar(u)) {
            new Alert(Alert.AlertType.INFORMATION, "Usuário ativado com sucesso").showAndWait();
            preencheTabelaUsuarios(usuarioDAO.getUsuarios());
        } else {
            new Alert(Alert.AlertType.ERROR, "Erro ao ativar o usuário.").showAndWait();
        }
    }

    @FXML
    private void btnDesativarUsuarioActionPerformed(ActionEvent evt) {

        Usuario u = tblUsuarios.getSelectionModel().getSelectedItem();

        if (u == null) {
            new Alert(Alert.AlertType.INFORMATION, "Selecione um usuário na tabela.").showAndWait();
            return;
        }

        ButtonType resposta = new Alert(Alert.AlertType.CONFIRMATION, "Deseja realmente desativar " + u.getNome() + "?", ButtonType.YES, ButtonType.NO).showAndWait().orElse(ButtonType.NO);

        if (resposta == ButtonType.YES) {
            u.setAtivo(false);

            if (usuarioDAO.editar(u)) {
                new Alert(Alert.AlertType.INFORMATION, "Usuário desativado com sucesso").showAndWait();
                preencheTabelaUsuarios(usuarioDAO.getUsuarios());

            } else {
                new Alert(Alert.AlertType.ERROR, "Erro ao desativar o usuário.").showAndWait();
            }
        }
    }

    // Coloca a lista na tabela

    public void preencheTabelaUsuarios(List<Usuario> listaUsuarios) {

        tblUsuarios.setItems(FXCollections.observableArrayList(listaUsuarios));
        tblUsuarios.refresh();   // redesenha as linhas com os dados novos
        lblTotalUsuarios.setText("Total: " + listaUsuarios.size() + " usuário(s)");
    }

    //abrir cadastro tela

    private void abrirCadastro(Usuario usuario) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/inf/museu/modulo_noticias/View/CadastroUsuario.fxml"));
            Parent tela = loader.load();

            if (usuario != null) {
                CadastroUsuarioController controller = loader.getController();
                controller.carregarUsuario(usuario);
            }

            Stage janela = new Stage();
            if (usuario == null) {
                janela.setTitle("Museu Treze de Maio - Novo usuário");
            } else {
                janela.setTitle("Museu Treze de Maio - Editar usuário");
            }
            janela.setScene(new Scene(tela));
            janela.setOnHidden(e -> preencheTabelaUsuarios(usuarioDAO.getUsuarios()));   // ao fechar, recarrega a tabela
            janela.show();

        } catch (Exception ex) {
            new Alert(Alert.AlertType.ERROR, "Erro ao abrir o cadastro: " + ex.getMessage()).showAndWait();
        }
    }

    @FXML private Label lblTituloGerenciarUsuarios;
    @FXML private TextField txtBuscaUsuario;
    @FXML private ComboBox<String> cbFiltroPerfil;
    @FXML private Button btnBuscarUsuario;
    @FXML private Button btnLimparFiltros;
    @FXML private TableView<Usuario> tblUsuarios;
    @FXML private TableColumn<Usuario, Integer> colIdUsuario;
    @FXML private TableColumn<Usuario, String> colNomeUsuario;
    @FXML private TableColumn<Usuario, String> colEmailUsuario;
    @FXML private TableColumn<Usuario, String> colPerfilUsuario;
    @FXML private TableColumn<Usuario, String> colStatusUsuario;
    @FXML private TableColumn<Usuario, String> colDataCadastroUsuario;
    @FXML private Label lblTotalUsuarios;
    @FXML private Button btnNovoUsuario;
    @FXML private Button btnEditarUsuario;
    @FXML private Button btnAtivarUsuario;
    @FXML private Button btnDesativarUsuario;
    @FXML private Label lblMensagemUsuarios;

}
