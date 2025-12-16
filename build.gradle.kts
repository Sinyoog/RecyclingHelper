// build.gradle.kts (Project level)
// 프로젝트 전체에 적용되는 빌드 설정

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.ksp) apply false
    alias(libs.plugins.hilt.android) apply false
}

tasks.register("clean", Delete::class) {
    delete(layout.buildDirectory)
}
