package com.dansmultipro.ops.controller;

import com.dansmultipro.ops.dto.CommonResponseDto;
import com.dansmultipro.ops.dto.CreateResponseDto;
import com.dansmultipro.ops.dto.PaginationResponseDto;
import com.dansmultipro.ops.dto.UpdateResponseDto;
import com.dansmultipro.ops.dto.product.CreateProductRequestDto;
import com.dansmultipro.ops.dto.product.ProductResponseDto;
import com.dansmultipro.ops.dto.product.UpdateProductRequestDto;
import com.dansmultipro.ops.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/products")
public class ProductsController {
    private final ProductService productService;

    public ProductsController(ProductService productService) {
        this.productService = productService;
    }

    @PreAuthorize("hasAnyAuthority('SA')")
    @PostMapping
    public ResponseEntity<CreateResponseDto> createProduct(
            @Valid @RequestBody CreateProductRequestDto request){
        CreateResponseDto response = productService.createProduct(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<PaginationResponseDto<ProductResponseDto>> getAll(@RequestParam (defaultValue = "1") Integer page,
                                                                            @RequestParam (defaultValue = "10") Integer size){
        PaginationResponseDto<ProductResponseDto> response = productService.getAllProduct(page, size);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @GetMapping("{id}")
    public ResponseEntity<ProductResponseDto> getById(@PathVariable String id){
        ProductResponseDto response = productService.getProductById(id);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PreAuthorize("hasAnyAuthority('SA')")
    @PutMapping("{id}")
    public ResponseEntity<UpdateResponseDto> updateProduct(@PathVariable String id,
            @Valid @RequestBody UpdateProductRequestDto request){
        UpdateResponseDto response = productService.updateProduct(id, request);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PreAuthorize("hasAnyAuthority('SA')")
    @DeleteMapping("{id}")
    public ResponseEntity<CommonResponseDto> deleteProduct(@PathVariable String id){
        CommonResponseDto response = productService.deleteProductById(id);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}
