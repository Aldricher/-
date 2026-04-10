package com.bf.config;

import com.bf.result.Dp_Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class WebExceptionAdvice {

    @ExceptionHandler(RuntimeException.class)
    public Dp_Result handleRuntimeException(RuntimeException e) {
        log.error(e.toString(), e);
        return Dp_Result.fail("服务器异常");
    }
}
