package model;

public enum Raridade {

    COMUM(1.0),
    RARA(1.2),
    SUPER_RARA(1.5),
    ULTRA_RARA(2.0);

    private final Double multiplicadorPoder;

    Raridade(Double multiplicadorPoder) {
        this.multiplicadorPoder = multiplicadorPoder;
    }

    public Double getMultiplicadorPoder() {
        return multiplicadorPoder;
    }
}
