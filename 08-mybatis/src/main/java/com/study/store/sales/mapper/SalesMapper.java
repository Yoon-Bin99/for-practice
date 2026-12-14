package com.study.store.sales.mapper;

import com.study.store.sales.vo.DailySalesVO;
import com.study.store.sales.vo.GoodsSalesVO;
import com.study.store.sales.vo.SalesSearchVO;
import com.study.store.sales.vo.StoreRankVO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface SalesMapper {

    /** [7-1] 일자별 매출 합계 */
    List<DailySalesVO> selectDailySales(SalesSearchVO search);

    /** [7-2] 점포별 매출 순위 (매출 없는 영업 중 점포 포함) */
    List<StoreRankVO> selectStoreRanking(SalesSearchVO search);

    /** [7-3] 상품별 매출 + 화면이 고른 정렬 */
    List<GoodsSalesVO> selectGoodsSales(SalesSearchVO search);
}
