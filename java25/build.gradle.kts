plugins {
    java
    application
}

// Java 25 ツールチェーン設定
java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

// ============================================================
// Java 25 での変化:
//   ✅ --enable-preview 不要になった (Finalized):
//      - Scoped Values          (JEP 506 - Finalized!)
//      - Flexible Constructor   (JEP 513 - Finalized!)
//      - Module Import Decl.    (JEP 511 - Finalized!)
//      - Compact Source Files   (JEP 512 - Finalized!)
//
//   🔍 まだ --enable-preview 必要 (Preview):
//      - Structured Concurrency (JEP 505 - 5th Preview, API が大きく変わった!)
//      - Primitive Patterns     (JEP 507 - 3rd Preview)
// ============================================================
tasks.withType<JavaCompile> {
    options.compilerArgs.addAll(listOf("--enable-preview"))
    options.release = 25
}

tasks.withType<JavaExec> {
    jvmArgs("--enable-preview")
}

tasks.withType<Test> {
    jvmArgs("--enable-preview")
}

application {
    mainClass = "com.example.Main"
}
