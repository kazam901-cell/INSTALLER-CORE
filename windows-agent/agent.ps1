[CmdletBinding()]
param([ValidateSet('Diagnostics','LicenseStatus')][string]$Action = 'Diagnostics')
$ErrorActionPreference = 'Stop'
switch ($Action) {
    'Diagnostics' { & (Join-Path $PSScriptRoot 'diagnostics.ps1') }
    'LicenseStatus' {
        Get-CimInstance SoftwareLicensingProduct |
            Where-Object { $_.PartialProductKey } |
            Select-Object Name, Description, LicenseStatus |
            ConvertTo-Json
    }
}
