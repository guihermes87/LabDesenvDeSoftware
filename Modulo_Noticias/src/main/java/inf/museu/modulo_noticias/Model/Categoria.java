package inf.museu.modulo_noticias.Model;

import java.util.Objects;

public class Categoria {

    private Integer id;

    private String nome;

    private String descricao;

    public Categoria() {

    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Categoria outra)) return false;
        return id != null && id.equals(outra.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    // O ComboBox mostra o toString(): por isso devolve so o nome
    @Override
    public String toString() {
        return nome;
    }
}
