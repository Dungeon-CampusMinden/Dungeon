# Spiel der Spiele – Weihnachten in der Kita

Konzept für den Escape Room `christmaskita`. Es setzt die Vorlage „Spiel der Spiele“ (Rätsel 1–4,
Raumplan, vier Spielszenen) in einen Escape Room mit 60 Minuten Zeitlimit um.

## Story

**Kita Sternschnuppe, 23. Dezember, 15:00 Uhr. In einer Stunde beginnt die Weihnachtsfeier.**
Seit Wochen haben die Kinder gebastelt, geprobt und ihre Spielbereiche geschmückt, um sie ihren
Eltern zu zeigen. Frau Tannberg, die Kita-Leiterin, hat dich als **Spielexpertin** eingeladen.
Doch als du ankommst, ist die Kita still: Türen zu, Schlüssel weg, der Baum dunkel, überall
Glitzer. Um 16 Uhr stehen 42 Kinder vor der Tür.

Niemand erklärt den Spielenden, was zu tun ist. Sie müssen selbst herausfinden, **was passiert
ist, wer dahintersteckt und wie die Feier noch zu retten ist.**

### Grundsätze

- **Fridolin ist Gegenspieler, kein Helfer.** Er erklärt nichts und gibt keine Wege vor. Man
  hört ihn kichern, findet seinen Glitzer, seine Krümel und seine Fußspuren. Er meldet sich nur,
  um zu sticheln: bei Streichen und wenn er grummelnd zugeben muss, dass etwas geklappt hat.
  Zu sehen ist er erst ganz am Ende.
- **Hinweise sind Spuren, keine Anweisungen.** Die Glitzerspur an der Fotowand führt zum
  Adventskalender, Mehl-Fußspuren im Büro zum Schrank, Wunschzettel verraten, was den Kindern
  fehlt, die Inschrift über dem Bilderrahmen ist selbst das Rätsel.
- **Die Zeit drängt.** Über der Piazza läuft ein Countdown von 60 Minuten. Frau Tannberg schreibt
  nach 15, 30, 45 und 55 Minuten, wie es bei den wartenden Kindern aussieht. Läuft die Zeit ab,
  fällt die Feier aus und das Spiel endet verloren. Die Minigames halten die Uhr nicht an.
- **Die Kinder geben der Feier ein Gesicht.** Am Weihnachtsbaum hängen ihre Wunschzettel („Dass
  Mira beim Zaubern mitmachen darf“, „Mehr Zeit zum Bauen. Ole“, „Dass ich beim Fangen mitspielen
  darf. Karla“). Genau diesen Kindern begegnet man später in den Spielszenen.
- **Der Gegenspieler hat ein Motiv.** Vier Seiten aus **Fridolins Tagebuch** liegen versteckt in
  Gruppenraum I, Archiv, Bauraum und Außengelände. Sie erzählen, warum er das tut: Seit 30 Jahren
  wohnt er in der Kita, und er erlebt, wie freies Spiel Förderplänen und Lernzielen weichen muss.
  Wer sie liest, versteht ihn, bevor er sich zeigt.

### Spannungsbogen

| Akt | Inhalt | Gefühl |
| --- | --- | --- |
| Ankunft (15:00) | Intro, Frau Tannberg in Panik, „Noch 60 Minuten“ | Schock, Dringlichkeit |
| Spurensuche | Wichteltür mit spöttischem Zettel, Glitzerspur, leere Fotowand, Wunschzettel | Neugier, Wer war das? |
| Räume zurückerobern | Gruppenraum I, Gruppenraum II, Außengelände (Rätsel 1), Spielsachen (Rätsel 2) | Fortschritt, Aha |
| Die Kinder | Vier Spielszenen (Rätsel 4), Tagebuchseiten | Mitgefühl, Fridolin verstehen |
| Der Baum leuchtet | Lichterkette, Fridolin ruft dich zum Sofa | Finale kündigt sich an |
| Konfrontation | Fridolin zeigt sich, erzählt sein Motiv, stellt vier Fragen (Rätsel 3) | Showdown |
| 16:00 | Gewonnen: Feier und Mail von Frau Tannberg. Verloren: Die Kinder gehen nach Hause. | Erleichterung oder Niederlage |

## Raumplan

Der Plan folgt der Skizze. Der Level ist 58 × 32 Kacheln groß, y = 0 ist unten.

