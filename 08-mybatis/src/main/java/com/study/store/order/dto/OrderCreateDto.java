package com.study.store.order.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 발주 등록 요청 (POST /api/orders)
 * <pre>
 * { "storeCd": "S0001", "orderYmd": "20261214", "remark": "주말 행사",
 *   "items": [ { "goodsCd": "G001", "orderQty": 10 }, { "goodsCd": "G004", "orderQty": 24 } ] }
 * </pre>
 * 단가는 받지 않는다. 서버가 상품 테이블의 가격으로 계산한다.
 */
@Getter
@Setter
public class OrderCreateDto {

    @NotBlank
    private String storeCd;

    @NotBlank
    @Pattern(regexp = "\\d{8}", message = "발주일은 YYYYMMDD 형식입니다.")
    private String orderYmd;

    @Size(max = 200)
    private String remark;

    @NotEmpty(message = "발주 상품이 없습니다.")
    @Valid                       // 목록 안의 Item 까지 검증하려면 필요
    private List<Item> items;

    @Getter
    @Setter
    public static class Item {

        @NotBlank
        private String goodsCd;

        @NotNull
        @Min(1)
        @Max(999)
        private Integer orderQty;
    }
}
