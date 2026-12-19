**[Deutsch](#deutsch) | [English](#english)**

## <a id="deutsch"></a>Deutsch

### Worum geht es?

The Last Hour ist ein Escape-Room-Spiel zur IT-Sicherheit. Dr. Elias Mertens, Sicherheitsforscher bei Ciphera Labs, ist seit 72 Stunden verschwunden. Ihr durchsucht sein Büro, bringt seinen Computer zum Laufen und folgt seinen Nachrichten. Dabei geht es um Manipulation am Telefon und per E-Mail, Passwörter und Zugänge, verschlüsselte Hinweise und gefährliche USB-Sticks. Eine Uhr an der Wand zählt 60 Minuten herunter.

- Für: Schulklassen, Studierende und alle, die IT-Sicherheit spielerisch kennenlernen wollen
- Spieler: 1 oder 2, jeder an seinem eigenen Rechner
- Sprache: Englisch. Deutsch kann eingestellt werden: **Settings** → **Language**.
- Dauer: 60 Minuten (die Uhr läuft im Spiel mit)

![Hauptmenü von The Last Hour](https://raw.githubusercontent.com/Dungeon-CampusMinden/Dungeon/{{REF}}/doc/release/{{GAME}}/menu.png)

{{INSTALL_DE}}

### Alleine spielen

Das Spiel startet auf Englisch. In Klammern stehen die Knopfnamen der deutschen Oberfläche.

1. Starte das Spiel (siehe oben).
2. Klicke im Hauptmenü auf **Host Game** (**Spiel hosten**). Auch wenn du allein spielst, heißt der Knopf so.
3. Es erscheint eine Frage zum Datenschutz. Das Spiel funktioniert auch mit **Play without tracking** (**Ohne Tracking spielen**).
4. Gib bei **Player name** (**Spielername**) einen Namen ein und klicke auf **Confirm** (**Bestätigen**).
5. Wähle deinen Charakter. Das Spiel beginnt.

![Name eingeben](https://raw.githubusercontent.com/Dungeon-CampusMinden/Dungeon/{{REF}}/doc/release/{{GAME}}/name.png)

![Charakter wählen](https://raw.githubusercontent.com/Dungeon-CampusMinden/Dungeon/{{REF}}/doc/release/{{GAME}}/character.png)

Steuerung: Mit W, A, S, D läufst du. Mit E oder einem Mausklick sprichst du mit Figuren und benutzt Gegenstände. B öffnet das Questlog mit deinen Aufgaben, Esc das Pausemenü.

![Szene aus dem Spiel](https://raw.githubusercontent.com/Dungeon-CampusMinden/Dungeon/{{REF}}/doc/release/{{GAME}}/scene.png)

### Zu zweit spielen

Ihr braucht zwei Rechner im selben Netz, z. B. im selben WLAN. Über das Internet oder zu zweit an einem Bildschirm geht es nicht. Eine Person startet das Spiel (Host), die andere tritt bei.

Person 1 (Host):

1. Klicke auf **Host Game** (**Spiel hosten**) und starte das Spiel wie beim Alleinspielen.
2. Fragt Windows, ob das Spiel ins Netzwerk darf, klicke auf „Zugriff zulassen“. Auf dem Mac klicke bei der Frage nach eingehenden Verbindungen auf „Erlauben“.
3. Drücke im Spiel Esc und klicke auf **Client Info** (**Client Infos**). Dort steht unter „Players can connect via (port: 7777)“ die Adresse deines Rechners, z. B. `192.168.0.65`. Stehen dort mehrere Adressen, ist es meist die, die mit `192.168.`, `10.` oder `172.16.` bis `172.31.` beginnt.
4. Sage diese Adresse der anderen Person.

![Adresse des Hosts im Pausemenü unter Client Info](https://raw.githubusercontent.com/Dungeon-CampusMinden/Dungeon/{{REF}}/doc/release/{{GAME}}/ip.png)

Person 2:

1. Klicke im Hauptmenü auf **Join Game** (**Spiel beitreten**).
2. Gib bei **Player name** (**Spielername**) einen eigenen Namen ein.
3. Ersetze bei **Server address** (**Serveradresse**) die vorgegebene `127.0.0.1` durch die Adresse des Hosts. Bei **Port** bleibt `7777` stehen.
4. Klicke auf **Confirm** (**Bestätigen**) und wähle deinen Charakter.

![Fenster zum Beitreten](https://raw.githubusercontent.com/Dungeon-CampusMinden/Dungeon/{{REF}}/doc/release/{{GAME}}/join.png)

### Weiterspielen

Das Spiel speichert an wichtigen Stellen automatisch. Beim nächsten Start klickt ihr im Hauptmenü auf **Continue** (**Fortsetzen**). Der Spielstand liegt nur auf dem Rechner des Hosts, als Datei `the-last-hour-save.json` im Ordner, aus dem das Spiel gestartet wurde (unter Windows im entpackten Ordner `TheLastHour`). Die Mac-App speichert ihn in `~/Library/Application Support/TheLastHour`. Wer weiterspielen will, hostet also wieder vom selben Rechner. **Host Game** (**Spiel hosten**) startet neu und überschreibt den Spielstand; das Spiel fragt vorher nach.

### Hilfe bei Problemen

- **Ich komme nicht weiter.** Das Questlog (B) zeigt, was als Nächstes zu tun ist.
- **Windows blockiert das Spiel.** Klicke auf „Weitere Informationen“ und dann auf „Trotzdem ausführen“.
- **Das Spiel startet unter Windows nicht oder meldet fehlende Dateien.** Du hast es wahrscheinlich aus der ZIP-Datei heraus gestartet. Entpacke die ZIP-Datei zuerst mit „Alle extrahieren…“.
- **macOS öffnet das Spiel nicht.** Öffne „Systemeinstellungen“ → „Datenschutz & Sicherheit“ und klicke bei der Meldung zum Spiel auf „Dennoch öffnen“ (siehe macOS).
- **Person 2 findet den Host nicht („Connection refused“ bzw. „Verbindung abgelehnt“).** Prüft, ob beide im selben WLAN sind und ob die Adresse genau stimmt. Hat die Firewall des Hosts den Zugriff blockiert, erlaubt ihn in den Firewall-Einstellungen. Manche WLANs in Hochschulen oder Hotels verbieten Verbindungen zwischen Geräten; nutzt dann z. B. den Hotspot eines Handys.

Etwas anderes funktioniert nicht? Melde es unter [Issues](https://github.com/Dungeon-CampusMinden/Dungeon/issues).

---

## <a id="english"></a>English

### What is it about?

The Last Hour is an escape room game about cybersecurity. Dr. Elias Mertens, security researcher at Ciphera Labs, has been missing for 72 hours. You search his office, get his computer running and follow his messages. Along the way you deal with manipulation by phone and e-mail, passwords and access, encoded clues and dangerous USB sticks. A clock on the wall counts down 60 minutes.

- For: school classes, students and anyone who wants to learn about cybersecurity through play
- Players: 1 or 2, each on their own computer
- Language: English. German can be selected: **Settings** → **Language**.
- Duration: 60 minutes (the clock runs in the game)

![Main menu of The Last Hour](https://raw.githubusercontent.com/Dungeon-CampusMinden/Dungeon/{{REF}}/doc/release/{{GAME}}/menu.png)

{{INSTALL_EN}}

### Play alone

1. Start the game (see above).
2. In the main menu, click **Host Game**. Even when you play alone, the button has this name.
3. A question about privacy appears. The game also works with **Play without tracking**.
4. Enter a name under **Player name** and click **Confirm**.
5. Choose your character. The game begins.

![Entering a name](https://raw.githubusercontent.com/Dungeon-CampusMinden/Dungeon/{{REF}}/doc/release/{{GAME}}/name.png)

![Choosing a character](https://raw.githubusercontent.com/Dungeon-CampusMinden/Dungeon/{{REF}}/doc/release/{{GAME}}/character.png)

Controls: Walk with W, A, S, D. Press E or click to talk to characters and use objects. B opens the quest log with your tasks, Esc the pause menu.

![Scene from the game](https://raw.githubusercontent.com/Dungeon-CampusMinden/Dungeon/{{REF}}/doc/release/{{GAME}}/scene.png)

### Play together

You need two computers in the same network, e.g. the same Wi-Fi. Playing over the internet or on one shared screen is not possible. One person starts the game (host), the other joins.

Person 1 (host):

1. Click **Host Game** and start the game as when playing alone.
2. If Windows asks whether the game may use the network, click "Allow access". On a Mac, click "Allow" when asked about incoming connections.
3. In the game, press Esc and click **Client Info**. Under "Players can connect via (port: 7777)" you see the address of your computer, e.g. `192.168.0.65`. If there are several addresses, it is usually the one starting with `192.168.`, `10.` or `172.16.` to `172.31.`.
4. Tell the other person this address.

![Address of the host in the pause menu under Client Info](https://raw.githubusercontent.com/Dungeon-CampusMinden/Dungeon/{{REF}}/doc/release/{{GAME}}/ip.png)

Person 2:

1. In the main menu, click **Join Game**.
2. Enter your own name under **Player name**.
3. Under **Server address**, replace the preset `127.0.0.1` with the address of the host. Leave **Port** at `7777`.
4. Click **Confirm** and choose your character.

![Window for joining](https://raw.githubusercontent.com/Dungeon-CampusMinden/Dungeon/{{REF}}/doc/release/{{GAME}}/join.png)

### Continue later

The game saves automatically at important points. Next time, click **Continue** in the main menu. The save is stored only on the host's computer, as the file `the-last-hour-save.json` in the folder the game was started from (on Windows in the extracted folder `TheLastHour`). The Mac app keeps it in `~/Library/Application Support/TheLastHour`. So to continue, host again from the same computer. **Host Game** starts over and overwrites the save; the game asks first.

### Help with problems

- **I am stuck.** The quest log (B) shows what to do next.
- **Windows blocks the game.** Click "More info", then "Run anyway".
- **The game does not start on Windows or reports missing files.** You probably started it from inside the ZIP file. Extract the ZIP file first with "Extract All…".
- **macOS does not open the game.** Open "System Settings" → "Privacy & Security" and click "Open Anyway" next to the message about the game (see macOS).
- **Person 2 cannot find the host ("Connection refused").** Check that both are on the same Wi-Fi and that the address is exactly right. If the host's firewall blocked the access, allow it in the firewall settings. Some Wi-Fi networks at universities or hotels block connections between devices; then use e.g. a phone's hotspot.

Something else does not work? Report it under [Issues](https://github.com/Dungeon-CampusMinden/Dungeon/issues).
