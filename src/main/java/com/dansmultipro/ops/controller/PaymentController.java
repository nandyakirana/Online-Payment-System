package com.dansmultipro.ops.controller;

import com.dansmultipro.ops.dto.CommonResponseDto;
import com.dansmultipro.ops.dto.CreateResponseDto;
import com.dansmultipro.ops.dto.PaginationResponseDto;
import com.dansmultipro.ops.dto.payment.CreatePaymentRequestDto;
import com.dansmultipro.ops.dto.payment.PaymentResponseDto;
import com.dansmultipro.ops.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/payments")
public class PaymentController {
    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping
    @PreAuthorize("hasAnyAuthority('CUSTOMER')")
    public ResponseEntity<CreateResponseDto> create(
            @Valid @RequestBody CreatePaymentRequestDto request){
        CreateResponseDto response = paymentService.create(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<PaginationResponseDto<PaymentResponseDto>> getAll(@RequestParam (defaultValue = "1") Integer page,
                                                                            @RequestParam (defaultValue = "10") Integer size){
        PaginationResponseDto<PaymentResponseDto> response = paymentService.getAll(page, size);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @GetMapping("{id}")
    public ResponseEntity<PaymentResponseDto> getById(@RequestParam String id){
        PaymentResponseDto response = paymentService.getById(id);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PreAuthorize("hasAnyAuthority('GATEWAY')")
    @PatchMapping("{id}/{code}")
    public ResponseEntity<CommonResponseDto> update(@PathVariable String id,
                                                          @PathVariable String code){
        CommonResponseDto response = paymentService.update(id, code);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}
