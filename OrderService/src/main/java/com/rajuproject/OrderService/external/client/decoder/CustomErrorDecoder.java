package com.rajuproject.OrderService.external.client.decoder;

import com.rajuproject.OrderService.exception.CustomException;
import com.rajuproject.OrderService.external.client.response.ErrorResponse;
import feign.Response;
import feign.codec.ErrorDecoder;
import lombok.extern.log4j.Log4j2;
import org.aspectj.bridge.IMessage;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;

@Log4j2
public class CustomErrorDecoder implements ErrorDecoder {


    @Override
    public Exception decode(String s, Response response) {

        ObjectMapper objectMapper=new ObjectMapper();

        log.info("Request URL   : {}", response.request().url());
        log.info("Request hdrs : {}", response.request().headers());

        try {
            ErrorResponse errorResponse
                    =objectMapper.readValue(response.body().asInputStream(), ErrorResponse.class);

            return new CustomException(errorResponse.getErrorMessage(),
                    errorResponse.getErrorCode(),
                    response.status());

        } catch (IOException e) {
            throw new CustomException("Internal server error",
                    "INTERNAL_SERVER_ERROR",
                    500);
        }

    }
}

