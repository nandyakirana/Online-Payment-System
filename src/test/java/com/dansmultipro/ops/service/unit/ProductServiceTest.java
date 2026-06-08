package com.dansmultipro.ops.service.unit;


import com.dansmultipro.ops.constant.Message;
import com.dansmultipro.ops.dto.PaginationResponseDto;
import com.dansmultipro.ops.dto.UpdateResponseDto;
import com.dansmultipro.ops.dto.product.CreateProductRequestDto;
import com.dansmultipro.ops.dto.product.ProductResponseDto;
import com.dansmultipro.ops.dto.product.UpdateProductRequestDto;
import com.dansmultipro.ops.model.Product;
import com.dansmultipro.ops.pojo.AuthorizationPojo;
import com.dansmultipro.ops.repository.ProductRepository;
import com.dansmultipro.ops.service.PrincipalService;
import com.dansmultipro.ops.service.impl.ProductServiceImpl;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@ExtendWith(MockitoExtension.class)
public class ProductServiceTest {
    @Mock
    private ProductRepository productRepository;

    @Mock
    private PrincipalService principalService;

    @InjectMocks
    private ProductServiceImpl productService;

    @Test
    void shouldCreateProduct_whenDataInsert() {
        productService.setPrincipalService(principalService);
        var auth = new AuthorizationPojo(UUID.randomUUID());
        Mockito.when(principalService.getPrincipal()).thenReturn(auth);

        var request = new CreateProductRequestDto();
        request.setCode("PR001");
        request.setName("Pulsa");
        request.setMinimumAmount(BigDecimal.valueOf(100000));

        var productId = UUID.randomUUID();
        var savedProduct = new Product();
        savedProduct.setId(productId);

        Mockito.when(productRepository.existsByCode(request.getCode())).thenReturn(false);
        Mockito.when(productRepository.save(Mockito.any())).thenReturn(savedProduct);

        var result = productService.createProduct(request);

        Assertions.assertEquals(productId, result.getId());
        Assertions.assertEquals(Message.CREATE.getName(), result.getMessage());

        Mockito.verify(productRepository, Mockito.atLeast(1))
                .save(Mockito.any());
    }

    @Test
    void shouldUpdateProduct_whenDataValid() {
        var productId = UUID.randomUUID();

        productService.setPrincipalService(principalService);
        var auth = new AuthorizationPojo(UUID.randomUUID());
        Mockito.when(principalService.getPrincipal()).thenReturn(auth);

        var request = new UpdateProductRequestDto();
        request.setVersion(1);

        var existingProduct = new Product();
        existingProduct.setId(productId);
        existingProduct.setCode("CODE");
        existingProduct.setVersion(1);

        Mockito.when(productRepository.findById(Mockito.any())).thenReturn(Optional.of(existingProduct));
        Mockito.when(productRepository.saveAndFlush(Mockito.any())).thenReturn(existingProduct);

        UpdateResponseDto result =
                productService.updateProduct(productId.toString(), request);

        Assertions.assertEquals(2, result.getVersion());

        Mockito.verify(productRepository, Mockito.atLeast(1)).findById(productId);
        Mockito.verify(productRepository).saveAndFlush(existingProduct);
    }

    @Test
    void shouldGetAllProduct(){
        Integer page = 1;
        Integer size = 10;

        var product1 = new Product();
        product1.setId(UUID.randomUUID());
        product1.setName("P1");
        product1.setCode("PR001");
        product1.setMinimumAmount(BigDecimal.valueOf(50000));
        product1.setVersion(1);

        var product2 = new Product();
        product2.setId(UUID.randomUUID());
        product2.setName("P2");
        product2.setCode("PR002");
        product2.setMinimumAmount(BigDecimal.valueOf(100000));
        product2.setVersion(1);

        List<Product> productList = List.of(product1, product2);
        Pageable pageable = PageRequest.of(page - 1, size);

        Page<Product> productPage = new PageImpl<>(productList, pageable, productList.size());

        Mockito.when(productRepository.findAll(pageable)).thenReturn(productPage);

        PaginationResponseDto<ProductResponseDto> result = productService.getAllProduct(page, size);

        Assertions.assertEquals(2, result.getData().size());
        Assertions.assertEquals("PR001", result.getData().getFirst().getCode());
        Assertions.assertEquals("PR002", result.getData().get(1).getCode());

        Mockito.verify(productRepository, Mockito.atLeast(1)).findAll(pageable);
    }

    @Test
    void shouldGetAllProduct_whenIsValid(){
        var productId = UUID.randomUUID();

        var product = new Product();
        product.setId(productId);
        product.setName("Product 1");
        product.setCode("P01");
        product.setMinimumAmount(BigDecimal.valueOf(50000));

        Mockito.when(productRepository.findById(Mockito.any())).thenReturn(Optional.of(product));

        ProductResponseDto result = productService.getProductById(productId.toString());

        Assertions.assertEquals(productId, result.getId());
        Assertions.assertEquals("Product 1", result.getName());

        Mockito.verify(productRepository, Mockito.atLeast(1)).findById(productId);
    }
}
