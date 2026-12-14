package com.study.store.order.vo;

import com.study.store.common.BaseVO;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.ArrayList;
import java.util.List;

/**
 * 발주 헤더 + 상세 목록 (1:N).
 * 조회할 때는 5-1 의 resultMap 이 조인 결과 여러 행을 이 객체 하나 + items 목록으로 묶어 준다.
 */
@Getter
@Setter
@ToString
public class OrderVO extends BaseVO {

    private Long orderNo;           // 등록할 때 6-1 의 <selectKey> 가 시퀀스 값을 채워 준다
    private String storeCd;
    private String storeNm;
    private String orderYmd;
    private String orderStatCd;
    private String orderStatNm;
    private Long totalAmt;
    private String remark;

    private List<OrderItemVO> items = new ArrayList<>();
}
