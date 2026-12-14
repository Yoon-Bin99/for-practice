package com.study.store.code.controller;

import com.study.store.code.service.CodeService;
import com.study.store.code.vo.CodeVO;
import com.study.store.common.ApiResponse;
import com.study.store.common.BaseRestController;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** [예제] GET /api/codes/REGION → 지역 콤보박스 데이터 */
@RestController
@RequestMapping("/api/codes")
@RequiredArgsConstructor
public class CodeController extends BaseRestController {

    private final CodeService codeService;

    @GetMapping("/{groupCd}")
    public ApiResponse<List<CodeVO>> getCodes(@PathVariable String groupCd) {
        return ApiResponse.success(codeService.getCodes(groupCd));
    }
}
