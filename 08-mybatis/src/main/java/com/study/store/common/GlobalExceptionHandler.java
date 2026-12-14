package com.study.store.common;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

/**
 * 컨트롤러에서 던진 예외를 공통 응답(ApiResponse)으로 바꾼다.
 * 컨트롤러마다 try-catch 를 쓰지 않아도 되는 이유.
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BizException.class)
    public ResponseEntity<ApiResponse<Void>> handleBiz(BizException e) {
        ErrorCode code = e.getErrorCode();
        log.warn("[업무 오류] {} {}", code.getCode(), e.getMessage());
        return ResponseEntity.status(code.getStatus()).body(ApiResponse.fail(code, e.getMessage()));
    }

    /** @Valid 검증 실패 (@RequestBody 는 MethodArgumentNotValidException, @ModelAttribute 는 BindException. 전자가 후자를 상속한다) */
    @ExceptionHandler(BindException.class)
    public ResponseEntity<ApiResponse<Void>> handleValidation(BindException e) {
        String message = e.getFieldErrors().stream()
                .map(err -> err.getField() + ": " + err.getDefaultMessage())
                .collect(Collectors.joining(", "));
        return ResponseEntity.badRequest().body(ApiResponse.fail(ErrorCode.INVALID_PARAM, message));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleEtc(Exception e) {
        log.error("[시스템 오류]", e);
        return ResponseEntity.internalServerError()
                .body(ApiResponse.fail(ErrorCode.SERVER_ERROR, String.valueOf(e.getMessage())));
    }
}