```text
 y=31 ┌──────────────────────────────── Außengelände (Schnee) ───────────────────────────────┐
      │  Bäume       Sandkasten     Fangenspiel-Kinder       Schneefläche                    │
 y=22 ├────────────┬──────────[🔒 Puzzle-Tür]──────────────┬───────┬─────────────────────────┤
      │ Gruppen-   │  Adventskalender         Sofa (Ende)   │Stau-  │ Gruppenraum II          │
      │ raum I     │                                        │raum   │ Küche, Podeste, Bücher  │
      │ Bücherregal│  Weihnachtsbaum + Geschenke   Tische   ├───────┤                         │
      │ Brettspiel-🔒Foto  Fotowand  Spieletisch (Memory)   │ WC    │                         │
      │ tisch      │                                        ├───────┼─🔒Login                 │
 y=10 ├───D────────┼──D─────┬──D──┬─────────────────┬──D────┤ Flur  │──────────D──────────────┤
      │ Theater-   │ WC     │Ein- │ Büro            │Archiv │       │ Bauraum                 │
      │ raum       │        │gang D Frau Tannberg   │Papier-│       │ Lego-Tisch, Boxen       │
      │ Bühne,     │        │ ★   │ Schrank         │korb   │       │ mit Stöckchen           │
      │ Kleiderst. │        │Start│                 │       │       │                         │
 y=0  └────────────┴────────┴─────┴─────────────────┴───────┴───────┴─────────────────────────┘
      x=0          13       20    24                31      38      42                     57
```

Die Wände liegen auf den Linien. Flur, WC und Stauraum teilen sich die Spalte x = 35–42 neben der
Piazza. Das Archiv erreicht man über den Flur. Im Level-Editor lässt sich das alles direkt
umbauen.

## Rätsel: von der Vorlage zum Spiel

Die Vorlage ist inhaltlich stark, ihre Rätsel liegen aber offen: Fotos liegen bereit, der Code
steht im Buch, Gegenstände liegen auf der Piazza. Die Umsetzung **versteckt** deshalb die
Rätselzutaten in Minigames und Orten und lässt die Spielerin Zusammenhänge selbst herstellen.

### Rätsel 1 – Funktionen des Spiels (Räume erspielen)

| Raum | Funktion | Vorlage | Umsetzung |
| --- | --- | --- | --- |
| Gruppenraum I | Freiheit / Selbstentfaltung | Fotos liegen aus, richtiges wählen | Die **Fotowand** neben der Tür hat einen leeren Rahmen. Fridolin hat die drei Fotos im **Adventskalender** versteckt. Die Spielerin legt ein Foto in den **Bilderrahmen an der Tür** (Item-Receptacle). Ein falsches Foto bringt Feedback, warum es zu zielgerichtet ist. |
| Außengelände | Interaktion / Integration | Puzzle liegt vor der Tür | Das Bild „Kinder bauen zusammen eine Hütte“ ist in **6 Teile** zerrissen, verteilt auf Adventskalender (2), ein Geschenk, Büroschrank, Kostümkiste im Theater und Papierkorb im Archiv. Zusammengesetzt wird im vorhandenen Puzzle-UI, das fertige Bild kommt an die **Pinnwand an der Gartentür**. |
| Gruppenraum II | Lernen | Altes Buch mit Code | Das Buch steht im **Bücherregal von Gruppenraum I**, zwischen anderen Büchern (Canvas-Minigame „Bücherregal stöbern“). Den Code „Lernen mit Freude“ gibt man in die **Einloggmaske am Türcomputer** im Flur ein. |

### Rätsel 2 – Spielformen (Gegenstände in die richtigen Räume)

Die vier Gegenstände liegen nicht einfach herum, jeder steckt in einem Minigame auf der Piazza:

| Gegenstand | Versteck | Ziel (Receptacle) | Spielform |
| --- | --- | --- | --- |
| Murmeln | Geschenk 1 unter dem Baum | Podeste in Gruppenraum II | Funktionsspiel |
| Hüte | Geschenk 2 unter dem Baum | Kleiderstange im Theaterraum | Fantasie- und Rollenspiel |
| Würfel | Preis im **Weihnachts-Memory** am Spieletisch | Brettspieltisch in Gruppenraum I | Regelspiel |
| Leere Kartons | Stauraum | Boxen im Bauraum | Konstruktionsspiel |

