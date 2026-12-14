# Lösungsbücher für die Escape Rooms

Ein Lösungsbuch richtet sich an Lehrende und Betreuende, nicht an Spielende. Es ist so vollständig
wie ein klassischer Spieleguide: Wer es gelesen hat, kann jede Frage der Studierenden zum Raum
beantworten, ohne den Raum selbst durchgespielt zu haben. Es zeigt nicht nur den kürzesten Weg,
sondern auch Alternativen, typische Fehlversuche und die Antworten des Spiels darauf. Alle Bücher
enthalten volle Spoiler.

Jedes Buch liegt als Markdown-Datei mit Bildern und zusätzlich als PDF zum Ausdrucken vor.

## Übersicht

| Raum | Fach | Spieler | Dauer | Buch | PDF |
| --- | --- | --- | --- | --- | --- |
| The Last Hour | Cybersecurity | 1–2 | 60-Minuten-Countdown | [lasthour.md](lasthour/lasthour.md) | [lasthour.pdf](lasthour/lasthour.pdf) |
| System Recovery | Programmieren 1, Arrays in Java | 1–2, kooperativ | gemeinsame 60 Minuten | [systemrecovery.md](systemrecovery/systemrecovery.md) | [systemrecovery.pdf](systemrecovery/systemrecovery.pdf) |
| Das Erbe der Seelenweber | Einführung in die Programmierung (Informatik, 1. Semester) | 1–2 | geplant 60–65 Minuten | [soulweaver.md](soulweaver/soulweaver.md) | [soulweaver.pdf](soulweaver/soulweaver.pdf) |
| Morph & Co. KG: Die Wörterfabrik | Germanistische Linguistik, Morphologie | 1–2 | 60 Minuten, danach automatischer Stopp | [morphco.md](morphco/morphco.md) | [morphco.pdf](morphco/morphco.pdf) |
| Spiel der Spiele: Weihnachten in der Kita | Pädagogik der frühen Kindheit, Spiel in der Kita | 1–2, kooperativ | gemeinsamer Countdown von 60 Minuten | [christmaskita.md](christmaskita/christmaskita.md) | [christmaskita.pdf](christmaskita/christmaskita.pdf) |

## Vorlage für neue Lösungsbücher

Alle Bücher folgen demselben Aufbau. Wer ein Buch für einen weiteren Raum schreibt, hält sich an
die Regeln in diesem Abschnitt.

### Ablage und Namen

```text
doc/escape_room/solution_books/
├── README.md              diese Übersicht und Vorlage
└── <paket>/
    ├── <paket>.md         das Lösungsbuch
    ├── <paket>.pdf        dasselbe als PDF
    └── images/
        ├── 01-hauptmenue.png
        ├── 01-hauptmenue.license.md
        └── …
```

- `<paket>` ist der Paketname des Raums in Kleinbuchstaben (`game/src/rooms/<paket>/`), ohne
  Leerzeichen.
- Ältere Walkthroughs eines Raums werden mit `git mv` hierher verschoben und auf diese Vorlage
  umgeschrieben, damit die Historie erhalten bleibt. Noch passende Bilder werden übernommen und
  nach dem Namensschema umbenannt, veraltete ersetzt.
- Das README des Raums (`game/src/rooms/<paket>/README.md`) verlinkt im Abschnitt „For educators“
  Buch und PDF mit der Zeile
  `-   [Solution book] (German, full spoilers, also as [PDF][Solution book PDF])` und
  Referenzlinks am Ende der Datei. Nach einem Umzug darf `git grep` keinen alten Pfad mehr finden.
- Die Bücher sind auf Deutsch, die Bilder zeigen die deutsche Spieloberfläche. Knopf- und
  Menünamen stehen so im Buch, wie das deutsche Spiel sie zeigt. Startet ein Raum auf Englisch,
  steht der englische Name in Klammern dahinter, und Abschnitt 5 sagt, wo man die Sprache
  umstellt.

### Gliederung

Alle Bücher haben dieselben Überschriften in derselben Reihenfolge. Gibt es etwas in einem Raum
nicht, bleibt die Überschrift stehen, darunter steht ein Satz wie „Diesen Raum gibt es nur für eine
Person.“

