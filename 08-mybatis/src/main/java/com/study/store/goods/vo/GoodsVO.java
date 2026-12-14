package com.study.store.goods.vo;

import com.study.store.common.BaseVO;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class GoodsVO extends BaseVO {

    private String goodsCd;
    private String goodsNm;
    private String categoryCd;
    private String categoryNm;
    private Long unitPrice;
    private String useYn;
}
