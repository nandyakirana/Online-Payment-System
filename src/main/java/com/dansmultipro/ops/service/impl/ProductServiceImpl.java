package com.dansmultipro.ops.service.impl;

import com.dansmultipro.ops.constant.Message;
import com.dansmultipro.ops.dto.CommonResponseDto;
import com.dansmultipro.ops.dto.CreateResponseDto;
import com.dansmultipro.ops.dto.PaginationResponseDto;
import com.dansmultipro.ops.dto.UpdateResponseDto;
import com.dansmultipro.ops.dto.product.CreateProductRequestDto;
import com.dansmultipro.ops.dto.product.ProductResponseDto;
import com.dansmultipro.ops.dto.product.UpdateProductRequestDto;
import com.dansmultipro.ops.exception.BadParameterException;
import com.dansmultipro.ops.exception.DataIntegrationException;
import com.dansmultipro.ops.exception.DeleteNotAllowedException;
import com.dansmultipro.ops.exception.DuplicateDataException;
import com.dansmultipro.ops.model.Product;
import com.dansmultipro.ops.repository.PaymentRepository;
import com.dansmultipro.ops.repository.ProductRepository;
import com.dansmultipro.ops.service.ProductService;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ProductServiceImpl extends BaseService implements ProductService {
    private final ProductRepository productRepository;
    private final PaymentRepository paymentRepository;

    public ProductServiceImpl(ProductRepository productRepository, PaymentRepository paymentRepository) {
        this.productRepository = productRepository;
        this.paymentRepository = paymentRepository;
    }

    @Transactional(rollbackOn = Exception.class)
    @Override
    public CreateResponseDto createProduct(CreateProductRequestDto request) {
        if (productRepository.existsByCode(request.getCode())){
            throw new DuplicateDataException("Product code is already exist");
        }

        Product product = new Product();
        product.setCode(request.getCode());
        product.setName(request.getName());
        product.setMinimumAmount(request.getMinimumAmount());
        prepareCreate(product);
        Product productSaved = productRepository.save(product);
        return new CreateResponseDto(productSaved.getId(), Message.CREATE.getName());
    }

    @Override
    public PaginationResponseDto<ProductResponseDto> getAllProduct(Integer page, Integer size) {
        if (page < 1 || size < 1){
            throw new BadParameterException("Page or size must greater than 0");
        }

        Pageable pageable = PageRequest.of(page -1, size);

        Page<Product> productPage = productRepository.findAll(pageable);

        List<Product> products = productPage.getContent();

        List<ProductResponseDto> responseDtoList = new ArrayList<>();
        for (Product item : products) {
            ProductResponseDto dto = new ProductResponseDto(item.getId(),
                    item.getCode(), item.getName(), item.getMinimumAmount(), item.getVersion());
            responseDtoList.add(dto);
        }

        PaginationResponseDto<ProductResponseDto> paginationResponseDto =
                new PaginationResponseDto<>(responseDtoList, page, size, productPage.getTotalElements());
        return paginationResponseDto;
    }

    @Override
    public ProductResponseDto getProductById(String id) {
        var productId = validateId(id);
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        return new ProductResponseDto(product.getId(), product.getCode(), product.getName(),
                product.getMinimumAmount(), product.getVersion());
    }

    @Transactional(rollbackOn = Exception.class)
    @Override
    public UpdateResponseDto updateProduct(String id, UpdateProductRequestDto request) {
        var productId = validateId(id);
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        if (!product.getVersion().equals(request.getVersion())) {
            throw new DataIntegrationException("Request version does not match current data version");
        }

        if (!product.getCode().equals(request.getCode())){
            if (productRepository.existsByCode(request.getCode())){
                throw new DuplicateDataException("Product code is already exists");
            }
        }

        product.setCode(request.getCode());
        product.setName(request.getName());
        product.setMinimumAmount(request.getMinimumAmount());
        product.setVersion(request.getVersion());

        prepareUpdate(product);
        Product productUpdated = productRepository.saveAndFlush(product);
        return new UpdateResponseDto(productUpdated.getVersion(), Message.UPDATE.getName());
    }

    @Transactional(rollbackOn = Exception.class)
    @Override
    public CommonResponseDto deleteProductById(String id) {
        var productId = validateId(id);
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        if (paymentRepository.existsByProduct(product)){
            throw new DeleteNotAllowedException("Product cannot be deleted because there are existing transaction");
        }

        productRepository.delete(product);
        return new CommonResponseDto(Message.DELETE.getName());
    }
}
