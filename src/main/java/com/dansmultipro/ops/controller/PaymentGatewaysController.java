package com.dansmultipro.ops.controller;

import com.dansmultipro.ops.dto.CommonResponseDto;
import com.dansmultipro.ops.dto.CreateResponseDto;
import com.dansmultipro.ops.dto.PaginationResponseDto;
import com.dansmultipro.ops.dto.UpdateResponseDto;
import com.dansmultipro.ops.dto.payment_gateway.CreatePaymentGatewayRequestDto;
import com.dansmultipro.ops.dto.payment_gateway.PaymentGatewayResponseDto;
import com.dansmultipro.ops.dto.payment_gateway.UpdatePaymentGatewayRequestDto;
import com.dansmultipro.ops.service.PaymentGatewayService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/payment-gateways")
public class PaymentGatewaysController {
    private final PaymentGatewayService paymentGatewayService;

    public PaymentGatewaysController(PaymentGatewayService paymentGatewayService) {
        this.paymentGatewayService = paymentGatewayService;
    }

    @PreAuthorize("hasAnyAuthority('SA')")
    @PostMapping
    public ResponseEntity<CreateResponseDto> create(
            @Valid @RequestBody CreatePaymentGatewayRequestDto request){
        CreateResponseDto response = paymentGatewayService.create(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<PaginationResponseDto<PaymentGatewayResponseDto>> getAll(@RequestParam (defaultValue = "1") Integer page,
                                                                                   @RequestParam (defaultValue = "10") Integer size){
        PaginationResponseDto<PaymentGatewayResponseDto> response = paymentGatewayService.getAll(page, size);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @GetMapping("{id}")
    public ResponseEntity<PaymentGatewayResponseDto> getById(@PathVariable String id){
        PaymentGatewayResponseDto response = paymentGatewayService.getById(id);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PreAuthorize("hasAnyAuthority('SA')")
    @PutMapping("{id}")
    public ResponseEntity<UpdateResponseDto> update(@PathVariable String id,
            @Valid @RequestBody UpdatePaymentGatewayRequestDto request){
        UpdateResponseDto response = paymentGatewayService.update(id, request);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PreAuthorize("hasAnyAuthority('SA')")
    @DeleteMapping("{id}")
    public ResponseEntity<CommonResponseDto> delete(@PathVariable String id){
        CommonResponseDto response = paymentGatewayService.delete(id);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}
