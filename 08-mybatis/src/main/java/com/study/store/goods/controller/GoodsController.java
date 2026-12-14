package com.study.store.goods.controller;

import com.study.store.common.ApiResponse;
import com.study.store.common.BaseRestController;
import com.study.store.goods.mapper.GoodsMapper;
import com.study.store.goods.vo.GoodsVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * [예제] 판매 중인 상품 목록 (GET /api/goods?categoryCd=DRINK).
 * 업무 로직이 없는 단순 조회라 서비스 없이 Mapper 를 바로 불렀다.
 * 팀 규칙에 따라 "무조건 서비스를 거친다" 로 정하는 곳도 많다.
 */
@RestController
@RequestMapping("/api/goods")
@RequiredArgsConstructor
public class GoodsController extends BaseRestController {

    private final GoodsMapper goodsMapper;

    @GetMapping
    public ApiResponse<List<GoodsVO>> getGoods(@RequestParam(required = false) String categoryCd) {
        return ApiResponse.success(goodsMapper.selectGoodsList(categoryCd));
    }
}
