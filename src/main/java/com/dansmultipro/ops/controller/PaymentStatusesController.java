package com.dansmultipro.ops.controller;

import com.dansmultipro.ops.dto.PaginationResponseDto;
import com.dansmultipro.ops.dto.payment_status.PaymentStatusResponseDto;
import com.dansmultipro.ops.service.PaymentStatusService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/payment-statuses")
public class PaymentStatusesController {
    private final PaymentStatusService paymentStatusService;

    public PaymentStatusesController(PaymentStatusService paymentStatusService) {
        this.paymentStatusService = paymentStatusService;
    }

    @GetMapping
    public ResponseEntity<PaginationResponseDto<PaymentStatusResponseDto>> getAll(@RequestParam(defaultValue = "1") Integer page,
                                                                                  @RequestParam (defaultValue = "10") Integer size){
        PaginationResponseDto<PaymentStatusResponseDto> response = paymentStatusService.getAll(page, size);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @GetMapping("{id}")
    public ResponseEntity<PaymentStatusResponseDto> getById(@PathVariable String id){
        PaymentStatusResponseDto response = paymentStatusService.getById(id);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}
