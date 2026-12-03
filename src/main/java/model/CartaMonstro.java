package model;

public class CartaMonstro extends Carta {
    private Integer nivel;
    private Integer ataque;
    private Integer defesa;
    private String atributo;

    public CartaMonstro(Integer id, String nome, String codigo, Raridade raridade,
                        Integer nivel, Integer ataque, Integer defesa, String atributo) {
        super(id, nome, codigo, raridade);
        this.nivel = nivel;
        this.ataque = ataque;
        this.defesa = defesa;
        this.atributo = atributo;
    }

    public Boolean exigeTributo() {
        return nivel != null && nivel >= 5;
    }

    public void aplicarBonus(Integer bonus) {
        if (bonus != null) {
            this.ataque += bonus;
        }
    }

    @Override
    public Double calcularPoderDuelo() {
        double poder = (ataque + (defesa * 0.5)) * getRaridade().getMultiplicadorPoder();
        if (nivel >= 7) {
            poder *= 0.85;
        }
        return poder;
    }

    @Override
    public String exibirResumo() {
        return String.format("%s | Monstro Nv.%d (%s) | ATK: %d / DEF: %d%s",
                super.exibirResumo(), nivel, atributo, ataque, defesa,
                exigeTributo() ? " [Exige Tributo]" : "");
    }

    public Integer getNivel() {
        return nivel;
    }

    public void setNivel(Integer nivel) {
        this.nivel = nivel;
    }

    public Integer getAtaque() {
        return ataque;
    }

    public void setAtaque(Integer ataque) {
        this.ataque = ataque;
    }

    public Integer getDefesa() {
        return defesa;
    }

    public void setDefesa(Integer defesa) {
        this.defesa = defesa;
    }

    public String getAtributo() {
        return atributo;
    }

    public void setAtributo(String atributo) {
        this.atributo = atributo;
    }
}