# Morph & Co. KG: Die Wörterfabrik

<p align="center"><img src="../../../../doc/img/readme/morph-co.png" alt="Morph &amp; Co. KG: a technician in the word factory in front of crates for the word classes and a conveyor belt"></p>

<p align="center"><a href="https://github.com/Dungeon-CampusMinden/Dungeon/releases?q=Morph"><img src="https://img.shields.io/badge/Download-Morph_%26_Co.-2ea44f?style=for-the-badge&logo=github" alt="Download Morph &amp; Co."></a></p>

A morphology escape room for 1 or 2 players. From the repository: `./gradlew :game:runMorphCo`

## For players

For centuries, the word factory of Morph & Co. KG has produced every German word. This morning
the machines went haywire: prefixes end up on the wrong words, inflections get mixed up, and
quality control has stopped the production. When you arrive, the alarm is so loud that the shift
supervisor can only shout "ZU LAUT. ALARM!" at you. Silence the alarm, find out what is broken,
repair the affix sorting unit and the inflection line and restart the production. You have one
hour: then the automatic total stop kicks in and communication collapses. Play alone or with a
partner.

## For educators

| | |
| --- | --- |
| Subject | German linguistics (Germanistische Linguistik), morphology |
| Contents | inflectable word classes, prefixes, suffixes and circumfixes, word formation vs. inflection, free morphemes, morpheme analysis |
| Players | 1 or 2, alone or in multiplayer |
| Duration | 60 minutes limit; after one hour of play the automatic total stop ends the shift |

Players take their security card from the locker, switch off the alarm in the control room and plug
the cables of the fuse box back in so the door to the corridor has power. The production control
system tells them which two machines are broken; the door opens without it. In any order, they sort
the words of two sentences into crates for the inflectable word classes, cut words into morphemes,
sort the affixes, tell word formation from inflection and put broken circumfixes back together for
the affix sorting unit, and finally answer a question about the morphemes of *Überlegungen* to
restart the production. The handout "Morphemtypen und wo sie zu finden sind" is split into two
books, one in each hall, so both halls depend on each other. Optional extras: a wastepaper basket,
phone numbers to try, a book with 100 hamster jokes and a hidden side quest around a chocolate bar
in the snack machine.

**Controls and help:** move with W, A, S, D and interact by clicking an object or pressing E; B
opens the quest log, Esc closes dialogs. Every puzzle works with the mouse (drag and drop, or click
a piece and then its target), and the timing puzzles also work with the keyboard. Wrong answers cost
nothing. The shift supervisor at the entrance gives a hint for the current step. The technical
hotline (phone in the control room, extension **42**) helps with the same step in three stages: a
direction, a tip and finally the solution, which it reveals only after asking. The quest log keeps
tasks, clues and every hint heard.
Every puzzle close-up except the computer has a **?** button next to “Close” (keyboard H, controller
Y). It opens a popup with the controls of the puzzle; at the circumfix assembly station and in the
maintenance mode of A-12, the popup also holds the task. Esc, Enter or the popup's “Close” button
closes it and leaves the close-up open.

**Evaluation:** with the players' consent, the room records puzzle starts, solutions, attempts
and the hints used.

-   [Walkthrough] with screenshots (German, full spoilers, also as [PDF][Walkthrough PDF])
-   [Concept] (German)
-   [Handout "Morphemtypen und wo sie zu finden sind"][Handout] (German)

## Technical notes

-   **Play a release:** download a package from the [releases]. On Windows, extract
    `MorphCo-win-x86_64.zip` and start `MorphCo/MorphCo.exe`; on Linux, extract
    `MorphCo-linux-x86_64.tar.gz` and start `MorphCo/bin/MorphCo`. Both packages include Java. On
    other systems such as macOS, use `MorphCo.jar`: it needs the [Java SE Development Kit 25 LTS]
    and starts with `java -jar MorphCo.jar`.
-   **Play from source:** `./gradlew :game:runMorphCo`
-   **Multiplayer:** one player chooses *Schicht beginnen* (start shift), the other
    *Spiel beitreten* (join game). A dedicated server starts with
    `./gradlew :game:runMorphCoServer`.
