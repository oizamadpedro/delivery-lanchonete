package br.edu.ufes.delivery.frete;

import java.math.BigDecimal;

/** Strategy: cada regra de frete é uma classe que implementa este método. */
public interface RegraFrete {
    BigDecimal calcular(BigDecimal distanciaKm);
}
