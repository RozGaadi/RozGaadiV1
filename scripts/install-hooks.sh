#!/bin/bash

# Ensure .git/hooks directory exists
mkdir -p .git/hooks

# 1. PRE-PUSH HOOK (Branch Naming)
cat << 'EOF' > .git/hooks/pre-push
#!/bin/bash
local_branch="$(git rev-parse --abbrev-ref HEAD)"
protected_branches="^(main|master|release/.*|hotfix/.*)$"
feature_pattern="^feature/[a-zA-Z0-9_-]+/.+$"

if [[ ! $local_branch =~ $protected_branches ]] && [[ ! $local_branch =~ $feature_pattern ]]; then
    echo "--------------------------------------------------------------------------------"
    echo "❌ ERROR: Invalid branch name: \"$local_branch\""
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
EOF

# 2. POST-MERGE HOOK (Smart Gradle Sync)
cat << 'EOF' > .git/hooks/post-merge
#!/bin/bash
# Only sync if gradle files changed during merge
if git diff-tree -r --name-only --no-commit-id ORIG_HEAD HEAD | grep -E '\.(gradle|gradle\.kts)$|gradle\.properties|gradle-wrapper\.properties|libs\.versions\.toml' > /dev/null; then
    echo "🔄 Gradle files changed. Running background Gradle sync..."
    ./gradlew help -q &
fi
EOF

# 3. POST-CHECKOUT HOOK (Smart Gradle Sync)
cat << 'EOF' > .git/hooks/post-checkout
#!/bin/bash
# $1 = previous HEAD, $2 = new HEAD, $3 = flag (1 = branch checkout)
if [ "$3" -eq 1 ]; then
    if git diff-tree -r --name-only --no-commit-id "$1" "$2" | grep -E '\.(gradle|gradle\.kts)$|gradle\.properties|gradle-wrapper\.properties|libs\.versions\.toml' > /dev/null; then
        echo "🔄 Gradle files changed. Running background Gradle sync..."
        ./gradlew help -q &
    fi
fi
EOF

# Make hooks executable
chmod +x .git/hooks/pre-push
chmod +x .git/hooks/post-merge
chmod +x .git/hooks/post-checkout

echo "✅ Git hooks installed successfully!"
echo "• Pre-push: Branch naming enforcement"
echo "• Post-merge/Post-checkout: Smart Gradle sync (triggered only on build file changes)"
