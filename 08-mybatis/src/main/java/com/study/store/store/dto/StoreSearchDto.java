package com.study.store.store.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Getter;
import lombok.Setter;

/**
 * 화면 → 서버 검색 요청. GET /api/stores?storeNm=유성&regionCd=DAEJEON&page=1&size=10
 * 쿼리 파라미터를 @ModelAttribute 로 받으므로 기본 생성자 + setter 가 필요하다.
 */
@Getter
@Setter
public class StoreSearchDto {

    private String storeNm;
    private String storeTypeCd;
    private String regionCd;
    private String useYn;

    @Min(value = 1, message = "페이지는 1부터입니다.")
    private Integer page;

    @Min(value = 1, message = "페이지 크기는 1 이상입니다.")
    @Max(value = 100, message = "페이지 크기는 100 이하입니다.")
    private Integer size;
}
