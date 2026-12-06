package com.temnafesta.presentation.dto;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;

public record PaginaPedidosKpiCache(List<PedidoResponseDto> content, long totalElements) {

    public Page<PedidoResponseDto> toPage() {
        return new PageImpl<>(content, PageRequest.of(0, 1), totalElements);
    }
}
