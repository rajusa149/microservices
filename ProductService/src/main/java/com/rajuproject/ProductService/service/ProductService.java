package com.rajuproject.ProductService.service;

import com.rajuproject.ProductService.model.ProductRequest;
import com.rajuproject.ProductService.model.ProductResponse;

public interface ProductService {
    long addProduct(ProductRequest productRequest);

   public ProductResponse getProductById(long productId);

    void reduceQuantity(long productId, long quantity);
}
