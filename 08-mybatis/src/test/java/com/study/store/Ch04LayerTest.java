package com.study.store;

import com.study.store.common.BizException;
import com.study.store.common.ErrorCode;
import com.study.store.store.service.StoreService;
import com.study.store.store.vo.StoreVO;
import com.study.store.support.PracticeTest;
import com.study.store.support.Todo;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("4장. 계층 구조: Controller(DTO ↔ VO) · Service")
class Ch04LayerTest extends PracticeTest {

    @Autowired
    StoreService storeService;

    @Test
    @DisplayName("[4-1] 목록 API: 앞뒤 공백을 지운 점포명으로 검색, 페이지 크기 적용")
    void listApiTrimsKeyword() throws Exception {
        Todo.require("2-1", "2-2", "2-3");
        call(get("/api/stores").param("storeNm", "  유성 ").param("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("0000"))
                .andExpect(jsonPath("$.data.totalCount").value(2))
                .andExpect(jsonPath("$.data.totalPages").value(2))
                .andExpect(jsonPath("$.data.page").value(1))
                .andExpect(jsonPath("$.data.content.length()").value(1))
                .andExpect(jsonPath("$.data.content[0].storeCd").value("S0001"));
    }

    @Test
    @DisplayName("[4-1] 목록 API: 공백만 입력하면 조건 없음, 기본 페이지 크기 10")
    void listApiBlankKeyword() throws Exception {
        Todo.require("2-1", "2-2", "2-3");
        call(get("/api/stores").param("storeNm", "   "))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalCount").value(13))
                .andExpect(jsonPath("$.data.size").value(10))
                .andExpect(jsonPath("$.data.content.length()").value(10));

        call(get("/api/stores").param("size", "101"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("E400"));
    }

    @Test
    @DisplayName("[4-2] 페이징 응답: 응답 DTO 로 바꿔서 내부 컬럼(등록자 등)은 내보내지 않는다")
    void pageResponseUsesDto() throws Exception {
        Todo.require("2-1", "2-2", "2-3");
        call(get("/api/stores").param("regionCd", "BUSAN").param("page", "2").param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalCount").value(4))
                .andExpect(jsonPath("$.data.totalPages").value(2))
                .andExpect(jsonPath("$.data.page").value(2))
                .andExpect(jsonPath("$.data.content[0].storeCd").value("S0011"))
                .andExpect(jsonPath("$.data.content[0].regionNm").value("부산"))
                .andExpect(jsonPath("$.data.content[0].regId").doesNotExist())
                .andExpect(jsonPath("$.data.content[0].useYn").doesNotExist());
    }

    @Test
    @DisplayName("[4-3] 등록 서비스: 중복 점포코드는 업무 오류(E409), 폐점한 코드도 재사용 불가")
    void registerDuplicate() {
        Todo.require("3-1");
        StoreVO dup = new StoreVO();
        dup.setStoreCd("S0001");
        assertThat(thrownBy(() -> storeService.registerStore(dup)))
                .as("영업 중인 점포코드 중복")
                .isInstanceOfSatisfying(BizException.class,
                        e -> assertThat(e.getErrorCode()).isEqualTo(ErrorCode.DUPLICATE_STORE));

        StoreVO closed = new StoreVO();
        closed.setStoreCd("S0007");
        assertThat(thrownBy(() -> storeService.registerStore(closed)))
                .as("폐점한 점포코드도 중복")
                .isInstanceOfSatisfying(BizException.class,
                        e -> assertThat(e.getErrorCode()).isEqualTo(ErrorCode.DUPLICATE_STORE));
    }

    @Test
    @DisplayName("[4-3] 등록 서비스: 새 점포코드는 저장하고 그 코드를 돌려준다")
    void registerNew() {
        Todo.require("3-1");
        StoreVO vo = new StoreVO();
        vo.setStoreCd("S0101");
        vo.setStoreNm("대전시청점");
        vo.setStoreTypeCd("FRANCHISE");
        vo.setRegionCd("DAEJEON");
        vo.setOwnerNm("신규주");
        vo.setOpenYmd("20261214");
        vo.setRegId("tester");

        assertThat(storeService.registerStore(vo)).isEqualTo("S0101");
        assertThat(jdbc.queryForObject("SELECT store_nm FROM tb_store WHERE store_cd = 'S0101'", String.class))
                .isEqualTo("대전시청점");
    }

    @Test
    @DisplayName("[4-4] 등록 API: 201, 등록자는 헤더 사용자, 빈 문자열 경영주는 NULL 로")
    void registerApi() throws Exception {
        Todo.require("3-1");
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("storeCd", "S0102");
        body.put("storeNm", "대전역 2호점");
        body.put("storeTypeCd", "DIRECT");
        body.put("regionCd", "DAEJEON");
        body.put("ownerNm", "");
        body.put("telNo", "042-111-0102");
        body.put("openYmd", "20261214");

        call(post("/api/stores").header("X-User-Id", "kim")
                .contentType(MediaType.APPLICATION_JSON).content(json(body)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").value("0000"))
                .andExpect(jsonPath("$.data").value("S0102"));

        Map<String, Object> row = jdbc.queryForMap("SELECT * FROM tb_store WHERE store_cd = 'S0102'");
        assertThat(row.get("REG_ID")).as("등록자는 X-User-Id 헤더 값").isEqualTo("kim");
        assertThat(row.get("OWNER_NM")).as("빈 문자열 경영주는 NULL 로 저장").isNull();
        assertThat(row.get("TEL_NO")).isEqualTo("042-111-0102");
    }

    @Test
    @DisplayName("[4-4] 등록 API: 중복이면 409 + 코드 E409, 형식 오류면 400")
    void registerApiErrors() throws Exception {
        Todo.require("3-1");
        Map<String, Object> dup = new LinkedHashMap<>();
        dup.put("storeCd", "S0001");
        dup.put("storeNm", "중복");
        dup.put("storeTypeCd", "DIRECT");
        dup.put("regionCd", "DAEJEON");
        dup.put("openYmd", "20261214");
        call(post("/api/stores").contentType(MediaType.APPLICATION_JSON).content(json(dup)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("E409"));

        dup.put("storeCd", "X1");
        call(post("/api/stores").contentType(MediaType.APPLICATION_JSON).content(json(dup)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("E400"));
    }
}
