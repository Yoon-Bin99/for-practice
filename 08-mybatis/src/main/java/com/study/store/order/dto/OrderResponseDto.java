package com.study.store.order.dto;

import com.study.store.order.vo.OrderItemVO;
import com.study.store.order.vo.OrderVO;

import java.util.List;

/** 발주 조회 응답 */
public record OrderResponseDto(
        Long orderNo,
        String storeCd,
        String storeNm,
        String orderYmd,
        String orderStatCd,
        String orderStatNm,
        Long totalAmt,
        String remark,
        List<Item> items
) {

    public record Item(Integer itemSeq, String goodsCd, String goodsNm, Integer orderQty, Long unitPrice, Long orderAmt) {

        static Item from(OrderItemVO vo) {
            return new Item(vo.getItemSeq(), vo.getGoodsCd(), vo.getGoodsNm(), vo.getOrderQty(), vo.getUnitPrice(), vo.getOrderAmt());
        }
    }

    public static OrderResponseDto from(OrderVO vo) {
        return new OrderResponseDto(
                vo.getOrderNo(),
                vo.getStoreCd(),
                vo.getStoreNm(),
                vo.getOrderYmd(),
                vo.getOrderStatCd(),
                vo.getOrderStatNm(),
                vo.getTotalAmt(),
                vo.getRemark(),
                vo.getItems().stream().map(Item::from).toList()
        );
    }
}