Die Geschenkanhänger und die **Wunschzettel** in den Räumen sind kleine Rätsel, z. B.
Theaterraum: *„Wir wollen in andere Rollen schlüpfen – uns fehlt noch etwas für den Kopf!“*.
Falsch abgelegt gibt es Feedback zur Spielform. Richtig abgelegt erscheint ein kurzer Satz zur
Spielform.

### Rätsel 4 – Spielszenen

Die vier Szenen aus `szenen.md` werden zu Begegnungen mit Kindern (NPCs). Ansprechen startet die
Szene (Prefab *Spielszene*). Eine falsche Antwort bringt ein eigenes, kurzes Feedback und dann
einen neuen Versuch. Eine richtige Antwort zeigt das Feedback aus der Vorlage, und das Kind
bedankt sich.

| Szene | Ort | Kinder |
| --- | --- | --- |
| Der Lego-Stein | Bauraum, Lego-Tisch | Ole, Finn |
| Die Zauberschule | Theaterraum, Kleiderstange | Elin, Noah, Pia, Mira |
| Remmidemmi | Piazza, Tische | Yusuf, Ben, Lotta, Amelie, Theo |
| Fangenspielen | Außengelände, Sandkasten | Jonas, Ida, Femi, Karla |

### Lichterkette (Brücke zum Finale)

Im Stauraum liegt die kaputte **Lichterkette** (vorhandenes Kabel-Minigame). Angeschlossen
leuchten die Lichter am Weihnachtsbaum.

### Rätsel 3 – Merkmale des Spiels (Finale)

Wenn Rätsel 1, 2 und 4 gelöst sind und die Lichterkette leuchtet, klingelt ein Glöckchen und
Fridolin ruft dich zum Sofa. Türchen 24 lässt sich jetzt öffnen. Vorher steckt auf dem Sofa nur ein
Pappschild: *„Thron des Wichtelkönigs. Betreten verboten, bis die Kita wieder spielt.“* Beim ersten
Besuch zeigt sich Fridolin und erzählt sein Motiv. Dann folgen die vier Reime wie in der Vorlage
(Prefab *Reimrätsel*). Nach „Später“ setzt das Sofa beim ersten ungelösten Reim fort:

1. Freitext mit Toleranzliste. Groß-/Kleinschreibung, Umlaute und Satzzeichen sind egal.
2. Nach dem ersten Fehlversuch kommt der inhaltliche Hinweis.
3. Nach dem zweiten Fehlversuch gibt es zwei Optionen (richtiger Begriff oder Gegenteil).

Nach dem letzten Reim folgt der Abschluss: die Mail von Frau Tannberg, die die erkannten Lücken
aufgreift.

## Konsequenzen: Fridolins Wichtelstreiche

Raten soll sich nicht lohnen. Beim ersten Fehler verkündet Fridolin die **Wichtelregel**: *„Wer
falsch rät, dem spiel ich einen Streich!“* Nach einer falschen Antwort folgt erst das Feedback,
dann taucht Fridolin auf und spielt einen Streich. Dieser ist ein kurzes Minigame, das man lösen
muss, bevor es weitergeht. Das Minigame lässt sich nicht schließen, und die Uhr läuft weiter:
Raten kostet Zeit.

| Streich | Minigame | Story |
| --- | --- | --- |
| **Wichtel-Chaos** | Fridolin kippt die Spielkisten aus. Bücher, Verkleidung und Bastelsachen müssen per Drag & Drop zurück in die richtige Kiste, eine falsche Kiste wirft das Teil zurück. | Aufräumen gehört zum Kita-Alltag und ist zugleich ein Sortierspiel. |
| **Fang den Wichtel** | Fridolin springt aus Schneehügeln und verschwindet wieder. Man muss ihn mehrmals erwischen, mit jedem Treffer wird er schneller. | Er hat dir die Antwort „geklaut“, du holst sie dir zurück. |

Die beiden Streiche wechseln sich ab. Mit jeder weiteren falschen Antwort wird der nächste Streich
etwas länger: mehr Teile, mehr Treffer, bis zu einer Obergrenze. Wo Streiche kommen:

- **Spielszenen und Reimrätsel:** falsche Antwort → Feedback → Streich → dieselbe Frage noch
  einmal. Beim Reimrätsel bleibt die Hilfe-Staffel (Hinweis, dann Auswahl) erhalten.
