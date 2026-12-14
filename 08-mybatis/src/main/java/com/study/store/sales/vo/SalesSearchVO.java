package com.study.store.sales.vo;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/** 매출 조회 조건. 기간은 YYYYMMDD 문자열 (tb_sale.sale_ymd 가 CHAR(8) 이라서 문자열 비교로 범위 검색) */
@Getter
@Setter
@ToString
public class SalesSearchVO {

    private String storeCd;     // 없으면 전체 점포
    private String fromYmd;
    private String toYmd;
    private String sortKey;     // 7-3 정렬 기준: amt(기본) / qty / name
}