-   **[DEER-Editor] (level editor):** `./gradlew :game:runMorphCoLevelEditor`
-   **Autoplay:** `./gradlew :game:runMorphCoAutoplay` plays the room once from start to end.
-   **Tests:** `./gradlew :game:test --tests 'rooms.morphco.*'`
-   Texts: `game/assets/language/morphCo/` (German and English)

  [Walkthrough]: ../../../../doc/escape_room/room_concepts/morph_co/Morph%20&%20Co%20Walkthrough/MorphCo.md
  [Walkthrough PDF]: ../../../../doc/escape_room/room_concepts/morph_co/Morph%20&%20Co%20Walkthrough/MorphCo.pdf
  [Concept]: ../../../../doc/escape_room/room_concepts/morph_co/morph_co_concept.md
  [Handout]: ../../../../doc/escape_room/room_concepts/morph_co/Handout_Morphemtypen.pdf
  [DEER-Editor]: ../../../../game/doc/deer_editor.md
  [releases]: https://github.com/Dungeon-CampusMinden/Dungeon/releases?q=Morph
  [Java SE Development Kit 25 LTS]: https://jdk.java.net/25/

## Developer notes (German)

### Aufbau

| Paket | Inhalt |
| --- | --- |
| `MorphCo` | Starter, Server-/Client-Setup, Speicherpunkte, Tracking-Einwilligung |
| `level` | `MorphCoLevel` (Server), `MorphCoClientLevel`, ein Controller pro Bereich: `ControlRoom`, `Corridor`, `FlexionLine`, `AffixSorter`, `CircumfixStation`, `ShiftLead`, die versteckte Nebenquest `SnackQuest` (Snackautomat, Lager und Küche); die Technik-Hotline `HintHotline` am Telefon (gestufte Hinweise zum Schritt der Schichtleitung); Zustand und Questlog |
| `puzzles` | reine Rätselmodelle (Wortarten, Affixe, Zirkumfixe, Zahlenfragen) |
| `petrinet` | `MorphCoMilestone`, `MorphCoProgressNet` |
| `ui` | eigene Dialoge: Aussehen des Engine-Kartenlesers (`feature.interaction.cardreader`, für dessen Dialogtyp `CARD_READER` registriert), Sicherungsbox (Aussehen des Engine-Kabeldialogs `feature.interaction.cables`, die Kabel legt `ControlRoom` fest), Aussehen des Engine-Telefons (`feature.interaction.phone`, für dessen Dialogtyp `PHONE` registriert; Ansagen auf einem Bildschirm unter dem Apparat), Nahansicht der Konsole im Kontrollraum (`AlarmConsoleUI`; die Antworten des Servers stehen im Display, die Konsole bleibt offen), Papierkorb, Krimskrams-Haufen in A-12 (`PileUI`, Wühlen wie im Papierkorb), Telefon und Nahansicht der Affix-Sortieranlage mit dem Ziffernblock `KeypadNode` (Zifferneingabe `DigitEntry` aus `feature.interaction.phone`; Aussehen `KEYPAD` mit C und OK für das Schloss, `PHONE` mit grünem und rotem Hörer fürs Telefon), Wortarten-Kisten, Affix-Zerschneiden, Eingabeschächte, Zirkumfixstation (drei Schälchen auf einer Werkbank), PC mit Neustart als Terminal; alle auf dem Canvas-Framework (`feature.canvas`) mit `MorphCoConsoleUI` als Rahmen und `MorphCoUI` als gemeinsamem Stil; die Bücher (Handbuch, Morphemtypen, Hamsterbuch) ohne Rahmen als aufgeschlagenes Buch `BookUI` (`images/open-book.png`) über dem abgedunkelten Spiel, das ihren Inhalt nach gemessener Höhe auf die Seiten verteilt und mit Pfeilen, Pfeiltasten oder Controller umblättert; Wortarten-Kisten, Affix-Fächer, Eingabeschächte und Zirkumfixstation sortieren auf dem Zuordnungs-Board `SortBoard` aus `feature.interaction.sorting` im Aussehen `MorphCoSortBoard` (Kisten, Fächer, Maschinenschächte oder Schälchen; ein abgelegtes Teil fällt sichtbar hinein) |
| `items` | Zirkumfix-Teile und die Bände „Morphemtypen“ im Inventar |
| `save`, `network`, `util` | Speicherstand, Entity-State-Sync (`IntroSeenSync`), Texte, Übersetzer, Achievements, Tracking, Sounds der Dialoge |

