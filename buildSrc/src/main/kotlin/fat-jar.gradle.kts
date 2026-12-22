/*
 * Copyright 2026, TeamDev. All rights reserved.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * https://www.apache.org/licenses/LICENSE-2.0
 *
 * Redistribution and use in source and/or binary forms, with or without
 * modification, must retain the above copyright notice and the following
 * disclaimer.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS
 * "AS IS" AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT
 * LIMITED TO, THE IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR
 * A PARTICULAR PURPOSE ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT
 * OWNER OR CONTRIBUTORS BE LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL,
 * SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES (INCLUDING, BUT NOT
 * LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES; LOSS OF USE,
 * DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND ON ANY
 * THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT
 * (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE
 * OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */

import io.spine.dependency.local.Validation
import io.spine.gradle.publish.SpinePublishing
import io.spine.gradle.publish.setup

plugins {
    java
    `maven-publish`
    id("com.gradleup.shadow")
}

/**
 * Creates a custom publication called `fatJar`, taking the output of `tasks.shadowJar`
 * as the sole publication artifact.
 *
 * This kind of publishing works in combination with exclusion of standard publishing for this
 * module specified in the root project under [SpinePublishing.modulesWithCustomPublishing].
 */
publishing {
    publications {
        create("fatJar", MavenPublication::class) {
            artifact(tasks.shadowJar)
        }
    }
}

tasks.publish {
    dependsOn(tasks.shadowJar)
}

/**
 * Disables the `jar` task, leaving the archive file to `tasks.shadowJar` alone.
 *
 * `tasks.shadowJar` below sets the empty `archiveClassifier`, so it writes the very file
 * the `jar` task would write. A module applying this plugin has no sources of its own,
 * so its plain JAR holds nothing but the manifest. With both tasks enabled, nothing orders
 * them, and the one that runs last wins. Uploads to a Maven repository wait for
 * the publication checksums, which wait for `shadowJar` but not for `jar`, so `jar`
 * could run last and replace the fat JAR with the empty one. That is how
 * `validation-java-bundle:2.0.0-M1` was published with the manifest only.
 */
tasks.jar {
    enabled = false
}

tasks.shadowJar {
    exclude(
        "META-INF/gradle-plugins/io.spine.tools.compiler.properties",

        /*
         * Exclude Gradle types to reduce the size of the resulting JAR.
         *
         * Those required for the plugins are available at runtime anyway.
         */
        "org/gradle/**",

        /*
         * Remove all third-party plugin declarations as well.
         *
         * They should be loaded from their respective dependencies.
         */
        "META-INF/gradle-plugins/com**",
        "META-INF/gradle-plugins/net**",
        "META-INF/gradle-plugins/org**",

        /* Exclude license files that cause or may cause issues with LicenseReport.
           We analyze these files when building artifacts we depend on. */
        "about_files/**",
        "license/**",

        "ant_tasks/**", // `resource-ant.jar` is of no use here.

        /* Exclude `https://github.com/JetBrains/pty4j`.
          We don't need the terminal. */
        "resources/com/pty4j/**",

        // Protobuf files.
        "google/**/*.proto",
        "spine/**/*.proto",
        "src/**",

        // Java source code files of the package `org.osgi`.
        "OSGI-OPT/**",

        // Kotlin runtime. It's going to be provided.
        "kotlin/**",
        "kotlinx/**",

        // Kotlin module files for Kotlin Stdlib artifacts.
        "META-INF/kotlin-stdlib**",

        // Annotations available via ProtoData classpath.
        "android/annotation/**",
        "javax/annotation/**",
        "org/intellij/**",
        "org/jetbrains/**",

        // Exclude the descriptor set file which comes from `spine-validation-jvm-runtime`
        // used to build Validation itself.
        "io.spine.validation_jvm-runtime_main_${Validation.version}.desc",
    )

    isZip64 = true  /* The archive has way too many items. So using the Zip64 mode. */
    archiveClassifier.set("")    /** To prevent Gradle setting something like `osx-x86_64`. */
    setup()
}
