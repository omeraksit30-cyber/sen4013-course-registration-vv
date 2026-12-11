# HTML -> PDF with headless Edge (Windows). Usage: .\scripts\build-pdfs.ps1
Set-Location (Join-Path $PSScriptRoot "..")
$edge = "C:\Program Files (x86)\Microsoft\Edge\Application\msedge.exe"
$src = "file:///" + ((Resolve-Path "docs/report/Project_Report.html").Path -replace '\\', '/')
& $edge --headless=new --disable-gpu --no-pdf-header-footer --print-to-pdf="deliverables\SEN4013_Project_Report_Omer_Aksit_2104201.pdf" $src
Write-Host "Written: deliverables\SEN4013_Project_Report_Omer_Aksit_2104201.pdf"
# The Tools Review and AI Declaration PDFs are final files supplied by the student and are NOT regenerated.
