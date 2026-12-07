package inf.museu.modulo_noticias.Model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

public class Usuario {

    public static final String ADMINISTRADOR = "Administrador";
    public static final String EDITOR = "Editor";
    public static final String LEITOR = "Leitor";

    private Integer id;

    private String nome;

    private String email;

    private String senha;

    private String perfil = LEITOR;

    private boolean ativo = true;


    private LocalDateTime dataCadastro;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getSenha() { return senha; }
    public void setSenha(String senha) { this.senha = senha; }

    public String getPerfil() { return perfil; }
    public void setPerfil(String perfil) { this.perfil = perfil; }

    public boolean isAtivo() { return ativo; }
    public void setAtivo(boolean ativo) { this.ativo = ativo; }

    public LocalDateTime getDataCadastro() { return dataCadastro; }
    public void setDataCadastro(LocalDateTime dataCadastro) { this.dataCadastro = dataCadastro; }




    public String getStatusTexto() {
        if (ativo) {
            return "Ativo";
        }
        return "Inativo";
    }


    public String getDataCadastroFormatada() {
        if (dataCadastro == null) {
            return "";
        }
        return dataCadastro.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Usuario outro)) return false;
        return id != null && id.equals(outro.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    // A senha fica fora do toString de propósito (não aparecer em logs)
    @Override
    public String toString() {
        return nome;
    }
}
