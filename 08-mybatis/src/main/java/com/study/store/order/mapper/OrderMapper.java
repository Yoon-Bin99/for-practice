package com.study.store.order.mapper;

import com.study.store.order.vo.OrderItemVO;
import com.study.store.order.vo.OrderVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface OrderMapper {

    /** [5-2] 발주 한 건 + 상세 목록. 결과는 5-1 의 resultMap 으로 묶는다 */
    OrderVO selectOrderDetail(Long orderNo);

    /** [6-1] 발주 헤더 등록. 실행 후 order.getOrderNo() 에 시퀀스로 딴 번호가 들어 있어야 한다 */
    int insertOrder(OrderVO order);

    /** [6-2] 발주 상세 여러 건을 INSERT 한 번으로 */
    int insertOrderItems(@Param("orderNo") Long orderNo,
                         @Param("items") List<OrderItemVO> items,
                         @Param("regId") String regId);
}
