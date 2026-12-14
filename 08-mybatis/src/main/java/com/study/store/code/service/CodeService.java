package com.study.store.code.service;

import com.study.store.code.mapper.CodeMapper;
import com.study.store.code.vo.CodeVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** [예제] 업무 공통 서비스. 실무 프로젝트의 bizcommon 같은 위치 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CodeService {

    private final CodeMapper codeMapper;

    public List<CodeVO> getCodes(String groupCd) {
        return codeMapper.selectCodeList(groupCd);
    }
}
