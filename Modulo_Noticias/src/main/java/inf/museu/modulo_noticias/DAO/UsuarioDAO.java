package inf.museu.modulo_noticias.DAO;

import inf.museu.modulo_noticias.Model.Usuario;
import inf.museu.modulo_noticias.conexao.Conexao;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class UsuarioDAO {

    private Conexao conexao;
    private Connection conn;

    public UsuarioDAO() {
        this.conexao = new Conexao();
        this.conn = this.conexao.getConexao();
    }

    /** Busca do Gerenciar usuários. nome = "" e perfil = "" trazem todos (igual ao getPessoasNome). */
    public List<Usuario> getUsuariosNome(String nome, String perfil) {

        String sql = "SELECT * FROM usuario WHERE nome LIKE ? AND perfil LIKE ? ORDER BY nome";

        try {

            PreparedStatement stmt = conn.prepareStatement(sql, ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_UPDATABLE);

            stmt.setString(1, "%" + nome + "%");
            stmt.setString(2, "%" + perfil + "%");

            ResultSet rs = stmt.executeQuery();

            List<Usuario> listaUsuarios = new ArrayList();

            while (rs.next()) {
                listaUsuarios.add(montarUsuario(rs));
            }

            return listaUsuarios;

        } catch (SQLException ex) {

            System.out.println("Erro ao consultar os usuários" + ex.getMessage());

            return new ArrayList();

        }

    }

    public List<Usuario> getUsuarios() {

        String sql = "SELECT * FROM usuario ORDER BY nome";

        try {

            PreparedStatement stmt = conn.prepareStatement(sql, ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_UPDATABLE);

            ResultSet rs = stmt.executeQuery();

            List<Usuario> listaUsuarios = new ArrayList();

            while (rs.next()) {
                listaUsuarios.add(montarUsuario(rs));
            }

            return listaUsuarios;

        } catch (SQLException ex) {

            System.out.println("Erro ao consultar todos os usuários" + ex.getMessage());

            return new ArrayList();

        }

    }

    /** Login e cadastro: busca pelo e-mail (sem diferenciar maiúsculas). Retorna null se não existir. */
    public Usuario getUsuarioEmail(String email) {

        String sql = "SELECT * FROM usuario WHERE LOWER(email) = LOWER(?)";
        try {
            PreparedStatement stmt = conn.prepareStatement(sql, ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_UPDATABLE);
            stmt.setString(1, email);
            ResultSet rs = stmt.executeQuery();

            if (rs.first()) {
                return montarUsuario(rs);
            }

        } catch (SQLException ex) {

            System.out.println("Erro ao consultar o usuário" + ex.getMessage());
        }
        return null;
    }

    public boolean inserir(Usuario usuario) {
        try {
            String sql = "INSERT INTO usuario(nome, email, senha, perfil, ativo, data_cadastro) VALUES (?,?,?,?,?,?);";
            PreparedStatement stmt = this.conn.prepareStatement(sql);
            stmt.setString(1, usuario.getNome());
            stmt.setString(2, usuario.getEmail());
            stmt.setString(3, usuario.getSenha());
            stmt.setString(4, usuario.getPerfil());
            stmt.setBoolean(5, usuario.isAtivo());
            stmt.setTimestamp(6, Timestamp.valueOf(LocalDateTime.now()));   // data de cadastro = agora

            stmt.execute();
            return true;
        } catch (SQLException ex) {
            System.out.println("Erro ao inserir usuário:" + ex.getMessage());
            return false;
        }
    }

    public boolean editar(Usuario usuario) {

        try {
            String sql = "UPDATE usuario set nome =?, email =?, senha =?, perfil =?, ativo =? where id =? ";
            PreparedStatement stmt = this.conn.prepareStatement(sql);
            stmt.setString(1, usuario.getNome());
            stmt.setString(2, usuario.getEmail());
            stmt.setString(3, usuario.getSenha());
            stmt.setString(4, usuario.getPerfil());
            stmt.setBoolean(5, usuario.isAtivo());
            stmt.setInt(6, usuario.getId());

            stmt.execute();
            return true;
        } catch (SQLException ex) {
            System.out.println("Erro ao atualizar usuário:" + ex.getMessage());
            return false;
        }

    }

    public boolean excluir(int id) {

        try {

            String sql = "delete from usuario where id=?";

            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, id);
            stmt.execute();
            return true;

        } catch (SQLException ex) {
            System.out.println("Erro ao excluir usuário" + ex.getMessage());
            return false;
        }

    }

    private Usuario montarUsuario(ResultSet rs) throws SQLException {
        Usuario u = new Usuario();
        u.setId(rs.getInt("id"));
        u.setNome(rs.getString("nome"));
        u.setEmail(rs.getString("email"));
        u.setSenha(rs.getString("senha"));
        u.setPerfil(rs.getString("perfil"));
        u.setAtivo(rs.getBoolean("ativo"));
        Timestamp data = rs.getTimestamp("data_cadastro");
        if (data != null) {
            u.setDataCadastro(data.toLocalDateTime());
        }
        return u;
    }

}
