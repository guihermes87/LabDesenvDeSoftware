package inf.museu.modulo_noticias.Controller;
import inf.museu.modulo_noticias.DAO.CategoriaDAO;
import inf.museu.modulo_noticias.DAO.NoticiaDAO;
import inf.museu.modulo_noticias.Model.Categoria;
import inf.museu.modulo_noticias.Model.Noticia;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import java.io.File;
import java.time.LocalDate;
import java.util.List;


public class CadastroNoticiaController {

    private final NoticiaDAO nDAO = new NoticiaDAO();
    private final CategoriaDAO cDAO = new CategoriaDAO();

    private int idNoticia = 0;
    private int idCategoria = 0;
    private String caminhoImagem = "";   // caminho do arquivo da capa escolhido no computador

    @FXML
    private void initialize() {

        // Tabela de notícias:
        colIdNoticia.setCellValueFactory(new PropertyValueFactory<>("id"));
        colTituloNoticia.setCellValueFactory(new PropertyValueFactory<>("titulo"));
        colCategoriaNoticia.setCellValueFactory(new PropertyValueFactory<>("categoriaNome"));    // getCategoriaNome()
        colAutorNoticia.setCellValueFactory(new PropertyValueFactory<>("autor"));
        colDataNoticia.setCellValueFactory(new PropertyValueFactory<>("dataFormatada"));         // getDataFormatada()
        colSituacaoNoticia.setCellValueFactory(new PropertyValueFactory<>("situacao"));
        colDestaqueNoticia.setCellValueFactory(new PropertyValueFactory<>("destaqueTexto"));     // getDestaqueTexto()

        // Tabela de categorias

        colIdCategoria.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNomeCategoria.setCellValueFactory(new PropertyValueFactory<>("nome"));
        colDescricaoCategoria.setCellValueFactory(new PropertyValueFactory<>("descricao"));

        cbFiltroSituacaoNoticia.setValue("Todas");

        preencheTabelaCategorias();
        preencheTabelaNoticias();
    }


