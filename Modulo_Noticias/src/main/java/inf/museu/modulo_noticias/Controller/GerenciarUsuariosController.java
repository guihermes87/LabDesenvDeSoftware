package inf.museu.modulo_noticias.Controller;

import inf.museu.modulo_noticias.Model.Usuario;
import inf.museu.modulo_noticias.DAO.UsuarioDAO;
import inf.museu.modulo_noticias.Mensagem;
import inf.museu.modulo_noticias.Sessao;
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

/**
 * Tela GerenciarUsuarios.fxml - Gerenciamento de usuários (somente ADMINISTRADOR):
 * lista, busca, novo, edição, ativar e desativar.
 *
 * O acesso ao banco é feito pelos DAOs (JDBC com PreparedStatement).
 */
public class GerenciarUsuariosController {

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();


    @FXML
    private void initialize() {
        // Tabela: cada coluna recebe o nome do atributo (get) do Usuario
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
            Mensagem.showMessageDialog(null, "Nenhum usuário encontrado.", "Mensagem", Mensagem.INFORMATION_MESSAGE);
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
            Mensagem.showMessageDialog(null, "Selecione um usuário na tabela.", "Mensagem", Mensagem.INFORMATION_MESSAGE);
            return;
        }

        abrirCadastro(u);
    }

    @FXML
    private void btnAtivarUsuarioActionPerformed(ActionEvent evt) {

        Usuario u = tblUsuarios.getSelectionModel().getSelectedItem();

        if (u == null) {
            Mensagem.showMessageDialog(null, "Selecione um usuário na tabela.", "Mensagem", Mensagem.INFORMATION_MESSAGE);
            return;
        }
        if (u.isAtivo()) {
            Mensagem.showMessageDialog(null, "Este usuário já está ativo.", "Mensagem", Mensagem.INFORMATION_MESSAGE);
            return;
        }

        u.setAtivo(true);

        if (usuarioDAO.editar(u)) {
            Mensagem.showMessageDialog(null, "Usuário ativado com sucesso", "Mensagem", Mensagem.INFORMATION_MESSAGE);
            preencheTabelaUsuarios(usuarioDAO.getUsuarios());
        } else {
            Mensagem.showMessageDialog(null, "Erro ao ativar o usuário.", "Erro", Mensagem.ERROR_MESSAGE);
        }
    }

    @FXML
    private void btnDesativarUsuarioActionPerformed(ActionEvent evt) {

        Usuario u = tblUsuarios.getSelectionModel().getSelectedItem();

        if (u == null) {
            Mensagem.showMessageDialog(null, "Selecione um usuário na tabela.", "Mensagem", Mensagem.INFORMATION_MESSAGE);
            return;
        }
        if (!u.isAtivo()) {
            Mensagem.showMessageDialog(null, "Este usuário já está inativo.", "Mensagem", Mensagem.INFORMATION_MESSAGE);
            return;
        }
        if (Sessao.usuarioLogado != null && u.getId().equals(Sessao.usuarioLogado.getId())) {
            Mensagem.showMessageDialog(null, "Você não pode desativar o próprio usuário.", "Atenção", Mensagem.WARNING_MESSAGE);
            return;
        }

        int resposta = Mensagem.showConfirmDialog(null, "Deseja realmente desativar " + u.getNome() + "?", "Desativar", Mensagem.YES_NO_OPTION);

        if (resposta == Mensagem.YES_OPTION) {
            u.setAtivo(false);

            if (usuarioDAO.editar(u)) {
                Mensagem.showMessageDialog(null, "Usuário desativado com sucesso", "Mensagem", Mensagem.INFORMATION_MESSAGE);
                preencheTabelaUsuarios(usuarioDAO.getUsuarios());
            } else {
                Mensagem.showMessageDialog(null, "Erro ao desativar o usuário.", "Erro", Mensagem.ERROR_MESSAGE);
            }
        }
    }

    /** Coloca a lista na tabela e atualiza o total. */
    public void preencheTabelaUsuarios(List<Usuario> listaUsuarios) {
        tblUsuarios.setItems(FXCollections.observableArrayList(listaUsuarios));
        lblTotalUsuarios.setText("Total: " + listaUsuarios.size() + " usuário(s)");
    }

    /**
     * Abre a tela CadastroUsuario.fxml numa janela separada.
     * usuario == null: cadastro novo | usuario preenchido: edição desse usuário.
     * Quando a janela fecha, a tabela é atualizada.
     */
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
            Mensagem.showMessageDialog(null, "Erro ao abrir o cadastro: " + ex.getMessage(), "Erro", Mensagem.ERROR_MESSAGE);
        }
    }

    // =====================================================================
    // Declaração dos componentes da tela (GerenciarUsuarios.fxml)
    // =====================================================================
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
    // Fim da declaração dos componentes
}
