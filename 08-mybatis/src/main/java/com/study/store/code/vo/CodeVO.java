package com.study.store.code.vo;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/** 공통코드 한 건. 화면 콤보박스의 (값, 표시 이름) 쌍 */
@Getter
@Setter
@ToString
public class CodeVO {

    private String groupCd;
    private String code;
    private String codeNm;
    private Integer sortOrd;
}
