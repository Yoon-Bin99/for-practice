package com.study.ds.ex04_queue;

import com.study.ds.common.Check;

import java.util.NoSuchElementException;

public class Ex04Main {

    public static void main(String[] args) {
        Check.run("4-1, 4-2 offer / poll (먼저 넣은 것부터)", () -> {
            MyArrayQueue<String> queue = new MyArrayQueue<>();
            queue.offer("a");
            queue.offer("b");
            queue.offer("c");
            Check.equal("peek", "a", queue.peek());
            Check.equal("poll 순서", "a, b, c", queue.poll() + ", " + queue.poll() + ", " + queue.poll());
            Check.isTrue("모두 꺼내면 비어 있음", queue.isEmpty());
            Check.throwsException("빈 큐 poll", NoSuchElementException.class, queue::poll);
        });

        Check.run("4-1, 4-2 원형으로 돌아가기 (용량 4)", () -> {
            MyArrayQueue<Integer> queue = new MyArrayQueue<>();
            queue.offer(1);
            queue.offer(2);
            queue.offer(3);
            queue.poll();             // 1 꺼냄
            queue.poll();             // 2 꺼냄 → 앞쪽 두 칸이 비었음
            queue.offer(4);
            queue.offer(5);           // 배열 끝을 넘어 0번 칸으로 돌아가야 함
            System.out.println("    내부 배열: " + queue.rawArray());
            Check.equal("용량은 그대로 4 (빈 칸 재사용)", 4, queue.capacity());
            Check.equal("꺼내는 순서", "3, 4, 5", queue.poll() + ", " + queue.poll() + ", " + queue.poll());
        });

        Check.run("4-3 grow (원형으로 돌아간 상태에서 확장)", () -> {
            MyArrayQueue<Integer> queue = new MyArrayQueue<>();
            queue.offer(1);
            queue.offer(2);
            queue.offer(3);
            queue.poll();
            queue.poll();
            queue.offer(4);
            queue.offer(5);
            queue.offer(6);           // 여기서 꽉 참: [5, 6, 3, 4] 처럼 돌아간 상태
            queue.offer(7);           // 확장 발생
            System.out.println("    확장 후 내부 배열: " + queue.rawArray());
            Check.isTrue("용량이 늘어났다 (4 → " + queue.capacity() + ")", queue.capacity() >= 8);
            StringBuilder order = new StringBuilder();
            while (!queue.isEmpty()) {
                order.append(queue.poll()).append(queue.isEmpty() ? "" : ", ");
            }
            Check.equal("확장 후에도 순서 유지", "3, 4, 5, 6, 7", order.toString());
        });
    }
}
