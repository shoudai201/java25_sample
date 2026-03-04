package com.example;

import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Virtual Threads デモ - synchronized ブロックでのピン留め解消 (JEP 491)
 *
 * Java 21: Virtual Threads が Finalized (JEP 444)
 *          ただし synchronized ブロックでピン留め (Pinning) が発生していた
 * Java 24: JEP 491 - synchronized ブロック内でもピン留めが発生しなくなった!
 * Java 25: Java 24 の改善を継承 (変化なし)
 *
 * ピン留め (Pinning) とは:
 *   Virtual Thread が synchronized ブロック/メソッドに入ると、
 *   その Virtual Thread がキャリアスレッドに「固定」され、
 *   I/O 待ちなどの間もキャリアスレッドを占有し続ける問題。
 *
 *   Java 21: synchronized でピン留め発生 → ReentrantLock を推奨していた
 *   Java 24 以降: synchronized でもピン留めが発生しない!
 *
 * Java 25 では Java 24 の改善をそのまま継承。コードは Java 24/25 で同じ。
 */
public class VirtualThreadsDemo {

    private static final Object MONITOR = new Object();
    private static final AtomicInteger syncCounter     = new AtomicInteger(0);
    private static final AtomicInteger reentrantCounter = new AtomicInteger(0);

    public static void run() throws Exception {

        // --- synchronized ブロックを使う Virtual Thread (Java 25 では安全!) ---
        System.out.println("  [synchronized] 1000 Virtual Threads で synchronized ブロック:");
        syncCounter.set(0);
        long start = System.currentTimeMillis();

        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 0; i < 1000; i++) {
                executor.submit(() -> {
                    // ⚠️ Java 21: このブロックで Virtual Thread がピン留めされていた
                    // ✅ Java 24+: JEP 491 でピン留め解消済み! キャリアスレッドを解放できる
                    synchronized (MONITOR) {
                        Thread.sleep(1);
                        syncCounter.incrementAndGet();
                    }
                    return null;
                });
            }
        }

        long elapsed = System.currentTimeMillis() - start;
        System.out.println("    完了: " + syncCounter.get() + " タスク, " + elapsed + "ms");
        System.out.println("    ✅ Java 25: synchronized でもピン留め解消済み (JEP 491)");

        // --- ReentrantLock との比較 ---
        var lock = new ReentrantLock();
        System.out.println("  [ReentrantLock] 比較 (Java 21 以来ピン留めなし):");
        reentrantCounter.set(0);
        start = System.currentTimeMillis();

        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 0; i < 1000; i++) {
                executor.submit(() -> {
                    lock.lock();
                    try {
                        Thread.sleep(1);
                        reentrantCounter.incrementAndGet();
                    } finally {
                        lock.unlock();
                    }
                    return null;
                });
            }
        }

        elapsed = System.currentTimeMillis() - start;
        System.out.println("    完了: " + reentrantCounter.get() + " タスク, " + elapsed + "ms");
        System.out.println("    📊 Java 21: ReentrantLock の方が高速だった");
        System.out.println("       Java 25: synchronized も同等の性能 (JEP 491 の恩恵)");
    }
}
