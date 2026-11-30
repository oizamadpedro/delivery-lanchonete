package br.edu.ufes.delivery;

import br.edu.ufes.delivery.modelo.Item;
import br.edu.ufes.delivery.modelo.Modalidade;
import br.edu.ufes.delivery.modelo.Pedido;
import br.edu.ufes.delivery.modelo.Produto;
import br.edu.ufes.delivery.rotas.RotasPedido;
import java.math.BigDecimal;
import java.util.List;
import org.apache.camel.CamelContext;
import org.apache.camel.ProducerTemplate;
import org.apache.camel.impl.DefaultCamelContext;

/** Sobe o Camel, envia alguns pedidos ao pipeline e mostra o resultado de cada um. */
public class Aplicacao {

    public static void main(String[] args) throws Exception {
        CamelContext camel = new DefaultCamelContext();
        camel.addRoutes(new RotasPedido());
        camel.start();
        ProducerTemplate produtor = camel.createProducerTemplate();

        List<Item> doisHamburgueres = List.of(new Item(Produto.HAMBURGUER, 2));

        enviar(produtor, "1. Entrega a 3 km",
                Pedido.novo(doisHamburgueres, Modalidade.ENTREGA, new BigDecimal("3"), null));
        enviar(produtor, "2. Entrega a 5 km",
                Pedido.novo(doisHamburgueres, Modalidade.ENTREGA, new BigDecimal("5"), null));
        enviar(produtor, "3. Entrega a 3 km com cupom BEMVINDO10",
                Pedido.novo(doisHamburgueres, Modalidade.ENTREGA, new BigDecimal("3"), "BEMVINDO10"));
        enviar(produtor, "4. Retirada",
                Pedido.novo(doisHamburgueres, Modalidade.RETIRADA, null, null));
        enviar(produtor, "5. Retirada com cupom LANCHE20",
                Pedido.novo(doisHamburgueres, Modalidade.RETIRADA, null, "LANCHE20"));
        enviar(produtor, "6. Cupom que não existe",
                Pedido.novo(doisHamburgueres, Modalidade.RETIRADA, null, "GRATIS"));
        enviar(produtor, "7. Carrinho vazio",
                Pedido.novo(List.of(), Modalidade.ENTREGA, new BigDecimal("3"), null));

        camel.stop();
    }

    /** Coloca o pedido no canal de entrada da modalidade e espera o pedido processado voltar. */
    private static void enviar(ProducerTemplate produtor, String titulo, Pedido pedido) {
        System.out.println();
        System.out.println("=== " + titulo + " ===");
        System.out.println("[entrada]   " + pedido);

        String canal = pedido.modalidade() == Modalidade.ENTREGA ? RotasPedido.ENTREGA : RotasPedido.RETIRADA;
        Pedido resultado = produtor.requestBody(canal, pedido, Pedido.class);

        System.out.println("Resultado:  " + resultado);
    }
}
