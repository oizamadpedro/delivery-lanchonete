package br.edu.ufes.delivery.filtros;

import br.edu.ufes.delivery.modelo.Cupom;
import br.edu.ufes.delivery.modelo.Item;
import br.edu.ufes.delivery.modelo.Modalidade;
import br.edu.ufes.delivery.modelo.Pedido;
import org.apache.camel.Exchange;
import org.apache.camel.Processor;

/** Filtro 1: confere se o pedido pode ser processado. Se não puder, marca o pedido com o motivo do erro. */
public class ValidarPedido implements Processor {

    @Override
    public void process(Exchange exchange) {
        Pedido pedido = exchange.getMessage().getBody(Pedido.class);
        String erro = procurarErro(pedido);
        if (erro != null) {
            exchange.getMessage().setBody(pedido.comErro(erro));
        }
    }

    private String procurarErro(Pedido pedido) {
        if (pedido.itens().isEmpty()) {
            return "Adicione pelo menos um item ao pedido.";
        }
        for (Item item : pedido.itens()) {
            if (item.quantidade() < 1 || item.quantidade() > 99) {
                return "A quantidade de cada item deve estar entre 1 e 99.";
            }
        }
        if (pedido.modalidade() == Modalidade.ENTREGA
                && (pedido.distanciaKm() == null || pedido.distanciaKm().signum() <= 0)) {
            return "Informe uma distância maior que zero para a entrega.";
        }
        if (pedido.cupom() != null && !Cupom.existe(pedido.cupom())) {
            return "O cupom " + pedido.cupom() + " não existe.";
        }
        return null;
    }
}
