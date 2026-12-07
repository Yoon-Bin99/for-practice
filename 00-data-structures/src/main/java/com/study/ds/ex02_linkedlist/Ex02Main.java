package com.study.ds.ex02_linkedlist;

import com.study.ds.common.Check;

import java.util.NoSuchElementException;

public class Ex02Main {

    public static void main(String[] args) {
        Check.run("2-1, 2-2 addFirst / addLast", () -> {
            MyLinkedList<String> list = new MyLinkedList<>();
            list.addLast("b");
            list.addLast("c");
            list.addFirst("a");
            Check.equal("앞 → 뒤", "[a, b, c]", list.toString());
            Check.equal("뒤 → 앞 (prev 연결 확인)", "[c, b, a]", list.toReverseString());
            Check.equal("getFirst / getLast", "a / c", list.getFirst() + " / " + list.getLast());
            Check.equal("size", 3, list.size());
        });

        Check.run("2-3 node(index) 탐색", () -> {
            MyLinkedList<Integer> list = new MyLinkedList<>();
            for (int i = 0; i < 10; i++) {
                list.add(i * 10);
            }
            Check.equal("get(0)", 0, list.get(0));
            Check.equal("get(3) - 앞에서 찾기", 30, list.get(3));
            Check.equal("get(8) - 뒤에서 찾기", 80, list.get(8));
            Check.equal("get(9)", 90, list.get(9));
        });

        Check.run("2-4 add(index, value)", () -> {
            MyLinkedList<String> list = new MyLinkedList<>();
            list.add("a");
            list.add("c");
            list.add(1, "b");
            list.add(0, "start");
            list.add(4, "end");
            Check.equal("앞 → 뒤", "[start, a, b, c, end]", list.toString());
            Check.equal("뒤 → 앞", "[end, c, b, a, start]", list.toReverseString());
        });

        Check.run("2-5 unlink (remove / removeFirst / removeLast)", () -> {
            MyLinkedList<String> list = new MyLinkedList<>();
            for (String s : new String[]{"a", "b", "c", "d", "e"}) {
                list.add(s);
            }
            Check.equal("remove(2) 중간 삭제", "c", list.remove(2));
            Check.equal("removeFirst", "a", list.removeFirst());
            Check.equal("removeLast", "e", list.removeLast());
            Check.equal("남은 원소 앞 → 뒤", "[b, d]", list.toString());
            Check.equal("남은 원소 뒤 → 앞", "[d, b]", list.toReverseString());

            list.removeLast();
            list.removeLast();
            Check.isTrue("모두 지우면 비어 있음", list.isEmpty());
            list.add("new");   // head, tail 이 제대로 비워졌다면 다시 넣어도 정상 동작
            Check.equal("비운 뒤 다시 추가", "[new]", list.toString());
            Check.equal("getFirst == getLast", "new / new", list.getFirst() + " / " + list.getLast());
            list.removeFirst();
            Check.throwsException("빈 리스트에서 removeFirst", NoSuchElementException.class, list::removeFirst);
        });
    }
}
