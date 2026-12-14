package com.study.store.store.dto;

import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/**
 * 점포 수정 요청 (PUT /api/stores/{storeCd}). 바꿀 항목만 보낸다.
 * 보내지 않은 항목(null)은 DB 값을 그대로 둬야 한다. → 3-2 의 <set> + <if> 로 처리
 */
@Getter
@Setter
public class StoreUpdateDto {

    @Size(max = 100)
    private String storeNm;
    private String regionCd;
    private String ownerNm;
    private String telNo;
}
