package com.study.store.sales.vo;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class GoodsSalesVO {

    private String goodsCd;
    private String goodsNm;
    private Long totalQty;
    private Long totalAmt;
}
