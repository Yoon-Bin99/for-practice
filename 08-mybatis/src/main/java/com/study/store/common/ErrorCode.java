package com.study.store.common;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

/**
 * 화면이 분기할 수 있도록 응답 code 로 내려주는 업무 오류 코드.
 * 화면은 message 문자열이 아니라 code 로 분기해야 한다. (문구는 바뀔 수 있으므로)
 */
@Getter
@RequiredArgsConstructor
public enum ErrorCode {

    SUCCESS("0000", "정상 처리되었습니다.", HttpStatus.OK),
    INVALID_PARAM("E400", "입력값이 올바르지 않습니다.", HttpStatus.BAD_REQUEST),
    NOT_FOUND("E404", "데이터가 없습니다.", HttpStatus.NOT_FOUND),
    DUPLICATE_STORE("E409", "이미 등록된 점포코드입니다.", HttpStatus.CONFLICT),
    INVALID_GOODS("E422", "발주할 수 없는 상품이 있습니다.", HttpStatus.UNPROCESSABLE_ENTITY),
    SERVER_ERROR("E500", "처리 중 오류가 발생했습니다.", HttpStatus.INTERNAL_SERVER_ERROR);

    private final String code;
    private final String message;
    private final HttpStatus status;
}
