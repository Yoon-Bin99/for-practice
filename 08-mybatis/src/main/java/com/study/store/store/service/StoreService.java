package com.study.store.store.service;

import com.study.store.common.BizException;
import com.study.store.common.ErrorCode;
import com.study.store.common.PageResponse;
import com.study.store.store.dto.StoreResponseDto;
import com.study.store.store.mapper.StoreMapper;
import com.study.store.store.vo.StoreSearchVO;
import com.study.store.store.vo.StoreVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 점포 업무 로직. 화면 형식(DTO 요청)을 모르고 VO 만 다룬다.
 * 클래스 레벨 readOnly = true, 쓰기 메서드만 @Transactional 로 덮어쓰는 것이 흔한 실무 패턴.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StoreService {

    private final StoreMapper storeMapper;

    /** [완성] 단건 조회. 없으면 404 */
    public StoreResponseDto getStore(String storeCd) {
        StoreVO store = storeMapper.selectStoreDetail(storeCd);
        if (store == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "점포코드 " + storeCd);
        }
        return StoreResponseDto.from(store);
    }

    /**
     * TODO 4-2. 목록 + 전체 건수 → 페이징 응답
     *  - storeMapper.selectStoreList(search) 로 목록을, selectStoreCount(search) 로 전체 건수를 조회한다.
     *  - 목록의 StoreVO 를 StoreResponseDto.from 으로 바꾼다. (stream().map(...).toList())
     *  - new PageResponse<>(목록, 전체건수, search.getPage(), search.getSize()) 를 돌려준다.
     *  포인트: 화면 그리드는 "이번 페이지 목록" 과 "전체 건수" 가 둘 다 있어야 페이지 번호를 그릴 수 있다.
     *          VO 를 그대로 내보내지 않고 응답 DTO 로 바꾸는 위치가 서비스인지 컨트롤러인지는 팀마다 다르다.
     *          이 프로젝트는 "요청 DTO→VO 는 컨트롤러, VO→응답 DTO 는 서비스" 로 정했다.
     */
    public PageResponse<StoreResponseDto> getStores(StoreSearchVO search) {
        throw new UnsupportedOperationException("TODO 4-2 StoreService.getStores");
    }

    /**
     * TODO 4-3. 점포 등록
     *  - storeMapper.countStoreByCd 가 0 보다 크면 new BizException(ErrorCode.DUPLICATE_STORE, store.getStoreCd()) 를 던진다.
     *  - 아니면 storeMapper.insertStore(store) 후 점포코드를 돌려준다.
     *  포인트: PK 중복을 DB 오류(DuplicateKeyException)로 터뜨리지 않고 업무 오류로 먼저 막으면
     *          화면에 "이미 등록된 점포코드입니다" 같은 의미 있는 메시지(code E409)를 줄 수 있다.
     *          쓰기 메서드라 @Transactional 을 붙여 클래스의 readOnly 를 덮어썼다.
     */
    @Transactional
    public String registerStore(StoreVO store) {
        throw new UnsupportedOperationException("TODO 4-3 StoreService.registerStore");
    }

    /** [완성] 수정. 바뀐 행이 없으면 없는(또는 폐점한) 점포 */
    @Transactional
    public void updateStore(StoreVO store) {
        int updated = storeMapper.updateStore(store);
        if (updated == 0) {
            throw new BizException(ErrorCode.NOT_FOUND, "점포코드 " + store.getStoreCd());
        }
    }

    /** [완성] 여러 건 삭제. 빈 목록을 그대로 넘기면 IN () 문법 오류가 나므로 먼저 막는다 */
    @Transactional
    public int deleteStores(List<String> storeCdList, String updId) {
        if (storeCdList == null || storeCdList.isEmpty()) {
            throw new BizException(ErrorCode.INVALID_PARAM, "삭제할 점포가 없습니다");
        }
        return storeMapper.deleteStores(storeCdList, updId);
    }
}
