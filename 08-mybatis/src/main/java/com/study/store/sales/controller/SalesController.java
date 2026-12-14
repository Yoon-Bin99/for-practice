package com.study.store.sales.controller;

import com.study.store.common.ApiResponse;
import com.study.store.common.BaseRestController;
import com.study.store.sales.service.SalesService;
import com.study.store.sales.vo.DailySalesVO;
import com.study.store.sales.vo.GoodsSalesVO;
import com.study.store.sales.vo.SalesSearchVO;
import com.study.store.sales.vo.StoreRankVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * [완성] 매출 통계 API.
 * GET /api/sales/daily?fromYmd=20261201&toYmd=20261207&storeCd=S0001
 * GET /api/sales/ranking?fromYmd=20261201&toYmd=20261207
 * GET /api/sales/goods?fromYmd=20261201&toYmd=20261207&sortKey=qty
 * 조회 전용 통계라 응답 DTO 없이 VO 를 그대로 내보냈다. (점포 API 의 DTO 분리와 비교해 보기)
 */
@RestController
@RequestMapping("/api/sales")
@RequiredArgsConstructor
public class SalesController extends BaseRestController {

    private final SalesService salesService;

    @GetMapping("/daily")
    public ApiResponse<List<DailySalesVO>> daily(@ModelAttribute SalesSearchVO search) {
        return ApiResponse.success(salesService.getDailySales(search));
    }

    @GetMapping("/ranking")
    public ApiResponse<List<StoreRankVO>> ranking(@ModelAttribute SalesSearchVO search) {
        return ApiResponse.success(salesService.getStoreRanking(search));
    }

    @GetMapping("/goods")
    public ApiResponse<List<GoodsSalesVO>> goods(@ModelAttribute SalesSearchVO search) {
        return ApiResponse.success(salesService.getGoodsSales(search));
    }
}
