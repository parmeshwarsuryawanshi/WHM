# Validates agile/backlog.json and regenerates agile/board.md (Windows PowerShell 5.1 compatible)
$ErrorActionPreference = 'Stop'

$scriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$agileDir  = Split-Path -Parent $scriptDir
$jsonPath  = Join-Path $agileDir 'backlog.json'
$boardPath = Join-Path $agileDir 'board.md'

if (-not (Test-Path $jsonPath)) {
    throw "Missing backlog file: $jsonPath"
}

$data = Get-Content -Path $jsonPath -Raw -Encoding UTF8 | ConvertFrom-Json

$validStatuses = @('BACKLOG','READY','IN_PROGRESS','BLOCKED','IN_REVIEW','DONE')
$storyMap = @{}
foreach ($s in $data.stories) {
    if ($storyMap.ContainsKey($s.id)) {
        throw "Duplicate story ID: $($s.id)"
    }
    if ($validStatuses -notcontains $s.status) {
        throw "Invalid status '$($s.status)' on story $($s.id)"
    }
    if ([int]$s.points -gt 8) {
        Write-Warning "Story $($s.id) is $($s.points) pts (>8). Split before pulling into an active sprint."
    }
    $storyMap[$s.id] = $s
}

# Check dependency IDs exist
foreach ($s in $data.stories) {
    foreach ($dep in $s.dependsOn) {
        if (-not $storyMap.ContainsKey($dep)) {
            throw "Story $($s.id) depends on unknown story ID: $dep"
        }
    }
}

$totalStories = $data.stories.Count
$totalPoints  = ($data.stories | Measure-Object -Property points -Sum).Sum
$doneStories  = @($data.stories | Where-Object { $_.status -eq 'DONE' }).Count
$donePoints   = ($data.stories | Where-Object { $_.status -eq 'DONE' } | Measure-Object -Property points -Sum).Sum
if (-not $donePoints) { $donePoints = 0 }
$inProgCount  = @($data.stories | Where-Object { $_.status -eq 'IN_PROGRESS' }).Count
$blockedCount = @($data.stories | Where-Object { $_.status -eq 'BLOCKED' }).Count
$pctPoints    = if ($totalPoints -gt 0) { [math]::Round(($donePoints / $totalPoints) * 100, 1) } else { 0 }

$activeSprintId = $data.activeSprintId
$activeSprint = $data.sprints | Where-Object { $_.id -eq $activeSprintId } | Select-Object -First 1
$sprintStories = $data.stories | Where-Object { $_.sprintId -eq $activeSprintId }
$sprintTotalPts = ($sprintStories | Measure-Object -Property points -Sum).Sum
$sprintDonePts  = ($sprintStories | Where-Object { $_.status -eq 'DONE' } | Measure-Object -Property points -Sum).Sum
if (-not $sprintDonePts) { $sprintDonePts = 0 }

$lines = New-Object System.Collections.Generic.List[string]
$lines.Add("# WarehouseOS (WOS) - Live Agile Board")
$lines.Add("")
$lines.Add("> **Auto-generated** from ``agile/backlog.json`` via ``agile/scripts/update-board.ps1`` - do not edit manually.")
$lines.Add("> **Last Generated:** $(Get-Date -Format 'yyyy-MM-dd HH:mm:ss zzz')")
$lines.Add("")
$lines.Add("## Overall Project Snapshot")
$lines.Add("")
$lines.Add("| Metric | Value |")
$lines.Add("| :--- | :--- |")
$lines.Add("| **Active Sprint** | ``$($activeSprint.id)`` - $($activeSprint.name) |")
$lines.Add("| **Sprint Goal** | $($activeSprint.goal) |")
$lines.Add("| **Overall Progress (Points)** | **$donePoints / $totalPoints pts ($pctPoints%)** |")
$lines.Add("| **Stories Done / Total** | **$doneStories / $totalStories** |")
$lines.Add("| **Active Sprint Progress** | **$sprintDonePts / $sprintTotalPts pts** |")
$lines.Add("| **WIP (In Progress)** | $inProgCount (limit: $($data.wipLimitPerStream) per stream) |")
$lines.Add("| **Blocked Stories** | $blockedCount |")
$lines.Add("")
$lines.Add("## Active Sprint Kanban (``$activeSprintId``)")
$lines.Add("")
$lines.Add("| ID | Status | Pts | Priority | Owner | Depends On | Title |")
$lines.Add("| :--- | :--- | :---: | :---: | :--- | :--- | :--- |")
foreach ($st in $sprintStories) {
    $deps = if ($st.dependsOn.Count -gt 0) { ($st.dependsOn -join ', ') } else { '-' }
    $lines.Add("| ``$($st.id)`` | **$($st.status)** | $($st.points) | $($st.priority) | $($st.ownerRole) | $deps | $($st.title) |")
}

$lines.Add("")
$lines.Add("## Milestones Progress")
$lines.Add("")
$lines.Add("| Milestone | Name | Status | Done / Total Pts | Stories Done |")
$lines.Add("| :--- | :--- | :---: | :---: | :---: |")
foreach ($m in $data.milestones) {
    $ms = @($data.stories | Where-Object { $_.milestoneId -eq $m.id })
    $mTotal = ($ms | Measure-Object -Property points -Sum).Sum
    if (-not $mTotal) { $mTotal = 0 }
    $mDone  = ($ms | Where-Object { $_.status -eq 'DONE' } | Measure-Object -Property points -Sum).Sum
    if (-not $mDone) { $mDone = 0 }
    $mDoneCnt = @($ms | Where-Object { $_.status -eq 'DONE' }).Count
    $mTotalCnt = $ms.Count
    $lines.Add("| ``$($m.id)`` | $($m.name) | **$($m.status)** | $mDone / $mTotal | $mDoneCnt / $mTotalCnt |")
}

$lines.Add("")
$lines.Add("## Sprint Summary")
$lines.Add("")
$lines.Add("| Sprint | Milestone | Status | Done / Total Pts | Goal |")
$lines.Add("| :--- | :---: | :---: | :---: | :--- |")
foreach ($sp in $data.sprints) {
    $ss = @($data.stories | Where-Object { $_.sprintId -eq $sp.id })
    $sTotal = ($ss | Measure-Object -Property points -Sum).Sum
    if (-not $sTotal) { $sTotal = 0 }
    $sDone  = ($ss | Where-Object { $_.status -eq 'DONE' } | Measure-Object -Property points -Sum).Sum
    if (-not $sDone) { $sDone = 0 }
    $lines.Add("| ``$($sp.id)`` | ``$($sp.milestoneId)`` | **$($sp.status)** | $sDone / $sTotal | $($sp.goal) |")
}

$utf8NoBom = New-Object System.Text.UTF8Encoding($false)
[System.IO.File]::WriteAllLines($boardPath, $lines, $utf8NoBom)

Write-Host "Validated $totalStories stories ($totalPoints pts). Done: $doneStories ($donePoints pts, $pctPoints%). Updated $boardPath" -ForegroundColor Green