| Überschrift | Inhalt |
| --- | --- |
| `# Lösungsbuch: <Raumname>` | darunter ein Zitatblock mit Spoilerwarnung, Zielgruppe des Buchs und „Stand: <Monat Jahr>“, dann das Titelbild (Hauptmenü oder Startszene) |
| `## Inhalt` | verlinktes Inhaltsverzeichnis, die Schritte aus Abschnitt 7 eingerückt |
| `## 1. Steckbrief` | Tabelle: Fach/Thema, Lernziele (3–6), Zielgruppe, Spielerzahl, Dauer/Zeitlimit, Sprache(n), Start (Release und `./gradlew :game:run<Raum>`), Speichern/Fortsetzen, Tracking |
| `## 2. Die Geschichte in Kürze` | 3–8 Sätze zu Ausgangslage und Ziel |
| `## 3. Übersichtskarte` | Bild des ganzen Levels mit nummerierten Markern und Tabelle `Nr. \| Ort \| Station/Rätsel \| braucht \| ergibt` |
| `## 4. Ablauf auf einen Blick` | Tabelle `Schritt \| Station \| braucht \| schaltet frei \| parallel möglich zu` und 2–4 Sätze, wo die Reihenfolge frei ist und wo nicht |
| `## 5. Bedienung` | Tasten, Maus und Controller als Tabelle, Interagieren, Inventar, besondere Oberflächen (Terminal, PC, Telefon, Buch) mit Bild |
| `## 6. Hilfesystem` | wie Hinweise funktionieren (Stufen, Zeiten, Kosten), Questlog, was Lehrende davon erwarten können; mit Bild |
| `## 7. Lösungsweg Schritt für Schritt` | je Station oder Rätsel ein `### Schritt N: <Name>` im Aufbau unten |
| `## 8. Mehrspieler` | was sich zu zweit ändert: wer was sieht, Aufgabenteilung, Verbinden; mit Bild |
| `## 9. Optionales und Geheimnisse` | Nebenrätsel, Easter Eggs, Achievements (Tabelle `Name \| Bedingung \| Hinweis`), Dinge ohne Funktion, die oft für Rätsel gehalten werden |
| `## 10. Ende des Spiels` | Abschluss, Abspann oder Auswertung, was bei Zeitablauf passiert, Neustart und Fortsetzen; mit Bild |
| `## 11. Hinweise für Lehrende` | Unterabschnitte `### Spickzettel` (Tabelle `Schritt \| Lösung`, höchstens eine Seite), `### Häufige Hänger` (Tabelle `Woran Studierende hängen \| woran man es erkennt \| was man sagen kann`, ohne die Lösung zu verraten), `### Zeitbedarf` (Minuten je Abschnitt; eine Schätzung wird als solche gekennzeichnet), `### Technische Probleme` (Neustart, Fortsetzen, Verbindung), bei Debug-Bildern zuletzt `### Debug-Ansichten in diesem Buch` (zwei Sätze) |
| `## Anhang` | nur bei Bedarf: lange Code-Lösungen, Tabellen, Varianten |

### Aufbau eines Schritts

Jeder Schritt in Abschnitt 7 ist eine Station oder ein Rätsel. Die Teile stehen als fett gesetzte
Zeilen, nicht als eigene Überschriften, damit das Inhaltsverzeichnis kurz bleibt. Die Reihenfolge
ist fest; was nicht zutrifft, entfällt.

| Zeile | Inhalt |
| --- | --- |
| **Wo:** | wie man hinkommt, mit der Kartennummer aus Abschnitt 3; Bild der Station im Raum |
| **Aufgabe:** | was das Spiel zeigt und verlangt, mit Bild der Rätseloberfläche; Spieltexte wörtlich, wo sie für die Lösung wichtig sind |
| **Lösung:** | exakt: Codes, Antworten, Reihenfolgen, Programmcode in Codeblöcken; Bild der gelösten Oberfläche |
| **Warum:** | fachlicher Hintergrund in 2–5 Sätzen, auch für Lehrende, die das Thema nicht selbst unterrichten |
| **Alternativen:** | andere gültige Wege, freie Reihenfolgen, zufällige Varianten (alle Varianten oder die Regel, wie man sie erkennt) |
| **Fehlversuche:** | typische falsche Eingaben, die Antwort des Spiels wörtlich, mögliche Strafen (Zeit, Zurücksetzen) |
| **Hinweise im Spiel:** | was Hilfestufen, Questlog oder andere Quellen zu diesem Schritt sagen, gekürzt |
| **Ergebnis:** | was danach freigeschaltet ist oder sich ändert; Bild, wenn sichtbar |

