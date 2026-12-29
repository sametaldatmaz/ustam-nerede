package com.ustamnerede.backend.dto.response;

import java.util.List;
import java.util.function.Function;

public record ListeCevabi<T>(List<T> content, int totalElements) {

    public static <E, T> ListeCevabi<T> of(List<E> liste, Function<E, T> mapper) {
        return new ListeCevabi<>(liste.stream().map(mapper).toList(), liste.size());
    }
}
