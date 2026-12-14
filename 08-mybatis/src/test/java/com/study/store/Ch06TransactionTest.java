package com.study.store;

import com.study.store.common.BizException;
import com.study.store.common.ErrorCode;
import com.study.store.order.mapper.OrderMapper;
import com.study.store.order.service.OrderService;
import com.study.store.order.vo.OrderItemVO;
import com.study.store.order.vo.OrderVO;
import com.study.store.support.PracticeTest;
import com.study.store.support.Todo;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("6장. 채번 · 일괄 등록 · 트랜잭션")
class Ch06TransactionTest extends PracticeTest {

    @Autowired
    OrderMapper orderMapper;

    @Autowired
    OrderService orderService;

    private static OrderVO newOrder(String storeCd, Object... goodsAndQty) {
        OrderVO order = new OrderVO();
        order.setStoreCd(storeCd);
        order.setOrderYmd("20261214");
        order.setRegId("tester");
        for (int i = 0; i < goodsAndQty.length; i += 2) {
            OrderItemVO item = new OrderItemVO();
            item.setGoodsCd((String) goodsAndQty[i]);
            item.setOrderQty((Integer) goodsAndQty[i + 1]);
            order.getItems().add(item);
        }
        return order;
    }

    private int countOrders() {
        return jdbc.queryForObject("SELECT COUNT(*) FROM tb_order", Integer.class);
    }

    @Test
    @DisplayName("[6-1] 헤더 등록: selectKey 가 시퀀스 번호(2001~)를 VO 에 채운다")
    void insertOrderWithSequence() {
        Todo.require("6-1");
        OrderVO order = newOrder("S0002");
        order.setTotalAmt(0L);
        order.setRemark("selectKey 확인");

        assertThat(orderMapper.insertOrder(order)).isEqualTo(1);

        assertThat(order.getOrderNo()).as("INSERT 후 order.getOrderNo() 가 채워져야 함 (<selectKey keyProperty=\"orderNo\">)")
                .isNotNull().isGreaterThanOrEqualTo(2001L);
        Map<String, Object> row = jdbc.queryForMap("SELECT * FROM tb_order WHERE order_no = ?", order.getOrderNo());
        assertThat(row.get("STORE_CD")).isEqualTo("S0002");
        assertThat(row.get("ORDER_STAT_CD")).as("새 발주는 REQ(요청)").isEqualTo("REQ");
        assertThat(row.get("REMARK")).isEqualTo("selectKey 확인");
        assertThat(row.get("REG_ID")).isEqualTo("tester");

        OrderVO next = newOrder("S0002");
        next.setTotalAmt(0L);
        orderMapper.insertOrder(next);
        assertThat(next.getOrderNo()).as("다음 번호").isEqualTo(order.getOrderNo() + 1);
    }

    @Test
    @DisplayName("[6-2] 상세 일괄 등록: INSERT 한 번으로 3행")
    void insertItemsAtOnce() {
        Todo.require("6-1", "6-2");
        OrderVO order = newOrder("S0003");
        order.setTotalAmt(0L);
        orderMapper.insertOrder(order);

        OrderItemVO a = item(1, "G001", 2, 1300L);
        OrderItemVO b = item(2, "G004", 10, 900L);
        OrderItemVO c = item(3, "G008", 1, 2500L);
        int inserted = orderMapper.insertOrderItems(order.getOrderNo(), List.of(a, b, c), "tester");

        assertThat(inserted).as("INSERT 된 행 수").isEqualTo(3);
        List<Map<String, Object>> rows = jdbc.queryForList(
                "SELECT * FROM tb_order_item WHERE order_no = ? ORDER BY item_seq", order.getOrderNo());
        assertThat(rows).hasSize(3);
        assertThat(rows).extracting(r -> r.get("GOODS_CD")).containsExactly("G001", "G004", "G008");
        assertThat(rows.get(1).get("ORDER_QTY").toString()).isEqualTo("10");
        assertThat(rows.get(1).get("ORDER_AMT").toString()).isEqualTo("9000");
        assertThat(rows.get(2).get("REG_ID")).isEqualTo("tester");
    }

