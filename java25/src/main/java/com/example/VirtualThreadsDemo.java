package com.example;

import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Virtual Threads デモ - synchronized ブロックでのピン留め解消 (JEP 491)
 *
 * Java 21: Virtual Threads が Finalized (JEP 444)
 * Java 24: JEP 491 - synchronized ブロック内でもピン留めが発生しなくなった!
 *
 * ピン留め (Pinning) とは:
 *   Virtual Thread が synchronized ブロック/メソッドに入ると、
 *   その Virtual Thread がキャリアスレッドに「固定」され、
 *   I/O 待ちなどの間もキャリアスレッドを占有し続ける問題。
 *
 *   Java 23 以前: synchronized でピン留め発生 → -Djdk.tracePinnedThreads で確認可能
 *   Java 24 以降: synchronized でもピン留めが発生しない!
 *
 * Java 24/25 どちらでも同じコード・同じ動作。
 */
public class VirtualThreadsDemo {

    private static final Object MONITOR = new Object();
    private static final AtomicInteger syncCounter    = new AtomicInteger(0);
    private static final AtomicInteger reentrantCounter = new AtomicInteger(0);

    public static void run() throws Exception {

        // --- synchronized ブロックを使う Virtual Thread ---
        System.out.println("  [synchronized] 1000 Virtual Threads で synchronized ブロック:");
        syncCounter.set(0);
        long start = System.currentTimeMillis();

        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 0; i < 1000; i++) {
                executor.submit(() -> {
                    // Java 24 以前: このブロックで Virtual Thread がピン留めされる
                    // Java 24 以降: ピン留めなし! キャリアスレッドを解放できる
                    synchronized (MONITOR) {
                        // わずかな I/O 相当の遅延をシミュレート
                        Thread.sleep(1);
                        syncCounter.incrementAndGet();
                    }
                    return null;
                });
            }
        } // executor.close() で全タスク完了を待機

        long elapsed = System.currentTimeMillis() - start;
        System.out.println("    完了: " + syncCounter.get() + " タスク, " + elapsed + "ms");
        System.out.println("    ※ Java 24+: synchronized でもピン留め解消済み");

        // --- ReentrantLock との比較 ---
        // ReentrantLock は Java 21 以来ピン留めが発生しない (設計上)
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
        System.out.println("    ※ Java 24 以前は ReentrantLock の方が高速だったが、");
        System.out.println("       Java 24+ では synchronized も同等の性能になった");
    }
}
