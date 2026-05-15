#!/bin/bash

# Define the hook content
HOOK_CONTENT='#!/bin/bash

local_branch="$(git rev-parse --abbrev-ref HEAD)"

# Branches that are allowed without the prefix
protected_branches="^(main|master|develop|release/.*|hotfix/.*|private/.*)$"

# Pattern for feature branches
feature_pattern="^feature/[a-z0-9_-]+/.+$"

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

exit 0'

# Ensure .git/hooks directory exists
mkdir -p .git/hooks

# Write to pre-push hook
echo "$HOOK_CONTENT" > .git/hooks/pre-push
chmod +x .git/hooks/pre-push

# Also write to pre-commit for earlier feedback
echo "$HOOK_CONTENT" > .git/hooks/pre-commit
chmod +x .git/hooks/pre-commit

echo "✅ Git hooks installed successfully!"
echo "Branch naming convention: feature/user/branch-name"
