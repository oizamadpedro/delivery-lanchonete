package br.edu.ufes.delivery.modelo;

import java.math.BigDecimal;

/** Cardápio da lanchonete. */
public enum Produto {
    HAMBURGUER("Hambúrguer da casa", "25.00"),
    SANDUICHE("Sanduíche vegetariano", "22.00"),
    BATATA("Batata frita", "12.00"),
    SUCO("Suco natural", "8.00");

    private final String nome;
    private final BigDecimal preco;

    Produto(String nome, String preco) {
        this.nome = nome;
        this.preco = new BigDecimal(preco);
    }

    public String getNome() {
        return nome;
    }

    public BigDecimal getPreco() {
        return preco;
    }
}
