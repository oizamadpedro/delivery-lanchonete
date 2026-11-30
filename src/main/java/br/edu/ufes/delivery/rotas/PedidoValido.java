package br.edu.ufes.delivery.rotas;

import br.edu.ufes.delivery.modelo.Pedido;
import org.apache.camel.Exchange;
import org.apache.camel.Predicate;

/** Condição usada pelo Message Filter: o pedido só segue no pipeline se a validação não encontrou erro. */
public class PedidoValido implements Predicate {

    @Override
    public boolean matches(Exchange exchange) {
        return exchange.getMessage().getBody(Pedido.class).valido();
    }
}
