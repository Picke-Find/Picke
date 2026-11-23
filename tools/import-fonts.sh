#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
ANDROID="$(cd "${1:-$ROOT/../Picke-android}" && pwd)"
SRC="$ANDROID/presentation/src/main/res/font"
WEB_DST="$ROOT/composeApp/src/wasmJsMain/composeResources/font"
MOBILE_DST="$ROOT/composeApp/src/mobileMain/composeResources/font"
WEIGHTS=(regular medium semibold bold extrabold)

command -v pyftsubset > /dev/null || { echo "pyftsubset이 없습니다. README의 폰트 항목을 참고하세요." >&2; exit 1; }
[ -d "$SRC" ] || { echo "폰트 폴더를 찾을 수 없습니다: $SRC" >&2; exit 1; }

COMMON="U+0020-007E,U+00A0-00FF,U+2000-206F,U+20A0-20BF,U+2100-214F,U+2190-21FF,U+2200-22FF,U+2460-24FF,U+25A0-25FF,U+2600-26FF,U+2700-27BF,U+3000-303F,U+3131-318E,U+FF00-FFEF"
HANGUL_ALL="U+AC00-D7A3"

WORK="$(mktemp -d)"
trap 'rm -rf "$WORK"' EXIT

python3 - "$WORK/ksx1001.txt" <<'EOF'
import sys
chars = [bytes([hi, lo]).decode("euc-kr") for hi in range(0xB0, 0xC9) for lo in range(0xA1, 0xFF)]
assert len(chars) == 2350
open(sys.argv[1], "w", encoding="utf-8").write("".join(chars))
EOF

mkdir -p "$WEB_DST" "$MOBILE_DST"

for weight in "${WEIGHTS[@]}"; do
    cp "$SRC/pretendard_$weight.otf" "$MOBILE_DST/pretendard_$weight.otf"
done

subset() {
    local weight="$1"
    shift
    pyftsubset "$SRC/pretendard_$weight.otf" \
        --output-file="$WEB_DST/pretendard_$weight.otf" \
        --layout-features='*' \
        "$@"
    printf '%-10s %s bytes\n' "$weight" "$(wc -c < "$WEB_DST/pretendard_$weight.otf" | tr -d ' ')"
}

for weight in regular medium; do
    subset "$weight" --unicodes="$COMMON,$HANGUL_ALL"
done
for weight in semibold bold extrabold; do
    subset "$weight" --unicodes="$COMMON" --text-file="$WORK/ksx1001.txt"
done