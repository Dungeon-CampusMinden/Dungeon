# Dungeon Level Editor

Build your own dungeon game and send it to your players: design the level, add puzzles, dialogs, images and sounds, and export it as a game for Windows and Linux.

## Requirements

Desktop Windows or Linux (x86_64). Java does not need to be installed.

## Start

- Windows: Extract `DungeonLevelEditor-win-x86_64.zip` and start `DungeonLevelEditor/DungeonLevelEditor.exe`.
- Linux: Extract `DungeonLevelEditor-linux-x86_64.tar.gz` and start `DungeonLevelEditor/bin/DungeonLevelEditor`.

Keep the extracted folder together: the editor exports games from the files in it.

## Projects

The editor opens your last project, or a new one on the first start. Every change is saved right away. The project button at the top right lists your projects: create new ones, switch between them, rename or delete them. Drop a `.level` file onto the window to import it as a new project.

## Game name, menu and characters

The **Game Info** prefab sets the name of the game, its language and its main menu (name color, background image, music). **Available Character** prefabs choose the characters players can pick.

## Images and sounds

Drop `.png`, `.jpg` or `.wav` files onto the window, or add them with **Add Files** in the **Resources** window of the project bar. The window lists your files and the game's own by folder, searchable by name; it renames and deletes your files too, and a renamed file stays in use wherever the level uses it. Image properties, e.g. of **Show Image**, show their image: click it to choose another one. Sounds appear in the sound lists under their file name.

## Testing

**Play** starts the level from the beginning, `F4` returns to the editor.

## Export

**Export** writes the game for Windows (`.zip`) and Linux (`.tar.gz`) into the chosen folder. Send the archive to your players: they extract it and start the program named after your game. One player hosts the game, the others join over the local network.