- **Bilderrahmen und die vier Spielform-Plätze:** falscher Gegenstand → Feedback → Streich.
- **Keine Streiche:** Türcomputer (Tippfehler sind keine Wissensfehler) und Kabel-Minigame.

Umsetzung: Ein Prefab `wichtelstreich` ist für alle Fehlerquellen da. Spielszene und Reimrätsel
haben das Event *Falsch beantwortet* und die Aktion *Erneut fragen*. Ist *Falsch beantwortet*
verknüpft, wartet die Frage, bis *Erneut fragen* kommt. Sie fragt nur den Spieler erneut, der bei
ihr falsch geantwortet hat. So kann ein einziger Streich alle Fragen bedienen.

## Ausbau: Gameplay-Ideen aus dem Monster-Konzept

> Status: **geplant, noch nicht umgesetzt.** Grundlage ist das frühere Konzept „Weihnachten im
> Monsterkindergarten – Reimsuche und Wiedergutmachung“. Es behandelt dieselben vier Fachinhalte,
> macht sie aber deutlich spielerischer. Die Ideen sind hier an Fridolin, die Kita-Figuren und das
> 60-Minuten-Limit angepasst.

### Was das Monster-Konzept anders macht

| Prinzip | Monster-Konzept | Unser Stand | Übertragung |
| --- | --- | --- | --- |
| Beobachten statt lesen | Szenen öffnen erst nach drei Beobachtungen (Kind A, Gegenstand, Kind B) die Antworten | Szene ist ein Text, danach direkt vier Antworten | übernehmen |
| Folgen zeigen | Jede Antwort hat eine sichtbare Folge im Spiel, nicht nur ein Feedback | Feedbacktext | übernehmen |
| Wiedergutmachung statt Strafe | Fehler führen zu einer passenden Reparatur: zerrissene Skizze kleben, Turm neu bauen, Laufkurs legen | allgemeiner Wichtelstreich (Chaos oder Fangen) | Fridolins Streiche werden thematisch |
| Herleiten statt ablesen | „Lernen mit Freude“ aus drei Kinderzeugnissen mit je zwei Wortstempeln erschließen | Passwort steht im uralten Buch | übernehmen |
| Selbst tun | Falsches Foto: erst selbst ein Tuch über Äste spannen; Spielformen: danach die Murmelbahn wirklich bauen | Ablage nimmt Gegenstand an | übernehmen |
| Sammeln über die ganze Karte | acht Reimzeilen an Spielsachen versteckt, im Reimbuch zu Paaren gelegt | vier fertige Reime auf dem Sofa | übernehmen |
| Synthese im Finale | Festplan: fünf Spielbereiche mit Abstandsregeln aus den Szenen auslegen | Reime, dann Ende | als letzte Forderung Fridolins übernehmen |
| Hilfe auf Wunsch | Festpost mit Brief und ausklappbarem Tipp | keine Hilfe | als Hilfe mit Zeitkosten übernehmen |

### Neuer Ablauf (Zielwerte für 60 Minuten)

| Minute | Phase | Neues Gameplay |
| --- | --- | --- |
| 0–4 | Ankunft, Spurensuche | Intro, Frau Tannberg, Wichteltür, Glitzerspur |
| 4–15 | Drei Türen | Fotowand mit Selbstbau-Fehlerweg, Mosaik am Garten, Wortschloss aus Kinderzeugnissen |
| 15–20 | Spielsachen | Geschenke, Memory, Kartons, Ablagen |
| 20–30 | Werkstätten | Murmelbahn auf den Podesten, Kartonbrücke in der Bauecke |
| 30–42 | Die Kinder | Vier Beobachtungsszenen mit Folgen und Wiedergutmachung |
| 42–52 | Fridolins Reime | Acht Zeilen sammeln, im Reimbuch paaren und deuten |
| 52–58 | Fridolins letzte Forderung | Festplan auslegen |
| 58–60 | Puffer | Fehler, Hilfe, Umwege |

### 1. Drei Türen mit mehr Tiefe

**Fotowand (Gruppenraum I).** Die drei Fotos aus dem Adventskalender zeigen erst in der Nahansicht,
was die Kinder tun. Wer ein falsches Foto in den Rahmen legt, bekommt einen passenden Streich:
Fridolin hat das Bastelmaterial der Kuschelecke in einen Korb gestopft. Die Spielenden bauen daraus
selbst eine Höhle (Canvas: Tuch, zwei Äste, Klammern frei anordnen, kein Richtig oder Falsch,
nur „fertig“). Danach sieht man die Fotos mit anderen Augen und darf erneut wählen.

