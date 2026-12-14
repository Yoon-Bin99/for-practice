package com.study.store.order.vo;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/** 발주 상세 한 줄 */
@Getter
@Setter
@ToString
public class OrderItemVO {

    private Integer itemSeq;        // 1부터. 서비스가 채운다
    private String goodsCd;
    private String goodsNm;
    private Integer orderQty;
    private Long unitPrice;         // 서비스가 상품 테이블의 현재 단가로 채운다 (화면이 보낸 가격을 믿지 않는다)
    private Long orderAmt;
}
