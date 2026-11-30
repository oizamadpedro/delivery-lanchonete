package br.edu.ufes.delivery.filtros;

import br.edu.ufes.delivery.frete.FreteFixo;
import br.edu.ufes.delivery.frete.FretePorDistancia;
import br.edu.ufes.delivery.frete.RegraFrete;
import br.edu.ufes.delivery.modelo.Pedido;
import java.math.BigDecimal;
import org.apache.camel.Exchange;
import org.apache.camel.Processor;

/** Filtro 4 (só na entrega): escolhe a regra de frete pela distância e calcula o valor. */
public class CalcularFrete implements Processor {

    @Override
    public void process(Exchange exchange) {
        Pedido pedido = exchange.getMessage().getBody(Pedido.class);

        RegraFrete regra;
        if (pedido.distanciaKm().compareTo(new BigDecimal("3")) <= 0) {
            regra = new FreteFixo();
        } else {
            regra = new FretePorDistancia();
        }

        exchange.getMessage().setBody(pedido.comFrete(regra.calcular(pedido.distanciaKm())));
    }
}