**Mosaik am Gartentor (Außengelände).** Bleibt im Kern das Bildpuzzle. Neu: Die Pinnwand zeigt einen
Umriss, an dem die Außenkanten erkennbar sind, und zwei Stücke liegen offen auf der Piazza, statt
alle in Minigames zu stecken. So entsteht schneller ein erster Erfolg.

**Wortschloss (Gruppenraum II).** Über der Tür stand „Lernen mit Freude“. Fridolin hat die Wörter
abgekratzt, übrig ist „_____ ___ ______“. Statt im uralten Buch steht die Lösung in drei
**Kinderzeugnissen** (Bild mit zwei Wortstempeln, nur einer passt):

| Fundort | Zeugnis | Stempel | Passend |
| --- | --- | --- | --- |
| Tafel auf der Piazza | Die erste Mauer fiel um, beim zweiten Versuch legen die Kinder breite Steine unten. | LERNEN / KOPIEREN | LERNEN |
| Brief am Bücherregal | Karla hält das Dach, Finn baut die Stützen. „Finn baut das Dach ___ Karla.“ | MIT / FÜR | MIT |
| Kritzelei im Flur | Nuri erfindet einen Tanz und lacht, als die anderen mitmachen. | FREUDE / PFLICHT | FREUDE |

Eine falsche Eingabe lässt die Stempel aus der Halterung springen („Fridolin kichert hinter der
Tür“). Das uralte Buch bleibt als Fachtext, der erklärt, warum die drei Wörter zusammengehören.

### 2. Werkstätten: Spielformen selbst spielen

Liegen alle vier Spielsachen richtig, werden zwei Spielbereiche bespielbar. Sie zeigen die
Spielformen durch Tun, und jede Werkstatt gibt Reimzeilen frei (siehe 4).

- **Murmelbahn auf den Podesten (Funktionsspiel).** Canvas-Raster mit Rinnenstücken, ein Klick dreht
  ein Stück um 90°. „Murmel loslassen“ zeigt die Fahrt, stoppt sie, sieht man wo. Drei Bahnen mit
  steigender Schwierigkeit, die dritte mit einem goldenen Glöckchen, das die Murmel unterwegs
  anstoßen muss. Ausprobieren, scheitern, ändern: genau das ist Funktionsspiel.
- **Kartonbrücke in der Bauecke (Konstruktionsspiel).** Leere Kartons als Bretter und Stützen über
  einen „Fluss“ aus blauen Tüchern. Jedes Teil hat Länge und Tragkraft. Drei Fahrten mit
  wachsender Last (Kuscheltier, Bausteinkiste, Geschenkschlitten). Ein Teil, das nachgibt, bricht
  sichtbar ein. Nur dieses Teil tauschen und neu testen.

Fridolin ist darüber sichtlich verärgert: Bei einer erfolgreichen Fahrt hört man ihn schimpfen.

### 3. Spielszenen als Beobachtung mit Folgen

Statt eines Textblocks öffnet jede Szene ein **Szenenbild** (Canvas) mit drei anklickbaren Stellen,
z. B. bei der Lego-Szene: Ole, die Bausteinkiste, Finn. Jede Stelle zeigt eine Beobachtung. Erst
nach allen drei erscheint die Frage mit vier Antworten. Jede Antwort zeigt ihre **Folge** im
Szenenbild (z. B. bei „Stein wegnehmen“: Die Kiste ist zu, beide Fahrzeuge bleiben unfertig), bevor
das Feedback kommt.

Bei einer falschen Antwort sabotiert Fridolin genau diese Situation, und die Spielenden machen sie
in einem kleinen Minigame wieder gut. Danach dürfen sie neu entscheiden:

| Szene | Fridolins Streich | Wiedergutmachung (Canvas) |
| --- | --- | --- |
| Der Lego-Stein | zerreißt die gemeinsame Fahrzeugskizze | sechs Papierstücke zur Skizze legen (Fahrerhaus links, Ladefläche rechts, Räder unten) |
| Die Zauberschule | versteckt Miras Umhang und den Sternstab | Einladungskarte für Mira gestalten: Frage oben, Kostüm in der Mitte, drei Unterschriften unten |
| Remmidemmi | stößt den Zapfenturm um | Turm neu stapeln: festes Brett unten, breiter Zapfen Mitte, Stern oben; Rütteltest |
| Fangenspielen | verwischt die Laufbahn im Schnee | Rundkurs um den Sandkasten aus Platten legen, mit Ruhebank; Karla läuft ihn ab |

