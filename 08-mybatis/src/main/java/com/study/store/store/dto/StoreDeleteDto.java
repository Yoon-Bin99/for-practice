package com.study.store.store.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/** 점포 여러 건 삭제 요청 (그리드에서 체크한 행들). { "storeCdList": ["S0001", "S0002"] } */
@Getter
@Setter
public class StoreDeleteDto {

    @NotEmpty(message = "삭제할 점포를 선택하세요.")
    private List<String> storeCdList;
}
