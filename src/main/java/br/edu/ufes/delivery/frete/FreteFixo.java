package br.edu.ufes.delivery.frete;

import java.math.BigDecimal;

/** Até 3 km: R$ 5,00. */
public class FreteFixo implements RegraFrete {

    @Override
    public BigDecimal calcular(BigDecimal distanciaKm) {
        return new BigDecimal("5.00");
    }
}