Die allgemeinen Streiche (Chaos, Fangen) bleiben für die Ablagen und die Pinnwand.

### 4. Fridolins Reime: Zeilen sammeln statt Text eintippen

Fridolin hat seine vier Reime zerschnitten. Die **acht Zeilen** hängen an Spielsachen und Orten in der
ganzen Kita, zwei davon in den Werkstätten. Wer eine findet, trägt sie in **Fridolins Reimbuch**
ein (Inventargegenstand, öffnet einen Canvas). Im Reimbuch legt man zusammengehörige Zeilen zu
Paaren und deutet den fertigen Reim (Freitext wie bisher, mit Toleranzliste).

| Reim | Zeile 1 (Fundort) | Zeile 2 (Fundort) | Lösung |
| --- | --- | --- | --- |
| Freude | Kuschelecke | Murmelbahn | Freude |
| Freiwilligkeit | Wunschbaum | Gartenhütte | Freiwilligkeit |
| Fantasie | Kleiderstange | Kapitänsmütze auf der Piazza | Fantasie |
| Prozess | Bauecke, Holzvorrat | Kartonbrücke | Prozess |

Nach einer falschen Deutung bleibt dieser Reim gesperrt, bis man den Fundort seiner zweiten Zeile
erneut untersucht hat („Lies genauer, wo du das gefunden hast“). Die anderen Reime bleiben offen.
Das Sofa bleibt der Ort der Begegnung: Fridolin will die gedeuteten Reime persönlich hören.

### 5. Fridolins letzte Forderung: der Festplan

Nach den Reimen gibt Fridolin die Feier noch nicht frei: *„Schöne Worte. Aber zeig mir, dass ihr es
wirklich anders macht.“* Auf dem Planungstisch der Piazza liegt ein Raster mit fünf Feldern. Die
Spielenden legen Brettspieltisch, Bauteppich, Baumaterialregal, Kostümständer und Kuschelecke so aus,
dass die Regeln aus den Szenen gelten:

- Der laute Brettspieltisch grenzt weder an den Bauteppich noch an die Kuschelecke (Remmidemmi).
- Das Baumaterialregal steht direkt neben dem Bauteppich (Lego-Stein: genug Material für alle).
- Der Kostümständer steht am Rand, damit neue Mitspielende dazukommen können (Zauberschule).

„Plan prüfen“ nennt die erste verletzte Regel. Jede Anordnung, die alle Regeln erfüllt, gilt.
Dann gibt Fridolin auf, der Weihnachtsbaum leuchtet und die Feier beginnt. Frau Tannbergs Mail
greift den Plan auf: „Ihr Raumplan bleibt auch nach den Feiertagen.“

### 6. Hilfe mit Preis: Frau Tannbergs Handy

Statt der Festpost des Monster-Konzepts kann man Frau Tannberg jederzeit anschreiben (Handy im
Inventar). Sie schickt einen Hinweis zum nächsten offenen Schritt, auf Wunsch einen konkreteren.
Jeder Hinweis kostet zwei Minuten auf dem Countdown („Ich musste die Kinder kurz allein lassen“).
Das hält die Spannung und lässt niemanden stecken bleiben.

### Umsetzung

| Baustein | Umsetzung | Aufwand |
| --- | --- | --- |
| Beobachtungsszenen mit Folgen | `play-scene` um Beobachtungen und Folgetexte erweitern, Szenenbild als Canvas | mittel |
| Vier Wiedergutmachungen | Canvas-Minigames: Skizze (Bildpuzzle oder Stückelegen), Einladung, Turm, Rundkurs | hoch |
| Wortschloss aus Zeugnissen | neues Prefab `word-stamps` (Bild, zwei Stempel), Text-Keypad bleibt | niedrig |
| Selbstbau-Höhle | Canvas mit freien Teilen | niedrig |
| Murmelbahn, Kartonbrücke | zwei Canvas-Minigames mit Leveln | hoch |
| Reimzeilen und Reimbuch | Prefab `rhyme-line`, Reimbuch-Item mit Canvas, `rhyme-riddle` liest das Reimbuch | mittel |
| Festplan | Canvas-Raster mit Regeln als Prefab-Eigenschaften | mittel |
| Hinweise mit Zeitkosten | Aktion „Zeit abziehen“ am `timer`, Hinweis-Prefab | niedrig |

