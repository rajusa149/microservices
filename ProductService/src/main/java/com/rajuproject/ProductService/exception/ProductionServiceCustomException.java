package com.rajuproject.ProductService.exception;

import lombok.Data;

@Data
public class ProductionServiceCustomException extends RuntimeException{

    private String errorCode;

    public ProductionServiceCustomException(String message, String errorCode){
        super(message);
        this.errorCode=errorCode;
    }
}