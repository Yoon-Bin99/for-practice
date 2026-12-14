package com.study.store.store.mapper;

import com.study.store.store.vo.StoreSearchVO;
import com.study.store.store.vo.StoreVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 점포 Mapper. SQL 은 resources/mapper/store/StoreMapper.xml 에 있다.
 * (메서드 이름 = XML 의 id)
 */
@Mapper
public interface StoreMapper {

    /** [1-1] 영업 중인 점포 한 건 */
    StoreVO selectStore(String storeCd);

    /** [1-2] 영업 중인 점포 한 건 + 공통코드 이름(점포유형명, 지역명) */
    StoreVO selectStoreDetail(String storeCd);

    /** [2-2] 검색 + 페이징 */
    List<StoreVO> selectStoreList(StoreSearchVO search);

    /** [2-3] 검색 조건에 맞는 전체 건수 */
    long selectStoreCount(StoreSearchVO search);

    /** [완성] 폐점 포함, 같은 점포코드가 있는지 (중복 검사용) */
    int countStoreByCd(String storeCd);

    /** [3-1] 등록 */
    int insertStore(StoreVO store);

    /** [3-2] 수정 (null 이 아닌 항목만) */
    int updateStore(StoreVO store);

    /**
     * [3-3] 여러 건 소프트 삭제.
     * 파라미터가 2개 이상이면 @Param 으로 이름을 붙여야 XML 에서 #{updId} 처럼 부를 수 있다.
     */
    int deleteStores(@Param("storeCdList") List<String> storeCdList, @Param("updId") String updId);
}
