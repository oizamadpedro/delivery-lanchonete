# Delivery da lanchonete — Pipes and Filters

Projeto de Sistemas de Software, UFES, 2026-2. Tema 4: **Arquitetura Pipes and Filters** com **Apache Camel**.

**Equipe:** Paulo Victor Ferreira Freire · Pedro Augusto Coelho Damazio · Paulo Henrique Bressanini Rizzi · David Martins da Silva · Marcos César Marinho da Cunha · Julya Fonseca Couto

## O que o sistema faz

Calcula o valor de um pedido de lanchonete. O pedido passa por uma sequência de filtros, e cada filtro faz um único cálculo:

1. **Validar:** confere itens, distância e cupom.
2. **Subtotal:** soma preço × quantidade.
3. **Cupom:** aplica o desconto (`BEMVINDO10` = 10%, `LANCHE20` = 20%).
4. **Frete:** só na entrega. Até 3 km custa R$ 5,00; acima disso, soma R$ 2,00 por km excedente.
5. **Totalizar:** total = subtotal − desconto + frete.

## Como rodar

Requisitos: **JDK 21** e **Maven 3.9**. A primeira execução precisa de internet para baixar as dependências.

```text
mvn clean verify
java -jar target/delivery-lanchonete.jar
```

O primeiro comando compila o projeto. O segundo envia 7 pedidos de exemplo ao pipeline e mostra no terminal como o pedido sai de cada filtro.

No NetBeans ou no IntelliJ, abra a pasta do projeto (o `pom.xml`) e execute a classe `br.edu.ufes.delivery.Aplicacao`.

## Arquitetura

```mermaid
flowchart LR
  E["direct:entrega"] --> V["direct:validar"]
  R["direct:retirada"] --> V
  V -->|válido| S["direct:subtotal"]
  V -->|inválido| X["volta com erro"]
  S --> C["direct:cupom"]
  C -->|entrega| F["direct:frete"]
  C -->|retirada| T["direct:totalizar"]
  F --> T
```

| Elemento da arquitetura | No código |
| --- | --- |
| **Filtro** | Uma classe em `filtros/` para cada etapa. Cada uma implementa `Processor` do Camel: recebe o pedido, calcula uma coisa e devolve o pedido. |
| **Pipe (canal)** | Os endpoints `direct:` (`direct:validar`, `direct:subtotal`...). |
| **Pipeline** | `rotas/RotasPedido.java`. É o único arquivo que define a ordem dos filtros. |
| **Mensagem** | `modelo/Pedido.java`. É um `record`, portanto imutável: cada filtro cria um pedido novo com mais um campo preenchido. |
| **Fonte de dados** | `Aplicacao.java`, que envia o pedido ao canal `direct:entrega` ou `direct:retirada`. |
| **Reutilização** | Os pipelines de entrega e de retirada usam os mesmos filtros. A retirada só não passa pelo frete. |

### Exemplo da transformação dos dados (entrega a 3 km com cupom BEMVINDO10)

```text
[entrada]   Pedido ENTREGA | subtotal=?        | desconto=R$ 0,00 | frete=R$ 0,00 | total=?
[subtotal]  Pedido ENTREGA | subtotal=R$ 50,00 | desconto=R$ 0,00 | frete=R$ 0,00 | total=?
[cupom]     Pedido ENTREGA | subtotal=R$ 50,00 | desconto=R$ 5,00 | frete=R$ 0,00 | total=?
[frete]     Pedido ENTREGA | subtotal=R$ 50,00 | desconto=R$ 5,00 | frete=R$ 5,00 | total=?
[totalizar] Pedido ENTREGA | subtotal=R$ 50,00 | desconto=R$ 5,00 | frete=R$ 5,00 | total=R$ 50,00
```

### Padrões de projeto

- **Pipes and Filters:** o cálculo é dividido em filtros pequenos e independentes, ligados por canais. Isso facilita testar, reaproveitar e incluir etapas novas.
- **Strategy:** em `frete/`, `FreteFixo` e `FretePorDistancia` implementam `RegraFrete`. O filtro de frete escolhe a regra pela distância. Uma regra nova seria uma classe nova, sem mexer no filtro.
- **Message Filter:** `.filter(new PedidoValido())` nas rotas. Se a validação encontrar erro, o pedido não segue para os cálculos.

## Estrutura

```text
src/main/java/br/edu/ufes/delivery/
├── Aplicacao.java        sobe o Camel e envia os pedidos de exemplo
├── modelo/               Pedido (a mensagem), Item, Produto, Cupom, Modalidade
├── filtros/              os 5 filtros
├── frete/                regras de frete (Strategy)
└── rotas/                canais e ordem dos filtros (RotasPedido)
```

## Resultados esperados

| Pedido (2 hambúrgueres, R$ 50,00) | Desconto | Frete | Total |
| --- | ---: | ---: | ---: |
| Entrega a 3 km | R$ 0,00 | R$ 5,00 | R$ 55,00 |
| Entrega a 5 km | R$ 0,00 | R$ 9,00 | R$ 59,00 |
| Entrega a 3 km + `BEMVINDO10` | R$ 5,00 | R$ 5,00 | R$ 50,00 |
| Retirada | R$ 0,00 | R$ 0,00 | R$ 50,00 |
| Retirada + `LANCHE20` | R$ 10,00 | R$ 0,00 | R$ 40,00 |
| Cupom `GRATIS` | — | — | rejeitado na validação |
| Carrinho vazio | — | — | rejeitado na validação |
