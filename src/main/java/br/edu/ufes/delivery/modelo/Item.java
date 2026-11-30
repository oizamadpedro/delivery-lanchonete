package br.edu.ufes.delivery.modelo;

import java.math.BigDecimal;

/** Uma linha do pedido: qual produto e quantas unidades. */
public record Item(Produto produto, int quantidade) {

    public BigDecimal valor() {
        return produto.getPreco().multiply(BigDecimal.valueOf(quantidade));
    }
}
