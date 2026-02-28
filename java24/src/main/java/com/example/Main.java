package com.example;

/**
 * Java 24 機能比較デモ - エントリーポイント
 *
 * 実行方法: ./gradlew :java24:run
 */
public class Main {

    public static void main(String[] args) throws Exception {
        System.out.println("╔══════════════════════════════════════════════════════╗");
        System.out.println("║         Java 24 Feature Demonstrations               ║");
        System.out.println("╚══════════════════════════════════════════════════════╝");
        System.out.println("Java version: " + System.getProperty("java.version"));
        System.out.println();

        // ① Stream Gatherers - Java 24 で Finalized (Java 25 も同じ)
        System.out.println("━━━ ① Stream Gatherers (JEP 485) ─ Java 24 で FINALIZED ━━━");
        StreamGatherersDemo.run();

        // ② Scoped Values - Java 24 では 4th Preview → Java 25 で Finalized
        System.out.println("\n━━━ ② Scoped Values (JEP 487) ─ Java 24: 4th PREVIEW ━━━");
        System.out.println("    ⚠️  Java 24 では --enable-preview フラグが必要");
        System.out.println("    ✅  Java 25 では不要 (JEP 506 として Finalized)");
        ScopedValuesDemo.run();

        // ③ Structured Concurrency - Java 24: 4th Preview, Java 25: 5th Preview (API変更!)
        System.out.println("\n━━━ ③ Structured Concurrency (JEP 499) ─ Java 24: 4th PREVIEW ━━━");
        System.out.println("    ⚠️  Java 24 API: new StructuredTaskScope.ShutdownOnFailure()");
        System.out.println("    🔄  Java 25 API: StructuredTaskScope.open(Joiner...) に変更!");
        StructuredConcurrencyDemo.run();

        // ④ Flexible Constructor Bodies - Java 24: 3rd Preview → Java 25 で Finalized
        System.out.println("\n━━━ ④ Flexible Constructor Bodies (JEP 492) ─ Java 24: 3rd PREVIEW ━━━");
        System.out.println("    ⚠️  Java 24 では --enable-preview フラグが必要");
        System.out.println("    ✅  Java 25 では不要 (JEP 513 として Finalized)");
        FlexibleConstructorDemo.run();

        // ⑤ Module Import Declarations - Java 24: 2nd Preview → Java 25 で Finalized
        System.out.println("\n━━━ ⑤ Module Import Declarations (JEP 494) ─ Java 24: 2nd PREVIEW ━━━");
        System.out.println("    ⚠️  Java 24 では --enable-preview フラグが必要");
        System.out.println("    ✅  Java 25 では不要 (JEP 511 として Finalized)");
        ModuleImportDemo.run();

        // ⑥ Virtual Threads without Pinning - Java 24 で Finalized
        System.out.println("\n━━━ ⑥ Virtual Threads - Sync without Pinning (JEP 491) ─ FINALIZED ━━━");
        System.out.println("    ✅  Java 24 で Finalized (Java 23 以前は synchronized でピン留め発生)");
        VirtualThreadsDemo.run();

        System.out.println("\n╔══════════════════════════════════════════════════════╗");
        System.out.println("║                  Java 24 Demo 完了                  ║");
        System.out.println("╚══════════════════════════════════════════════════════╝");
    }
}
