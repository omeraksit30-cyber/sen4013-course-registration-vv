#!/usr/bin/env bash
# HTML -> PDF with headless Chrome (macOS / Linux). Usage: scripts/build-pdfs.sh
set -euo pipefail
cd "$(dirname "$0")/.."
CHROME="${CHROME:-/Applications/Google Chrome.app/Contents/MacOS/Google Chrome}"
command -v google-chrome >/dev/null 2>&1 && [ ! -x "$CHROME" ] && CHROME=google-chrome
pdf() { "$CHROME" --headless=new --disable-gpu --no-pdf-header-footer --print-to-pdf="$2" "file://$PWD/$1"; }
pdf docs/report/Project_Report.html deliverables/SEN4013_Project_Report_Omer_Aksit_2104201.pdf
echo "Written: deliverables/SEN4013_Project_Report_Omer_Aksit_2104201.pdf"
# The Tools Review and AI Declaration PDFs are final files supplied by the student and are NOT regenerated.
