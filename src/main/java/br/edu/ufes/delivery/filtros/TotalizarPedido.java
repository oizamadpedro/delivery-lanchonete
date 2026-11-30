package br.edu.ufes.delivery.filtros;

import br.edu.ufes.delivery.modelo.Pedido;
import java.math.BigDecimal;
import org.apache.camel.Exchange;
import org.apache.camel.Processor;

/** Filtro 5: total = subtotal − desconto + frete. */
public class TotalizarPedido implements Processor {

    @Override
    public void process(Exchange exchange) {
        Pedido pedido = exchange.getMessage().getBody(Pedido.class);

        BigDecimal total = pedido.subtotal().subtract(pedido.desconto()).add(pedido.frete());

        exchange.getMessage().setBody(pedido.comTotal(total));
    }
}
