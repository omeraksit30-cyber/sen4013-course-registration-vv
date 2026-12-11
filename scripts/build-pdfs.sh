#!/usr/bin/env bash
# HTML -> PDF with headless Chrome (macOS / Linux). Usage: scripts/build-pdfs.sh
# Override the browser with CHROME=/path/to/chrome (Chrome, Chromium or chrome-headless-shell) and add extra
# browser flags with CHROME_FLAGS (e.g. CHROME_FLAGS="--single-process --no-zygote --no-sandbox" in a sandbox).
set -euo pipefail
cd "$(dirname "$0")/.."
CHROME="${CHROME:-/Applications/Google Chrome.app/Contents/MacOS/Google Chrome}"
command -v google-chrome >/dev/null 2>&1 && [ ! -x "$CHROME" ] && CHROME=google-chrome
PROFILE="$(mktemp -d "${TMPDIR:-/tmp}/crs-pdf.XXXXXX")"
pdf() { "$CHROME" --headless=new --disable-gpu --no-pdf-header-footer --no-first-run --user-data-dir="$PROFILE" \
          ${CHROME_FLAGS:-} --print-to-pdf="$2" "file://$PWD/$1"; }
pdf docs/report/Project_Report.html deliverables/SEN4013_Project_Report_Omer_Aksit_2104201.pdf
pdf docs/ai-declaration/AI_Declaration.html deliverables/SEN4013_AI_Declaration_Omer_Aksit_2104201.pdf
rm -rf "$PROFILE"
echo "Written: deliverables/SEN4013_Project_Report_Omer_Aksit_2104201.pdf"
echo "Written: deliverables/SEN4013_AI_Declaration_Omer_Aksit_2104201.pdf"
# The Tools Review PDF is a final file supplied by the student and is NOT regenerated.
