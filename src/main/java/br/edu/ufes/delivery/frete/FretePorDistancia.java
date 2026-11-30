package br.edu.ufes.delivery.frete;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Acima de 3 km: R$ 5,00 + R$ 2,00 por quilômetro excedente. */
public class FretePorDistancia implements RegraFrete {

    @Override
    public BigDecimal calcular(BigDecimal distanciaKm) {
        BigDecimal kmExcedentes = distanciaKm.subtract(new BigDecimal("3"));
        BigDecimal frete = new BigDecimal("5.00").add(kmExcedentes.multiply(new BigDecimal("2.00")));
        return frete.setScale(2, RoundingMode.HALF_UP);
    }
}
