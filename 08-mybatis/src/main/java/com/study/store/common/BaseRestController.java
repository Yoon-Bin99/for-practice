package com.study.store.common;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 모든 컨트롤러의 공통 부모.
 * 실무 프로젝트에서 자주 보는 형태로, 지금은 로거와 사용자 헤더 이름만 공통으로 둔다.
 * (getClass() 라서 로그에는 실제 자식 컨트롤러 이름이 찍힌다)
 */
public abstract class BaseRestController {

    /** 로그인 기능 대신, 요청 헤더로 사용자 ID 를 받는다. 등록자·수정자(REG_ID, UPD_ID)에 들어간다 */
    protected static final String USER_HEADER = "X-User-Id";
    protected static final String DEFAULT_USER = "tester";

    protected final Logger log = LoggerFactory.getLogger(getClass());
}
