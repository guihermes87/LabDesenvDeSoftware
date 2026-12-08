package inf.museu.modulo_noticias.Controller;

import inf.museu.modulo_noticias.DAO.UsuarioDAO;
import inf.museu.modulo_noticias.Model.Usuario;
import inf.museu.modulo_noticias.Sessao;
import javafx.event.ActionEvent;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import inf.museu.modulo_noticias.Mensagem;


public class EditarPerfilController {

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    // gera e confere o hash BCrypt da senha
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();



    @FXML
    private void initialize() {
        if (Sessao.usuarioLogado == null) {
            lblMensagemPerfil.setText("Nenhum usuário logado. Entre no sistema pelo Login.");
            btnSalvarPerfil.setDisable(true);
            return;
        }
        preencherFormulario();
    }

    @FXML
    private void btnCancelarPerfilActionPerformed(ActionEvent evt) {
        preencherFormulario();
    }

    @FXML
    private void btnSalvarPerfilActionPerformed(ActionEvent evt) {

        Usuario logado = Sessao.usuarioLogado;
        String nome = txtNomePerfil.getText().trim();
        String email = txtEmailPerfil.getText().trim();
        String senhaAtual = pwdSenhaAtual.getText();
        String novaSenha = pwdNovaSenha.getText();
        String confirmarSenha = pwdConfirmarNovaSenha.getText();

        if (nome.isEmpty()) {
            Mensagem.showMessageDialog(null, "Informe o nome.", "Atenção", Mensagem.WARNING_MESSAGE);
            txtNomePerfil.requestFocus();
            return;
        }
        if (email.isEmpty()) {
            Mensagem.showMessageDialog(null, "Informe o e-mail.", "Atenção", Mensagem.WARNING_MESSAGE);
            txtEmailPerfil.requestFocus();
            return;
        }

        //Para invalidar o e-mail

        if (!email.contains("@") || !email.contains(".")) {
            Mensagem.showMessageDialog(null, "Informe um e-mail válido.", "Atenção", Mensagem.WARNING_MESSAGE);
            txtEmailPerfil.requestFocus();
            return;
        }

        // se já existir no BD
        Usuario donoDoEmail = usuarioDAO.getUsuarioEmail(email);
        if (donoDoEmail != null && !donoDoEmail.getId().equals(logado.getId())) {
            Mensagem.showMessageDialog(null, "Já existe outro usuário com este e-mail.", "Atenção", Mensagem.WARNING_MESSAGE);
            txtEmailPerfil.requestFocus();
            return;
        }

        // Troca de senha
        String senhaFinal = logado.getSenha();
        if (!senhaAtual.isEmpty() || !novaSenha.isEmpty() || !confirmarSenha.isEmpty()) {

            if (!encoder.matches(senhaAtual, logado.getSenha())) {
                Mensagem.showMessageDialog(null, "A senha atual está incorreta.", "Atenção", Mensagem.WARNING_MESSAGE);
                pwdSenhaAtual.requestFocus();
                return;
            }
            if (novaSenha.length() < 8) {
                Mensagem.showMessageDialog(null, "A nova senha deve ter ao menos 8 caracteres.", "Atenção", Mensagem.WARNING_MESSAGE);
                pwdNovaSenha.requestFocus();
                return;
            }
            if (!novaSenha.matches(".*[A-Za-z].*") || !novaSenha.matches(".*[0-9].*")) {   // tem letra? tem número?
                Mensagem.showMessageDialog(null, "A nova senha deve ter letras e números.", "Atenção", Mensagem.WARNING_MESSAGE);
                pwdNovaSenha.requestFocus();
                return;
            }
            if (!novaSenha.equals(confirmarSenha)) {
                Mensagem.showMessageDialog(null, "A confirmação não confere com a nova senha.", "Atenção", Mensagem.WARNING_MESSAGE);
                pwdConfirmarNovaSenha.requestFocus();
                return;
            }
            senhaFinal = encoder.encode(novaSenha);   // hash da nova senha
        }

        // Montar o objeto
        Usuario u = new Usuario();
        u.setId(logado.getId());
        u.setNome(nome);
        u.setEmail(email);
        u.setSenha(senhaFinal);
        u.setPerfil(logado.getPerfil());
        u.setAtivo(logado.isAtivo());

        if (usuarioDAO.editar(u)) {

            logado.setNome(nome);
            logado.setEmail(email);
            logado.setSenha(senhaFinal);

            Mensagem.showMessageDialog(null, "Salvamento efetuado com sucesso", "Mensagem", Mensagem.INFORMATION_MESSAGE);
            preencherFormulario();
        } else {
            Mensagem.showMessageDialog(null, "Erro ao salvar o perfil.", "Erro", Mensagem.ERROR_MESSAGE);
        }
    }

    /** Mostra os dados do usuário logado e limpa os campos de senha. */
    private void preencherFormulario() {
        Usuario logado = Sessao.usuarioLogado;
        txtNomePerfil.setText(logado.getNome());
        txtEmailPerfil.setText(logado.getEmail());
        lblPerfilAtual.setText(logado.getPerfil());
        pwdSenhaAtual.setText("");
        pwdNovaSenha.setText("");
        pwdConfirmarNovaSenha.setText("");
        txtNomePerfil.requestFocus();
    }


    @FXML private Label lblTituloPerfil;
    @FXML private TextField txtNomePerfil;
    @FXML private TextField txtEmailPerfil;
    @FXML private Label lblPerfilAtual;
    @FXML private PasswordField pwdSenhaAtual;
    @FXML private PasswordField pwdNovaSenha;
    @FXML private PasswordField pwdConfirmarNovaSenha;
    @FXML private Label lblMensagemPerfil;
    @FXML private Button btnCancelarPerfil;
    @FXML private Button btnSalvarPerfil;

}
