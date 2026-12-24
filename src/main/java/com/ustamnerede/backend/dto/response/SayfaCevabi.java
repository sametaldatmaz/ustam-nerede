package com.ustamnerede.backend.dto.response;

import org.springframework.data.domain.Page;

import java.util.List;
import java.util.function.Function;

public record SayfaCevabi<T>(List<T> content, int page, int size, long totalElements, int totalPages) {

    public static <E, T> SayfaCevabi<T> of(Page<E> sayfa, Function<E, T> mapper) {
        return new SayfaCevabi<>(sayfa.map(mapper).getContent(), sayfa.getNumber(), sayfa.getSize(),
                sayfa.getTotalElements(), sayfa.getTotalPages());
    }
}
