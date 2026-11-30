package br.edu.ufes.delivery.filtros;

import br.edu.ufes.delivery.modelo.Cupom;
import br.edu.ufes.delivery.modelo.Pedido;
import java.math.BigDecimal;
import java.math.RoundingMode;
import org.apache.camel.Exchange;
import org.apache.camel.Processor;

/** Filtro 3: calcula o desconto do cupom sobre o subtotal. Sem cupom, o desconto continua zero. */
public class AplicarCupom implements Processor {

    @Override
    public void process(Exchange exchange) {
        Pedido pedido = exchange.getMessage().getBody(Pedido.class);
        if (pedido.cupom() == null) {
            return;
        }

        BigDecimal percentual = Cupom.valueOf(pedido.cupom()).getPercentual();
        BigDecimal desconto = pedido.subtotal().multiply(percentual)
                .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);

        exchange.getMessage().setBody(pedido.comDesconto(desconto));
    }
}
