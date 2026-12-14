package com.study.store;

import com.study.store.order.mapper.OrderMapper;
import com.study.store.order.vo.OrderItemVO;
import com.study.store.order.vo.OrderVO;
import com.study.store.support.PracticeTest;
import com.study.store.support.Todo;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("5장. 1:N 조회 (resultMap)")
class Ch05ResultMapTest extends PracticeTest {

    @Autowired
    OrderMapper orderMapper;

    @Test
    @DisplayName("[5-1, 5-2] 발주 1건 + 상세 3건이 객체 하나로 묶인다")
    void orderWithItems() {
        Todo.require("5-1", "5-2");
        OrderVO order = orderMapper.selectOrderDetail(1001L);

        assertThat(order).isNotNull();
        assertThat(order.getOrderNo()).isEqualTo(1001L);
        assertThat(order.getStoreCd()).isEqualTo("S0001");
        assertThat(order.getStoreNm()).as("storeNm (tb_store 조인)").isEqualTo("유성온천점");
        assertThat(order.getOrderYmd()).isEqualTo("20261201");
        assertThat(order.getOrderStatCd()).isEqualTo("CONF");
        assertThat(order.getOrderStatNm()).as("orderStatNm (공통코드 ORDER_STAT)").isEqualTo("확정");
        assertThat(order.getTotalAmt()).isEqualTo(65_500L);
        assertThat(order.getRemark()).isEqualTo("1차 정기 발주");
        assertThat(order.getRegId()).as("regId 도 <result> 로 매핑했는지").isEqualTo("SYSTEM");
        assertThat(order.getRegDt()).isNotNull();

        assertThat(order.getItems()).as("상세 3건이 items 목록으로 묶여야 함 (<collection>)").hasSize(3);
        assertThat(order.getItems()).extracting(OrderItemVO::getItemSeq).as("순번 순서").containsExactly(1, 2, 3);
        OrderItemVO first = order.getItems().get(0);
        assertThat(first.getGoodsCd()).isEqualTo("G001");
        assertThat(first.getGoodsNm()).as("goodsNm (tb_goods 조인)").isEqualTo("삼각김밥 참치마요");
        assertThat(first.getOrderQty()).isEqualTo(20);
        assertThat(first.getUnitPrice()).isEqualTo(1_300L);
        assertThat(first.getOrderAmt()).isEqualTo(26_000L);
        assertThat(order.getItems()).extracting(OrderItemVO::getOrderAmt).containsExactly(26_000L, 27_000L, 12_500L);
    }

    @Test
    @DisplayName("[5-2] 상세 1건짜리 발주, 없는 발주번호는 null")
    void singleItemAndNotFound() {
        Todo.require("5-1", "5-2");
        OrderVO order = orderMapper.selectOrderDetail(1003L);
        assertThat(order.getItems()).hasSize(1);
        assertThat(order.getItems().get(0).getGoodsNm()).isEqualTo("제육 도시락");
        assertThat(order.getStoreNm()).isEqualTo("둔산중앙점");

        assertThat(orderMapper.selectOrderDetail(9999L)).isNull();
    }

    @Test
    @DisplayName("[5-2] 상세가 아직 없는 발주도 헤더는 나온다 (상세 쪽 LEFT JOIN)")
    void orderWithoutItems() {
        Todo.require("5-1", "5-2");
        jdbc.update("INSERT INTO tb_order (order_no, store_cd, order_ymd, order_stat_cd, total_amt, reg_id) "
                + "VALUES (1900, 'S0003', '20261214', 'REQ', 0, 'test')");

        OrderVO order = orderMapper.selectOrderDetail(1900L);
        assertThat(order).as("상세가 없어서 헤더까지 사라짐 → INNER JOIN 이 아닌지 확인").isNotNull();
        assertThat(order.getStoreNm()).isEqualTo("대전역점");
        assertThat(order.getItems()).as("상세가 없으면 빈 목록").isEmpty();
    }

    @Test
    @DisplayName("[5-2] 조회 API: GET /api/orders/1005")
    void orderApi() throws Exception {
        Todo.require("5-1", "5-2");
        call(get("/api/orders/1005"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.storeNm").value("해운대점"))
                .andExpect(jsonPath("$.data.orderStatNm").value("요청"))
                .andExpect(jsonPath("$.data.items.length()").value(3))
                .andExpect(jsonPath("$.data.items[2].goodsNm").value("삼각김밥 참치마요"));

        call(get("/api/orders/9999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("E404"));
    }
}