Kartenleser, Zuordnungs-Board, Kabel-Stecken und Telefon sind Engine-Features mit Prefabs im
DEER-Editor (`feature.interaction.cardreader`, `feature.interaction.sorting`,
`feature.interaction.cables`, `feature.interaction.phone`). Messung, Zuordnen, Stecken und Wählen
kommen aus der Engine. Morph & Co. liefert nur das Aussehen (`CardReaderUI`, `MorphCoSortBoard`,
`FuseBoxUI`, `PhoneUI`) und die Rätseldaten: Wörter, Fächer und Prüfungen in `puzzles`, die Kabel
der Sicherungsbox und die Leitungen des Telefons in `ControlRoom`.

Neue Rätsellogik gehört in den Controller ihres Bereichs; Meilensteine werden nur über
`MorphCoLevel.complete(...)` abgeschlossen, damit Questlog und Speicherstand mitlaufen.

Das Zeitlimit von `MorphCo.TIME_LIMIT_SECONDS` (eine Stunde) misst der Server auf der aktiven
Spielzeit (`Game.playClock()`). Die Schichtuhr im Flur trägt den Countdown als
`WorldTimerComponent`; `WorldTimerSync` der Engine überträgt ihn mit Start und Länge, und
`WorldTimerSystem` zeigt ihn auf jedem Client als rote Anzeige der Uhr. In einer offenen Nahansicht
ist die Flur-Uhr nicht zu sehen, deshalb zeigt `MorphCoConsoleUI` dieselbe Anzeige rechts in ihrer
Kopfzeile. Ist die Stunde um, beendet `MorphCoLevel` den Lauf mit `FAILURE`, löscht den Spielstand
und zeigt „Schicht gescheitert“, danach Abspann und Umfrage wie beim normalen Ende. Ein Spielstand,
dessen Stunde abgelaufen ist, wird nicht als Fortsetzung angeboten.

Info-Texte zu Plakaten, Möbeln, Schildern und Fundstücken zeigt `MorphCoProps.note(...)` ohne Titel
und damit ohne blaue Kopfzeile; Rätsel und Maschinen behalten mit `popup(...)` ihren Titel.
Türschilder, die nur ihre eigene Aufschrift wiederholen würden, sind nicht interagierbar.

Die Nahansichten der Rätsel erben von `MorphCoConsoleUI`. Wer dem Konstruktor einen Hilfetext
gibt, bekommt den ?-Knopf in der Kopfzeile und das Hilfe-Popup; ohne Hilfetext gibt es keinen Knopf.
Damit Tastatur (H) und Controller (Y) das Popup öffnen, muss der Eingabekontext des Dialogs die
Aktion `MorphCoConsoleUI.HELP` kennen; `MorphCoDialogs.register()` fügt sie für die Nahansichten
mit Hilfe hinzu, `AffixSorterUI` nimmt sie in ihren eigenen Eingabekontext auf.

Gefühle und Reaktionen zeigt der Raum als Emote über der Figur statt im Text:
`MorphCoProps.popupReaction(...)` setzt das Emote über den Spieler, sobald das Popup geschlossen ist
(Dialoge verdecken die Figuren), `noteReaction(...)` tut dasselbe für Info-Texte ohne Titel. Die
Schichtleitung zeigt nach einem Gespräch, wie es ihr gerade geht; während der Reparaturen wartet sie
nur.

### Objekte platzieren

