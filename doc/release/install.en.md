### Which file do I need?

Download only the file for your system. Each file is about 120 to 220 MB.

| System | File |
|---|---|
| Windows | [{{GAME}}-win-x86_64.zip](https://github.com/Dungeon-CampusMinden/Dungeon/releases/download/{{TAG}}/{{GAME}}-win-x86_64.zip) |
| Linux | [{{GAME}}-linux-x86_64.tar.gz](https://github.com/Dungeon-CampusMinden/Dungeon/releases/download/{{TAG}}/{{GAME}}-linux-x86_64.tar.gz) |
| macOS with Apple chip (M1, M2, M3, M4 …) | [{{GAME}}-macos-arm64.zip](https://github.com/Dungeon-CampusMinden/Dungeon/releases/download/{{TAG}}/{{GAME}}-macos-arm64.zip) |
| macOS with Intel chip | [{{GAME}}-macos-x86_64.zip](https://github.com/Dungeon-CampusMinden/Dungeon/releases/download/{{TAG}}/{{GAME}}-macos-x86_64.zip) |

You also find the files at the very bottom of this page under "Assets":

![Download list under "Assets"](https://raw.githubusercontent.com/Dungeon-CampusMinden/Dungeon/{{REF}}/doc/release/{{GAME}}/assets.png)

### Install and start

#### Windows

1. Download [{{GAME}}-win-x86_64.zip](https://github.com/Dungeon-CampusMinden/Dungeon/releases/download/{{TAG}}/{{GAME}}-win-x86_64.zip). It usually ends up in your "Downloads" folder.
2. Right-click the ZIP file and choose "Extract All…". Then click "Extract". This creates a new, normal folder.
3. Important: Do not start the game from inside the ZIP file. Files are missing there.
4. In the extracted folder, open the folder `{{GAME}}`.
5. Double-click `{{GAME}}.exe`.
6. On the first start, Windows may show "Windows protected your PC". This happens because the game is not registered with Microsoft. Click "More info", then "Run anyway".

You do not need Java on Windows. It is already included in the folder.

#### macOS

1. Download the file for your Mac: [{{GAME}}-macos-arm64.zip](https://github.com/Dungeon-CampusMinden/Dungeon/releases/download/{{TAG}}/{{GAME}}-macos-arm64.zip) for Macs with an Apple chip (M1, M2, M3, M4 …) or [{{GAME}}-macos-x86_64.zip](https://github.com/Dungeon-CampusMinden/Dungeon/releases/download/{{TAG}}/{{GAME}}-macos-x86_64.zip) for older Macs with an Intel chip. You can see which chip your Mac has in the Apple menu under "About This Mac".
2. Double-click the ZIP file in your "Downloads" folder. This creates the app `{{GAME}}`. If your browser has already extracted the file, the app is right there.
3. Drag `{{GAME}}` into the "Applications" folder and double-click it there.
4. On the first start, macOS says that `{{GAME}}` was not opened because Apple could not check it for malware. This happens because the game is not notarized by Apple. Click "Done", open "System Settings" → "Privacy & Security", scroll down and click "Open Anyway" next to the message about `{{GAME}}`. Confirm once more with "Open Anyway" and your password. After that, the game starts with a double-click.

Before macOS 15 there is a shortcut: right-click `{{GAME}}`, choose "Open" and confirm with "Open".

You do not need Java on a Mac. It is already included in the app.

If the app does not start at all, you can also use [{{GAME}}.jar](https://github.com/Dungeon-CampusMinden/Dungeon/releases/download/{{TAG}}/{{GAME}}.jar) with Java installed ([Eclipse Temurin 25](https://adoptium.net/temurin/releases/?version=25), package "JDK", the file ending in `.pkg`). Then start the game in the Terminal (Cmd + Space, type `Terminal`) with `java -jar ~/Downloads/{{GAME}}.jar` and keep the window open while you play.

#### Linux

1. Download [{{GAME}}-linux-x86_64.tar.gz](https://github.com/Dungeon-CampusMinden/Dungeon/releases/download/{{TAG}}/{{GAME}}-linux-x86_64.tar.gz).
2. Extract the file, e.g. with right-click → "Extract Here" or in a terminal with `tar -xzf {{GAME}}-linux-x86_64.tar.gz`.
3. Start `{{GAME}}/bin/{{GAME}}`, e.g. in a terminal with `./{{GAME}}/bin/{{GAME}}`.

You do not need Java on Linux. It is already included in the folder.
