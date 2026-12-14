package com.study.store.support;

import org.junit.jupiter.api.Assumptions;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/** Mapper XML 에 자리표시(TODO_x_y)가 남아 있으면 그 문제는 건너뜀(⏳)으로 처리한다 */
public final class Todo {

    private static List<String> mapperXmls;

    private Todo() {
    }

    /** 예: Todo.require("2-1", "2-2") → 둘 중 하나라도 빈칸이면 건너뜀 */
    public static void require(String... numbers) {
        for (String no : numbers) {
            String marker = "TODO_" + no.replace('-', '_');
            for (String xml : mapperXmls()) {
                if (xml.contains(marker)) {
                    Assumptions.abort("⏳ TODO " + no + " 를 아직 작성하지 않았습니다");
                }
            }
        }
    }

    private static synchronized List<String> mapperXmls() {
        if (mapperXmls == null) {
            try {
                List<String> list = new ArrayList<>();
                for (Resource r : new PathMatchingResourcePatternResolver().getResources("classpath*:mapper/**/*.xml")) {
                    list.add(r.getContentAsString(StandardCharsets.UTF_8));
                }
                mapperXmls = list;
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }
        return mapperXmls;
    }
}
