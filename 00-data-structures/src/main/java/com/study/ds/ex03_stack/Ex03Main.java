package com.study.ds.ex03_stack;

import com.study.ds.common.Check;

import java.util.NoSuchElementException;

public class Ex03Main {

    public static void main(String[] args) {
        Check.run("3-1 ~ 3-3 push / pop / peek", () -> {
            MyStack<Integer> stack = new MyStack<>();
            stack.push(1);
            stack.push(2);
            stack.push(3);
            Check.equal("peek 은 꺼내지 않고 보기만", 3, stack.peek());
            Check.equal("peek 후 size 그대로", 3, stack.size());
            Check.equal("pop 순서 (나중에 넣은 것부터)", "3, 2, 1", stack.pop() + ", " + stack.pop() + ", " + stack.pop());
            Check.isTrue("모두 꺼내면 비어 있음", stack.isEmpty());
            Check.throwsException("빈 스택 pop", NoSuchElementException.class, stack::pop);
            Check.throwsException("빈 스택 peek", NoSuchElementException.class, stack::peek);
        });

        Check.run("3-4 괄호 검사 (스택 활용)", () -> {
            Check.isTrue("\"()[]{}\" → true", BracketChecker.isBalanced("()[]{}"));
            Check.isTrue("\"{[()()]}\" → true", BracketChecker.isBalanced("{[()()]}"));
            Check.isTrue("\"if (a[0] == b) { ok(); }\" → true", BracketChecker.isBalanced("if (a[0] == b) { ok(); }"));
            Check.isTrue("\"(]\" → false (짝이 다름)", !BracketChecker.isBalanced("(]"));
            Check.isTrue("\"([)]\" → false (순서가 꼬임)", !BracketChecker.isBalanced("([)]"));
            Check.isTrue("\"((\" → false (닫히지 않음)", !BracketChecker.isBalanced("(("));
            Check.isTrue("\"())\" → false (여는 괄호 없이 닫음)", !BracketChecker.isBalanced("())"));
        });
    }
}
