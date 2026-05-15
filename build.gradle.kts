// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.google.services) apply false
    alias(libs.plugins.kover) apply false
}

tasks.register("installGitHooks") {
    val hooksDir = layout.projectDirectory.dir(".git/hooks")
    val prePushFile = hooksDir.file("pre-push")
    val preCommitFile = hooksDir.file("pre-commit")
    
    val hookContent = """
        #!/bin/bash
        local_branch="$(git rev-parse --abbrev-ref HEAD)"
        protected_branches="^(main|master|develop|release/.*|hotfix/.*|private/.*)$"
        feature_pattern="^feature/[a-z0-9_-]+/.+$"

        if [[ ! ${'$'}local_branch =~ ${'$'}protected_branches ]] && [[ ! ${'$'}local_branch =~ ${'$'}feature_pattern ]]; then
            echo "--------------------------------------------------------------------------------"
            echo "❌ ERROR: Invalid branch name: \"${'$'}local_branch\""
            echo ""
            echo "RULES:"
            echo "1. Use the \"feature/user/branch-name\" naming convention for new features."
            echo "   (e.g., feature/shubh/login-ui)"
            echo "2. Ensure all Compose previews are working before submitting a PR."
            echo "3. Follow the clean architecture principles as implemented in the app module."
            echo "--------------------------------------------------------------------------------"
            exit 1
        fi
        exit 0
    """.trimIndent()

    outputs.files(prePushFile, preCommitFile)
    
    doLast {
        if (hooksDir.asFile.exists()) {
            prePushFile.asFile.writeText(hookContent)
            prePushFile.asFile.setExecutable(true)
            preCommitFile.asFile.writeText(hookContent)
            preCommitFile.asFile.setExecutable(true)
            println("✅ Git hooks installed successfully!")
        }
    }
}

// Hook into the build process
afterEvaluate {
    tasks.findByName("assembleDebug")?.dependsOn("installGitHooks")
    tasks.findByName("clean")?.dependsOn("installGitHooks")
}
