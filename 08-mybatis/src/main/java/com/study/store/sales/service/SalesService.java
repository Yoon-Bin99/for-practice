package com.study.store.sales.service;

import com.study.store.common.BizException;
import com.study.store.common.ErrorCode;
import com.study.store.sales.mapper.SalesMapper;
import com.study.store.sales.vo.DailySalesVO;
import com.study.store.sales.vo.GoodsSalesVO;
import com.study.store.sales.vo.SalesSearchVO;
import com.study.store.sales.vo.StoreRankVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** [완성] 매출 조회. 실습 빈칸은 SalesMapper.xml(7장)에 있다 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SalesService {

    private final SalesMapper salesMapper;

    public List<DailySalesVO> getDailySales(SalesSearchVO search) {
        checkPeriod(search);
        return salesMapper.selectDailySales(search);
    }

    public List<StoreRankVO> getStoreRanking(SalesSearchVO search) {
        checkPeriod(search);
        return salesMapper.selectStoreRanking(search);
    }

    public List<GoodsSalesVO> getGoodsSales(SalesSearchVO search) {
        checkPeriod(search);
        return salesMapper.selectGoodsSales(search);
    }

    /** 기간 없이 통계를 돌리면 전체 테이블을 집계한다. 실무에서는 최대 조회 기간도 제한한다 */
    private void checkPeriod(SalesSearchVO search) {
        if (search.getFromYmd() == null || search.getToYmd() == null
                || search.getFromYmd().compareTo(search.getToYmd()) > 0) {
            throw new BizException(ErrorCode.INVALID_PARAM, "조회 기간을 확인하세요");
        }
    }
}
