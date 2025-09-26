#!/bin/bash

echo "Running detekt..."

./gradlew detekt --continue
detektStatus=$?
# return 1 exit code if running checks fails
[ $detektStatus -ne 0 ] && exit 1

echo "Running spotlessCheck..."

# Workaround for only scanning files changed on staging
# stash any unstaged changes
git stash -q --keep-index
./gradlew spotlessCheck --daemon --continue
RESULT=$?
git stash pop -q
exit $RESULT