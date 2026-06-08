package com.dansmultipro.ops.service;

import com.dansmultipro.ops.dto.CommonResponseDto;
import com.dansmultipro.ops.dto.CreateResponseDto;
import com.dansmultipro.ops.dto.PaginationResponseDto;
import com.dansmultipro.ops.dto.UpdateResponseDto;
import com.dansmultipro.ops.dto.product.CreateProductRequestDto;
import com.dansmultipro.ops.dto.product.ProductResponseDto;
import com.dansmultipro.ops.dto.product.UpdateProductRequestDto;

public interface ProductService {
    CreateResponseDto createProduct(CreateProductRequestDto request);

    PaginationResponseDto<ProductResponseDto> getAllProduct(Integer page, Integer size);

    ProductResponseDto getProductById(String id);

    UpdateResponseDto updateProduct(String id, UpdateProductRequestDto request);

    CommonResponseDto deleteProductById(String id);
}
