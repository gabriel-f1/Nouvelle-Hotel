package model;

import jakarta.persistence.*;

@Entity
@Table(name = "usuarios")
public class Usuario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String username;

    @Column(nullable = false)
    private String password;

    @Column(name = "tipo", nullable = false)
    private String cargo; // FUNCIONARIO, GERENTE, ADMIN

    // Novo campo para controle de permissões
    @Column(name = "permissoes", length = 1000)
    private String permissoes; // JSON ou lista de permissões

    // Construtores
    public Usuario() {}

    public Usuario(String username, String password, String cargo) {
        this.username = username;
        this.password = password;
        this.cargo = cargo;
        this.permissoes = definirPermissoesPadrao(cargo);
    }

    // Método para definir permissões padrão baseadas no cargo
    private String definirPermissoesPadrao(String cargo) {
        switch (cargo) {
            case "ADMIN":
                return "DASHBOARD:READ,CLIENTES:READ,CLIENTES:WRITE,QUARTOS:READ,QUARTOS:WRITE,USUARIOS:READ,USUARIOS:WRITE";
            case "GERENTE":
                return "DASHBOARD:READ,CLIENTES:READ,CLIENTES:WRITE,QUARTOS:READ,QUARTOS:WRITE";
            case "FUNCIONARIO":
                return "DASHBOARD:READ,BOAS_VINDAS:READ,CLIENTES:READ,QUARTOS:READ";
            default:
                return "BOAS_VINDAS:READ";
        }
    }

    // Getters e Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    
    public String getCargo() { return cargo; }
    public void setCargo(String cargo) { 
        this.cargo = cargo;
        this.permissoes = definirPermissoesPadrao(cargo);
    }
    
    public String getPermissoes() { return permissoes; }
    public void setPermissoes(String permissoes) { this.permissoes = permissoes; }

    // Método para verificar permissão
    public boolean temPermissao(String recurso, String acao) {
        if (permissoes == null) return false;
        String permissaoProcurada = recurso + ":" + acao;
        String[] permissoesArray = permissoes.split(",");
        for (String permissao : permissoesArray) {
            if (permissao.trim().equals(permissaoProcurada)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public String toString() {
        return username + " (" + cargo + ")";
    }
}