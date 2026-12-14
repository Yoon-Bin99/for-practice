package com.study.store.sales.vo;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class StoreRankVO {

    private Integer rnk;        // RANK 는 Oracle 예약어라 컬럼 별칭으로 쓰지 않는다
    private String storeCd;
    private String storeNm;
    private Long totalAmt;
}
