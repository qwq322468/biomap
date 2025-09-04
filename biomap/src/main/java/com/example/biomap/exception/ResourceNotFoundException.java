package com.example.biomap.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

//當查詢不存在時拋出此例外
@ResponseStatus(HttpStatus.NOT_FOUND)
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String resourceName, String fieldName, Object fieldValue) {
        super(String.format("找不到資源 '%s'，其中 '%s' = '%s'", resourceName, fieldName, fieldValue));
    }
}
