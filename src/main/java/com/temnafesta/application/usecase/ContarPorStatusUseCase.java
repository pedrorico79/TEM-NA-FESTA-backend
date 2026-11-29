package com.temnafesta.application.usecase;

import com.temnafesta.domain.ports.out.repository.PedidoRepositoryPort;
import com.temnafesta.domain.vo.StatusProducaoEnum;
import org.springframework.cache.annotation.Cacheable;

import java.util.LinkedHashMap;
import java.util.Map;

public class ContarPorStatusUseCase {

    private final PedidoRepositoryPort pedidoRepository;

    public ContarPorStatusUseCase(PedidoRepositoryPort pedidoRepository) {
        this.pedidoRepository = pedidoRepository;
    }

    @Cacheable(cacheNames = "pedidos-resumo", key = "'geral'")
    public Map<String, Long> executar() {
        Map<String, Long> resumo = new LinkedHashMap<>();

        //temporario
        try {
            Thread.sleep(5000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        }
        //

        for (StatusProducaoEnum status : StatusProducaoEnum.values()) {
            resumo.put(status.name(), pedidoRepository.contarPorStatus(status));
        }

        resumo.put("PAGAMENTOS_PENDENTES", pedidoRepository.contarPedidosComPagamentoPendente());
        return resumo;
    }
}
