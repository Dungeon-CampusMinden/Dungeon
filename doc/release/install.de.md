### Welche Datei brauche ich?

Lade nur die Datei für dein System herunter. Jede Datei ist etwa 120 bis 210 MB groß.

| System | Datei |
|---|---|
| Windows | [{{GAME}}-win-x86_64.zip](https://github.com/Dungeon-CampusMinden/Dungeon/releases/download/{{TAG}}/{{GAME}}-win-x86_64.zip) |
| Linux | [{{GAME}}-linux-x86_64.tar.gz](https://github.com/Dungeon-CampusMinden/Dungeon/releases/download/{{TAG}}/{{GAME}}-linux-x86_64.tar.gz) |
| macOS | zuerst Java installieren (siehe unten), dann [{{GAME}}.jar](https://github.com/Dungeon-CampusMinden/Dungeon/releases/download/{{TAG}}/{{GAME}}.jar) |

Die Dateien stehen auch ganz unten auf dieser Seite unter „Assets“:

![Download-Liste mit markierten Dateien für Windows, Linux und macOS](https://raw.githubusercontent.com/Dungeon-CampusMinden/Dungeon/{{TAG}}/doc/release/{{GAME}}/assets.png)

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

Für macOS gibt es keine fertige App. Das Spiel läuft mit Java, einem kostenlosen Programm, das du einmal installierst.

1. Öffne die Seite [Eclipse Temurin 25 bei Adoptium](https://adoptium.net/de/temurin/releases/?version=25).
2. Wähle als Betriebssystem „macOS“ und als Paket „JDK“. Bei der Architektur wählst du „aarch64“ für Macs mit Apple-Chip (M1, M2, M3, M4 …) oder „x64“ für ältere Macs mit Intel-Chip. Welchen Chip dein Mac hat, steht im Apple-Menü unter „Über diesen Mac“.
3. Lade die Datei mit der Endung `.pkg` herunter, doppelklicke sie und folge dem Installationsprogramm.
4. Lade [{{GAME}}.jar](https://github.com/Dungeon-CampusMinden/Dungeon/releases/download/{{TAG}}/{{GAME}}.jar) herunter.
5. Doppelklicke auf `{{GAME}}.jar`.
6. Meldet macOS, dass die Datei nicht geöffnet werden kann, weil sie von einem nicht verifizierten Entwickler stammt: Klicke mit der rechten Maustaste auf `{{GAME}}.jar`, wähle „Öffnen“ und bestätige mit „Öffnen“. Fehlt dieser Knopf, öffne „Systemeinstellungen“ → „Datenschutz & Sicherheit“, scrolle nach unten und klicke bei der Meldung zu `{{GAME}}.jar` auf „Dennoch öffnen“.

Startet das Spiel per Doppelklick gar nicht, geht es über das Terminal (ein Fenster, in das man Befehle tippt):

1. Drücke Cmd + Leertaste, tippe `Terminal` und drücke die Eingabetaste.
2. Tippe den folgenden Befehl und drücke die Eingabetaste. Er startet das Spiel aus deinem Ordner „Downloads“:

   ```sh
   java -jar ~/Downloads/{{GAME}}.jar
   ```

3. Lass das Terminal-Fenster offen, solange du spielst.

#### Linux

1. Lade [{{GAME}}-linux-x86_64.tar.gz](https://github.com/Dungeon-CampusMinden/Dungeon/releases/download/{{TAG}}/{{GAME}}-linux-x86_64.tar.gz) herunter.
2. Entpacke die Datei, z. B. mit Rechtsklick → „Hier entpacken“ oder im Terminal mit `tar -xzf {{GAME}}-linux-x86_64.tar.gz`.
3. Starte `{{GAME}}/bin/{{GAME}}`, z. B. im Terminal mit `./{{GAME}}/bin/{{GAME}}`.

Java brauchst du unter Linux nicht. Es ist schon im Ordner enthalten.
