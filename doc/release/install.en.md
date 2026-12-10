### Which file do I need?

Download only the file for your system. Each file is about 120 to 210 MB.

| System | File |
|---|---|
| Windows | [{{GAME}}-win-x86_64.zip](https://github.com/Dungeon-CampusMinden/Dungeon/releases/download/{{TAG}}/{{GAME}}-win-x86_64.zip) |
| Linux | [{{GAME}}-linux-x86_64.tar.gz](https://github.com/Dungeon-CampusMinden/Dungeon/releases/download/{{TAG}}/{{GAME}}-linux-x86_64.tar.gz) |
| macOS | install Java first (see below), then [{{GAME}}.jar](https://github.com/Dungeon-CampusMinden/Dungeon/releases/download/{{TAG}}/{{GAME}}.jar) |

You also find the files at the very bottom of this page under "Assets":

![Download list with the files for Windows, Linux and macOS marked](https://raw.githubusercontent.com/Dungeon-CampusMinden/Dungeon/{{TAG}}/doc/release/{{GAME}}/assets.png)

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

There is no ready-made app for macOS. The game runs with Java, a free program that you install once.

1. Open the page [Eclipse Temurin 25 at Adoptium](https://adoptium.net/temurin/releases/?version=25).
2. Choose "macOS" as the operating system and "JDK" as the package. For the architecture, choose "aarch64" for Macs with an Apple chip (M1, M2, M3, M4 …) or "x64" for older Macs with an Intel chip. You can see which chip your Mac has in the Apple menu under "About This Mac".
3. Download the file ending in `.pkg`, double-click it and follow the installer.
4. Download [{{GAME}}.jar](https://github.com/Dungeon-CampusMinden/Dungeon/releases/download/{{TAG}}/{{GAME}}.jar).
5. Double-click `{{GAME}}.jar`.
6. If macOS says the file cannot be opened because it is from an unidentified developer: Right-click `{{GAME}}.jar`, choose "Open" and confirm with "Open". If there is no such button, open "System Settings" → "Privacy & Security", scroll down and click "Open Anyway" next to the message about `{{GAME}}.jar`.

If the game does not start with a double-click at all, use the Terminal (a window where you type commands):

1. Press Cmd + Space, type `Terminal` and press Return.
2. Type the following command and press Return. It starts the game from your "Downloads" folder:

   ```sh
   java -jar ~/Downloads/{{GAME}}.jar
   ```

3. Keep the Terminal window open while you play.

#### Linux

1. Download [{{GAME}}-linux-x86_64.tar.gz](https://github.com/Dungeon-CampusMinden/Dungeon/releases/download/{{TAG}}/{{GAME}}-linux-x86_64.tar.gz).
2. Extract the file, e.g. with right-click → "Extract Here" or in a terminal with `tar -xzf {{GAME}}-linux-x86_64.tar.gz`.
3. Start `{{GAME}}/bin/{{GAME}}`, e.g. in a terminal with `./{{GAME}}/bin/{{GAME}}`.

You do not need Java on Linux. It is already included in the folder.
