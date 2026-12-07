package inf.museu.modulo_noticias.DAO;

import inf.museu.modulo_noticias.Model.Categoria;
import inf.museu.modulo_noticias.Model.Noticia;
import inf.museu.modulo_noticias.conexao.Conexao;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class NoticiaDAO {

    private Conexao conexao;
    private Connection conn;

    public NoticiaDAO() {
        this.conexao = new Conexao();
        this.conn = this.conexao.getConexao();
    }

    // Busca as notícias junto com o nome da categoria (JOIN pela coluna categoria_id)
    private static final String SELECT = "SELECT n.*, c.nome AS categoria_nome, c.descricao AS categoria_descricao "
            + "FROM noticia n JOIN categoria c ON c.id = n.categoria_id ";

    /** Filtro da aba Notícias cadastradas. situacao = "" traz todas (igual ao getPessoasNome). */
    public List<Noticia> getNoticiasSituacao(String situacao) {

        String sql = SELECT + "WHERE n.situacao LIKE ? ORDER BY n.id DESC";

        try {

            PreparedStatement stmt = conn.prepareStatement(sql, ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_UPDATABLE);

            stmt.setString(1, "%" + situacao + "%");

            ResultSet rs = stmt.executeQuery(); //retorno da consulta e armazena no ResultSet

            List<Noticia> listaNoticias = new ArrayList();

            while (rs.next()) {
                listaNoticias.add(montarNoticia(rs));
            }

            return listaNoticias;

        } catch (SQLException ex) {

            System.out.println("Erro ao consultar as notícias" + ex.getMessage());

            return new ArrayList();

        }

    }

    /*Feed publicadas */

    public List<Noticia> getNoticiasPublicadas() {

        String sql = SELECT + "WHERE n.situacao = ? ORDER BY n.destaque DESC, n.data_publicacao DESC";

        try {

            PreparedStatement stmt = conn.prepareStatement(sql, ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_UPDATABLE);

            stmt.setString(1, "Publicada");

            ResultSet rs = stmt.executeQuery();

            List<Noticia> listaNoticias = new ArrayList();

            while (rs.next()) {
                listaNoticias.add(montarNoticia(rs));
            }

            return listaNoticias;

        } catch (SQLException ex) {

            System.out.println("Erro ao consultar as notícias publicadas" + ex.getMessage());

            return new ArrayList();

        }

    }

    /** Busca do Feed: só publicadas. titulo = "" e categoria = "" trazem todas (igual ao getPessoasNome). */
    public List<Noticia> getNoticiasTitulo(String titulo, String categoria) {

        String sql = SELECT + "WHERE n.situacao = ? AND n.titulo LIKE ? AND c.nome LIKE ? "
                + "ORDER BY n.destaque DESC, n.data_publicacao DESC";

        try {

            PreparedStatement stmt = conn.prepareStatement(sql, ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_UPDATABLE);

            stmt.setString(1, "Publicada");
            stmt.setString(2, "%" + titulo + "%");
            stmt.setString(3, "%" + categoria + "%");

            ResultSet rs = stmt.executeQuery();

            List<Noticia> listaNoticias = new ArrayList();

            while (rs.next()) {
                listaNoticias.add(montarNoticia(rs));
            }

            return listaNoticias;

        } catch (SQLException ex) {

            System.out.println("Erro ao consultar as notícias" + ex.getMessage());

            return new ArrayList();

        }

    }

    public boolean inserir(Noticia noticia) {
        try {
            String sql = "INSERT INTO noticia(titulo, resumo, texto, imagem_capa, categoria_id, autor, data_publicacao, situacao, destaque) "
                    + "VALUES (?,?,?,?,?,?,?,?,?);";
            PreparedStatement stmt = this.conn.prepareStatement(sql);
            stmt.setString(1, noticia.getTitulo());
            stmt.setString(2, noticia.getResumo());
            stmt.setString(3, noticia.getTexto());
            stmt.setString(4, noticia.getImagemCapa());
            stmt.setInt(5, noticia.getCategoria().getId());
            stmt.setString(6, noticia.getAutor());
            if (noticia.getDataPublicacao() == null) {
                stmt.setNull(7, Types.DATE);
            } else {
                stmt.setDate(7, Date.valueOf(noticia.getDataPublicacao()));   // LocalDate -> java.sql.Date
            }
            stmt.setString(8, noticia.getSituacao());
            stmt.setBoolean(9, noticia.isDestaque());

            stmt.execute();
            return true;
        } catch (SQLException ex) {
            System.out.println("Erro ao inserir notícia:" + ex.getMessage());
            return false;
        }
    }

    public boolean editar(Noticia noticia) {

        try {
            String sql = "UPDATE noticia set titulo =?, resumo =?, texto =?, imagem_capa =?, categoria_id =?, autor =?, "
                    + "data_publicacao =?, situacao =?, destaque =? where id =? ";
            PreparedStatement stmt = this.conn.prepareStatement(sql);
            stmt.setString(1, noticia.getTitulo());
            stmt.setString(2, noticia.getResumo());
            stmt.setString(3, noticia.getTexto());
            stmt.setString(4, noticia.getImagemCapa());
            stmt.setInt(5, noticia.getCategoria().getId());
            stmt.setString(6, noticia.getAutor());
            if (noticia.getDataPublicacao() == null) {
                stmt.setNull(7, Types.DATE);
            } else {
                stmt.setDate(7, Date.valueOf(noticia.getDataPublicacao()));
            }
            stmt.setString(8, noticia.getSituacao());
            stmt.setBoolean(9, noticia.isDestaque());
            stmt.setInt(10, noticia.getId());

            stmt.execute();
            return true;
        } catch (SQLException ex) {
            System.out.println("Erro ao atualizar notícia:" + ex.getMessage());
            return false;
        }

    }

    public boolean excluir(int id) {

        try {

            String sql = "delete from noticia where id=?";

            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, id);
            stmt.execute();
            return true;

        } catch (SQLException ex) {
            System.out.println("Erro ao excluir notícia" + ex.getMessage());
            return false;
        }

    }

    /** Monta o objeto Noticia */
    private Noticia montarNoticia(ResultSet rs) throws SQLException {
        Categoria c = new Categoria();
        c.setId(rs.getInt("categoria_id"));
        c.setNome(rs.getString("categoria_nome"));
        c.setDescricao(rs.getString("categoria_descricao"));

        Noticia n = new Noticia();
        n.setId(rs.getInt("id"));
        n.setTitulo(rs.getString("titulo"));
        n.setResumo(rs.getString("resumo"));
        n.setTexto(rs.getString("texto"));
        n.setImagemCapa(rs.getString("imagem_capa"));
        n.setCategoria(c);
        n.setAutor(rs.getString("autor"));
        Date data = rs.getDate("data_publicacao");
        if (data != null) {
            n.setDataPublicacao(data.toLocalDate());   // java.sql.Date -> LocalDate
        }
        n.setSituacao(rs.getString("situacao"));
        n.setDestaque(rs.getBoolean("destaque"));
        return n;
    }

}
