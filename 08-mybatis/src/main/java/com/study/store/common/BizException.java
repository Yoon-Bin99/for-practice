package com.study.store.common;

import lombok.Getter;

/**
 * 업무 규칙 위반을 알리는 예외. (중복 점포코드, 단종 상품 발주 등)
 * RuntimeException 이라서 @Transactional 메서드 밖으로 던져지면 롤백된다.
 */
@Getter
public class BizException extends RuntimeException {

    private final ErrorCode errorCode;

    public BizException(ErrorCode errorCode) {
        super(errorCode.getMessage());
        this.errorCode = errorCode;
    }

    public BizException(ErrorCode errorCode, String detail) {
        super(errorCode.getMessage() + " (" + detail + ")");
        this.errorCode = errorCode;
    }
}
