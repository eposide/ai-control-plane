# =============================================================================
# demo-retrieve-prompt.ps1
#
# Demonstrates calling the AI Control Plane runtime API to retrieve and render
# a published prompt.
#
# Usage:
#   .\demo-retrieve-prompt.ps1
#   .\demo-retrieve-prompt.ps1 -PromptKey "my-prompt" -Environment "PROD"
#   .\demo-retrieve-prompt.ps1 -PromptKey "my-prompt" -Variables @{ customerName = "Alice"; issueType = "Billing" }
# =============================================================================

param(
    [string]$BaseUrl     = "http://localhost:8080",
    [string]$PromptKey   = "customer-support-agent",
    [string]$Environment = "DEV",
    [hashtable]$Variables = @{}
)

function Write-Header([string]$text) {
    $line = "-" * 60
    Write-Host ""
    Write-Host $line -ForegroundColor DarkGray
    Write-Host "  $text" -ForegroundColor Cyan
    Write-Host $line -ForegroundColor DarkGray
}

function Write-Field([string]$label, [string]$value, [string]$colour = "White") {
    Write-Host ("  {0,-18} " -f "${label}:") -NoNewline -ForegroundColor DarkGray
    Write-Host $value -ForegroundColor $colour
}

# ?????? Step 1: Fetch raw prompt ??????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????

Write-Header "AI Control Plane - Runtime API Demo"
Write-Field "Base URL"    $BaseUrl
Write-Field "Prompt Key"  $PromptKey
Write-Field "Environment" $Environment

$getRawUrl = "${BaseUrl}/api/v1/runtime/prompts/${PromptKey}?environment=${Environment}"

Write-Header "GET ${getRawUrl}"

try {
    $raw = Invoke-RestMethod -Uri $getRawUrl -Method GET -ErrorAction Stop
}
catch {
    $status = $_.Exception.Response.StatusCode.value__
    Write-Host ""
    Write-Host "  ERROR $status" -ForegroundColor Red
    Write-Host "  $($_.ErrorDetails.Message)" -ForegroundColor Red
    Write-Host ""
    Write-Host "  Tip: make sure the prompt is published to '${Environment}' before calling the runtime API." -ForegroundColor Yellow
    Write-Host ""
    exit 1
}

Write-Host ""
Write-Field "Key"         $raw.promptKey           "Green"
Write-Field "Environment" $raw.environmentName     "Green"
Write-Field "Version"     "v$($raw.versionNumber)" "Green"

if ($raw.variables -and $raw.variables.Count -gt 0) {
    Write-Field "Variables" ($raw.variables -join ", ") "Yellow"
} else {
    Write-Field "Variables" "(none)" "DarkGray"
}

Write-Host ""
Write-Host "  Template content:" -ForegroundColor DarkGray
Write-Host ""
Write-Host "    $($raw.content)" -ForegroundColor White
Write-Host ""

# ?????? Step 2: Render with variables ???????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????

# If no variables were passed but the prompt has template tokens,
# auto-populate them with placeholder values for demonstration.
if ($Variables.Count -eq 0 -and $raw.variables -and $raw.variables.Count -gt 0) {
    foreach ($varName in $raw.variables) {
        $Variables[$varName] = "<${varName}>"
    }
    Write-Host "  (No -Variables supplied -- using placeholder values for demo)" -ForegroundColor DarkYellow
    Write-Host ""
}

if ($Variables.Count -gt 0) {
    $renderUrl  = "${BaseUrl}/api/v1/runtime/prompts/${PromptKey}/render?environment=${Environment}"
    $renderBody = @{ variables = $Variables } | ConvertTo-Json -Depth 3

    Write-Header "POST ${renderUrl}"
    Write-Host ""
    Write-Host "  Request body:" -ForegroundColor DarkGray
    Write-Host ""
    foreach ($entry in $Variables.GetEnumerator()) {
        Write-Host "    $($entry.Key) = $($entry.Value)" -ForegroundColor Yellow
    }
    Write-Host ""

    try {
        $rendered = Invoke-RestMethod `
            -Uri         $renderUrl `
            -Method      POST `
            -Body        $renderBody `
            -ContentType "application/json" `
            -ErrorAction Stop
    }
    catch {
        $status = $_.Exception.Response.StatusCode.value__
        Write-Host "  ERROR $status" -ForegroundColor Red
        Write-Host "  $($_.ErrorDetails.Message)" -ForegroundColor Red
        Write-Host ""
        exit 1
    }

    Write-Host "  Rendered content:" -ForegroundColor DarkGray
    Write-Host ""
    Write-Host "    $($rendered.renderedContent)" -ForegroundColor Green
    Write-Host ""
}

Write-Header "Done"
Write-Host ""