Alle Objekte des Raums sind Prefab-Instanzen vom Typ `morphco-object` in der Level-Datei und werden
im Level-Editor im Prefab-Modus (4) gesetzt und verschoben. Eine Instanz hat Position, Objektart
(`MorphCoObjects.kinds()`, z. B. `console`, `crate`, `picture-summer`, `server`) und eine Zahl
(Kistenindex, Bandlänge, Größe einer Klickfläche in Zehntelkacheln). Förderbänder gibt es als `belt`
(Pfeile nach rechts) und `belt-left` (Pfeile nach links). Im Level beginnen und enden sie an einer
Maschine, einer Wand, einer Tür oder am Papierkorb. An beiden Enden sitzt eine Umlenktrommel
(`belt_end.png`, eigene Entität `<Name>-end`); das Band dazwischen ist um die beiden Trommeln
kürzer, sodass ein Band mit der Zahl n insgesamt n Kacheln lang ist. Bis zur Reparatur der Halle
steht das Band und springt ruckartig weiter, danach laufen die Pfeile gleichmäßig (`belt.png`,
Zustände `off`/`on`). Das Band in F-04 (`conveyor`) läuft nach der Reparatur von F-04, die Bänder
`a12-supply`, `a12-conveyor` und `f04-feed` nach der von A-12. `Conveyors` schiebt auf dem Server
jeden Spieler, dessen Füße auf einem Band stehen, in jedem Tick in Pfeilrichtung. Ein kaputtes Band
schiebt genauso stark wie ein laufendes, nur sein Bild ruckt. Der Schub ist schwächer als das Gehen,
gegen das Band kommt man also langsamer voran. Wände, Maschinen und geschlossene Türen halten einen
geschobenen Spieler wie einen gehenden auf. Wer einen Dialog offen hat, bleibt stehen, bis er ihn
schließt.

`belt-left-no-drum-left` und `belt-left-no-drum-right` haben links bzw. rechts keine Trommel, dort
geht das Band in das nächste über; so laufen `f04-feed` und `a12-conveyor` als ein Band durch die
Wand zwischen F-04 und A-12. Ist das vordere Ende eines Bandes offen, verschiebt es sein Bild, damit
die Pfeile am Übergang weiterlaufen. Wo ein Band rechts aus der Wand kommt wie `a12-supply`, setzt
`belt-left-tunnel-right` statt der Trommel eine Öffnung mit Gummilamellen wie an der Gepäckausgabe
(`belt_tunnel.png`, Entität `<Name>-tunnel`).

Die Nebenquest nutzt `snack-machine`, `locker-key` und `banknote`; Schlüssel und Geldschein
verschwinden für alle, sobald jemand sie aufhebt. Die Durchwahl des Hausmeisters steht auf dem
Werkzeugwagen `cart-1` in F-04.

Der Instanzname ist der Entitätsname, an den die Controller ihr Verhalten hängen
(`MorphCoObjects.on("console", ...)`); das greift auch, wenn der Editor ein verschobenes Objekt neu
erzeugt. Im Code stehen keine Positionen. Benannte Punkte gibt es für Türen und Auslöseflächen.
Reine Möbel ohne Verhalten brauchen keinen Code: eine Instanz mit beliebigem Namen genügt.
Wandbilder sind kleine Rahmen (`wall_*.png`); bei Interaktion zeigt der Raum das große Bild
(`*_large.png`). Die Raumgrafik hat 16 Pixel pro Kachel; Schilder und Displays mit Schrift haben 32,
damit die Wörter lesbar bleiben. Alle Schilder mit Schrift verwenden dieselbe Schrift (Roboto
Bold, 9 Pixel hohe Großbuchstaben); die Tür- und Hallenschilder sind außerdem gleich hoch, nur ihre
Breite folgt dem Text.

Schilder (`sign-*`, `cctv`), Wandbilder (`picture-*`), der Spiegel (`mirror`), der Kartenleser
(`card-slot`) und die Warnleuchte (`alarm-light`) rasten an der Wand ein: Beim Erzeugen setzt
`MorphCoObjects` ihre Unterkante auf den Warnstreifen der Wandkachel an ihrer Position oder direkt
darunter. Was dafür zu hoch ist, rutscht so weit nach unten, dass es nicht über die Wandkachel
hinausragt. Im Editor genügt es deshalb, sie ungefähr auf die Wand zu ziehen; frei ist nur die
x-Position. Abseits einer Wand bleibt die Position, wie sie ist.

