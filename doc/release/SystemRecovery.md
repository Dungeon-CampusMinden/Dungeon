**[Deutsch](#deutsch) | [English](#english)**

## <a id="deutsch"></a>Deutsch

### Worum geht es?

System Recovery ist ein Escape-Room-Spiel über Arrays in Java. Du wachst als KI-Agent in einer beschädigten Anlage auf und sollst die ausgefallenen Systeme wieder hochfahren. Dazu schreibst du echten Java-Code in Terminals im Spiel, und dein Code verändert die Anlage. Nach einer Stunde beginnt die Systemlöschung.

- Für: Studierende in Programmieren 1 und alle, die die Grundlagen von Java kennen
- Spieler: 1 (siehe „Zu zweit spielen“)
- Sprache: Deutsch. Englisch kann eingestellt werden.
- Dauer: 60 Minuten (die Uhr läuft im Spiel mit)

![Hauptmenü von System Recovery](https://raw.githubusercontent.com/Dungeon-CampusMinden/Dungeon/{{REF}}/doc/release/{{GAME}}/menu.png)

{{INSTALL_DE}}

### Alleine spielen

1. Starte das Spiel (siehe oben).
2. Klicke im Hauptmenü auf **Spiel starten**.
3. Es erscheint eine Frage zum Datenschutz. Das Spiel funktioniert auch mit **Ohne Tracking spielen**.
4. Gib bei **Spielername** einen Namen ein und klicke auf **Bestätigen**.
5. Wähle deinen Charakter. Das Spiel beginnt.

![Name eingeben](https://raw.githubusercontent.com/Dungeon-CampusMinden/Dungeon/{{REF}}/doc/release/{{GAME}}/name.png)

Steuerung: Mit W, A, S, D läufst du. Mit E oder einem Mausklick benutzt du Terminals und Gegenstände. B öffnet das Questlog mit deinen Aufgaben, Esc das Pausemenü. Die Sprache stellst du unter **Einstellungen** → **Sprache** um.

![Szene aus dem Spiel](https://raw.githubusercontent.com/Dungeon-CampusMinden/Dungeon/{{REF}}/doc/release/{{GAME}}/scene.png)

### Zu zweit spielen

In dieser Version spielt eine Person an einem Rechner. Das Beitreten über das Netzwerk ist abgeschaltet, deshalb fehlt im Hauptmenü der Knopf **Spiel beitreten**. Wer zu zweit spielen möchte, setzt sich gemeinsam an einen Rechner und löst die Aufgaben zusammen; eine Person steuert.

### Weiterspielen

Das Spiel speichert an Kontrollpunkten automatisch. Beim nächsten Start klickst du im Hauptmenü auf **Fortsetzen** und spielst mit der Zeit weiter, die noch übrig war. Der Spielstand liegt als Datei `system-recovery-save.json` im Ordner, aus dem das Spiel gestartet wurde (unter Windows im entpackten Ordner `SystemRecovery`). Die Mac-App speichert ihn in `~/Library/Application Support/SystemRecovery`. **Spiel starten** beginnt neu und überschreibt den Spielstand; das Spiel fragt vorher nach.

### Hilfe bei Problemen

- **Ich komme nicht weiter.** Geh zum Telefon. Es gibt dir zu jedem Schritt bis zu vier Hinweise, vom ersten Tipp bis zur Lösung. Das Questlog (B) zeigt die aktuelle Aufgabe.
- **Windows blockiert das Spiel.** Klicke auf „Weitere Informationen“ und dann auf „Trotzdem ausführen“.
- **Das Spiel startet unter Windows nicht oder meldet fehlende Dateien.** Du hast es wahrscheinlich aus der ZIP-Datei heraus gestartet. Entpacke die ZIP-Datei zuerst mit „Alle extrahieren…“.
- **macOS öffnet das Spiel nicht.** Öffne „Systemeinstellungen“ → „Datenschutz & Sicherheit“ und klicke bei der Meldung zum Spiel auf „Dennoch öffnen“ (siehe macOS).

Etwas anderes funktioniert nicht? Melde es unter [Issues](https://github.com/Dungeon-CampusMinden/Dungeon/issues).

---

## <a id="english"></a>English

### What is it about?

System Recovery is an escape room game about arrays in Java. You wake up as an AI agent in a damaged facility and have to bring the failed systems back online. To do so, you write real Java code into terminals in the game, and your code changes the facility. After one hour, the system wipe begins.

- For: students in Programming 1 and anyone who knows the basics of Java
- Players: 1 (see "Play together")
- Language: German. English can be selected.
- Duration: 60 minutes (the clock runs in the game)

![Main menu of System Recovery](https://raw.githubusercontent.com/Dungeon-CampusMinden/Dungeon/{{REF}}/doc/release/{{GAME}}/menu.png)

{{INSTALL_EN}}

### Play alone

The game starts in German. The button names in brackets are the ones of the English interface (**Einstellungen** → **Sprache**, in English **Settings** → **Language**).

1. Start the game (see above).
2. In the main menu, click **Spiel starten** (**Start Game**).
3. A question about privacy appears. The game also works with **Ohne Tracking spielen** (**Play without tracking**).
4. Enter a name under **Spielername** (**Player name**) and click **Bestätigen** (**Confirm**).
5. Choose your character. The game begins.

![Entering a name](https://raw.githubusercontent.com/Dungeon-CampusMinden/Dungeon/{{REF}}/doc/release/{{GAME}}/name.png)

Controls: Walk with W, A, S, D. Press E or click to use terminals and objects. B opens the quest log with your tasks, Esc the pause menu.

![Scene from the game](https://raw.githubusercontent.com/Dungeon-CampusMinden/Dungeon/{{REF}}/doc/release/{{GAME}}/scene.png)

### Play together

In this version, one person plays on one computer. Joining over the network is switched off, so the main menu has no **Spiel beitreten** (**Join Game**) button. If you want to play as a pair, sit together at one computer and solve the tasks together; one person controls the game.

### Continue later

The game saves automatically at checkpoints. Next time, click **Fortsetzen** (**Continue**) in the main menu to resume with the time that was left. The save is stored as the file `system-recovery-save.json` in the folder the game was started from (on Windows in the extracted folder `SystemRecovery`). The Mac app keeps it in `~/Library/Application Support/SystemRecovery`. **Spiel starten** (**Start Game**) starts over and overwrites the save; the game asks first.

### Help with problems

- **I am stuck.** Go to the telephone. It gives you up to four hints for every step, from a first tip to the solution. The quest log (B) shows the current task.
- **Windows blocks the game.** Click "More info", then "Run anyway".
- **The game does not start on Windows or reports missing files.** You probably started it from inside the ZIP file. Extract the ZIP file first with "Extract All…".
- **macOS does not open the game.** Open "System Settings" → "Privacy & Security" and click "Open Anyway" next to the message about the game (see macOS).

Something else does not work? Report it under [Issues](https://github.com/Dungeon-CampusMinden/Dungeon/issues).