### Bilder

Lehrende sollen jede Station und jede Rätseloberfläche wiedererkennen, ohne das Spiel offen zu
haben.

- **Menge:** Titelbild, Übersichtskarte, je eine Bedienoberfläche in den Abschnitten 5, 6 und 8
  und je Schritt in Abschnitt 7 mindestens zwei Bilder (Station im Raum und Rätseloberfläche),
  wo sichtbar dazu das Ergebnis. Als Faustregel 25–60 Bilder je Buch.
- **Herkunft:** nur Screenshots aus dem laufenden Spiel, keine Bildschirmfotos des ganzen
  Desktops und keine nachgezeichneten oder generierten Bilder. Die Tracking-Abfrage beim Spielen
  für die Bilder ablehnen.
- **Übersichtskarte:** ein Bild des ganzen Levels mit gut lesbaren nummerierten Markern (Kreis mit
  Zahl, kräftige Farbe, dunkler Rand), zum Beispiel mit Python und PIL gezeichnet. Die Nummern
  stimmen mit Tabelle und Schritten überein.
- **Markierungen** wie Pfeile oder Rahmen in anderen Bildern nur, wo sonst unklar ist, worauf es
  ankommt.
- **Debug-Ansichten:** Wo die Debug-Anzeige des Spiels (`F3`, `DebugDrawSystem`) etwas zeigt, das
  im normalen Bild fehlt, kommt zusätzlich ein Bild mit Debug-Anzeige dazu. Sie zeichnet Position
  und Blickrichtung, grüne Rahmen um Grafiken, rote um feste Hitboxen, weiße um unsichtbare
  Auslöser, einen Kreis um die Reichweite jedes benutzbaren Objekts und die benannten Punkte des
  Levels. Das hilft etwa bei der Frage, wo man stehen muss, um etwas zu benutzen, welches von
  mehreren gleichen Objekten etwas enthält, wo unsichtbare Auslöser liegen und wo kleine oder
  verdeckte Objekte stehen. Faustregel 3–10 Debug-Bilder je Buch, immer neben dem normalen Bild,
  nie statt seiner. Die Bildunterschrift beginnt mit „Debug-Ansicht (im normalen Spiel nicht
  sichtbar):“ und erklärt die Farben und Formen, die im Bild vorkommen; Abschnitt 11 erklärt in
  zwei Sätzen, was die Debug-Bilder zeigen. Räume mit Startschalter werden mit `--args=--debug`
  gestartet, dann `F3`. Bei Räumen mit einer Konstante wie `DEBUG_MODE = false` wird sie nur für die
  Aufnahmen lokal eingeschaltet und danach sofort mit `git checkout -- <datei>` zurückgesetzt. Im
  Commit steht keine Java-Änderung, und Belege für eine Lösung kommen nie aus einem Debug-Lauf.
- **Debug-Farben:** Die Bildunterschriften und Abschnitt 11 benutzen die Begriffe, die
  `DebugDrawSystem` zeichnet:

  | Darstellung | Bedeutung |
  | --- | --- |
  | orange Punkt | Position |
  | blauer Punkt | abweichender Mittelpunkt |
  | gelber Strich mit Querstrich am Ende | Blickrichtung |
  | grüner Rahmen | Bildgrenze der Grafik |
  | roter Rahmen | fester Kollider (blockiert) |
  | weißer Rahmen | durchlässiger Kollider (etwa unsichtbarer Auslöser) |
  | cyanfarbener Kreis | Reichweite der Interaktion |
  | grüner Name | Punkt aus der Leveldatei (hervorgehobene gelb) |