    private static OrderItemVO item(int seq, String goodsCd, int qty, long price) {
        OrderItemVO item = new OrderItemVO();
        item.setItemSeq(seq);
        item.setGoodsCd(goodsCd);
        item.setOrderQty(qty);
        item.setUnitPrice(price);
        item.setOrderAmt(price * qty);
        return item;
    }

    @Test
    @DisplayName("[6-3] 발주 등록 서비스: 헤더 + 상세 저장, 금액은 상품 단가로 계산")
    void createOrder() {
        Todo.require("1-1", "5-1", "5-2", "6-1", "6-2");
        Long orderNo = orderService.createOrder(newOrder("S0001", "G001", 2, "G004", 3));

        assertThat(orderNo).isNotNull();
        OrderVO saved = orderMapper.selectOrderDetail(orderNo);
        assertThat(saved.getTotalAmt()).as("2 x 1,300 + 3 x 900").isEqualTo(5_300L);
        assertThat(saved.getItems()).extracting(OrderItemVO::getItemSeq).containsExactly(1, 2);
        assertThat(saved.getItems()).extracting(OrderItemVO::getOrderAmt).containsExactly(2_600L, 2_700L);
    }

    @Test
    @DisplayName("[6-3] 단종 상품이 있으면 업무 오류, 아무것도 저장되지 않는다")
    void discontinuedGoods() {
        Todo.require("1-1");
        int before = countOrders();
        assertThat(thrownBy(() -> orderService.createOrder(newOrder("S0001", "G001", 1, "G012", 1))))
                .isInstanceOfSatisfying(BizException.class,
                        e -> assertThat(e.getErrorCode()).isEqualTo(ErrorCode.INVALID_GOODS));
        assertThat(countOrders()).isEqualTo(before);
    }

    /**
     * 이 테스트만 테스트 트랜잭션 밖에서 돈다. (NOT_SUPPORTED)
     * 서비스에 @Transactional 이 없으면 헤더 INSERT 가 바로 커밋되어 "헤더만 있는 발주" 가 남는다.
     */
    @Test
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    @DisplayName("[6-3] 상세 저장이 실패하면 헤더도 롤백된다 (@Transactional)")
    void rollbackWhenItemFails() {
        Todo.require("1-1", "6-1", "6-2");
        int before = countOrders();
        try {
            // 수량 100,000 은 ORDER_QTY NUMBER(5) 를 넘는다 → 헤더 INSERT 는 성공, 상세 INSERT 에서 DB 오류
            Throwable thrown = thrownBy(() -> orderService.createOrder(newOrder("S0002", "G001", 1, "G004", 100_000)));
            assertThat(thrown).as("상세 INSERT 에서 오류가 나야 함").isNotNull();
            assertThat(countOrders())
                    .as("헤더만 저장되고 남았음 → createOrder 에 @Transactional 이 없어서 롤백되지 않았다")
                    .isEqualTo(before);
        } finally {
            jdbc.update("DELETE FROM tb_order_item WHERE order_no >= 2001");
            jdbc.update("DELETE FROM tb_order WHERE order_no >= 2001");
        }
    }

    @Test
    @DisplayName("[6-3] 등록 API: POST /api/orders → 201 + 발주번호")
    void createOrderApi() throws Exception {
        Todo.require("1-1", "6-1", "6-2");
        String body = """
                { "storeCd": "S0009", "orderYmd": "20261214", "remark": "API 발주",
                  "items": [ { "goodsCd": "G005", "orderQty": 12 }, { "goodsCd": "G006", "orderQty": 6 } ] }
                """;
        String response = call(post("/api/orders").header("X-User-Id", "park")
                .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").value("0000"))
                .andReturn().getResponse().getContentAsString();

        Long orderNo = objectMapper.readTree(response).get("data").asLong();
        Map<String, Object> row = jdbc.queryForMap("SELECT * FROM tb_order WHERE order_no = ?", orderNo);
        assertThat(row.get("TOTAL_AMT").toString()).as("12 x 2,000 + 6 x 1,800").isEqualTo("34800");
        assertThat(row.get("REG_ID")).isEqualTo("park");
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM tb_order_item WHERE order_no = ?", Integer.class, orderNo))
                .isEqualTo(2);
    }
}
