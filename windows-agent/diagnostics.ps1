$ErrorActionPreference = 'Stop'
$os = Get-CimInstance Win32_OperatingSystem
$pc = Get-CimInstance Win32_ComputerSystem
[pscustomobject]@{
  OS = $os.Caption
  Version = $os.Version
  Architecture = $os.OSArchitecture
  RAM_GB = [math]::Round($pc.TotalPhysicalMemory / 1GB, 2)
  SystemDrive = $os.SystemDrive
  Free_GB = [math]::Round((Get-CimInstance Win32_LogicalDisk -Filter "DeviceID='$($os.SystemDrive)'").FreeSpace / 1GB, 2)
} | ConvertTo-Json
