package com.study.store.store.vo;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * 점포 목록 검색 조건. Mapper 로 넘기는 파라미터.
 * 화면에서 받은 StoreSearchDto 를 컨트롤러에서 이 VO 로 바꿔서 서비스에 넘긴다.
 */
@Getter
@Setter
@ToString
public class StoreSearchVO {

    private String storeNm;        // 점포명 부분 검색
    private String storeTypeCd;
    private String regionCd;
    private String useYn;          // null 이면 영업 중(Y)만

    private int page = 1;          // 1부터 시작
    private int size = 10;

    /** OFFSET 값. XML 에서 #{offset} 으로 쓰면 MyBatis 가 이 getter 를 호출한다 (필드가 없어도 getter 만 있으면 된다) */
    public int getOffset() {
        return (page - 1) * size;
    }
}