- **Format:** PNG, höchstens 1280 px breit, auf das Wesentliche zugeschnitten. Pixelgrafik auf
  eine Palette reduzieren (PIL `quantize` ohne Dithering, Speichern mit `optimize=True`). Bei
  Debug-Bildern die reinen Farben der Debug-Anzeige fest in die Palette nehmen, sonst werden die
  dünnen Kreise und Rahmen grau. Richtwert höchstens 300 KB je Bild und 12 MB je Buch.
- **Namen:** `NN-kurzname.png`. `NN` ist zweistellig und zählt in der Reihenfolge des ersten
  Auftretens im Buch; Kleinbuchstaben, Bindestriche, nur ASCII (`ue` statt `ü`).
- **Einbinden:** `![<Alternativtext, der den Inhalt beschreibt>](images/NN-kurzname.png)` und direkt
  darunter eine kursive Bildunterschrift `*Abb. N: …*`, die sagt, worauf man achten soll.
- **Lizenz:** Neben jeder PNG liegt eine `NN-kurzname.license.md` nach
  [`doc/license_rules.md`](../../license_rules.md), auch für übernommene Bilder:

  ```markdown
  - Quelle: Screenshot aus dem Spiel „<Raumname>“ (`./gradlew :game:run<Raum>`), Dungeon-Repository
  - Author: <GitHub-Name>
  - License: MIT (wie das Repository); die abgebildeten Spielgrafiken behalten ihre eigenen Lizenzen, siehe die `*.license.md`-Dateien unter `game/assets/` bzw. `dungeon/assets/`.
  ```

### PDF

Jedes Buch liegt zusätzlich als `<paket>.pdf` neben der Markdown-Datei, mit allen Bildern. Dafür
genügt, was auf einem üblichen Rechner schon vorhanden ist:

1. Ein kleines Python-Skript wandelt das Markdown in HTML um (Überschriften mit denselben Ankern
   wie auf GitHub, Tabellen, Listen, Codeblöcke, Zitatblöcke, jedes Bild als eigener Absatz). Das
   Skript gehört nicht ins Repository. Relative Links, die aus dem Buchordner hinausführen, schreibt
   es auf `https://github.com/Dungeon-CampusMinden/Dungeon/blob/master/<Pfad ab Repo-Wurzel>` um;
   sonst landet der lokale Dateipfad als `file://`-Link im PDF. Anker und Bilder unter `images/`
   bleiben, wie sie sind.
2. Das Stylesheet setzt A4 und verhindert Umbrüche mitten im Bild, etwa
   `@page { size: A4; margin: 15mm }`, `img { break-inside: avoid; max-width: 100% }` und eine
   Höchsthöhe für Bilder, damit jedes Bild auf eine Seite passt.
3. Google Chrome druckt die HTML-Datei ohne Fenster als PDF:

   ```bash
   "<Pfad zu Google Chrome>" --headless --no-pdf-header-footer \
     --print-to-pdf=<paket>.pdf <paket>.html
   ```

4. Das PDF durchblättern: Kein Bild darf über einen Seitenumbruch laufen, alle Bilder sind
   enthalten. Richtwert höchstens 15 MB. Das PDF enthält keinen lokalen Pfad:
   `grep -a -c -e 'file://' -e '/Users/' -e '/home/' <paket>.pdf` ergibt 0, und
   `grep -a -o '/URI *([^)]*)' <paket>.pdf` zeigt nur `https://`-Adressen.

### Stil

- Sachlich und direkt. Das Buch spricht über „die Spielenden“ oder „die Gruppe“ und richtet sich
  an Lehrende. Keine Du- oder Ihr-Form, „Sie“ nur, wo es nötig ist, sonst unpersönlich.
- Kurze Absätze, Tabellen für Listen von Gleichartigem, Codeblöcke für Code und Eingaben.
- Kein Füllstoff, keine Werbesprache, keine Gedankenstriche als Stilmittel, keine
  zusammenfassenden Schlussabsätze.
- Jede Lösung ist gegen den Code und die Level- und Sprachdateien geprüft, nicht nur durch
  Ausprobieren. Das Buch muss für jeden Spielstart stimmen.
