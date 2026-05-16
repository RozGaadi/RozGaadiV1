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
    val postMergeFile = hooksDir.file("post-merge")
    val postCheckoutFile = hooksDir.file("post-checkout")
    
    val branchNamingHook = """
        #!/bin/bash
        local_branch="$(git rev-parse --abbrev-ref HEAD)"
        protected_branches="^(main|master|release/.*|hotfix/.*)$"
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

    val autoSyncHook = """
        #!/bin/bash
        echo "🔄 Git event detected (merge/checkout). Running background Gradle sync..."
        ./gradlew help -q &
    """.trimIndent()

    outputs.files(prePushFile, preCommitFile, postMergeFile, postCheckoutFile)
    
    doLast {
        if (hooksDir.asFile.exists()) {
            prePushFile.asFile.writeText(branchNamingHook)
            prePushFile.asFile.setExecutable(true)
            preCommitFile.asFile.writeText(branchNamingHook)
            preCommitFile.asFile.setExecutable(true)
            
            postMergeFile.asFile.writeText(autoSyncHook)
            postMergeFile.asFile.setExecutable(true)
            postCheckoutFile.asFile.writeText(autoSyncHook)
            postCheckoutFile.asFile.setExecutable(true)
            
            println("✅ Git hooks (Branch Naming & Auto-Sync) installed successfully!")
        }
    }
}

// Hook into the build process
afterEvaluate {
    tasks.findByName("assembleDebug")?.dependsOn("installGitHooks")
    tasks.findByName("clean")?.dependsOn("installGitHooks")
}