    @FXML
    private void btnSalvarNoticiaActionPerformed(ActionEvent evt) {

        String titulo = txtTituloNoticia.getText().trim();
        String resumo = txtResumoNoticia.getText().trim();
        String texto = txtTextoNoticia.getText().trim();
        Categoria categoria = cbCategoriaNoticia.getValue();
        String autor = txtAutorNoticia.getText().trim();
        LocalDate dataPublicacao = dpDataPublicacao.getValue();

        String situacao = "";
        if (rdoRascunho.isSelected()) {
            situacao = "Rascunho";
        } else if (rdoPublicada.isSelected()) {
            situacao = "Publicada";
        } else if (rdoArquivada.isSelected()) {
            situacao = "Arquivada";
        }

        if (titulo.isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "Informe o título da notícia.").showAndWait();
            txtTituloNoticia.requestFocus();
            return;
        }
        if (titulo.length() > 200) {
            new Alert(Alert.AlertType.WARNING, "O título pode ter no máximo 200 caracteres.").showAndWait();
            txtTituloNoticia.requestFocus();
            return;
        }
        if (resumo.isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "Informe o resumo da notícia.").showAndWait();
            txtResumoNoticia.requestFocus();
            return;
        }
        if (resumo.length() > 500) {
            new Alert(Alert.AlertType.WARNING, "O resumo pode ter no máximo 500 caracteres.").showAndWait();
            txtResumoNoticia.requestFocus();
            return;
        }
        if (texto.isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "Informe o texto da notícia.").showAndWait();
            txtTextoNoticia.requestFocus();
            return;
        }
        if (caminhoImagem.length() > 255) {
            new Alert(Alert.AlertType.WARNING, "O caminho da imagem pode ter no máximo 255 caracteres.\nEscolha um arquivo em uma pasta mais próxima.").showAndWait();
            return;
        }
        if (categoria == null) {
            new Alert(Alert.AlertType.WARNING, "Selecione a categoria.").showAndWait();
            cbCategoriaNoticia.requestFocus();
            return;
        }
        if (situacao.isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "Selecione a situação.").showAndWait();
            return;
        }


        if (dataPublicacao == null && situacao.equals("Publicada")) {
            dataPublicacao = LocalDate.now();
        }

        Noticia n = new Noticia();
        n.setTitulo(titulo);
        n.setResumo(resumo);
        n.setTexto(texto);

        if (caminhoImagem.isEmpty()) {
            n.setImagemCapa(null);
        } else {
            n.setImagemCapa(caminhoImagem);
        }
        n.setCategoria(categoria);
        if (autor.isEmpty()) {
            n.setAutor(null);
        } else {
            n.setAutor(autor);
        }
        n.setDataPublicacao(dataPublicacao);
        n.setSituacao(situacao);
        n.setDestaque(chkDestaqueNoticia.isSelected());

        boolean salvou;

        if (idNoticia == 0) {
            salvou = nDAO.inserir(n);
        } else {
            n.setId(idNoticia);
            salvou = nDAO.editar(n);
        }

        if (salvou) {
            new Alert(Alert.AlertType.INFORMATION, "Salvamento efetuado com sucesso").showAndWait();
            limparFormulario();
            preencheTabelaNoticias();
        } else {
            new Alert(Alert.AlertType.ERROR, "Erro ao salvar a notícia.").showAndWait();
        }
    }

    @FXML
    private void btnLimparNoticiaActionPerformed(ActionEvent evt) {
        limparFormulario();
    }

    @FXML
    private void btnEscolherImagemActionPerformed(ActionEvent evt) {

        // abre a janela de arquivos do computador

        FileChooser seletor = new FileChooser();
        seletor.setTitle("Escolher imagem de capa");
        seletor.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Imagens", "*.png", "*.jpg", "*.jpeg", "*.gif"));

        File arquivo = seletor.showOpenDialog(btnEscolherImagem.getScene().getWindow());

        if (arquivo != null) {
            caminhoImagem = arquivo.toURI().toString();   // ex.: file:/Users/.../foto.jpg
            mostrarImagem();
        }
    }

    /** Mostra no quadro a imagem que está em caminhoImagem. */

    private void mostrarImagem() {
        Image imagem = new Image(caminhoImagem);

        if (imagem.isError()) {
            caminhoImagem = "";
            imgCapaNoticia.setImage(null);
            lblSemImagem.setVisible(true);
            lblArquivoImagem.setText("Nenhuma imagem carregada");
            new Alert(Alert.AlertType.WARNING, "Não foi possível abrir a imagem.").showAndWait();
        } else {
            imgCapaNoticia.setImage(imagem);
            lblSemImagem.setVisible(false);
            lblArquivoImagem.setText(new File(java.net.URI.create(caminhoImagem).getPath()).getName());   // nome do arquivo
        }
    }


    @FXML
    private void cbFiltroSituacaoNoticiaActionPerformed(ActionEvent evt) {
        preencheTabelaNoticias();
    }

    @FXML
    private void btnNovaNoticiaActionPerformed(ActionEvent evt) {
        limparFormulario();
        tabPaneNoticias.getSelectionModel().select(tabNoticia);
    }

    @FXML
    private void btnEditarNoticiaActionPerformed(ActionEvent evt) {
        Noticia n = tblNoticias.getSelectionModel().getSelectedItem();
        if (n == null) {
            new Alert(Alert.AlertType.INFORMATION, "Selecione uma notícia na tabela.").showAndWait();
            return;
        }

        limparFormulario();
        idNoticia = n.getId();
        txtTituloNoticia.setText(n.getTitulo());
        txtResumoNoticia.setText(n.getResumo());
        txtTextoNoticia.setText(n.getTexto());
        cbCategoriaNoticia.setValue(n.getCategoria());
        if (n.getAutor() != null) {
            txtAutorNoticia.setText(n.getAutor());
        }
        dpDataPublicacao.setValue(n.getDataPublicacao());

        if (n.getSituacao().equals("Publicada")) {
            rdoPublicada.setSelected(true);
        } else if (n.getSituacao().equals("Arquivada")) {
            rdoArquivada.setSelected(true);
        } else {
            rdoRascunho.setSelected(true);
        }

        chkDestaqueNoticia.setSelected(n.isDestaque());

        if (n.getImagemCapa() != null && !n.getImagemCapa().isEmpty()) {
            caminhoImagem = n.getImagemCapa();
            mostrarImagem();   // mostra a imagem salva
        }

        lblTituloCadastroNoticia.setText("Editar notícia #" + n.getId());
        btnSalvarNoticia.setText("Salvar alterações");
        tabPaneNoticias.getSelectionModel().select(tabNoticia);
    }

    @FXML
    private void btnExcluirNoticiaActionPerformed(ActionEvent evt) {

        Noticia n = tblNoticias.getSelectionModel().getSelectedItem();
        if (n == null) {
            new Alert(Alert.AlertType.INFORMATION, "Selecione uma notícia na tabela.").showAndWait();
            return;
        }

        ButtonType resposta = new Alert(Alert.AlertType.CONFIRMATION, "Deseja realmente excluir?", ButtonType.YES, ButtonType.NO).showAndWait().orElse(ButtonType.NO);

        if (resposta == ButtonType.YES) {

            if (nDAO.excluir(n.getId())) {
                new Alert(Alert.AlertType.INFORMATION, "ID excluído com sucesso").showAndWait();
                if (idNoticia == n.getId()) {
                    limparFormulario();   // a notícia excluída estava aberta para edição
                }
                preencheTabelaNoticias();
            } else {
                new Alert(Alert.AlertType.INFORMATION, "Erro ao excluir a notícia.").showAndWait();
            }
        }
    }


    @FXML
    private void btnSalvarCategoriaActionPerformed(ActionEvent evt) {

        String nome = txtNomeCategoria.getText().trim();
        String descricao = txtDescricaoCategoria.getText().trim();

        if (nome.isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "Informe o nome da categoria.").showAndWait();
            txtNomeCategoria.requestFocus();
            return;
        }

        Categoria c = new Categoria();
        c.setNome(nome);
        c.setDescricao(descricao);

        boolean salvou;
        if (idCategoria == 0) {
            salvou = cDAO.inserir(c);      // categoria nova: INSERT
        } else {
            c.setId(idCategoria);
            salvou = cDAO.editar(c);       // categoria em edição: UPDATE
        }

        if (salvou) {
            new Alert(Alert.AlertType.INFORMATION, "Salvamento efetuado com sucesso").showAndWait();
            limparCategoria();
            preencheTabelaCategorias();
            preencheTabelaNoticias();
        } else {
            new Alert(Alert.AlertType.ERROR, "Erro ao salvar a categoria (o nome já existe?).").showAndWait();
        }
    }

    @FXML
    private void btnLimparCategoriaActionPerformed(ActionEvent evt) {
        limparCategoria();
    }

    @FXML
    private void btnEditarCategoriaActionPerformed(ActionEvent evt) {
        Categoria c = tblCategorias.getSelectionModel().getSelectedItem();
        if (c == null) {
            new Alert(Alert.AlertType.INFORMATION, "Selecione uma categoria na tabela.").showAndWait();
            return;
        }

        idCategoria = c.getId();   // o Salvar vai fazer UPDATE nesta categoria
        txtNomeCategoria.setText(c.getNome());
        if (c.getDescricao() == null) {
            txtDescricaoCategoria.setText("");
        } else {
            txtDescricaoCategoria.setText(c.getDescricao());
        }
        btnSalvarCategoria.setText("Salvar alterações");
    }

    @FXML
    private void btnExcluirCategoriaActionPerformed(ActionEvent evt) {
        Categoria c = tblCategorias.getSelectionModel().getSelectedItem();
        if (c == null) {
            new Alert(Alert.AlertType.INFORMATION, "Selecione uma categoria na tabela.").showAndWait();
            return;
        }

        ButtonType resposta = new Alert(Alert.AlertType.CONFIRMATION, "Deseja realmente excluir?", ButtonType.YES, ButtonType.NO).showAndWait().orElse(ButtonType.NO);

        if (resposta == ButtonType.YES) {

            if (cDAO.excluir(c.getId())) {
                new Alert(Alert.AlertType.INFORMATION, "ID excluído com sucesso").showAndWait();
                limparCategoria();
                preencheTabelaCategorias();
            } else {
                new Alert(Alert.AlertType.INFORMATION, "Não é possível excluir: existem notícias usando esta categoria.").showAndWait();
            }
        }
    }



    //Busca as notícias no banco

    public void preencheTabelaNoticias() {
        String situacao = cbFiltroSituacaoNoticia.getValue();
        if (situacao == null || situacao.equals("Todas")) {
            situacao = "";
        }

        List<Noticia> listaNoticias = nDAO.getNoticiasSituacao(situacao);
        tblNoticias.setItems(FXCollections.observableArrayList(listaNoticias));
        lblTotalNoticias.setText("Total: " + listaNoticias.size() + " notícia(s)");
    }

    // Busca as categorias no banco
    public void preencheTabelaCategorias() {
        List<Categoria> listaCategorias = cDAO.getCategorias();
        tblCategorias.setItems(FXCollections.observableArrayList(listaCategorias));
        lblTotalCategorias.setText("Total: " + listaCategorias.size() + " categoria(s)");
        cbCategoriaNoticia.setItems(FXCollections.observableArrayList(listaCategorias));
    }

    private void limparFormulario() {
        idNoticia = 0;
        txtTituloNoticia.setText("");
        txtResumoNoticia.setText("");
        txtTextoNoticia.setText("");
        caminhoImagem = "";
        imgCapaNoticia.setImage(null);
        lblSemImagem.setVisible(true);
        lblArquivoImagem.setText("Nenhuma imagem carregada");
        cbCategoriaNoticia.setValue(null);
        txtAutorNoticia.setText("");
        dpDataPublicacao.setValue(null);
        rdoRascunho.setSelected(true);
        chkDestaqueNoticia.setSelected(false);
        lblTituloCadastroNoticia.setText("Cadastro de notícia");
        btnSalvarNoticia.setText("Salvar notícia");
        txtTituloNoticia.requestFocus();
    }

    private void limparCategoria() {
        idCategoria = 0;
        txtNomeCategoria.setText("");
        txtDescricaoCategoria.setText("");
        btnSalvarCategoria.setText("Salvar categoria");
        txtNomeCategoria.requestFocus();
    }


    @FXML private TabPane tabPaneNoticias;
    @FXML private Tab tabNoticia;
    @FXML private Label lblTituloCadastroNoticia;
    @FXML private TextField txtTituloNoticia;
    @FXML private TextArea txtResumoNoticia;
    @FXML private TextArea txtTextoNoticia;
    @FXML private ImageView imgCapaNoticia;
    @FXML private Label lblSemImagem;
    @FXML private Button btnEscolherImagem;
    @FXML private Label lblArquivoImagem;
    @FXML private ComboBox<Categoria> cbCategoriaNoticia;
    @FXML private TextField txtAutorNoticia;
    @FXML private DatePicker dpDataPublicacao;
    @FXML private RadioButton rdoRascunho;
    @FXML private RadioButton rdoPublicada;
    @FXML private RadioButton rdoArquivada;
    @FXML private CheckBox chkDestaqueNoticia;
    @FXML private Button btnSalvarNoticia;
    @FXML private ComboBox<String> cbFiltroSituacaoNoticia;
    @FXML private TableView<Noticia> tblNoticias;
    @FXML private TableColumn<Noticia, Integer> colIdNoticia;
    @FXML private TableColumn<Noticia, String> colTituloNoticia;
    @FXML private TableColumn<Noticia, String> colCategoriaNoticia;
    @FXML private TableColumn<Noticia, String> colAutorNoticia;
    @FXML private TableColumn<Noticia, String> colDataNoticia;
    @FXML private TableColumn<Noticia, String> colSituacaoNoticia;
    @FXML private TableColumn<Noticia, String> colDestaqueNoticia;
    @FXML private Label lblTotalNoticias;
    @FXML private TextField txtNomeCategoria;
    @FXML private TextField txtDescricaoCategoria;
    @FXML private Button btnSalvarCategoria;
    @FXML private TableView<Categoria> tblCategorias;
    @FXML private TableColumn<Categoria, Integer> colIdCategoria;
    @FXML private TableColumn<Categoria, String> colNomeCategoria;
    @FXML private TableColumn<Categoria, String> colDescricaoCategoria;
    @FXML private Label lblTotalCategorias;

}
