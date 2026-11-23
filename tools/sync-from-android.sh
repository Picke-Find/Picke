#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
ANDROID="$(cd "${1:-$ROOT/../Picke-android}" && pwd)"

DOMAIN_SRC="domain/src/main/java"
THEME_SRC="presentation/src/main/java/com/picke/presentation/ui/theme"
THEME_DST="$ROOT/synced/theme/com/picke/presentation/ui/theme"

if [ ! -d "$ANDROID/$DOMAIN_SRC" ] || [ ! -d "$ANDROID/$THEME_SRC/tokens" ]; then
    echo "Android 저장소를 찾을 수 없습니다: $ANDROID" >&2
    exit 1
fi

mkdir -p "$ROOT/synced/domain" "$THEME_DST/tokens"

rsync -a --delete "$ANDROID/$DOMAIN_SRC/" "$ROOT/synced/domain/"
rsync -a --delete "$ANDROID/$THEME_SRC/tokens/" "$THEME_DST/tokens/"
cp "$ANDROID/$THEME_SRC/PickeColors.kt" "$THEME_DST/PickeColors.kt"

COMMIT="$(git -C "$ANDROID" rev-parse HEAD)"
BRANCH="$(git -C "$ANDROID" rev-parse --abbrev-ref HEAD)"
DIRTY=""
if [ -n "$(git -C "$ANDROID" status --porcelain -- "$DOMAIN_SRC" "$THEME_SRC")" ]; then
    DIRTY=" (커밋되지 않은 변경 포함)"
fi

cat > "$ROOT/synced/SOURCE.md" <<EOF
# synced/

Android 저장소(Picke-android)에서 복사한 소스입니다. 직접 고치지 않습니다.
Android 저장소에서 고친 뒤 \`tools/sync-from-android.sh\`를 다시 실행합니다.

- 원본 커밋: \`$COMMIT\` ($BRANCH)$DIRTY
- domain/: \`$DOMAIN_SRC\`
- theme/: \`$THEME_SRC\`의 PickeColors.kt, tokens/
EOF

echo "복사 완료: $COMMIT ($BRANCH)$DIRTY"