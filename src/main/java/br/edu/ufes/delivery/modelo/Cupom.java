package br.edu.ufes.delivery.modelo;

import java.math.BigDecimal;

/** Cupons aceitos. O desconto é um percentual sobre o subtotal dos produtos. */
public enum Cupom {
    BEMVINDO10("10"),
    LANCHE20("20");

    private final BigDecimal percentual;

    Cupom(String percentual) {
        this.percentual = new BigDecimal(percentual);
    }

    public BigDecimal getPercentual() {
        return percentual;
    }

    /** Diz se existe um cupom com esse código. */
    public static boolean existe(String codigo) {
        for (Cupom cupom : values()) {
            if (cupom.name().equals(codigo)) {
                return true;
            }
        }
        return false;
    }
}
