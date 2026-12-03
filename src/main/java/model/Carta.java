package model;

public abstract class Carta {
    private Integer id;
    private String nome;
    private String codigo;
    private Raridade raridade;

    public Carta(Integer id, String nome, String codigo, Raridade raridade) {
        this.id = id;
        this.nome = nome;
        this.codigo = codigo;
        this.raridade = raridade;
    }

    public Carta(String nome, String codigo, Raridade raridade) {
        this(null, nome, codigo, raridade);
    }

    public abstract Double calcularPoderDuelo();

    public String exibirResumo() {
        return String.format("[%s] %s (%s) | Poder de Duelo: %.1f",
                codigo, nome, raridade, calcularPoderDuelo());
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public Raridade getRaridade() {
        return raridade;
    }

    public void setRaridade(Raridade raridade) {
        this.raridade = raridade;
    }
}
