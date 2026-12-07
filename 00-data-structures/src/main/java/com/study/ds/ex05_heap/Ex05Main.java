package com.study.ds.ex05_heap;

import com.study.ds.common.Check;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Random;

public class Ex05Main {

    record Task(String name, int priority) {
    }

    public static void main(String[] args) {
        Check.run("5-1, 5-3 offer + siftUp", () -> {
            MyPriorityQueue<Integer> pq = MyPriorityQueue.minHeap();
            for (int v : new int[]{50, 30, 40, 10, 20}) {
                pq.offer(v);
            }
            Check.equal("peek 은 가장 작은 값", 10, pq.peek());
            Check.isTrue("힙 규칙 (부모 ≤ 자식)", pq.isValidHeap());
        });

        Check.run("5-2, 5-4 poll + siftDown", () -> {
            MyPriorityQueue<Integer> pq = MyPriorityQueue.minHeap();
            for (int v : new int[]{50, 30, 40, 10, 20, 60, 5}) {
                pq.offer(v);
            }
            List<Integer> out = new ArrayList<>();
            while (!pq.isEmpty()) {
                out.add(pq.poll());
                if (!pq.isValidHeap()) {
                    Check.isTrue("poll 후 힙 규칙이 깨짐", false);
                    return;
                }
            }
            Check.equal("작은 순서대로 나온다", List.of(5, 10, 20, 30, 40, 50, 60), out);
            Check.throwsException("빈 큐 poll", NoSuchElementException.class, pq::poll);
        });

        Check.run("5-1 ~ 5-4 무작위 1000개 + 확장 (힙 정렬)", () -> {
            MyPriorityQueue<Integer> pq = MyPriorityQueue.minHeap();
            Random random = new Random(42);
            List<Integer> expected = new ArrayList<>();
            for (int i = 0; i < 1000; i++) {
                int v = random.nextInt(10_000);
                pq.offer(v);
                expected.add(v);
            }
            expected.sort(null);
            List<Integer> actual = new ArrayList<>();
            while (!pq.isEmpty()) {
                actual.add(pq.poll());
            }
            Check.isTrue("1000개가 정렬된 순서로 나온다", expected.equals(actual));
        });

        Check.run("Comparator 로 우선순위 바꾸기 (제네릭 활용)", () -> {
            // 우선순위 숫자가 "큰" 작업부터 처리
            MyPriorityQueue<Task> pq = new MyPriorityQueue<>(Comparator.comparingInt(Task::priority).reversed());
            pq.offer(new Task("이메일 답장", 1));
            pq.offer(new Task("장애 대응", 10));
            pq.offer(new Task("코드 리뷰", 5));
            Check.equal("처리 순서",
                    "장애 대응 → 코드 리뷰 → 이메일 답장",
                    pq.poll().name() + " → " + pq.poll().name() + " → " + pq.poll().name());
        });
    }
}
