# Exports agile/backlog.json into a Jira-compatible CSV import file (Windows PowerShell 5.1)
$ErrorActionPreference = 'Stop'

$scriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$agileDir  = Split-Path -Parent $scriptDir
$jsonPath  = Join-Path $agileDir 'backlog.json'
$csvPath   = Join-Path $agileDir 'jira-import-wos-v1.0.csv'

$data = Get-Content -Path $jsonPath -Raw -Encoding UTF8 | ConvertFrom-Json

$rows = New-Object System.Collections.Generic.List[object]

foreach ($e in $data.epics) {
    $rows.Add([PSCustomObject]@{
        'Issue Type'   = 'Epic'
        'Issue Key'    = $e.id
        'Summary'      = "$($e.id): $($e.name)"
        'Epic Name'    = $e.name
        'Epic Link'    = ''
        'Priority'     = $e.priority
        'Story Points' = ''
        'Status'       = 'To Do'
        'Sprint'       = ''
        'Labels'       = "milestone-$($e.milestoneId)"
        'Description'  = "WarehouseOS Epic $($e.id) ($($e.name)) targeting $($e.milestoneId)."
    })
}

foreach ($s in $data.stories) {
    $jiraStatus = switch ($s.status) {
        'DONE'        { 'Done' }
        'IN_PROGRESS' { 'In Progress' }
        'IN_REVIEW'   { 'In Review' }
        'BLOCKED'     { 'Blocked' }
        'READY'       { 'To Do' }
        default       { 'Backlog' }
    }
    $deps = if ($s.dependsOn -and $s.dependsOn.Count -gt 0) { $s.dependsOn -join ', ' } else { 'None' }
    $rows.Add([PSCustomObject]@{
        'Issue Type'   = 'Story'
        'Issue Key'    = $s.id
        'Summary'      = "[$($s.id)] $($s.title)"
        'Epic Name'    = ''
        'Epic Link'    = $s.epicId
        'Priority'     = $s.priority
        'Story Points' = $s.points
        'Status'       = $jiraStatus
        'Sprint'       = $s.sprintId
        'Labels'       = "milestone-$($s.milestoneId) role-$($s.ownerRole -replace '[^a-zA-Z0-9]+','-')"
        'Description'  = "Owner Role: $($s.ownerRole)`nDependencies: $deps`nNotes: $($s.notes)"
    })
}

$rows | Export-Csv -Path $csvPath -NoTypeInformation -Encoding UTF8
Write-Host "Exported $($rows.Count) rows ($($data.epics.Count) epics + $($data.stories.Count) stories) to $csvPath" -ForegroundColor Green
