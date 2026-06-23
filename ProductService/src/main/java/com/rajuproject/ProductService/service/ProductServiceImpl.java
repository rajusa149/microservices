package com.rajuproject.ProductService.service;

import com.rajuproject.ProductService.entity.Product;
import com.rajuproject.ProductService.exception.ProductionServiceCustomException;
import com.rajuproject.ProductService.model.ProductRequest;
import com.rajuproject.ProductService.model.ProductResponse;
import com.rajuproject.ProductService.repository.ProductRepository;

import lombok.extern.log4j.Log4j2;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import static org.springframework.beans.BeanUtils.*;

@Service
@Log4j2
public class ProductServiceImpl implements ProductService{

    @Autowired
    public ProductRepository productRepository;

    @Override
    public long addProduct(ProductRequest productRequest) {
        log.info("Adding Product");

        Product product=Product.builder()
                .productName(productRequest.getName())
                .quantity(productRequest.getQuantity())
                .price(productRequest.getPrice())
                .build();

        productRepository.save(product);

        log.info("Product created");

        return product.getProductId();
    }

    @Override
    public ProductResponse getProductById(long productId) {
        log.info("Get the product for productId:{}" , productId);

        Product product= productRepository.findById(productId)
                .orElseThrow(()->new ProductionServiceCustomException("product with given id not found", "PRODUCT NOT FOUND"));

        ProductResponse productResponse=
                new ProductResponse();
        copyProperties(product,productResponse);

        return productResponse;
    }

    @Override
    public void reduceQuantity(long productId, long quantity) {

        log.info("Reduce quantity {} for Id:{}", quantity,productId);

        Product product= productRepository.findById(productId)
                .orElseThrow(()->new ProductionServiceCustomException("product with given id not found",
                        "PRODUCT NOT FOUND"));

        if (product.getQuantity()<quantity){
            throw new ProductionServiceCustomException("Product doesn't have sufficient quantity",
                    "INSUFFICIENT QUANTITY");
        }
        product.setQuantity(product.getQuantity()-quantity);
        productRepository.save(product);

        log.info("Product quantity updated successfully");
    }
}