Empfohlene Reihenfolge nach Wirkung pro Aufwand: Wortschloss, Beobachtungsszenen, Festplan,
Reimzeilen, Hinweise, Wiedergutmachungen, Werkstätten.

## Minigames (Canvas)

Alle Minigames sind eigene Canvas-Node-Typen. Ihr Verhalten steckt im Node selbst, deshalb sind
sie über Prefab-Eigenschaften frei konfigurierbar. Der Server entscheidet über Belohnungen.

| Minigame | Prefab | Was man tut | Dauer |
| --- | --- | --- | --- |
| Adventskalender | `advent-calendar` | 24 Türchen öffnen: Fotos, Puzzleteile, Wichtelsprüche, Spiel-Fakten. Türchen 24 öffnet erst im Finale. | 3–5 min |
| Geschenk auspacken | `gift` | Geschenkpapierfetzen vom Paket ziehen, bis der Inhalt sichtbar ist | je 1 min |
| Weihnachts-Memory | `memory` | 6 Paare aufdecken, Preis: die Würfel | 2–3 min |
| Bücherregal | `bookshelf` | Buchrücken anklicken, im alten Buch steht der Code | 1–2 min |
| Wichtel-Chaos | `wichtel-prank` | Streich: Spielsachen in Bücher-, Verkleide- und Bastelkiste sortieren | 30–60 s |
| Fang den Wichtel | `wichtel-prank` | Streich: Fridolin anklicken, wenn er aus einem Schneehügel schaut | 20–40 s |

**Optik:** Die Minigames folgen dem Look der vorhandenen Dungeon-Minigames (z. B. Kabel):
Papier-Paneele mit Schlagschatten, dunkle Tinten-Schrift, das Spiel scheint dahinter durch. Jedes
Minigame liegt auf einem eigenen Spielbrett (Nachthimmel mit Schneehügeln, Holztisch, Filz,
Bücherregal mit aufgeschlagenem Buch, Kita-Boden, Schneegarten). Türchen schwingen auf, Karten
drehen sich um, aus dem Geschenk steigt der Inhalt mit Funkeln. Grafiken wie Fridolin, Schleife
und Stern sind kleine Pixel-Sprites aus Code (`KitaArt`). Sie brauchen keine Assets und lassen
sich später durch generierte Grafiken ersetzen.

Vorhandene Minigames, die wiederverwendet werden: **Bildpuzzle** (Außengelände),
**Papierkorb** (Archiv), **Kabel** (Lichterkette), **Text-Keypad** (Einloggmaske).

## Neue Prefabs für den Level-Editor

Alle Rätsel sind Prefabs und im Level-Editor (`./gradlew :game:runChristmasKitaLevelEditor`, `F4`)
verdrahtet. Texte, Antworten, Bilder und Belohnungen sind Eigenschaften.

| Prefab | Zweck | Wichtige Ports |
| --- | --- | --- |
| `kita-item` (Kita-Gegenstand) | Gegenstand mit eigenem Namen, Text, Icon und Bild (beim Benutzen). Liegt in der Welt oder wird von einem anderen Prefab gehalten. | Ausgang *Gegenstand* |
| `advent-calendar` | Adventskalender mit bis zu 6 Belohnungen an frei wählbaren Türchen | Slots *Belohnung 1–6*, Aktion *Türchen 24 freigeben*, Events *Belohnung gefunden*, *Türchen 24 geöffnet* |
| `gift` | Geschenk zum Auspacken mit Anhänger-Text | Slot *Inhalt*, Event *Ausgepackt* |
| `memory` | Memory mit 2–8 Paaren aus frei wählbaren Bildern | Slot *Preis*, Event *Gelöst* |
| `bookshelf` | Regal mit bis zu 8 Büchern (Titel und Text) | Event *Geöffnet* |
| `play-scene` (Spielszene) | Szene, 2–4 Antworten, richtige Antwort, Feedback je Antwort | Aktionen *Szene zeigen*, *Erneut fragen*, Events *Gelöst*, *Falsch beantwortet* |
| `rhyme-riddle` (Reimrätsel) | Freitext mit Toleranzliste, Hinweis, Zwei-Optionen-Fallback | Aktion *Rätsel zeigen*, *Erneut fragen*, Events *Gelöst*, *Falsch beantwortet* |
| `wichtel-prank` (Wichtelstreich) | Strafminigame nach falscher Antwort, abwechselnd oder fest, wird mit jedem Streich länger | Aktion *Streich spielen*, Event *Erledigt* |

