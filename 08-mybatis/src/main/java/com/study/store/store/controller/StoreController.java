package com.study.store.store.controller;

import com.study.store.common.ApiResponse;
import com.study.store.common.BaseRestController;
import com.study.store.common.PageResponse;
import com.study.store.store.dto.StoreDeleteDto;
import com.study.store.store.dto.StoreResponseDto;
import com.study.store.store.dto.StoreSaveDto;
import com.study.store.store.dto.StoreSearchDto;
import com.study.store.store.dto.StoreUpdateDto;
import com.study.store.store.service.StoreService;
import com.study.store.store.vo.StoreSearchVO;
import com.study.store.store.vo.StoreVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * 점포 API. 컨트롤러는 "화면 형식(DTO) ↔ 업무 형식(VO)" 을 바꾸고 서비스를 부르는 일만 한다.
 * (업무 규칙은 서비스에. 가맹 시스템의 Command 와 같은 역할)
 */
@RestController
@RequestMapping("/api/stores")
@RequiredArgsConstructor
public class StoreController extends BaseRestController {

    private final StoreService storeService;

    /**
     * TODO 4-1. 점포 목록 조회 (GET /api/stores?storeNm=유성&page=1&size=10)
     *  - StoreSearchDto(화면 요청) → StoreSearchVO(Mapper 파라미터) 로 바꿔서 storeService.getStores 를 부른다.
     *  - storeNm 은 앞뒤 공백을 지운다. 공백만 있으면 null 로. (StringUtils.hasText, String.strip)
     *    → "  유성 " 으로 검색해도 유성 점포가 나와야 하고, "   " 은 조건 없음과 같아야 한다.
     *  - page, size 가 null 이면 VO 의 기본값(1, 10)을 그대로 둔다.
     *  - ApiResponse.success(결과) 로 감싸서 돌려준다.
     *  포인트: @ModelAttribute 는 쿼리 파라미터를 setter 로 DTO 에 채운다. @Valid 로 page·size 범위를 검증한다.
     *          화면 입력을 정리(trim, 기본값)하는 일은 Mapper 까지 끌고 가지 말고 입구에서 끝낸다.
     */
    @GetMapping
    public ApiResponse<PageResponse<StoreResponseDto>> getStores(@Valid @ModelAttribute StoreSearchDto dto) {
        throw new UnsupportedOperationException("TODO 4-1 StoreController.getStores");
    }

    /** [완성] 점포 한 건 (GET /api/stores/S0001) */
    @GetMapping("/{storeCd}")
    public ApiResponse<StoreResponseDto> getStore(@PathVariable String storeCd) {
        return ApiResponse.success(storeService.getStore(storeCd));
    }

    /**
     * TODO 4-4. 점포 등록 (POST /api/stores)
     *  - StoreSaveDto 의 값을 StoreVO 에 옮기고, 등록자(regId)는 헤더로 받은 userId 를 넣는다.
     *  - 직영점처럼 ownerNm 이 빈 문자열("")로 오면 null 로 바꿔서 넣는다. (telNo 도 같게)
     *  - storeService.registerStore(vo) 가 돌려준 점포코드를 ApiResponse.success 로 감싼다. 상태 코드는 201.
     *  포인트: 등록자는 화면이 보낸 값이 아니라 서버가 아는 사용자(지금은 헤더, 실무는 로그인 세션·토큰)로 채운다.
     *          화면이 regId 를 보내게 하면 다른 사람 이름으로 등록할 수 있다.
     *  참고: 아래 updateStore 가 같은 방식의 완성 예제다.
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<String> registerStore(@Valid @RequestBody StoreSaveDto dto,
                                             @RequestHeader(value = USER_HEADER, defaultValue = DEFAULT_USER) String userId) {
        throw new UnsupportedOperationException("TODO 4-4 StoreController.registerStore");
    }

    /** [완성 예제] 점포 수정 (PUT /api/stores/S0001). DTO → VO 변환 + 수정자는 헤더에서 */
    @PutMapping("/{storeCd}")
    public ApiResponse<StoreResponseDto> updateStore(@PathVariable String storeCd,
                                                     @Valid @RequestBody StoreUpdateDto dto,
                                                     @RequestHeader(value = USER_HEADER, defaultValue = DEFAULT_USER) String userId) {
        StoreVO vo = new StoreVO();
        vo.setStoreCd(storeCd);
        vo.setStoreNm(dto.getStoreNm());
        vo.setRegionCd(dto.getRegionCd());
        vo.setOwnerNm(dto.getOwnerNm());
        vo.setTelNo(dto.getTelNo());
        vo.setUpdId(userId);
        storeService.updateStore(vo);
        return ApiResponse.success(storeService.getStore(storeCd));
    }

    /** [완성] 여러 점포 삭제 (DELETE /api/stores, 본문 { "storeCdList": [...] }) → 삭제한 건수 */
    @DeleteMapping
    public ApiResponse<Integer> deleteStores(@Valid @RequestBody StoreDeleteDto dto,
                                             @RequestHeader(value = USER_HEADER, defaultValue = DEFAULT_USER) String userId) {
        return ApiResponse.success(storeService.deleteStores(dto.getStoreCdList(), userId));
    }
}
