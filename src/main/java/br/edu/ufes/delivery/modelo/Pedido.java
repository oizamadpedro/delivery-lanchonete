package br.edu.ufes.delivery.modelo;

import java.math.BigDecimal;
import java.util.List;

/**
 * A mensagem que passa pelos canais do pipeline.
 *
 * <p>É um record, portanto imutável: nenhum filtro altera o pedido que recebeu. Cada filtro cria um
 * pedido novo com mais uma informação preenchida (subtotal, desconto, frete ou total) e o envia ao próximo canal.
 */
public record Pedido(
        List<Item> itens,
        Modalidade modalidade,
        BigDecimal distanciaKm,
        String cupom,
        BigDecimal subtotal,
        BigDecimal desconto,
        BigDecimal frete,
        BigDecimal total,
        String erro) {

    private static final BigDecimal ZERO = new BigDecimal("0.00");

    /** Pedido como sai da tela: só os dados informados pelo cliente, nenhum valor calculado. */
    public static Pedido novo(List<Item> itens, Modalidade modalidade, BigDecimal distanciaKm, String cupom) {
        String codigo = null;
        if (cupom != null && !cupom.isBlank()) {
            codigo = cupom.trim().toUpperCase();
        }
        return new Pedido(List.copyOf(itens), modalidade, distanciaKm, codigo, null, ZERO, ZERO, null, null);
    }

    public Pedido comErro(String mensagem) {
        return new Pedido(itens, modalidade, distanciaKm, cupom, subtotal, desconto, frete, total, mensagem);
    }

    public Pedido comSubtotal(BigDecimal valor) {
        return new Pedido(itens, modalidade, distanciaKm, cupom, valor, desconto, frete, total, erro);
    }

    public Pedido comDesconto(BigDecimal valor) {
        return new Pedido(itens, modalidade, distanciaKm, cupom, subtotal, valor, frete, total, erro);
    }

    public Pedido comFrete(BigDecimal valor) {
        return new Pedido(itens, modalidade, distanciaKm, cupom, subtotal, desconto, valor, total, erro);
    }

    public Pedido comTotal(BigDecimal valor) {
        return new Pedido(itens, modalidade, distanciaKm, cupom, subtotal, desconto, frete, valor, erro);
    }

    public boolean valido() {
        return erro == null;
    }

    @Override
    public String toString() {
        if (!valido()) {
            return "Pedido REJEITADO: " + erro;
        }
        return "Pedido " + modalidade
                + " | subtotal=" + texto(subtotal)
                + " | desconto=" + texto(desconto)
                + " | frete=" + texto(frete)
                + " | total=" + texto(total);
    }

    private static String texto(BigDecimal valor) {
        return valor == null ? "?" : "R$ " + valor.toPlainString().replace('.', ',');
    }
}
