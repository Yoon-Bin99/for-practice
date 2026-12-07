package com.study.ds.ex01_arraylist;

import com.study.ds.common.Check;

public class Ex01Main {

    public static void main(String[] args) {
        Check.run("1-1, 1-2 add / get", () -> {
            MyArrayList<String> list = new MyArrayList<>();
            list.add("a");
            list.add("b");
            list.add("c");
            Check.equal("size", 3, list.size());
            Check.equal("get(1)", "b", list.get(1));
            Check.throwsException("범위 밖 get(3)", IndexOutOfBoundsException.class, () -> list.get(3));
        });

        Check.run("1-6 grow (용량 4 → 자동 확장)", () -> {
            MyArrayList<Integer> list = new MyArrayList<>();
            for (int i = 0; i < 20; i++) {
                list.add(i);
            }
            Check.equal("20개 넣은 뒤 size", 20, list.size());
            Check.equal("get(19)", 19, list.get(19));
            Check.isTrue("용량이 늘어났다 (4 → " + list.capacity() + ")", list.capacity() >= 20);
        });

        Check.run("1-3 중간에 끼워 넣기 add(index, value)", () -> {
            MyArrayList<String> list = new MyArrayList<>();
            list.add("a");
            list.add("c");
            list.add(1, "b");
            list.add(0, "start");
            list.add(list.size(), "end");
            Check.equal("결과", "[start, a, b, c, end]", list.toString());
            Check.throwsException("범위 밖 add(10, x)", IndexOutOfBoundsException.class, () -> list.add(10, "x"));
        });

        Check.run("1-4 remove(index)", () -> {
            MyArrayList<String> list = new MyArrayList<>();
            list.add("a");
            list.add("b");
            list.add("c");
            list.add("d");
            Check.equal("remove(1) 반환값", "b", list.remove(1));
            Check.equal("뒤 원소가 앞으로 당겨짐", "[a, c, d]", list.toString());
            Check.equal("size", 3, list.size());
            Check.equal("마지막 원소 remove(2)", "d", list.remove(2));
            Check.equal("결과", "[a, c]", list.toString());
        });

        Check.run("1-5 indexOf (== 대신 equals)", () -> {
            MyArrayList<Integer> list = new MyArrayList<>();
            list.add(1);
            list.add(1000);
            list.add(null);
            // list 안의 1000 과 "값은 같지만 다른 객체"를 만든다 (128 이상은 Integer 캐시 밖이라 매번 새 객체)
            Integer target = Integer.valueOf(999) + 1;
            Check.equal("indexOf(1000) - 캐시 밖 Integer", 1, list.indexOf(target));
            Check.equal("indexOf(null)", 2, list.indexOf(null));
            Check.equal("없는 값", -1, list.indexOf(42));
            Check.isTrue("contains(1000)", list.contains(1000));
        });

        Check.run("1-7 iterator (for-each)", () -> {
            MyArrayList<Integer> list = new MyArrayList<>();
            for (int i = 1; i <= 10; i++) {
                list.add(i);
            }
            int sum = 0;
            for (int value : list) {   // Iterable 을 구현해야 for-each 가 된다
                sum += value;
            }
            Check.equal("1~10 합", 55, sum);
        });
    }
}
