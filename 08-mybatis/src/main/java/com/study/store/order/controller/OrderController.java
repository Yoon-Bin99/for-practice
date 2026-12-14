package com.study.store.order.controller;

import com.study.store.common.ApiResponse;
import com.study.store.common.BaseRestController;
import com.study.store.order.dto.OrderCreateDto;
import com.study.store.order.dto.OrderResponseDto;
import com.study.store.order.service.OrderService;
import com.study.store.order.vo.OrderItemVO;
import com.study.store.order.vo.OrderVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** [완성] 발주 API. 실습 빈칸은 OrderMapper.xml(5·6장)과 OrderService(6-3)에 있다 */
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController extends BaseRestController {

    private final OrderService orderService;

    @GetMapping("/{orderNo}")
    public ApiResponse<OrderResponseDto> getOrder(@PathVariable Long orderNo) {
        return ApiResponse.success(OrderResponseDto.from(orderService.getOrder(orderNo)));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<Long> createOrder(@Valid @RequestBody OrderCreateDto dto,
                                         @RequestHeader(value = USER_HEADER, defaultValue = DEFAULT_USER) String userId) {
        OrderVO order = new OrderVO();
        order.setStoreCd(dto.getStoreCd());
        order.setOrderYmd(dto.getOrderYmd());
        order.setRemark(dto.getRemark());
        order.setRegId(userId);
        for (OrderCreateDto.Item reqItem : dto.getItems()) {
            OrderItemVO item = new OrderItemVO();
            item.setGoodsCd(reqItem.getGoodsCd());
            item.setOrderQty(reqItem.getOrderQty());
            order.getItems().add(item);
        }
        return ApiResponse.success(orderService.createOrder(order));
    }
}
