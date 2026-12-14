package com.study.store.sales.vo;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class DailySalesVO {

    private String saleYmd;
    private Long totalQty;
    private Long totalAmt;
}
