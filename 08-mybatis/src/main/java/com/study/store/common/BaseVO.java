package com.study.store.common;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 모든 VO 가 상속하는 감사(audit) 컬럼.
 * 테이블마다 REG_ID, REG_DT, UPD_ID, UPD_DT 가 반복되므로 부모 클래스로 묶는다.
 * (JPA 의 BaseEntity + @CreatedDate 와 같은 목적. MyBatis 는 자동 채움이 없어서 SQL 에서 SYSDATE 를 직접 넣는다)
 */
@Getter
@Setter
public abstract class BaseVO {

    private String regId;
    private LocalDateTime regDt;
    private String updId;
    private LocalDateTime updDt;
}
