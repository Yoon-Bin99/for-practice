package com.study.store.support;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.catchThrowable;

/**
 * 채점 테스트의 공통 부모.
 * - @Transactional: 테스트가 끝나면 롤백. 앞 테스트에서 넣은 데이터가 다음 테스트에 영향을 주지 않는다.
 * - 빈칸 때문에 실패하면 건너뜀(⏳), 답이 틀리면 실패(❌), 맞으면 통과(✅)
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@ExtendWith(TodoExtension.class)
public abstract class PracticeTest {

    @Autowired
    protected MockMvc mvc;

    @Autowired
    protected JdbcTemplate jdbc;

    @Autowired
    protected ObjectMapper objectMapper;

    /** MockMvc 요청. 서버가 빈칸(TODO) 오류로 응답하면 건너뜀으로 처리한다 */
    protected ResultActions call(MockHttpServletRequestBuilder request) throws Exception {
        ResultActions result = mvc.perform(request);
        String body = result.andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        String todo = TodoExtension.findTodo(body);
        if (todo != null) {
            Assumptions.abort("⏳ TODO " + todo + " 를 아직 작성하지 않았습니다");
        }
        return result;
    }

    /**
     * 예외가 나야 하는 호출을 실행하고 그 예외를 돌려준다.
     * 빈칸(TODO) 때문에 난 예외면 건너뜀(⏳)으로 처리한다.
     */
    protected static Throwable thrownBy(ThrowingCallable callable) {
        Throwable thrown = catchThrowable(callable);
        for (Throwable t = thrown; t != null; t = t.getCause()) {
            String todo = TodoExtension.findTodo(t.getMessage());
            if (todo != null) {
                Assumptions.abort("⏳ TODO " + todo + " 를 아직 작성하지 않았습니다");
            }
        }
        return thrown;
    }

    protected String json(Object body) throws Exception {
        return objectMapper.writeValueAsString(body);
    }
}
