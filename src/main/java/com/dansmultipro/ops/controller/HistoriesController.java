package com.dansmultipro.ops.controller;

import com.dansmultipro.ops.dto.PaginationResponseDto;
import com.dansmultipro.ops.dto.history.HistoryResponseDto;
import com.dansmultipro.ops.service.HistoryService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/histories")
public class HistoriesController {
    private final HistoryService historyService;

    public HistoriesController(HistoryService historyService) {
        this.historyService = historyService;
    }

    @GetMapping()
    public ResponseEntity<PaginationResponseDto<HistoryResponseDto>> getAll(@RequestParam (defaultValue = "1") Integer page,
                                                                            @RequestParam (defaultValue = "10") Integer size){
        PaginationResponseDto<HistoryResponseDto> response = historyService.getAll(page, size);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}
