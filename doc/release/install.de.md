### Welche Datei brauche ich?

Lade nur die Datei für dein System herunter. Jede Datei ist etwa 120 bis 220 MB groß.

| System | Datei |
|---|---|
| Windows | [{{GAME}}-win-x86_64.zip](https://github.com/Dungeon-CampusMinden/Dungeon/releases/download/{{TAG}}/{{GAME}}-win-x86_64.zip) |
| Linux | [{{GAME}}-linux-x86_64.tar.gz](https://github.com/Dungeon-CampusMinden/Dungeon/releases/download/{{TAG}}/{{GAME}}-linux-x86_64.tar.gz) |
| macOS mit Apple-Chip (M1, M2, M3, M4 …) | [{{GAME}}-macos-arm64.zip](https://github.com/Dungeon-CampusMinden/Dungeon/releases/download/{{TAG}}/{{GAME}}-macos-arm64.zip) |
| macOS mit Intel-Chip | [{{GAME}}-macos-x86_64.zip](https://github.com/Dungeon-CampusMinden/Dungeon/releases/download/{{TAG}}/{{GAME}}-macos-x86_64.zip) |

Die Dateien stehen auch ganz unten auf dieser Seite unter „Assets“:

![Download-Liste unter „Assets“](https://raw.githubusercontent.com/Dungeon-CampusMinden/Dungeon/{{REF}}/doc/release/{{GAME}}/assets.png)

### Installieren und starten

#### Windows

1. Lade [{{GAME}}-win-x86_64.zip](https://github.com/Dungeon-CampusMinden/Dungeon/releases/download/{{TAG}}/{{GAME}}-win-x86_64.zip) herunter. Die Datei landet meist im Ordner „Downloads“.
2. Klicke mit der rechten Maustaste auf die ZIP-Datei und wähle „Alle extrahieren…“. Klicke im Fenster danach auf „Extrahieren“. Es entsteht ein neuer, normaler Ordner.
3. Wichtig: Starte das Spiel nicht direkt aus der ZIP-Datei. Dort fehlen ihm Dateien.
4. Öffne im entpackten Ordner den Ordner `{{GAME}}`.
5. Doppelklicke auf `{{GAME}}.exe`.
6. Beim ersten Start zeigt Windows vielleicht „Der Computer wurde durch Windows geschützt“. Das liegt daran, dass das Spiel nicht bei Microsoft registriert ist. Klicke auf „Weitere Informationen“ und dann auf „Trotzdem ausführen“.

Java brauchst du unter Windows nicht. Es ist schon im Ordner enthalten.

#### macOS

1. Lade die Datei für deinen Mac herunter: [{{GAME}}-macos-arm64.zip](https://github.com/Dungeon-CampusMinden/Dungeon/releases/download/{{TAG}}/{{GAME}}-macos-arm64.zip) für Macs mit Apple-Chip (M1, M2, M3, M4 …) oder [{{GAME}}-macos-x86_64.zip](https://github.com/Dungeon-CampusMinden/Dungeon/releases/download/{{TAG}}/{{GAME}}-macos-x86_64.zip) für ältere Macs mit Intel-Chip. Welchen Chip dein Mac hat, steht im Apple-Menü unter „Über diesen Mac“.
2. Doppelklicke die ZIP-Datei im Ordner „Downloads“. Es entsteht die App `{{GAME}}`. Hat dein Browser die Datei schon entpackt, liegt die App direkt dort.
3. Ziehe `{{GAME}}` in den Ordner „Programme“ und doppelklicke sie dort.
4. Beim ersten Start meldet macOS, dass `{{GAME}}` nicht geöffnet wurde, weil Apple es nicht auf Schadsoftware prüfen konnte. Das liegt daran, dass das Spiel nicht von Apple notarisiert ist. Klicke auf „Fertig“, öffne „Systemeinstellungen“ → „Datenschutz & Sicherheit“, scrolle nach unten und klicke bei der Meldung zu `{{GAME}}` auf „Dennoch öffnen“. Bestätige noch einmal mit „Dennoch öffnen“ und deinem Passwort. Danach startet das Spiel mit einem Doppelklick.

Vor macOS 15 geht es kürzer: Klicke mit der rechten Maustaste auf `{{GAME}}`, wähle „Öffnen“ und bestätige mit „Öffnen“.

Java brauchst du auf dem Mac nicht. Es ist schon in der App enthalten.

Startet die App gar nicht, geht es auch mit [{{GAME}}.jar](https://github.com/Dungeon-CampusMinden/Dungeon/releases/download/{{TAG}}/{{GAME}}.jar) und einem installierten Java ([Eclipse Temurin 25](https://adoptium.net/de/temurin/releases/?version=25), Paket „JDK“, Datei mit der Endung `.pkg`). Starte das Spiel dann im Terminal (Cmd + Leertaste, `Terminal` tippen) mit `java -jar ~/Downloads/{{GAME}}.jar` und lass das Fenster offen, solange du spielst.

#### Linux

1. Lade [{{GAME}}-linux-x86_64.tar.gz](https://github.com/Dungeon-CampusMinden/Dungeon/releases/download/{{TAG}}/{{GAME}}-linux-x86_64.tar.gz) herunter.
2. Entpacke die Datei, z. B. mit Rechtsklick → „Hier entpacken“ oder im Terminal mit `tar -xzf {{GAME}}-linux-x86_64.tar.gz`.
3. Starte `{{GAME}}/bin/{{GAME}}`, z. B. im Terminal mit `./{{GAME}}/bin/{{GAME}}`.

Java brauchst du unter Linux nicht. Es ist schon im Ordner enthalten.
