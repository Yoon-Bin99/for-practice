package com.study.store.store.dto;

import com.study.store.store.vo.StoreVO;

/**
 * 서버 → 화면 응답. VO 를 그대로 내보내지 않고 화면에 필요한 필드만 골라 담는다.
 * (등록자·수정자 같은 내부 컬럼은 숨김. 테이블이 바뀌어도 화면 응답 모양은 유지)
 */
public record StoreResponseDto(
        String storeCd,
        String storeNm,
        String storeTypeCd,
        String storeTypeNm,
        String regionCd,
        String regionNm,
        String ownerNm,
        String telNo,
        String openYmd
) {

    public static StoreResponseDto from(StoreVO vo) {
        return new StoreResponseDto(
                vo.getStoreCd(),
                vo.getStoreNm(),
                vo.getStoreTypeCd(),
                vo.getStoreTypeNm(),
                vo.getRegionCd(),
                vo.getRegionNm(),
                vo.getOwnerNm(),
                vo.getTelNo(),
                vo.getOpenYmd()
        );
    }
}
