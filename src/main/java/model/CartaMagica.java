package model;

public class CartaMagica extends Carta {
    private String tipoMagica;
    private Integer bonusAtaque;
    private Integer velocidadeSpell;

    public CartaMagica(Integer id, String nome, String codigo, Raridade raridade,
                       String tipoMagica, Integer bonusAtaque, Integer velocidadeSpell) {
        super(id, nome, codigo, raridade);
        this.tipoMagica = tipoMagica;
        this.bonusAtaque = bonusAtaque;
        this.velocidadeSpell = velocidadeSpell;
    }

    @Override
    public Double calcularPoderDuelo() {
        return (bonusAtaque + (velocidadeSpell * 500)) * getRaridade().getMultiplicadorPoder();
    }

    @Override
    public String exibirResumo() {
        return String.format("%s | Mágica (%s) | Bónus ATK: +%d | Vel. Spell: %d",
                super.exibirResumo(), tipoMagica, bonusAtaque, velocidadeSpell);
    }

    public String getTipoMagica() {
        return tipoMagica;
    }

    public void setTipoMagica(String tipoMagica) {
        this.tipoMagica = tipoMagica;
    }

    public Integer getBonusAtaque() {
        return bonusAtaque;
    }

    public void setBonusAtaque(Integer bonusAtaque) {
        this.bonusAtaque = bonusAtaque;
    }

    public Integer getVelocidadeSpell() {
        return velocidadeSpell;
    }

    public void setVelocidadeSpell(Integer velocidadeSpell) {
        this.velocidadeSpell = velocidadeSpell;
    }
}