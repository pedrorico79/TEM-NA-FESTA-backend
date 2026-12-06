package com.temnafesta.application.usecase;

import com.temnafesta.domain.exception.NaoEncontradoException;
import com.temnafesta.domain.model.Pedido;
import com.temnafesta.domain.ports.out.repository.PedidoRepositoryPort;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.transaction.annotation.Transactional;

public class ExcluirPedidoUseCase {

    private final PedidoRepositoryPort pedidoRepositoryPort;

    public ExcluirPedidoUseCase(PedidoRepositoryPort pedidoRepositoryPort) {
        this.pedidoRepositoryPort = pedidoRepositoryPort;
    }

    @CacheEvict(cacheNames = {"pedidos-resumo", "pedidos-atrasados-kpi", "pedidos-entregues-pendentes-kpi"}, allEntries = true)
    @Transactional
    public void executar(Long pedidoId) {
        Pedido pedido = pedidoRepositoryPort.buscarPorId(pedidoId)
                .orElseThrow(() -> new NaoEncontradoException("Pedido não encontrado com o ID: " + pedidoId));

        pedido.excluirLogicamente();

        pedidoRepositoryPort.salvar(pedido);
    }
}