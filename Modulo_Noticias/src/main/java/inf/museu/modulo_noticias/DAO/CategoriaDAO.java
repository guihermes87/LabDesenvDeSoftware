package inf.museu.modulo_noticias.DAO;

import inf.museu.modulo_noticias.Model.Categoria;
import inf.museu.modulo_noticias.conexao.Conexao;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CategoriaDAO {

    private Conexao conexao;
    private Connection conn;

    public CategoriaDAO() {
        this.conexao = new Conexao();
        this.conn = this.conexao.getConexao();
    }

    public List<Categoria> getCategorias() {

        String sql = "SELECT * FROM categoria ORDER BY nome";

        try {

            PreparedStatement stmt = conn.prepareStatement(sql, ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_UPDATABLE);

            ResultSet rs = stmt.executeQuery(); //retorno da consulta e armazena no ResultSet

            List<Categoria> listaCategorias = new ArrayList();

            while (rs.next()) {

                Categoria c = new Categoria();
                c.setId(rs.getInt("id"));
                c.setNome(rs.getString("nome"));
                c.setDescricao(rs.getString("descricao"));
                listaCategorias.add(c);

            }

            return listaCategorias;

        } catch (SQLException ex) {

            System.out.println("Erro ao consultar todas as categorias" + ex.getMessage());

            return new ArrayList();

        }

    }

    public boolean inserir(Categoria categoria) {
        try {
            String sql = "INSERT INTO categoria(nome, descricao) VALUES (?,?);";
            PreparedStatement stmt = this.conn.prepareStatement(sql);
            stmt.setString(1, categoria.getNome());
            stmt.setString(2, categoria.getDescricao());

            stmt.execute();
            return true;
        } catch (SQLException ex) {
            System.out.println("Erro ao inserir categoria:" + ex.getMessage());
            return false;
        }
    }

    public boolean editar(Categoria categoria) {

        try {
            String sql = "UPDATE categoria set nome =?, descricao =? where id =? ";
            PreparedStatement stmt = this.conn.prepareStatement(sql);
            stmt.setString(1, categoria.getNome());
            stmt.setString(2, categoria.getDescricao());
            stmt.setInt(3, categoria.getId());

            stmt.execute();
            return true;
        } catch (SQLException ex) {
            System.out.println("Erro ao atualizar categoria:" + ex.getMessage());
            return false;
        }

    }

    public boolean excluir(int id) {

        try {

            String sql = "delete from categoria where id=?";

            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, id);
            stmt.execute();
            return true;

        } catch (SQLException ex) {
            System.out.println("Erro ao excluir categoria" + ex.getMessage());   // ex.: categoria usada por uma notícia
            return false;
        }

    }

}
