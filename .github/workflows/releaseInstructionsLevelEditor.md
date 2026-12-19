# Dungeon Level Editor

Build your own dungeon game and send it to your players: design the level, add puzzles, dialogs, images and sounds, and export it as a game for Windows, Linux and macOS.

## Requirements

Desktop Windows or Linux (x86_64), or a Mac with an Apple chip (M1, M2, M3, M4 …); Macs with an Intel chip are not supported. Java does not need to be installed.

## Start

- Windows: Extract `DungeonLevelEditor-win-x86_64.zip` and start `DungeonLevelEditor/DungeonLevelEditor.exe`.
- Linux: Extract `DungeonLevelEditor-linux-x86_64.tar.gz` and start `DungeonLevelEditor/bin/DungeonLevelEditor`.
- macOS: Double-click `DungeonLevelEditor-macos-arm64.zip` in your "Downloads" folder, drag the app `DungeonLevelEditor` into the "Applications" folder and double-click it there.

Keep the extracted folder (on a Mac: the app) together: the editor exports games from the files in it.

On the first start, macOS says that `DungeonLevelEditor` was not opened because Apple could not check it for malware. This happens because the editor is not notarized by Apple. Click "Done", open "System Settings" → "Privacy & Security", scroll down and click "Open Anyway" next to the message about `DungeonLevelEditor`. Confirm once more with "Open Anyway" and your password. After that, the editor starts with a double-click. Before macOS 15 there is a shortcut: right-click `DungeonLevelEditor`, choose "Open" and confirm with "Open".

## Projects

The editor opens your last project, or a new one on the first start. Every change is saved right away. The project button at the top right lists your projects: create new ones, switch between them, rename or delete them. Drop a `.level` file onto the window to import it as a new project.

The projects are stored in the folder `Dungeon Level Editor` in `%APPDATA%` on Windows, in `~/.local/share` on Linux and in `~/Library/Application Support` on macOS.

## Game name, menu and characters

The **Game Info** prefab sets the name of the game, its language and its main menu (name color, background image, music). **Available Character** prefabs choose the characters players can pick.

## Images and sounds

Drop `.png`, `.jpg` or `.wav` files onto the window, or add them with **Add Files** in the **Resources** window of the project bar. The window lists your files and the game's own by folder, searchable by name; it renames and deletes your files too, and a renamed file stays in use wherever the level uses it. Image properties, e.g. of **Show Image**, show their image: click it to choose another one. Sounds appear in the sound lists under their file name.

## Testing

**Play** starts the level from the beginning, `F4` returns to the editor.

## Export

**Export** writes the game for Windows (`.zip`), Linux (`.tar.gz`) and macOS with an Apple chip (`-macos-arm64.zip`) into the chosen folder. Send the archive to your players: they extract it and start the program named after your game. On a Mac, players double-click the archive, drag the app named after your game into the "Applications" folder and open it there. On the first start they click "Open Anyway" in "System Settings" → "Privacy & Security" just like for the editor; before macOS 15 they right-click the app, choose "Open" and confirm with "Open". One player hosts the game, the others join over the local network.
