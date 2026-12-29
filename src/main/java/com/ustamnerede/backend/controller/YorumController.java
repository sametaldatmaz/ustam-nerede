package com.ustamnerede.backend.controller;

import com.ustamnerede.backend.dto.request.YorumIstegi;
import com.ustamnerede.backend.dto.response.YorumCevabi;
import com.ustamnerede.backend.service.YorumService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class YorumController {

    private final YorumService yorumService;

    @PostMapping("/api/reviews")
    @PreAuthorize("hasRole('CUSTOMER')")
    @ResponseStatus(HttpStatus.CREATED)
    public YorumCevabi yorumuGonder(@Valid @RequestBody YorumIstegi istek) {
        return yorumService.yorumuGonder(istek);
    }
}
