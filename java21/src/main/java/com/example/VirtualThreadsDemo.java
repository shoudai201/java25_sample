package com.example;

import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Virtual Threads デモ (JEP 444)
 *
 * Java 21: Virtual Threads が FINALIZED
 * Java 24: JEP 491 - synchronized ブロック内でもピン留めが発生しなくなった
 *
 * ピン留め (Pinning) とは:
 *   Virtual Thread が synchronized ブロック/メソッドに入ると、
 *   その Virtual Thread がキャリアスレッドに「固定」され、
 *   I/O 待ちなどの間もキャリアスレッドを占有し続ける問題。
 *
 *   Java 21: synchronized でピン留め発生 → -Djdk.tracePinnedThreads で確認可能
 *   Java 24 以降: JEP 491 で解消 → Java 25 でも改善済み
 *
 * このデモでは ReentrantLock を使った安全な方法も示す。
 * Java 21 では ReentrantLock の方が synchronized より高スループット。
 */
public class VirtualThreadsDemo {

    private static final Object MONITOR = new Object();
    private static final AtomicInteger syncCounter     = new AtomicInteger(0);
    private static final AtomicInteger reentrantCounter = new AtomicInteger(0);

    public static void run() throws Exception {

        // --- ReentrantLock (Java 21 推奨: ピン留めが発生しない) ---
        var lock = new ReentrantLock();
        System.out.println("  [ReentrantLock] Java 21 推奨: ピン留めが発生しない:");
        reentrantCounter.set(0);
        long start = System.currentTimeMillis();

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

        long elapsed = System.currentTimeMillis() - start;
        System.out.println("    完了: " + reentrantCounter.get() + " タスク, " + elapsed + "ms");
        System.out.println("    ✅ ReentrantLock は Java 21 でもピン留め発生なし");

        // --- synchronized ブロック (Java 21 では ピン留めが発生する!) ---
        System.out.println("  [synchronized] Java 21 ではピン留めが発生する:");
        syncCounter.set(0);
        start = System.currentTimeMillis();

        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 0; i < 1000; i++) {
                executor.submit(() -> {
                    // ⚠️ Java 21: このブロックで Virtual Thread がピン留めされる!
                    //              -Djdk.tracePinnedThreads=full で確認可能
                    // ✅ Java 24+: JEP 491 でピン留め解消済み
                    synchronized (MONITOR) {
                        Thread.sleep(1);
                        syncCounter.incrementAndGet();
                    }
                    return null;
                });
            }
        }

        elapsed = System.currentTimeMillis() - start;
        System.out.println("    完了: " + syncCounter.get() + " タスク, " + elapsed + "ms");
        System.out.println("    ⚠️ Java 21: synchronized ではピン留め発生 → ReentrantLock を推奨");
        System.out.println("       Java 25: JEP 491 (Java 24 で Finalized) によりピン留め解消済み");
    }
}
