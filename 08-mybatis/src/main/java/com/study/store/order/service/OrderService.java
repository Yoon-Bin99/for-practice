package com.study.store.order.service;

import com.study.store.common.BizException;
import com.study.store.common.ErrorCode;
import com.study.store.goods.mapper.GoodsMapper;
import com.study.store.goods.vo.GoodsVO;
import com.study.store.order.mapper.OrderMapper;
import com.study.store.order.vo.OrderItemVO;
import com.study.store.order.vo.OrderVO;
import com.study.store.store.mapper.StoreMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 발주 업무.
 * 이 클래스에는 일부러 클래스 레벨 @Transactional 을 붙이지 않았다. (6-3 에서 직접 붙여 보기)
 */
@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderMapper orderMapper;
    private final StoreMapper storeMapper;
    private final GoodsMapper goodsMapper;

    /** [완성] 발주 한 건 조회 */
    @Transactional(readOnly = true)
    public OrderVO getOrder(Long orderNo) {
        OrderVO order = orderMapper.selectOrderDetail(orderNo);
        if (order == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "발주번호 " + orderNo);
        }
        return order;
    }

    /**
     * TODO 6-3. 발주 등록 (헤더 1건 + 상세 N건을 하나의 트랜잭션으로)
     *  1. 메서드에 @Transactional 을 붙인다. (지금은 없다)
     *  2. validateAndPrepare(order) 로 점포·상품을 검증하고 순번·단가·금액을 채운다. 돌려받은 합계를 order.setTotalAmt 에
     *  3. orderMapper.insertOrder(order)      → 6-1 의 selectKey 가 order.orderNo 를 채운다
     *  4. orderMapper.insertOrderItems(order.getOrderNo(), order.getItems(), order.getRegId())
     *  5. 발주번호를 돌려준다.
     *  포인트: 헤더는 들어갔는데 상세에서 오류가 나면? 트랜잭션이 없으면 헤더만 남는다(반쪽 데이터).
     *          @Transactional 이 있으면 RuntimeException 이 메서드 밖으로 나갈 때 헤더까지 롤백된다.
     *          테스트 [6-3] 의 "상세 저장 실패" 케이스가 바로 이 상황을 만든다.
     */
    public Long createOrder(OrderVO order) {
        throw new UnsupportedOperationException("TODO 6-3 OrderService.createOrder");
    }

    /**
     * [완성] 점포·상품 검증 + 상세 순번·단가·금액 채우기. 발주 합계를 돌려준다.
     *  - 영업 중인 점포인지 (1-1 selectStore 사용)
     *  - 상품이 있고 단종(use_yn = 'N')이 아닌지
     *  - 단가는 화면이 보낸 값이 아니라 상품 테이블의 현재 가격으로
     */
    long validateAndPrepare(OrderVO order) {
        if (storeMapper.selectStore(order.getStoreCd()) == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "점포코드 " + order.getStoreCd());
        }
        List<OrderItemVO> items = order.getItems();
        if (items == null || items.isEmpty()) {
            throw new BizException(ErrorCode.INVALID_PARAM, "발주 상품이 없습니다");
        }

        List<String> goodsCdList = items.stream().map(OrderItemVO::getGoodsCd).distinct().toList();
        Map<String, GoodsVO> goodsMap = goodsMapper.selectGoodsByCodes(goodsCdList).stream()
                .collect(Collectors.toMap(GoodsVO::getGoodsCd, Function.identity()));

        long total = 0;
        int seq = 1;
        for (OrderItemVO item : items) {
            GoodsVO goods = goodsMap.get(item.getGoodsCd());
            if (goods == null || !"Y".equals(goods.getUseYn())) {
                throw new BizException(ErrorCode.INVALID_GOODS, item.getGoodsCd());
            }
            item.setItemSeq(seq++);
            item.setUnitPrice(goods.getUnitPrice());
            item.setOrderAmt(goods.getUnitPrice() * item.getOrderQty());
            total += item.getOrderAmt();
        }
        return total;
    }
}
