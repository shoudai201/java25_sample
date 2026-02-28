plugins {
    java
    application
}

// Java 24 ツールチェーン設定
// Gradle が JDK 24 をローカルで見つけられない場合、Foojay から自動ダウンロードします
java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(24)
    }
}

// ============================================================
// Java 24 で --enable-preview が必要な機能:
//   - Scoped Values          (JEP 487 - 4th Preview)  → Java 25 で Finalized!
//   - Structured Concurrency (JEP 499 - 4th Preview)  → Java 25 でも Preview (API変更)
//   - Flexible Constructor   (JEP 492 - 3rd Preview)  → Java 25 で Finalized!
//   - Module Import Decl.    (JEP 494 - 2nd Preview)  → Java 25 で Finalized!
//   - Compact Source Files   (JEP 495 - 4th Preview)  → Java 25 で Finalized!
//   - Primitive Patterns     (JEP 488 - 2nd Preview)  → Java 25 でも Preview
// ============================================================
tasks.withType<JavaCompile> {
    options.compilerArgs.addAll(listOf("--enable-preview"))
    options.release = 24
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
