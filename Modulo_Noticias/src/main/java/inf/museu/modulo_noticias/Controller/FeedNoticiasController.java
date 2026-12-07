package inf.museu.modulo_noticias.Controller;

import inf.museu.modulo_noticias.Model.Categoria;
import inf.museu.modulo_noticias.Model.Noticia;
import inf.museu.modulo_noticias.DAO.CategoriaDAO;
import inf.museu.modulo_noticias.DAO.NoticiaDAO;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.time.format.DateTimeFormatter;
import java.util.List;

import inf.museu.modulo_noticias.Mensagem;

/**
 * Tela FeedNoticias.fxml - Feed para os usuários cadastrados acompanharem as publicações.
 * Mostra apenas as notícias com situação "Publicada", da mais recente para a mais antiga.
 */
public class FeedNoticiasController {

    private final NoticiaDAO noticiaDAO = new NoticiaDAO();
    private final CategoriaDAO categoriaDAO = new CategoriaDAO();

    private final DateTimeFormatter formatoData = DateTimeFormatter.ofPattern("dd/MM/yyyy");


    @FXML
    public void initialize() {

        cbFiltroCategoriaFeed.getItems().setAll(categoriaDAO.getCategorias());

        // a notícia em destaque aparece com ★ antes do título
        lstNoticiasFeed.setCellFactory(lista -> new ListCell<Noticia>() {
            @Override
            protected void updateItem(Noticia n, boolean vazio) {
                super.updateItem(n, vazio);
                if (vazio || n == null) {
                    setText(null);
                } else if (n.isDestaque()) {
                    setText("★ " + n.getTitulo());
                } else {
                    setText(n.getTitulo());
                }
            }
        });

        // ao clicar numa notícia da lista, mostra ela completa à direita
        lstNoticiasFeed.getSelectionModel().selectedItemProperty().addListener((obs, antiga, nova) -> {
            if (nova != null) {
                mostrarNoticia(nova);
            }
        });

        preencheListaFeed(noticiaDAO.getNoticiasPublicadas());
        limparDetalhe();
    }

    @FXML
    private void btnBuscarFeedActionPerformed(ActionEvent evt) {

        String titulo = txtBuscaFeed.getText().trim();
        String categoria = "";   // "" = todas as categorias
        if (cbFiltroCategoriaFeed.getValue() != null) {
            categoria = cbFiltroCategoriaFeed.getValue().getNome();
        }

        List<Noticia> resultado = noticiaDAO.getNoticiasTitulo(titulo, categoria);

        preencheListaFeed(resultado);
        limparDetalhe();

        if (resultado.isEmpty()) {
            Mensagem.showMessageDialog(null, "Nenhuma notícia encontrada.", "Mensagem", Mensagem.INFORMATION_MESSAGE);
        }
    }

    @FXML
    private void btnLimparFiltrosFeedActionPerformed(ActionEvent evt) {
        txtBuscaFeed.clear();
        cbFiltroCategoriaFeed.setValue(null);
        preencheListaFeed(noticiaDAO.getNoticiasPublicadas());
        limparDetalhe();
    }

    @FXML
    private void btnFecharNoticiaActionPerformed(ActionEvent evt) {
        lstNoticiasFeed.getSelectionModel().clearSelection();
        limparDetalhe();
    }

    /** Coloca as notícias na lista */
    private void preencheListaFeed(List<Noticia> noticias) {
        lstNoticiasFeed.getItems().setAll(noticias);
        lblTotalFeed.setText(noticias.size() + " notícia(s)");
    }

    /** Mostra a notícia completa */
    private void mostrarNoticia(Noticia n) {

        lblTituloDetalhe.setText(n.getTitulo());
        lblDestaqueDetalhe.setVisible(n.isDestaque());
        lblDestaqueDetalhe.setManaged(n.isDestaque());
        lblResumoDetalhe.setText(n.getResumo());
        lblTextoDetalhe.setText(n.getTexto());

        if (n.getImagemCapa() != null && !n.getImagemCapa().isEmpty()) {
            imgCapaDetalhe.setImage(new Image(n.getImagemCapa(), true));   // true = carrega em segundo plano
        } else {
            imgCapaDetalhe.setImage(null);
        }

        btnFecharNoticia.setDisable(false);
    }

    /** Limpa o painel da direita. */
    private void limparDetalhe() {
        lblTituloDetalhe.setText("Selecione uma notícia para ler");
        lblDestaqueDetalhe.setVisible(false);
        lblDestaqueDetalhe.setManaged(false);
        lblCategoriaDetalhe.setText("");
        lblAutorDetalhe.setText("");
        lblDataDetalhe.setText("");
        lblResumoDetalhe.setText("");
        lblTextoDetalhe.setText("");
        imgCapaDetalhe.setImage(null);
        btnFecharNoticia.setDisable(true);
    }


    @FXML private Label lblTituloFeed;
    @FXML private TextField txtBuscaFeed;
    @FXML private ComboBox<Categoria> cbFiltroCategoriaFeed;
    @FXML private Button btnBuscarFeed;
    @FXML private Button btnLimparFiltrosFeed;
    @FXML private Label lblTituloRecentes;
    @FXML private ListView<Noticia> lstNoticiasFeed;
    @FXML private Label lblTotalFeed;
    @FXML private Label lblDestaqueDetalhe;
    @FXML private Label lblTituloDetalhe;
    @FXML private Label lblCategoriaDetalhe;
    @FXML private Label lblAutorDetalhe;
    @FXML private Label lblDataDetalhe;
    @FXML private ImageView imgCapaDetalhe;
    @FXML private Label lblResumoDetalhe;
    @FXML private Label lblTextoDetalhe;
    @FXML private Button btnFecharNoticia;
    @FXML private Label lblMensagemFeed;

}
