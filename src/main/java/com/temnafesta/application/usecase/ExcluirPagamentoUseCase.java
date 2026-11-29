package com.temnafesta.application.usecase;

import com.temnafesta.domain.exception.NaoEncontradoException;
import com.temnafesta.domain.model.Pedido;
import com.temnafesta.domain.ports.out.repository.PedidoRepositoryPort;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.transaction.annotation.Transactional;

public class ExcluirPagamentoUseCase {

    private final PedidoRepositoryPort pedidoRepositoryPort;

    public ExcluirPagamentoUseCase(PedidoRepositoryPort pedidoRepositoryPort) {
        this.pedidoRepositoryPort = pedidoRepositoryPort;
    }

    @CacheEvict(cacheNames = {"pedidos-resumo", "pedidos-atrasados-kpi", "pedidos-entregues-pendentes-kpi"}, allEntries = true)
    @Transactional
    public Pedido executar(Long pedidoId, Long pagamentoId) {
        Pedido pedido = pedidoRepositoryPort.buscarPorIdParaRegistrarPagamento(pedidoId)
                .orElseThrow(() -> new NaoEncontradoException("Pedido não encontrado com ID: " + pedidoId));

        pedido.cancelarPagamento(pagamentoId);

        return pedidoRepositoryPort.salvar(pedido);
    }
}
