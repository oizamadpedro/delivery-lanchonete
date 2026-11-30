package br.edu.ufes.delivery.rotas;

import br.edu.ufes.delivery.filtros.AplicarCupom;
import br.edu.ufes.delivery.filtros.CalcularFrete;
import br.edu.ufes.delivery.filtros.CalcularSubtotal;
import br.edu.ufes.delivery.filtros.TotalizarPedido;
import br.edu.ufes.delivery.filtros.ValidarPedido;
import org.apache.camel.LoggingLevel;
import org.apache.camel.builder.RouteBuilder;

/**
 * Monta o pipeline. É o único lugar que sabe a ordem dos filtros.
 *
 * <pre>
 * direct:entrega  → validar → subtotal → cupom → frete → totalizar
 * direct:retirada → validar → subtotal → cupom ────────→ totalizar
 * </pre>
 */
public class RotasPedido extends RouteBuilder {

    // Canais (pipes)
    public static final String ENTREGA = "direct:entrega";
    public static final String RETIRADA = "direct:retirada";
    static final String VALIDAR = "direct:validar";
    static final String SUBTOTAL = "direct:subtotal";
    static final String CUPOM = "direct:cupom";
    static final String FRETE = "direct:frete";
    static final String TOTALIZAR = "direct:totalizar";

    @Override
    public void configure() {

        // Pipeline de ENTREGA: passa pelos 5 filtros.
        from(ENTREGA).routeId("pipeline-entrega")
                .to(VALIDAR)
                .filter(new PedidoValido())
                    .to(SUBTOTAL)
                    .to(CUPOM)
                    .to(FRETE)
                    .to(TOTALIZAR)
                .end();

        // Pipeline de RETIRADA: reutiliza os mesmos filtros, sem o frete.
        from(RETIRADA).routeId("pipeline-retirada")
                .to(VALIDAR)
                .filter(new PedidoValido())
                    .to(SUBTOTAL)
                    .to(CUPOM)
                    .to(TOTALIZAR)
                .end();

        // Cada canal entrega a mensagem a um filtro e registra no log como o pedido saiu.
        from(VALIDAR).routeId("filtro-validar")
                .process(new ValidarPedido())
                .log(LoggingLevel.INFO, "pipeline", "[validar]   ${body}");

        from(SUBTOTAL).routeId("filtro-subtotal")
                .process(new CalcularSubtotal())
                .log(LoggingLevel.INFO, "pipeline", "[subtotal]  ${body}");

        from(CUPOM).routeId("filtro-cupom")
                .process(new AplicarCupom())
                .log(LoggingLevel.INFO, "pipeline", "[cupom]     ${body}");

        from(FRETE).routeId("filtro-frete")
                .process(new CalcularFrete())
                .log(LoggingLevel.INFO, "pipeline", "[frete]     ${body}");

        from(TOTALIZAR).routeId("filtro-totalizar")
                .process(new TotalizarPedido())
                .log(LoggingLevel.INFO, "pipeline", "[totalizar] ${body}");
    }
}
