#!/bin/sh
unset SDKROOT
unset SWIFT_DEBUG_INFORMATION_VERSION
unset SWIFT_DEBUG_INFORMATION_FORMAT
echo "Unsetting for xcode 16"
script_dir="${0%/*}"
mkdir -p "${PROJECT_DIR}/SixFlags/Code/Helpers/Generated/Sourcery"
"$script_dir"/sourcery/bin/sourcery --config "$script_dir"/Configs/sourcery_SixFlags.yml
