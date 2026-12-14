package com.study.store.goods.mapper;

import com.study.store.goods.vo.GoodsVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/** [예제] 완성된 Mapper. 발주(6장)에서 상품 가격·단종 여부를 확인할 때 쓴다 */
@Mapper
public interface GoodsMapper {

    List<GoodsVO> selectGoodsList(@Param("categoryCd") String categoryCd);

    /** 상품코드 목록으로 한 번에 조회 (단종 상품 포함. 판단은 서비스가 한다) */
    List<GoodsVO> selectGoodsByCodes(@Param("goodsCdList") List<String> goodsCdList);
}