Die Fehleranzeige von F-04 blinkt, solange die Anlage kaputt ist, die Lampe der Sicherungsbox,
solange sie ohne Kabel ist (beides `MorphCoProps.buildBlinking`: zwei Bilder nebeneinander).
F-04 und A-12 wippen (`MorphCoProps.buildMachine`: acht Bilder nebeneinander, in denen die Maschine
um einen Pixel gestaucht und gestreckt wird): kaputt ruckartig und mit blinkender roter Lampe,
repariert gleichmäßig mit grüner Lampe. Der Collider bewegt sich nicht mit. Solange die Hallen
kaputt sind, leuchten ihre Fehleranzeigen außerdem rot. Die Lampe der Sicherungsbox leuchtet
schwach rot, bis die Kabel stecken; danach brennt an ihr ein kleines grünes Notlicht (beides
`MorphCoLighting`).

### Geräusche und Musik

Der Server entscheidet, was zu hören ist, spielt aber selbst nichts ab: Er schickt die Geräusche an
die Clients, die sie abspielen. Wie die Sirene bekommt jeder Spieler eigene Schleifen (`targets`),
denn ein Geräusch, das vor dem Verbindungsaufbau startet, erreicht den Client nicht. Sirene und
Maschinen starten erst nach dem Intro des Spielers und blenden in 1,5 Sekunden ein
(`MorphCoLevel.startSound`, Lautstärke in Stufen über `changeVolume`); wer einen Spielstand
fortsetzt oder wieder beitritt, hört sie sofort.

Jeder Spieler hat genau eine Sirene (`system_recovery_alarm_siren`, global, 0.35), die läuft, bis
der Alarm aus ist. Geht der Spieler durch die Tür in den Kontrollraum, wird seine Sirene leiser
(0.12) und beim Zurückgehen wieder lauter (`Game.audio().changeVolume(...)`); sie startet dabei
nicht neu.

| Auslöser | Datei (`game/assets/sounds/`) | Quelle des Geräuschs | Lautstärke, Reichweite |
| --- | --- | --- | --- |
| Alarm aus | `morphco_printer_dying` (einmal: Drucker im Lüftungsschacht) | global | 0.3 |
| F-04 kaputt / repariert | `morphco_f04_squeak` / `morphco_f04_hum` | `flexion-machine` | 0.35 / 0.3, 10 Kacheln |
| Band in F-04 kaputt / repariert | `morphco_conveyor_jerky` / `morphco_conveyor_run` | linkes Ende von `conveyor` | 0.2 / 0.2, 8 Kacheln |
| A-12 kaputt / repariert | `morphco_a12_clatter` / `morphco_a12_plop` | `affix-sorter` | 0.25 / 0.4, 8 Kacheln |
| Band in A-12 kaputt / repariert | `morphco_conveyor_jerky` / `morphco_conveyor_run` | linkes Ende von `a12-conveyor` | 0.15 / 0.2, 6 Kacheln |

`MorphCoAmbience` startet die Maschinenschleifen und tauscht sie, sobald `MorphCoLevel.complete(...)`
eine Reparatur meldet. Jeder Client verrechnet die Lautstärken noch mit Gesamt- und
Effektlautstärke aus den Einstellungen. Ein Geräusch mit Reichweite wird mit dem Abstand zum
eigenen Helden gleichmäßig leiser und ist am Rand der Reichweite verklungen. Ein Geräusch links vom
Helden hört man links, eines rechts von ihm rechts. Die Reichweiten sind so gewählt, dass man
vor allem die Maschinen der eigenen Halle hört.

Die Hintergrundmusik (`game/assets/rooms/morphCo/factory_music.ogg`) spielt jeder Client selbst in
Schleife (`MorphCoMusic`). Sie setzt erst ein, sobald der Server dem Helden des Spielers
`IntroSeenComponent` gibt, also nach dem Intro oder beim Fortsetzen eines Spielstands, und blendet
in derselben Zeit ein, in der das Intro ausblendet. Sie folgt der Musik- und Gesamtlautstärke und
ist bei den Standardeinstellungen etwa so laut wie die Maschinengeräusche.
