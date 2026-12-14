package com.study.store.store.vo;

import com.study.store.common.BaseVO;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * 점포 VO. Mapper 의 입력(parameterType)과 결과(resultType)로 쓰는 DB 쪽 데이터 그릇.
 * 필드 이름은 컬럼 이름을 camelCase 로 바꾼 것과 같아야 자동 매핑된다. (STORE_TYPE_CD → storeTypeCd)
 */
@Getter
@Setter
@NoArgsConstructor
@ToString
public class StoreVO extends BaseVO {

    private String storeCd;
    private String storeNm;
    private String storeTypeCd;
    private String storeTypeNm;     // 공통코드 조인 결과 (테이블에는 없는 컬럼)
    private String regionCd;
    private String regionNm;        // 공통코드 조인 결과
    private String ownerNm;
    private String telNo;
    private String openYmd;
    private String useYn;
}
