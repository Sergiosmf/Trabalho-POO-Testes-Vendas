# Documentação do Sistema de Vendas

## Visão Geral

Este documento descreve a implementação de um sistema de vendas em Java desenvolvido com o objetivo de praticar testes automatizados e aplicar conceitos básicos de programação orientada a objetos. O sistema foi implementado de forma que todos os testes unitários em JUnit 5 passem com sucesso.

## Estrutura do Projeto

```
vendas/
├── pom.xml
├── src/
│   ├── main/
│   │   └── java/
│   │       └── br/
│   │           └── icev/
│   │               └── vendas/
│   │                   ├── Carrinho.java
│   │                   ├── Estoque.java
│   │                   ├── GatewayPagamento.java
│   │                   ├── Pedido.java
│   │                   ├── PoliticaDesconto.java
│   │                   ├── Produto.java
│   │                   ├── UtilDinheiro.java
│   │                   └── excecoes/
│   │                       ├── ErroPagamentoException.java
│   │                       ├── QuantidadeInvalidaException.java
│   │                       └── SemEstoqueException.java
│   └── test/
│       └── java/
│           └── br/
│               └── icev/
│                   └── vendas/
│                       ├── CarrinhoTeste.java
│                       ├── CheckoutTeste.java
│                       ├── EstoqueTeste.java
│                       └── ProdutoTeste.java
```

## Tecnologias Utilizadas

- **Java 17**: Linguagem de programação
- **JUnit 5.10.2**: Framework de testes unitários
- **Maven**: Gerenciamento de dependências e build
- **BigDecimal**: Para cálculos monetários precisos

## Classes Implementadas

### 1. Produto

Classe que representa um produto no sistema de vendas.

**Atributos:**
- `codigo` (String): Identificador único do produto
- `nome` (String): Nome descritivo do produto
- `precoUnitario` (BigDecimal): Preço unitário do produto

**Funcionalidades:**
- Validação de preço não-nulo e não-negativo no construtor
- Lança `NullPointerException` se o preço for nulo
- Lança `IllegalArgumentException` se o preço for negativo
- Implementação de `equals()` e `hashCode()` baseada no código do produto
- Dois produtos são considerados iguais se possuem o mesmo código

**Métodos públicos:**
- `String getCodigo()`
- `String getNome()`
- `BigDecimal getPrecoUnitario()`
- `boolean equals(Object o)`
- `int hashCode()`

### 2. UtilDinheiro

Classe utilitária final para operações monetárias.

**Funcionalidades:**
- Fornece método estático para arredondamento de valores monetários
- Utiliza `RoundingMode.HALF_UP` para arredondamento bancário padrão

**Métodos públicos:**
- `static BigDecimal arredondar2(BigDecimal valor)`: Arredonda o valor para 2 casas decimais

### 3. Estoque

Classe responsável pelo gerenciamento de inventário de produtos.

**Estrutura interna:**
- Utiliza `HashMap<String, Integer>` para armazenar quantidades por código de produto

**Funcionalidades:**
- Adicionar quantidade de produtos ao estoque
- Consultar disponibilidade de produtos
- Reservar produtos (reduz a quantidade disponível)
- Validação de quantidades (não aceita valores zero ou negativos)

**Métodos públicos:**
- `void adicionarEstoque(String codigo, int quantidade) throws QuantidadeInvalidaException`
- `int getDisponivel(String codigo)`
- `void reservar(String codigo, int quantidade) throws SemEstoqueException, QuantidadeInvalidaException`

**Exceções lançadas:**
- `QuantidadeInvalidaException`: Quando a quantidade é menor ou igual a zero
- `SemEstoqueException`: Quando não há estoque suficiente para reservar

### 4. Carrinho

Classe que representa o carrinho de compras.

**Estrutura interna:**
- Utiliza `HashMap<String, ItemCarrinho>` para armazenar itens
- Classe interna `ItemCarrinho` armazena produto e quantidade

**Funcionalidades:**
- Adicionar produtos ao carrinho com quantidade específica
- Acumular quantidade quando o mesmo produto é adicionado múltiplas vezes
- Calcular subtotal com arredondamento correto
- Aplicar políticas de desconto através de interface funcional
- Garantir que o total nunca seja negativo (mesmo com descontos excessivos)
- Contar total de itens no carrinho

**Métodos públicos:**
- `void adicionar(Produto produto, int quantidade) throws QuantidadeInvalidaException`
- `BigDecimal getSubtotal()`: Retorna subtotal arredondado para 2 casas decimais
- `BigDecimal getTotalCom(PoliticaDesconto politica)`: Aplica desconto e retorna total
- `int getTotalItens()`: Retorna soma de todas as quantidades

**Regras de negócio:**
- Quantidade deve ser maior que zero
- Subtotal é calculado multiplicando preço unitário pela quantidade de cada item
- Desconto é aplicado uma única vez sobre o subtotal
- Total negativo é convertido para zero

### 5. Pedido

Classe que representa um pedido realizado e pago.

**Atributos:**
- `itensPorCodigo` (Map<String, Integer>): Mapa de códigos de produtos e suas quantidades
- `totalPago` (BigDecimal): Valor total pago
- `codigoAutorizacao` (String): Código de autorização do pagamento
- `status` (Status): Status do pedido

**Enum Status:**
- `PAGO`: Pedido foi pago com sucesso

