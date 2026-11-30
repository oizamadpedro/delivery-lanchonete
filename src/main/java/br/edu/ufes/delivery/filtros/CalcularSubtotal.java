package br.edu.ufes.delivery.filtros;

import br.edu.ufes.delivery.modelo.Item;
import br.edu.ufes.delivery.modelo.Pedido;
import java.math.BigDecimal;
import org.apache.camel.Exchange;
import org.apache.camel.Processor;

/** Filtro 2: soma preço × quantidade de cada item. */
public class CalcularSubtotal implements Processor {

    @Override
    public void process(Exchange exchange) {
        Pedido pedido = exchange.getMessage().getBody(Pedido.class);

        BigDecimal subtotal = new BigDecimal("0.00");
        for (Item item : pedido.itens()) {
            subtotal = subtotal.add(item.valor());
        }

        exchange.getMessage().setBody(pedido.comSubtotal(subtotal));
    }
}
