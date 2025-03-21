[Setup]
AppName=Lehrerplanungstool
AppVersion=1.0
DefaultDirName={pf}\IGS-Landstuhl\Lehrerplanungstool
DefaultGroupName=IGS-Landstuhl
OutputDir=.
OutputBaseFilename=LehrerplanungstoolInstaller
Compression=lzma
SolidCompression=yes

[Files]
Source: "Lehrerplanungstool-v1.0.jar"; DestDir: "{app}"; Flags: ignoreversion
Source: "jre\*"; DestDir: "{app}\jre"; Flags: recursesubdirs createallsubdirs
Source: "start.bat"; DestDir: "{app}"; Flags: ignoreversion

[Icons]
Name: "{group}\Lehrerplanungstool"; Filename: "{app}\start.bat"
Name: "{commondesktop}\Lehrerplanungstool"; Filename: "{app}\start.bat"

[Run]
Filename: "{app}\start.bat";Description: "Lehrerplanungstool ausführen"; Parameters: ""; WorkingDir: "{app}"; Flags: postinstall nowait
