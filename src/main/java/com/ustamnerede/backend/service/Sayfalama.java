package com.ustamnerede.backend.service;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

public final class Sayfalama {

    public static final int MAX_SIZE = 50;

    private Sayfalama() {
    }

    public static Pageable sayfaAyari(int sayfa, int boyut, Sort sort) {
        return PageRequest.of(Math.max(sayfa, 0), Math.clamp(boyut, 1, MAX_SIZE), sort);
    }
}
