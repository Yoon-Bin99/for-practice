package com.study.store.store.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/** 점포 등록 요청 (POST /api/stores, JSON 본문) */
@Getter
@Setter
public class StoreSaveDto {

    @NotBlank
    @Pattern(regexp = "S\\d{4}", message = "점포코드는 S + 숫자 4자리입니다. (예: S0101)")
    private String storeCd;

    @NotBlank
    @Size(max = 100)
    private String storeNm;

    @NotBlank
    private String storeTypeCd;

    @NotBlank
    private String regionCd;

    private String ownerNm;     // 직영점은 비워도 된다

    private String telNo;

    @NotBlank
    @Pattern(regexp = "\\d{8}", message = "개점일은 YYYYMMDD 형식입니다.")
    private String openYmd;
}
