package inf.museu.modulo_noticias.Model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

public class Noticia {

    public static final String RASCUNHO = "Rascunho";
    public static final String PUBLICADA = "Publicada";
    public static final String ARQUIVADA = "Arquivada";

    private Integer id;

    private String titulo;

    private String resumo;

    private String texto;

    private String imagemCapa;      // caminho (URI) do arquivo da imagem


    private Categoria categoria;

    private String autor;

    private LocalDate dataPublicacao;


    private String situacao = RASCUNHO;


    private boolean destaque;


    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getResumo() { return resumo; }
    public void setResumo(String resumo) { this.resumo = resumo; }

    public String getTexto() { return texto; }
    public void setTexto(String texto) { this.texto = texto; }

    public String getImagemCapa() { return imagemCapa; }
    public void setImagemCapa(String imagemCapa) { this.imagemCapa = imagemCapa; }

    public Categoria getCategoria() { return categoria; }
    public void setCategoria(Categoria categoria) { this.categoria = categoria; }

    public String getAutor() { return autor; }
    public void setAutor(String autor) { this.autor = autor; }

    public LocalDate getDataPublicacao() { return dataPublicacao; }
    public void setDataPublicacao(LocalDate dataPublicacao) { this.dataPublicacao = dataPublicacao; }

    public String getSituacao() { return situacao; }
    public void setSituacao(String situacao) { this.situacao = situacao; }

    public boolean isDestaque() { return destaque; }
    public void setDestaque(boolean destaque) { this.destaque = destaque; }




    public String getCategoriaNome() {
        if (categoria == null) {
            return "";
        }
        return categoria.getNome();
    }


    public String getDataFormatada() {
        if (dataPublicacao == null) {
            return "";
        }
        return dataPublicacao.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
    }


    public String getDestaqueTexto() {
        if (destaque) {
            return "Sim";
        }
        return "Não";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Noticia outra)) return false;
        return id != null && id.equals(outra.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    @Override
    public String toString() {
        if (destaque) {
            return "★ " + titulo;   // destaque aparece com estrela no feed
        }
        return titulo;   // o ListView do feed mostra o título
    }
}
