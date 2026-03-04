plugins {
    java
    application
}

// Java 21 ツールチェーン設定
// Gradle が JDK 21 をローカルで見つけられない場合、Foojay から自動ダウンロードします
java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

// ============================================================
// Java 21 で --enable-preview が必要な機能:
//   - Scoped Values          (JEP 446 - 1st Preview)  → Java 25 で Finalized!
//   - Structured Concurrency (JEP 453 - 1st Preview)  → Java 25 でも Preview (API大幅変更)
//
// Java 21 で Finalized (--enable-preview 不要):
//   - Virtual Threads        (JEP 444)
//   - Record Patterns        (JEP 440)
//   - Pattern Matching for switch (JEP 441)
//   - Sequenced Collections  (JEP 431)
// ============================================================
tasks.withType<JavaCompile> {
    options.compilerArgs.addAll(listOf("--enable-preview"))
    options.release = 21
}

tasks.withType<JavaExec> {
    jvmArgs("--enable-preview")
}

// テスト実行時も preview フラグが必要
tasks.withType<Test> {
    jvmArgs("--enable-preview")
}

application {
    mainClass = "com.example.Main"
}
