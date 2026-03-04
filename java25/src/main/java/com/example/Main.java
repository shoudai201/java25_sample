package com.example;

/**
 * Java 25 LTS 機能デモ - エントリーポイント
 *
 * 実行方法: ./gradlew :java25:run
 */
public class Main {

    public static void main(String[] args) throws Exception {
        System.out.println("╔══════════════════════════════════════════════════════╗");
        System.out.println("║        Java 25 LTS Feature Demonstrations            ║");
        System.out.println("╚══════════════════════════════════════════════════════╝");
        System.out.println("Java version: " + System.getProperty("java.version"));
        System.out.println();

        // ① Virtual Threads - Java 21 LTS から改善 (synchronized でのピン留め解消)
        System.out.println("━━━ ① Virtual Threads - Sync without Pinning (JEP 491) ─ FINALIZED ━━━");
        System.out.println("    ✅  Java 24 で Finalized (Java 21 の synchronized ピン留め問題を解消)");
        System.out.println("    📝  Java 25 では引き続き改善済みの状態を継承");
        VirtualThreadsDemo.run();

        // ② Scoped Values - Java 21: 1st Preview → Java 25 で FINALIZED!
        System.out.println("\n━━━ ② Scoped Values (JEP 506) ─ Java 25 で FINALIZED ✅ ━━━");
        System.out.println("    ✅  Java 25 では --enable-preview フラグ不要!");
        System.out.println("    📝  Java 21: JEP 446 として 1st Preview。コードは同じ、build.gradle.kts の差分を確認");
        ScopedValuesDemo.run();

        // ③ Structured Concurrency - Java 21: 1st Preview → Java 25: 5th Preview (API大幅変更!)
        System.out.println("\n━━━ ③ Structured Concurrency (JEP 505) ─ Java 25: 5th PREVIEW (API変更!) ━━━");
        System.out.println("    🔄  Java 21 API: new StructuredTaskScope.ShutdownOnFailure()");
        System.out.println("    🔄  Java 25 API: StructuredTaskScope.open(Joiner...) に大変更!");
        System.out.println("    ⚠️  まだ Preview のため --enable-preview は引き続き必要");
        StructuredConcurrencyDemo.run();

        // ④ Stream Gatherers - Java 21 にはなく、Java 24 で Finalized → Java 25 でも利用可
        System.out.println("\n━━━ ④ Stream Gatherers (JEP 485) ─ Java 24 で FINALIZED ✅ ━━━");
        System.out.println("    ✅  Java 21 にはない新機能 (Java 22 で初登場、Java 24 で Finalized)");
        StreamGatherersDemo.run();

        // ⑤ Flexible Constructor Bodies - Java 21 にはなく、Java 25 で FINALIZED!
        System.out.println("\n━━━ ⑤ Flexible Constructor Bodies (JEP 513) ─ Java 25 で FINALIZED ✅ ━━━");
        System.out.println("    ✅  Java 21 にはない新機能 (Java 22 で初登場、Java 25 で Finalized)");
        FlexibleConstructorDemo.run();

        // ⑥ Module Import Declarations - Java 21 にはなく、Java 25 で FINALIZED!
        System.out.println("\n━━━ ⑥ Module Import Declarations (JEP 511) ─ Java 25 で FINALIZED ✅ ━━━");
        System.out.println("    ✅  Java 21 にはない新機能 (Java 23 で初登場、Java 25 で Finalized)");
        ModuleImportDemo.run();

        System.out.println("\n╔══════════════════════════════════════════════════════╗");
        System.out.println("║                  Java 25 Demo 完了                  ║");
        System.out.println("╚══════════════════════════════════════════════════════╝");
    }
}