Die Spielschriften kennen keine typografischen Zeichen: Texte im Level nutzen deshalb `"`, `-`
und `...` statt „“, – und …. Die Minigames ersetzen solche Zeichen selbst.

Fortschritt läuft über die vorhandenen **Flags** (`flag-set`, `flag-and-trigger`,
`flag-switch`). Die Prefab-Gruppen im Level heißen wie die Räume, so lassen sie sich im Editor
einzeln ein- und ausblenden.

## Assets, die noch generiert werden müssen

Alle Platzhalter sind vorhandene Texturen. Diese Liste gilt für die spätere Generierung.

**Charaktere und Porträts**

| Asset | Platzhalter | Hinweis |
| --- | --- | --- |
| Kinder-NPCs (mind. 6 Varianten, Animation wie `character/char03`) | `Villager`, `Rogue` | Kindergartenkinder, Winterkleidung für draußen |
| Frau Tannberg (NPC) | `Wizard` | Kita-Leiterin |
| Porträt Fridolin (Wichtel), 1:1 | `rooms/automaton/kleene_portrait.png` | Für `[speaker img=…]` bei Streichen und im Finale |
| Porträt Frau Tannberg, 1:1 | `rooms/ki/quinlan_portrait.png` | |
| Neuer NPC-Typ „Kind“ im `npc`-Prefab | – | Erweiterung von `NpcPrefab.Appearance` |

**Dekorationen (Deco)**

| Asset | Platzhalter |
| --- | --- |
| Weihnachtsbaum (groß, mit/ohne Lichter) | `TreeMedium` + Fackeln |
| Geschenke (3 Farben) | `FolderRed`, `FolderGreen`, `FolderBlue` |
| Adventskalender (Wandobjekt) | `Board` |
| Wichteltür (klein, an der Wand) | `Stickies` |
| Sofa Piazza | `CouchOrange` |
| Fotowand / Ausstellungsfläche | `Painting1` |
| Bilderrahmen an der Tür, Pinnwand Gartentür | `Painting2`, `Board` |
| Brettspieltisch rund, Lego-Tisch, Kita-Tische | `TableShort`, `TableLong` |
| Kleiderstange, Bühne | `LabLocker`, `ThinWallHorizontal` |
| Podeste in verschiedenen Höhen | `StampingTable` |
| Boxen mit Stöckchen und Tannenzapfen | `Cabinet` |
| Sandkasten, Schneemann, Schlitten | `LogBig`, `Bush1` |
| Küchenzeile Gruppenraum II | `Sink`, `CoffeeMaker` |
| Kinderbücherregal | `BookShelf` |

**Items und Bilder**

| Asset | Platzhalter |
| --- | --- |
| Item: Murmeln, Hüte, Würfel, leere Kartons | `items/rpg/item_pearl.png`, `armor_helmet_crusty.png`, `item_gem_quartz.png`, `item_sack.png` |
| Item: Foto (3×) + Bild je Foto (Naturmaterial, Origami-Boot, Brettspiel) | `items/rpg/item_paper.png`, `images/random_nothing.png` |
| Puzzlebild „Kinder bauen zusammen eine Hütte“ (quadratisch, **höchstens 300 px**: das Puzzle-UI ist 3,4-mal so breit wie das Bild und passt sonst nicht ins Fenster) | `rooms/morphCo/art/picture_marmot_large.png` |
| Memory-Motive (6×: Plätzchen, Stern, Glocke, Kerze, Mütze, Geschenk) | Food- und Item-Icons aus `items/rpg/` |
| Altes Buch (Item-Icon) | `items/rpg/item_book_brown.png` |
| Floor-Design „Kita“ (Holzboden, Teppich) und Schnee draußen | `DEFAULT`, Außengelände `ICE` |

**Sound (optional)**: Weihnachtliche Hintergrundmusik, Glöckchen beim Türchen, Papierrascheln.
