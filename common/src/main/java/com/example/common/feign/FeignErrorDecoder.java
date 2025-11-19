package com.example.common.feign;

import feign.Response;
import feign.codec.ErrorDecoder;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public class FeignErrorDecoder implements ErrorDecoder {

    private final ErrorDecoder defaultErrorDecoder = new Default();

    @Override
    public Exception decode(String methodKey, Response response) {
        // 根据 HTTP 状态码返回不同的异常
        if (response.status() >= 400 && response.status() <= 499) {
            return new ResponseStatusException(
                    HttpStatus.valueOf(response.status()),
                    "Feign Client Error: " + response.reason()
            );
        } else if (response.status() >= 500) {
             return new ResponseStatusException(
                    HttpStatus.valueOf(response.status()),
                    "Feign Server Error: " + response.reason()
            );
        }

        return defaultErrorDecoder.decode(methodKey, response);
    }
}
