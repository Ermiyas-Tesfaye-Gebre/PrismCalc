#!/usr/bin/env bash
set -euo pipefail

REPO_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPO_URL="https://github.com/Ermiyas-Tesfaye-Gebre/PrismCalc.git"

cd "$REPO_DIR"

if ! command -v git >/dev/null 2>&1; then
  echo "Installing git..."
  pkg install -y git
fi

# Prevent ownership warning on Android shared storage
git config --global --add safe.directory "$REPO_DIR"

if [ ! -d ".git" ]; then
  git init -b main
fi

if [ -z "$(git config user.name || true)" ]; then
  git config user.name "Ermiyas-Tesfaye-Gebre"
fi
if [ -z "$(git config user.email || true)" ]; then
  git config user.email "Ermiyas-Tesfaye-Gebre@users.noreply.github.com"
fi

git add -A

if git diff --cached --quiet; then
  echo "No new changes to commit."
else
  git commit -m "Initial PrismCalc Android app with GitHub Actions APK build"
fi

if git remote get-url origin >/dev/null 2>&1; then
  git remote set-url origin "$REPO_URL"
else
  git remote add origin "$REPO_URL"
fi

git branch -M main

echo "Pushing to $REPO_URL ..."
echo "(If prompted for a password, paste a GitHub Personal Access Token with 'repo' and 'workflow' scopes.)"
git push -u origin main

echo ""
echo "Done! Track the APK build here:"
echo "https://github.com/Ermiyas-Tesfaye-Gebre/PrismCalc/actions"
