**[Deutsch](#deutsch) | [English](#english)**

## <a id="deutsch"></a>Deutsch

### Worum geht es?

Das Erbe der Seelenweber ist ein Fantasy-Escape-Room-Spiel über die ersten Schritte beim Programmieren. Meister Valerius ist verschwunden, in seiner Schmiede ist nur noch der Steingolem Nox. Ihr weckt Nox auf, steuert ihn durch den Keller, bringt ihm in der Werkstatt neue Tricks bei und führt ihn durch das Labyrinth der Entscheidungen. Dabei geht es um Variablen, Schleifen, Methoden und Bedingungen.

- Für: Studierende im ersten Semester und alle, die mit dem Programmieren anfangen
- Spieler: 1 oder 2, jeder an seinem eigenen Rechner
- Sprache: Deutsch. Englisch kann eingestellt werden.
- Dauer: etwa 60 bis 65 Minuten

![Hauptmenü von Das Erbe der Seelenweber](https://raw.githubusercontent.com/Dungeon-CampusMinden/Dungeon/{{REF}}/doc/release/{{GAME}}/menu.png)

{{INSTALL_DE}}

### Alleine spielen

1. Starte das Spiel (siehe oben).
2. Klicke im Hauptmenü auf **Spiel hosten**. Auch wenn du allein spielst, heißt der Knopf so.
3. Es erscheint eine Frage zum Datenschutz. Das Spiel funktioniert auch mit **Ohne Tracking spielen**.
4. Gib bei **Spielername** einen Namen ein und klicke auf **Bestätigen**. Das Spiel beginnt.

![Name eingeben](https://raw.githubusercontent.com/Dungeon-CampusMinden/Dungeon/{{REF}}/doc/release/{{GAME}}/name.png)

Steuerung: Mit W, A, S, D läufst du. Mit E oder einem Mausklick sprichst du mit Figuren und benutzt Gegenstände. B öffnet das Questlog mit deinen Aufgaben, Esc das Pausemenü. Die Sprache stellst du unter **Einstellungen** → **Sprache** um.

![Szene aus dem Spiel](https://raw.githubusercontent.com/Dungeon-CampusMinden/Dungeon/{{REF}}/doc/release/{{GAME}}/scene.png)

### Zu zweit spielen

Ihr braucht zwei Rechner im selben Netz, z. B. im selben WLAN. Über das Internet oder zu zweit an einem Bildschirm geht es nicht. Eine Person startet das Spiel (Host), die andere tritt bei.

Person 1 (Host):

1. Klicke auf **Spiel hosten** und starte das Spiel wie beim Alleinspielen.
2. Fragt Windows, ob das Spiel ins Netzwerk darf, klicke auf „Zugriff zulassen“. Auf dem Mac klicke bei der Frage nach eingehenden Verbindungen auf „Erlauben“.
3. Drücke im Spiel Esc und klicke auf **Client Infos**. Dort steht unter „Spieler können sich verbinden über (Port: 7777)“ die Adresse deines Rechners, z. B. `192.168.0.65`. Stehen dort mehrere Adressen, ist es meist die, die mit `192.168.`, `10.` oder `172.16.` bis `172.31.` beginnt.
4. Sage diese Adresse der anderen Person.

![Adresse des Hosts im Pausemenü unter Client Infos](https://raw.githubusercontent.com/Dungeon-CampusMinden/Dungeon/{{REF}}/doc/release/{{GAME}}/ip.png)

Person 2:

1. Klicke im Hauptmenü auf **Spiel beitreten**.
2. Gib bei **Spielername** einen eigenen Namen ein.
3. Ersetze bei **Serveradresse** die vorgegebene `127.0.0.1` durch die Adresse des Hosts. Bei **Port** bleibt `7777` stehen.
4. Klicke auf **Bestätigen**.

![Fenster zum Beitreten](https://raw.githubusercontent.com/Dungeon-CampusMinden/Dungeon/{{REF}}/doc/release/{{GAME}}/join.png)

### Weiterspielen

Das Spiel speichert zu Beginn der Akte II, III und IV automatisch. Beim nächsten Start klickt ihr im Hauptmenü auf **Fortsetzen** und macht am Anfang des gespeicherten Akts weiter. Der Spielstand liegt nur auf dem Rechner des Hosts, als Datei `soulweaver-save.json` im Ordner, aus dem das Spiel gestartet wurde (unter Windows im entpackten Ordner `Soulweaver`). Die Mac-App speichert ihn in `~/Library/Application Support/Soulweaver`. Wer weiterspielen will, hostet also wieder vom selben Rechner. **Spiel hosten** startet neu und überschreibt den Spielstand; das Spiel fragt vorher nach.

### Hilfe bei Problemen

- **Ich komme nicht weiter.** Zu jeder Aufgabe könnt ihr im Spiel Hinweise freischalten, Schritt für Schritt bis zur Lösung. Das Questlog (B) zeigt die aktuelle Aufgabe.
- **Windows blockiert das Spiel.** Klicke auf „Weitere Informationen“ und dann auf „Trotzdem ausführen“.
- **Das Spiel startet unter Windows nicht oder meldet fehlende Dateien.** Du hast es wahrscheinlich aus der ZIP-Datei heraus gestartet. Entpacke die ZIP-Datei zuerst mit „Alle extrahieren…“.
- **macOS öffnet das Spiel nicht.** Öffne „Systemeinstellungen“ → „Datenschutz & Sicherheit“ und klicke bei der Meldung zum Spiel auf „Dennoch öffnen“ (siehe macOS).
- **Person 2 findet den Host nicht („Verbindung abgelehnt“).** Prüft, ob beide im selben WLAN sind und ob die Adresse genau stimmt. Hat die Firewall des Hosts den Zugriff blockiert, erlaubt ihn in den Firewall-Einstellungen. Manche WLANs in Hochschulen oder Hotels verbieten Verbindungen zwischen Geräten; nutzt dann z. B. den Hotspot eines Handys.

Etwas anderes funktioniert nicht? Melde es unter [Issues](https://github.com/Dungeon-CampusMinden/Dungeon/issues).

---

## <a id="english"></a>English

### What is it about?

The Soulweavers' Legacy (Das Erbe der Seelenweber) is a fantasy escape room game about the first steps in programming. Master Valerius has disappeared, and only the stone golem Nox is left in his forge. You wake Nox up, steer him through the cellar, teach him new tricks in the workshop and lead him through the labyrinth of decisions. Along the way you deal with variables, loops, methods and conditions.

- For: first-semester students and anyone who is starting to program
- Players: 1 or 2, each on their own computer
- Language: German. English can be selected.
- Duration: about 60 to 65 minutes

![Main menu of The Soulweavers' Legacy](https://raw.githubusercontent.com/Dungeon-CampusMinden/Dungeon/{{REF}}/doc/release/{{GAME}}/menu.png)

{{INSTALL_EN}}

### Play alone

The game starts in German. The button names in brackets are the ones of the English interface (**Einstellungen** → **Sprache**, in English **Settings** → **Language**).

1. Start the game (see above).
2. In the main menu, click **Spiel hosten** (**Host Game**). Even when you play alone, the button has this name.
3. A question about privacy appears. The game also works with **Ohne Tracking spielen** (**Play without tracking**).
4. Enter a name under **Spielername** (**Player name**) and click **Bestätigen** (**Confirm**). The game begins.

![Entering a name](https://raw.githubusercontent.com/Dungeon-CampusMinden/Dungeon/{{REF}}/doc/release/{{GAME}}/name.png)

Controls: Walk with W, A, S, D. Press E or click to talk to characters and use objects. B opens the quest log with your tasks, Esc the pause menu.

![Scene from the game](https://raw.githubusercontent.com/Dungeon-CampusMinden/Dungeon/{{REF}}/doc/release/{{GAME}}/scene.png)

### Play together

You need two computers in the same network, e.g. the same Wi-Fi. Playing over the internet or on one shared screen is not possible. One person starts the game (host), the other joins.

Person 1 (host):

1. Click **Spiel hosten** (**Host Game**) and start the game as when playing alone.
2. If Windows asks whether the game may use the network, click "Allow access". On a Mac, click "Allow" when asked about incoming connections.
3. In the game, press Esc and click **Client Infos** (**Client Info**). Under "Spieler können sich verbinden über (Port: 7777)" ("Players can connect via (port: 7777)") you see the address of your computer, e.g. `192.168.0.65`. If there are several addresses, it is usually the one starting with `192.168.`, `10.` or `172.16.` to `172.31.`.
4. Tell the other person this address.

![Address of the host in the pause menu under Client Infos](https://raw.githubusercontent.com/Dungeon-CampusMinden/Dungeon/{{REF}}/doc/release/{{GAME}}/ip.png)

Person 2:

1. In the main menu, click **Spiel beitreten** (**Join Game**).
2. Enter your own name under **Spielername** (**Player name**).
3. Under **Serveradresse** (**Server address**), replace the preset `127.0.0.1` with the address of the host. Leave **Port** at `7777`.
4. Click **Bestätigen** (**Confirm**).

![Window for joining](https://raw.githubusercontent.com/Dungeon-CampusMinden/Dungeon/{{REF}}/doc/release/{{GAME}}/join.png)

### Continue later

The game saves automatically at the start of acts II, III and IV. Next time, click **Fortsetzen** (**Continue**) in the main menu to resume at the start of the saved act. The save is stored only on the host's computer, as the file `soulweaver-save.json` in the folder the game was started from (on Windows in the extracted folder `Soulweaver`). The Mac app keeps it in `~/Library/Application Support/Soulweaver`. So to continue, host again from the same computer. **Spiel hosten** (**Host Game**) starts over and overwrites the save; the game asks first.

### Help with problems

- **I am stuck.** For every task you can unlock hints in the game, step by step up to the solution. The quest log (B) shows the current task.
- **Windows blocks the game.** Click "More info", then "Run anyway".
- **The game does not start on Windows or reports missing files.** You probably started it from inside the ZIP file. Extract the ZIP file first with "Extract All…".
- **macOS does not open the game.** Open "System Settings" → "Privacy & Security" and click "Open Anyway" next to the message about the game (see macOS).
- **Person 2 cannot find the host ("Verbindung abgelehnt", "Connection refused").** Check that both are on the same Wi-Fi and that the address is exactly right. If the host's firewall blocked the access, allow it in the firewall settings. Some Wi-Fi networks at universities or hotels block connections between devices; then use e.g. a phone's hotspot.

Something else does not work? Report it under [Issues](https://github.com/Dungeon-CampusMinden/Dungeon/issues).
