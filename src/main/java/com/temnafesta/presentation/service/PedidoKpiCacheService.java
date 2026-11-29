package com.temnafesta.presentation.service;

import com.temnafesta.application.usecase.ListarPedidosUseCase;
import com.temnafesta.domain.model.Pedido;
import com.temnafesta.domain.vo.StatusProducaoEnum;
import com.temnafesta.presentation.dto.PaginaPedidosKpiCache;
import com.temnafesta.presentation.dto.PedidoResponseDto;
import com.temnafesta.presentation.mapper.PedidoPresentationMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PedidoKpiCacheService {

    private final ListarPedidosUseCase listarPedidosUseCase;
    private final PedidoPresentationMapper mapper;

    @Cacheable(cacheNames = "pedidos-atrasados-kpi",
            key = "T(com.temnafesta.domain.time.RelogioNegocio).hoje().toString()")
    public PaginaPedidosKpiCache atrasados() {

        // temporario
        try {
            Thread.sleep(5000);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
        //

        return consultar(null, false, true);
    }

    @Cacheable(cacheNames = "pedidos-entregues-pendentes-kpi", key = "'geral'")
    public PaginaPedidosKpiCache entreguesComPagamentoPendente() {

        // temporario
        try {
            Thread.sleep(5000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        }
        //

        return consultar(List.of(StatusProducaoEnum.ENTREGUE), true, false);
    }

    private PaginaPedidosKpiCache consultar(
            List<StatusProducaoEnum> status,
            boolean pagamentoPendente,
            boolean atrasados
    ) {
        Page<Pedido> pagina = listarPedidosUseCase.executarComFiltros(
                null,
                status,
                null,
                pagamentoPendente,
                false,
                atrasados,
                PageRequest.of(0, 1)
        );

        Page<PedidoResponseDto> resposta = pagina.map(mapper::toResponse);

        return new PaginaPedidosKpiCache(resposta.getContent(), resposta.getTotalElements());
    }
}
