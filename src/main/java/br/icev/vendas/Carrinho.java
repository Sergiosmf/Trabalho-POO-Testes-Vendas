package br.icev.vendas;

import br.icev.vendas.excecoes.QuantidadeInvalidaException;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

public class Carrinho {
    private Map<String, ItemCarrinho> itensPorCodigo = new HashMap<>();
    
    private static class ItemCarrinho {
        Produto produto;
        int quantidade;
        
        ItemCarrinho(Produto produto, int quantidade) {
            this.produto = produto;
            this.quantidade = quantidade;
        }
    }
    
    public void adicionar(Produto produto, int quantidade) throws QuantidadeInvalidaException {
        if (quantidade <= 0) {
            throw new QuantidadeInvalidaException("Quantidade deve ser positiva");
        }
        
        String codigo = produto.getCodigo();
        if (itensPorCodigo.containsKey(codigo)) {
            ItemCarrinho item = itensPorCodigo.get(codigo);
            item.quantidade += quantidade;
        } else {
            itensPorCodigo.put(codigo, new ItemCarrinho(produto, quantidade));
        }
    }

    public BigDecimal getSubtotal() {
        BigDecimal subtotal = BigDecimal.ZERO;
        for (ItemCarrinho item : itensPorCodigo.values()) {
            BigDecimal precoItem = item.produto.getPrecoUnitario()
                    .multiply(new BigDecimal(item.quantidade));
            subtotal = subtotal.add(precoItem);
        }
        return UtilDinheiro.arredondar2(subtotal);
    }

    public BigDecimal getTotalCom(PoliticaDesconto politica) {
        BigDecimal subtotal = getSubtotal();
        BigDecimal total = politica.aplicar(subtotal);
        // Nunca retornar valor negativo
        if (total.compareTo(BigDecimal.ZERO) < 0) {
            return UtilDinheiro.arredondar2(BigDecimal.ZERO);
        }
        return UtilDinheiro.arredondar2(total);
    }

    public int getTotalItens() {
        int total = 0;
        for (ItemCarrinho item : itensPorCodigo.values()) {
            total += item.quantidade;
        }
        return total;
    }
}
