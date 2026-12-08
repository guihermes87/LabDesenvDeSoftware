package inf.museu.modulo_noticias.Controller;

import inf.museu.modulo_noticias.Model.Usuario;
import inf.museu.modulo_noticias.DAO.UsuarioDAO;
import inf.museu.modulo_noticias.Sessao;
import javafx.event.ActionEvent;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import javafx.fxml.FXML;
import javafx.stage.Stage;
import javafx.scene.control.*;

import inf.museu.modulo_noticias.Mensagem;


public class CadastroUsuarioController {

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    // gera e confere o hash BCrypt da senha (Spring Security Crypto)
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    // true quando a tela foi aberta pelo "Criar conta" (ninguém logado)
    private boolean cadastroPublico = false;

    // 0 usuário novo
    private int idUsuario = 0;

    // hash atual, mantido quando a senha fica em branco na edição
    private String senhaGuardada;

    @FXML
    public void initialize() {
        if (Sessao.usuarioLogado == null) {
            cadastroPublico = true;
            lblTituloCadastro.setText("Criar conta");
            cbPerfil.setValue("Leitor");
            cbPerfil.setDisable(true);
            chkAtivo.setSelected(true);
            chkAtivo.setDisable(true);
        }
    }


    // Tela do Gerenciar usuários: preenche a tela com o usuário

    public void carregarUsuario(Usuario u) {
        idUsuario = u.getId();
        senhaGuardada = u.getSenha();

        lblTituloCadastro.setText("Editar usuário");
        txtNome.setText(u.getNome());
        txtEmail.setText(u.getEmail());
        cbPerfil.setValue(u.getPerfil());
        chkAtivo.setSelected(u.isAtivo());
        lblRegrasSenha.setText("Deixe a senha em branco para manter a senha atual.");
    }

    @FXML
    private void btnCancelarCadastroActionPerformed(ActionEvent evt) {
        if (cadastroPublico || idUsuario != 0) {
            fecharJanela();
        } else {
            limparCadastro();
        }
    }

    @FXML
    private void btnSalvarCadastroActionPerformed(ActionEvent evt) {


        String nome = txtNome.getText().trim();
        String email = txtEmail.getText().trim();
        String senha = pwdSenha.getText();
        String confirmarSenha = pwdConfirmarSenha.getText();
        String perfil = cbPerfil.getValue();
        boolean ativo = chkAtivo.isSelected();


        if (nome.isEmpty()) {
            Mensagem.showMessageDialog(null, "Informe o nome.", "Atenção", Mensagem.WARNING_MESSAGE);
            txtNome.requestFocus();
            return;
        }
        if (email.isEmpty()) {
            Mensagem.showMessageDialog(null, "Informe o e-mail.", "Atenção", Mensagem.WARNING_MESSAGE);
            txtEmail.requestFocus();
            return;
        }
        if (!email.contains("@") || !email.contains(".")) {
            Mensagem.showMessageDialog(null, "Informe um e-mail válido.", "Atenção", Mensagem.WARNING_MESSAGE);
            txtEmail.requestFocus();
            return;
        }
        // senha em branco = mantém a atual (não valida)

        if (idUsuario == 0 || !senha.isEmpty()) {
            if (senha.length() < 8) {
                Mensagem.showMessageDialog(null, "A senha deve ter ao menos 8 caracteres.", "Atenção", Mensagem.WARNING_MESSAGE);
                pwdSenha.requestFocus();
                return;
            }
            if (!senha.matches(".*[A-Za-z].*") || !senha.matches(".*[0-9].*")) {   // tem letra? tem número?
                Mensagem.showMessageDialog(null, "A senha deve ter letras e números.", "Atenção", Mensagem.WARNING_MESSAGE);
                pwdSenha.requestFocus();
                return;
            }
            if (!senha.equals(confirmarSenha)) {
                Mensagem.showMessageDialog(null, "A confirmação não confere com a senha.", "Atenção", Mensagem.WARNING_MESSAGE);
                pwdConfirmarSenha.requestFocus();
                return;
            }
        }
        if (perfil == null) {
            Mensagem.showMessageDialog(null, "Selecione o perfil.", "Atenção", Mensagem.WARNING_MESSAGE);
            cbPerfil.requestFocus();
            return;
        }

        // e-mail já usado por OUTRO usuário

        Usuario existente = usuarioDAO.getUsuarioEmail(email);
        if (existente != null && existente.getId() != idUsuario) {
            Mensagem.showMessageDialog(null, "Já existe um usuário com este e-mail.", "Atenção", Mensagem.WARNING_MESSAGE);
            txtEmail.requestFocus();
            return;
        }

        // Montar o objeto

        Usuario usuario = new Usuario();
        usuario.setNome(nome);
        usuario.setEmail(email);
        usuario.setPerfil(perfil);
        usuario.setAtivo(ativo);

        if (senha.isEmpty()) {
            usuario.setSenha(senhaGuardada);            // edição sem trocar a senha
        } else {
            usuario.setSenha(encoder.encode(senha));    // grava o hash, nunca a senha digitada
        }

        // Gravar no banco

        boolean salvou;
        if (idUsuario == 0) {
            salvou = usuarioDAO.inserir(usuario);
        } else {
            usuario.setId(idUsuario);
            salvou = usuarioDAO.editar(usuario);
        }

        if (salvou) {
            if (cadastroPublico) {
                Mensagem.showMessageDialog(null, "Conta criada com sucesso. Faça o login para acompanhar o feed.", "Mensagem", Mensagem.INFORMATION_MESSAGE);
                fecharJanela();
            } else if (idUsuario != 0) {
                Mensagem.showMessageDialog(null, "Salvamento efetuado com sucesso", "Mensagem", Mensagem.INFORMATION_MESSAGE);
                fecharJanela();   // volta para o Gerenciar usuários
            } else {
                Mensagem.showMessageDialog(null, "Salvamento efetuado com sucesso", "Mensagem", Mensagem.INFORMATION_MESSAGE);
                limparCadastro();
            }
        } else {
            Mensagem.showMessageDialog(null, "Erro ao salvar o usuário.", "Erro", Mensagem.ERROR_MESSAGE);
        }
    }

    // Fecha a janela
    private void fecharJanela() {
        Stage janela = (Stage) btnSalvarCadastro.getScene().getWindow();
        janela.close();
    }


    private void limparCadastro() {
        txtNome.clear();
        txtEmail.clear();
        pwdSenha.clear();
        pwdConfirmarSenha.clear();
        chkAtivo.setSelected(true);
        if (cadastroPublico) {
            cbPerfil.setValue("Leitor");
        } else {
            cbPerfil.setValue(null);
        }
        txtNome.requestFocus();
    }


    @FXML private Label lblTituloCadastro;
    @FXML private TextField txtNome;
    @FXML private TextField txtEmail;
    @FXML private PasswordField pwdSenha;
    @FXML private PasswordField pwdConfirmarSenha;
    @FXML private ComboBox<String> cbPerfil;
    @FXML private CheckBox chkAtivo;
    @FXML private Label lblRegrasSenha;
    @FXML private Label lblMensagemCadastro;
    @FXML private Button btnCancelarCadastro;
    @FXML private Button btnSalvarCadastro;
    
}