**Métodos públicos:**
- `BigDecimal getTotalPago()`
- `String getCodigoAutorizacao()`
- `Status getStatus()`
- `int getQuantidadeItem(String codigo)`: Retorna quantidade de um item específico

### 6. PoliticaDesconto (Interface)

Interface funcional para aplicação de descontos.

**Método:**
- `BigDecimal aplicar(BigDecimal subtotal)`: Recebe subtotal e retorna valor com desconto

**Uso:**
```java
PoliticaDesconto dezPorCento = subtotal -> subtotal.multiply(new BigDecimal("0.90"));
BigDecimal total = carrinho.getTotalCom(dezPorCento);
```

### 7. GatewayPagamento (Interface)

Interface para integração com sistemas de pagamento.

**Método:**
- `String cobrar(BigDecimal valor) throws ErroPagamentoException`: Processa pagamento e retorna código de autorização

## Exceções

### QuantidadeInvalidaException
- Herda de `Exception`
- Lançada quando quantidade é zero ou negativa
- Utilizada em operações de estoque e carrinho

### SemEstoqueException
- Herda de `Exception`
- Lançada quando não há estoque suficiente para atender uma reserva
- Utilizada no gerenciamento de estoque

### ErroPagamentoException
- Herda de `Exception`
- Lançada quando há falha no processamento de pagamento
- Utilizada na integração com gateway de pagamento

## Fluxo de Processo de Checkout

O sistema implementa o seguinte fluxo para processo de compra:

1. **Validação de estoque**: Verifica se há estoque suficiente para todos os itens
2. **Cálculo do total**: Aplica política de desconto sobre o subtotal do carrinho
3. **Processamento de pagamento**: Chama o gateway de pagamento com o valor total
4. **Reserva de estoque**: Após pagamento bem-sucedido, reserva os produtos
5. **Criação do pedido**: Gera objeto Pedido com status PAGO

**Regras importantes:**
- Estoque não é alterado se o pagamento falhar
- Pagamento só é processado se houver estoque suficiente
- Gateway não é chamado se não houver estoque

## Testes Implementados

### ProdutoTeste (3 testes)
- `criaProdutoValido()`: Verifica criação correta de produto
- `naoPermitePrecoNegativoOuNulo()`: Valida exceções para preços inválidos
- `igualdadePorCodigo()`: Testa equals e hashCode baseados no código

### EstoqueTeste (3 testes)
- `adicionaEConsultaEstoque()`: Testa adição e consulta de estoque
- `naoAceitaQuantidadeZeroOuNegativa()`: Valida rejeição de quantidades inválidas
- `reservarReduzEstoqueELimita()`: Verifica reserva e validação de estoque insuficiente

### CarrinhoTeste (4 testes)
- `somaItensComArredondamento()`: Valida cálculo de subtotal com arredondamento
- `naoPermiteQuantidadeInvalida()`: Testa validação de quantidade
- `acumulaQuantidadeMesmoCodigo()`: Verifica acumulação de produtos iguais
- `aplicaDescontoUmaUnicaVezENuncaNegativo()`: Testa aplicação de desconto e proteção contra valores negativos

### CheckoutTeste (3 testes)
- `checkoutComSucesso()`: Testa fluxo completo de checkout bem-sucedido
- `falhaSeSemEstoqueSuficiente()`: Valida falha quando não há estoque
- `repropagaFalhaDePagamentoSemAlterarEstoque()`: Verifica que estoque não é alterado em caso de falha de pagamento

## Resultados da Execução dos Testes

```
Tests run: 13, Failures: 0, Errors: 0, Skipped: 0

- CheckoutTeste: 3 testes passando
- ProdutoTeste: 3 testes passando
- EstoqueTeste: 3 testes passando
- CarrinhoTeste: 4 testes passando
```

## Executando o Projeto

### Pré-requisitos
- Java 17 ou superior
- Maven 3.6 ou superior

### Compilar o projeto
```bash
mvn compile
```

### Executar todos os testes
```bash
mvn test -Dtest="*Teste"
```

### Executar testes específicos
```bash
mvn test -Dtest=ProdutoTeste
mvn test -Dtest=CarrinhoTeste
```

## Decisões de Design

### Uso de BigDecimal
Todos os valores monetários utilizam `BigDecimal` para evitar problemas de arredondamento e precisão típicos de tipos `float` e `double`.

### Imutabilidade
A classe `Produto` foi implementada com atributos finais, garantindo imutabilidade após criação.

### Encapsulamento
Estruturas internas como `ItemCarrinho` são privadas e encapsuladas dentro da classe `Carrinho`.

### Validação antecipada
Todas as validações são realizadas no início dos métodos, seguindo o princípio "fail-fast".

### Uso de interfaces funcionais
`PoliticaDesconto` foi implementada como interface funcional, permitindo uso de expressões lambda.

## Padrões de Código

- Nomenclatura em português seguindo convenções do projeto
- Validações explícitas com mensagens de erro descritivas
- Separação clara entre lógica de negócio e estruturas de dados
- Métodos pequenos com responsabilidade única
- Uso adequado de exceções verificadas para casos de erro esperados

## Conclusão

O sistema de vendas foi implementado com sucesso, atendendo a todos os requisitos especificados nos testes unitários. A implementação demonstra boas práticas de programação orientada a objetos, incluindo encapsulamento, validação de dados, uso adequado de exceções e separação de responsabilidades. Todos os 13 testes unitários passam com sucesso, validando o correto funcionamento do sistema.
