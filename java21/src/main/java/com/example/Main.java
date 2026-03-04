package com.example;

/**
 * Java 21 LTS 機能デモ - エントリーポイント
 *
 * 実行方法: ./gradlew :java21:run
 */
public class Main {

    public static void main(String[] args) throws Exception {
        System.out.println("╔══════════════════════════════════════════════════════╗");
        System.out.println("║        Java 21 LTS Feature Demonstrations            ║");
        System.out.println("╚══════════════════════════════════════════════════════╝");
        System.out.println("Java version: " + System.getProperty("java.version"));
        System.out.println();

        // ① Virtual Threads - Java 21 で Finalized (ただし synchronized でピン留め発生)
        System.out.println("━━━ ① Virtual Threads (JEP 444) ─ Java 21 で FINALIZED ━━━");
        System.out.println("    ⚠️  Java 21: synchronized ブロック内でピン留め (Pinning) が発生");
        System.out.println("    ✅  Java 24+: JEP 491 でピン留め解消 → Java 25 でも改善済み");
        VirtualThreadsDemo.run();

        // ② Scoped Values - Java 21: 1st Preview → Java 25 で Finalized
        System.out.println("\n━━━ ② Scoped Values (JEP 446) ─ Java 21: 1st PREVIEW ━━━");
        System.out.println("    ⚠️  Java 21 では --enable-preview フラグが必要");
        System.out.println("    ✅  Java 25 では不要 (JEP 506 として Finalized)");
        ScopedValuesDemo.run();

        // ③ Structured Concurrency - Java 21: 1st Preview → Java 25: 5th Preview (API大幅変更!)
        System.out.println("\n━━━ ③ Structured Concurrency (JEP 453) ─ Java 21: 1st PREVIEW ━━━");
        System.out.println("    ⚠️  Java 21 API: new StructuredTaskScope.ShutdownOnFailure()");
        System.out.println("    🔄  Java 25 API: StructuredTaskScope.open(Joiner...) に大変更!");
        StructuredConcurrencyDemo.run();

        // ④ Record Patterns - Java 21 で Finalized
        System.out.println("\n━━━ ④ Record Patterns (JEP 440) ─ Java 21 で FINALIZED ━━━");
        System.out.println("    ✅  --enable-preview 不要");
        System.out.println("    📝  Java 25 でも継続してサポート");
        RecordPatternsDemo.run();

        // ⑤ Pattern Matching for switch - Java 21 で Finalized
        System.out.println("\n━━━ ⑤ Pattern Matching for switch (JEP 441) ─ Java 21 で FINALIZED ━━━");
        System.out.println("    ✅  --enable-preview 不要 / null 処理・guard (when) が可能");
        PatternMatchingSwitchDemo.run();

        // ⑥ Sequenced Collections - Java 21 で Finalized
        System.out.println("\n━━━ ⑥ Sequenced Collections (JEP 431) ─ Java 21 で FINALIZED ━━━");
        System.out.println("    ✅  --enable-preview 不要");
        System.out.println("    📝  Java 25 では Stream Gatherers など別途追加あり");
        SequencedCollectionsDemo.run();

        System.out.println("\n╔══════════════════════════════════════════════════════╗");
        System.out.println("║                  Java 21 Demo 完了                  ║");
        System.out.println("╚══════════════════════════════════════════════════════╝");
    }
}
