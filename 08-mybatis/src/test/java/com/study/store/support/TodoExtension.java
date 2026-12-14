package com.study.store.support;

import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.TestExecutionExceptionHandler;
import org.opentest4j.TestAbortedException;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 아직 빈칸(TODO)인 곳 때문에 실패한 테스트를 "실패(❌)" 대신 "건너뜀(⏳)" 으로 바꿔 준다.
 * - Java 빈칸: throw new UnsupportedOperationException("TODO 4-1 ...")
 * - XML 빈칸: SELECT TODO_1_1 FROM DUAL 같은 자리표시 SQL 이 내는 오류
 */
public class TodoExtension implements TestExecutionExceptionHandler {

    static final Pattern TODO = Pattern.compile("TODO[ _](\\d)[-_](\\d)");

    @Override
    public void handleTestExecutionException(ExtensionContext context, Throwable throwable) throws Throwable {
        for (Throwable t = throwable; t != null; t = t.getCause()) {
            if (t instanceof AssertionError) {
                break;          // 채점 실패(❌)는 그대로 보여 준다
            }
            String todo = findTodo(t.getMessage());
            if (todo != null) {
                throw new TestAbortedException("⏳ TODO " + todo + " 를 아직 작성하지 않았습니다");
            }
        }
        throw throwable;
    }

    static String findTodo(String message) {
        if (message == null) {
            return null;
        }
        Matcher m = TODO.matcher(message);
        return m.find() ? m.group(1) + "-" + m.group(2) : null;
    }
}
