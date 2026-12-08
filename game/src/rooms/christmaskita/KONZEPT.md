# Spiel der Spiele – Weihnachten in der Kita

Konzept für den Escape Room `christmaskita`. Es setzt die Vorlage „Spiel der Spiele“ (Funktionen,
Spielformen, Merkmale des Spiels, vier Spielszenen) in einen Escape Room mit 60 Minuten Zeitlimit
um.

## Story

**Kita Sternschnuppe, 23. Dezember, 15:00 Uhr. Um vier beginnt die Weihnachtsfeier.**
Du bist Praktikantin oder Praktikant, in deiner letzten Praxiswoche. Zur Feier kommen Kinder, Eltern
und zum ersten Mal der Träger: Sie soll zeigen, wofür die Kita das Fördergeld braucht. Frau
Tannberg, Leiterin und deine Anleiterin, hat Vorführstationen geplant („Zahlenland“,
„Schwungübungen“). Doch als du ankommst, ist die Kita verschlossen, der Baum dunkel, überall liegt
Glitzer.

Im Eingang steht **Fridolin**, der Kita-Wichtel, mit allen Schlüsseln und Tannbergs Ordner
„Förderantrag Weihnachtsfeier“. Sein Motiv sagt er gleich: Heute zählt nur, was Geld bringt, sogar
die Feier ist eine Vorführung für den Träger, und gespielt wird nicht mehr. Also fällt die Feier
aus, außer du zeigst ihm, wozu die Räume da sind. Seine Regel: **Einen Raum bekommt zurück, wer
zeigt, wozu er da ist.** Jeder Raum, in dem wieder gespielt wird, bringt den nächsten Schlüssel.
Dazu gibt er dir seinen ersten Reim als Frage mit, dann verschwindet er hinter seiner Tür auf der
Piazza. Erst danach spricht Frau Tannberg: Sie muss mit den Kindern in den Turnraum, du holst die
Räume zurück.

Im Finale legt Tannberg das Vorführprogramm weg und hängt Fridolins Festplan auf: „In jedem Raum:
spielen“. Der Träger sieht spielende Kinder.

### Grundsätze

- **Fridolin ist Gegenspieler, kein Helfer.** Er erklärt nichts. Man hört ihn kichern und findet
  seinen Glitzer. Er meldet sich nur, um zu sticheln: bei falschen Antworten und wenn er grummelnd
  zugeben muss, dass etwas geklappt hat. Zu sehen ist er beim Spielstart im Eingang und im
  Finale vor dem Sofa, so groß wie die Vorschulkinder.
- **Hinweise sind Spuren, keine Anweisungen.** Die Glitzerspur führt zum Adventskalender, die
  Mehlspur im Büro zum Schrank, die Wunschzettel verraten, was den Kindern fehlt.
- **Spiel bringt Schlüssel.** Einen Schlüssel gibt es nicht für eine richtige Antwort, sondern
  wenn ein Spiel wirklich läuft: Material am Platz und die Kinder spielen. Jeder Schlüssel öffnet den
  nächsten Raum, der letzte Fridolins Tür.
- **Fehler kosten Zeit, keine Strafe.** Falsch abgelegt oder falsch geantwortet gibt es Feedback und
  einen Satz von Fridolin, dann sofort einen neuen Versuch.
- **Die Zeit drängt.** Über der Piazza läuft ein Countdown von 60 Minuten. Frau Tannberg schreibt
  nach 15, 30, 45 und 55 Minuten. Läuft die Zeit ab, spielt man weiter und bekommt am Ende den
  traurigen Schluss.
- **Wunschzettel führen zu den Szenen.** Am Weihnachtsbaum hängen die Wunschzettel der Kinder („Dass
  Mira beim Zaubern mitmachen darf“). Genau diesen Kindern begegnet man in den Spielszenen.

### Spannungsbogen

| Akt | Inhalt | Gefühl |
| --- | --- | --- |
| Ankunft (15:00) | Intro, Fridolin mit Motiv und Reim 1, Frau Tannberg, „Noch 60 Minuten“ | Dringlichkeit |
| Spurensuche | Wichteltür mit Fridolins Brief, Glitzerspur, leere Fotowand | Neugier |
| Räume zurückholen | Gruppenraum I, Büro, Stauraum, Theater, Archiv, Garten, Gruppenraum II, Bauecke | Fortschritt, Aha |
| Spiele in Gang bringen | Spielsachen an ihren Platz, Szenen mit den Kindern, fünf Schlüssel | Mitgefühl, Fridolin verstehen |
| Der Baum leuchtet, Fridolins Tür | Lichterkette, Goldschlüssel in die Wichteltür, Fridolin erscheint vor dem Sofa | Finale kündigt sich an |
| Konfrontation | Fridolin stellt seine Frage vom Anfang und drei weitere Reime (Merkmale) | Höhepunkt |
| Ende | Rechtzeitig: Tannberg legt das Vorführprogramm weg, die Feier beginnt. Zu spät: Das Fest beginnt verspätet, du versprichst Fridolin, es nächstes Jahr besser zu machen. | Erleichterung oder Wehmut |

## Raumplan

Der Plan folgt der Skizze. Der Level ist 58 × 32 Kacheln groß, y = 0 ist unten.

```text
 y=31 ┌──────────────────────────────── Außengelände (Schnee) ───────────────────────────────┐
      │  Bäume       Sandkasten     Fangenspiel-Kinder       Schneefläche                    │
 y=22 ├────────────┬──────────[🔒 Pinnwand]────────────────┬───────┬─────────────────────────┤
      │ Gruppen-   │ Fotowand Adventskalender Sofa (Ende)   │Stau-  │ Gruppenraum II          │
      │ raum I     │                                        │raum   │ Küche, Podeste,         │
      │ Bücherregal│  Weihnachtsbaum               Tische   ├───────┤ Murmelbahn              │
      │ Brettspiel-🔒Foto            Würfeltisch            │ WC    │                         │
      │ tisch      │                                        ├───────┼─🔒Leitsatz-Schild       │
 y=10 ├───D────────┼──D─────┬──D──┬─────────────────┬──D────┤ Flur  │──────────D──────────────┤
      │ Theater-   │ WC     │Ein- │ Büro            │Archiv │       │ Bauecke                 │
      │ raum       │        │gang D Frau Tannberg   │Papier-│       │ Lego-Tisch, Boxen       │
      │ Bühne,     │        │ ★   │ Schrank         │korb   │       │ mit Stöckchen           │
      │ Kleiderst. │        │Start│                 │       │       │                         │
 y=0  └────────────┴────────┴─────┴─────────────────┴───────┴───────┴─────────────────────────┘
      x=0          13       20    24                31      38      42                     57
```

Die Wände liegen auf den Linien. Flur, WC und Stauraum teilen sich die Spalte x = 35–42 neben der
Piazza. Das Archiv erreicht man über den Flur. Im Level-Editor lässt sich das alles direkt
umbauen.

## Ablauf

Die Kette im Level. Fortschritt läuft über Flags, die beim Speichern erhalten bleiben.

1. **Eingang, Fridolin und Frau Tannberg.** Nach dem Intro spricht dich Fridolin an
   (`leaving-npc` `fridolin-intro`, Figur „Fridolin“): wer er ist, warum die Türen zu sind, was er
   will, dazu Reim 1. Dann läuft er über die Piazza zur Wichteltür und verschwindet. Sein Event
   *Ausgeredet* startet Frau Tannberg (`leaving-npc` `tannberg`). Nach ihrem letzten Dialog setzt
   sie `auftrag`: Das Questlog zeigt den Tab „Die Feier retten“. Dann läuft sie mittig durch die
   Nordtür und über die Piazza durch die Gartentür, die hinter ihr wieder zugeht, und den
   verschneiten Gartenweg nach Osten entlang, „die Kinder im Turnraum hinhalten“. Am Ende des Wegs
   verschwindet sie, sobald sie niemand mehr sieht. Nach dem Laden kommt sie nicht wieder.
2. **Piazza, Wichteltür** (`wichteltuer`, Prefab `kita-elf-door`): Fridolins Brief mit Regel und
   Motiv zum Nachlesen, darunter ein winziges Schlüsselloch (siehe Schritt 11).
3. **Gruppenraum I (Funktion Freiheit).** Die Fotowand ist leer, die Fotos stecken im
   Adventskalender (Türchen 5, 9, 14); beim Öffnen erscheint das Foto groß. Ins Foto an den
   Bilderrahmen neben der Tür gehört das Bild, auf dem Kinder ohne Ziel und Vorlage spielen
   (Naturmaterial). Das Messingschild darüber (`messingschild`) nennt die Funktion: „Hier
   entscheiden die Kinder selbst, was und wie sie spielen.“ Ein falsches Foto führt zum freien Bauen
   (`hoehle`, `repair` im Modus *Höhle*): auf einer leeren Wiese ohne Vorlage bauen, dann neu
   wählen. Danach `gr1-offen`. Im Gruppenraum liegt der Büroschlüssel.
4. **Büro** (`door-lock`, Schlüssel): Tannbergs Notiz, Mehlspur zum Schrank mit einem Bildstück.
5. **Stauraum** (`kita-wall-keypad`, Code `591417` = alle Türchen mit etwas zum Mitnehmen,
   kleinste zuerst; der Zettel daneben verrät das). Vor dem Regal stehen drei Wichtelpäckchen (`paket-wuerfel`, `paket-huete`,
   `paket-kartons`, Prefab `gift`): Fridolin hat Würfel, Hüte und Kartons als Geschenke verpackt.
   Der Anhänger jedes Päckchens beschreibt die Spielform seines Inhalts. Die Murmeln stecken im
   zugeklebten Memory im Archiv (`archiv-memory`, Prefab `memory`, 6 Paare mit je einem Satz zur
   Spielform). Fridolin hat die Gruppen-Etiketten vertauscht (`stauraum-schild-text`), nur die
   Wunschzettel in den Räumen zeigen, was wohin gehört. Außerdem steht hier der abgeschlossene
   Lichterschrank (`lichterschrank`).
   **Theater** und **Archiv** sind ebenfalls zu (`door-lock` `theater-schloss`,
   `archiv-schloss`): Der Theaterschlüssel kommt aus dem Regelspiel, der Archivschlüssel aus
   dem Rollenspiel.
6. **Garten (Funktion Interaktion und Integration).** Das Foto „Hüttenbau“ ist in vier Stücke
   zerrissen: Büroschrank, Kostümkiste im Theater, Adventskalender (Türchen 17), Papierkorb im
   Archiv (15 Blätter). Zusammengesetzt (`image-puzzle`) kommt es an die Pinnwand an der Gartentür
   → `garten-offen`.
7. **Gruppenraum II (Funktion Lernen).** Neben der Tür hängt das leere Leitsatz-Schild
   (`leitsatz-schild`) mit drei Haken. Fridolin hat die Holzwörter abgenommen und je eine Fälschung
   danebengelegt. Man nimmt das Wort, das zum Bild der Kinder passt; danach zeigt der Fundort nur
   noch einen kurzen Satz (`zeugnis-…-leer`). Am Schild (`kita-motto-sign`) legt man die drei
   Wörter aus dem Inventar auf ihre Plätze → „Lernen mit Freude“, `gr2-offen`. Ein gelegtes Wort
   bleibt hängen. Die Kita-Konzeption im Archiv (`archiv-regal-text`) nennt den Leitsatz und damit
   die Reihenfolge; ein falsch gelegtes Wort kommt zurück ins Inventar und verweist auf sie
   (`leitsatz-falsch`). Jeder Fundort öffnet das Bild der Kinder groß (`[img-block …]` im
   Fragetext, englisch mit `_en`-Bild, weil `RichLabel` keine Sprachvariante sucht), darunter nur eine
   kurze Zeile und die Frage; die Lösung erkennt man am Bild.

   | Fundort | Bild der Kinder | Holzwörter | Passend |
   | --- | --- | --- | --- |
   | Tafel auf der Piazza (`zeugnis-tafel`) | `images/drawing_blocks.png`: links der umgefallene Turm, rechts die stehende Mauer mit breiten Steinen unten, „Beim zweiten Mal hat es gehalten!“ | LERNEN / KOPIEREN | LERNEN |
   | Brief an der Pinnwand im Büro (`zeugnis-brief`) | `images/letter_hut.png`: Karla und Finn bauen zusammen die Hütte; im Text „Karla hält das Dach, Finn baut die Stützen. Finn baut das Dach ___ Karla.“ | MIT / FÜR | MIT |
   | Kritzelei im Flur (`zeugnis-kritzelei`) | `images/drawing_dance.png`: Nuri tanzt vor, die anderen machen lachend mit, „Nuri-Tanz!!!“ | FREUDE / PFLICHT | FREUDE |

8. **Fünf Spiele in Gang bringen** (siehe unten). Jedes setzt `spiel-…` und gibt einen Schlüssel.
   Die **Bauecke** (`door-lock` `bauecke-schloss`) öffnet der Schlüssel aus dem Funktionsspiel.
9. **Stauraum, Lichterkette.** Der Schlüssel aus dem Spiel draußen kommt in den Lichterschrank
   (`item-receptacle`, ein Feld). Dann tauscht `lichterschrank-tausch` den Schrank gegen die Kabel
   (`cables`) → `lichterkette`, der Baum leuchtet.
10. **Fridolins Reimbuch** (`fridolins-reimbuch`, Prefab `rhyme-book`, Piazza): Fridolin hat die
    Seite „Wie Große mitspielen“ in acht Zeilen zerschnippelt (`reimzeile-1-1` … `reimzeile-4-2`,
    Prefab `rhyme-line`). Fünf liegen offen in Gruppenraum I, auf der Piazza, im Garten, im Theater
    und im Bauraum, drei gibt es nach dem Memory, der Kartonbrücke und der Murmelbahn. Zwei Zeilen,
    die sich reimen, gehören auf eine Seite; vier Reimpaare zur Rolle der Fachkraft (zuschauen,
    Zeit und Material geben, auf Einladung mitspielen, einbeziehen) → `reime-komplett`.
11. **Wichteltür.** Der Goldschlüssel aus dem Konstruktionsspiel kommt ins Schlüsselloch
    (`kita-elf-door`, ein Feld). Fehlt noch der Garten, der Baum oder das Reimbuch, gibt Fridolin
    den Schlüssel mit einer Antwort durch die Tür zurück; jeder andere Gegenstand kommt sofort
    zurück. Sonst klingelt ein Glöckchen, die Tür geht auf → `wichteltuer-offen`.
12. **Finale.** `finale-check` wartet auf alle acht Räume (`raeume-offen`), `lichterkette`,
    `reime-komplett` und `wichteltuer-offen` und setzt `sofa-bereit`: Fridolin (`kita-child`
    `fridolin`) steht vor dem Sofa. Er stellt seine Frage vom Anfang und die weiteren Reime
    (`reim-1` … `reim-4`). Danach wählt `ende-check` den Schluss (`abschluss` oder
    `abschluss-spaet`), und das Spiel endet.

### Spiele und Schlüssel

Ein Spiel ist ein `flag-and-trigger` (`station-regelspiel` usw.). Er feuert, sobald das Material
am Platz ist und die Kinder spielen. Dann zeigt er den Fundtext (`station-…-text`), setzt das Flag
und übergibt den Schlüssel (`kita-item`, Aktion *Übergeben*).

| Spiel (Erledigt-Icon) | Material → Ablage | Kinder | Flag | Schlüssel → öffnet |
| --- | --- | --- | --- | --- |
| Regelspiel (Würfel) | Würfel → Brettspieltisch, Gruppenraum I | Szene Remmidemmi | `spiel-regelspiel` | `theaterschluessel` → Theater |
| Rollenspiel (Krone) | Hüte → Kleiderstange, Theater | Szene Zauberschule | `spiel-rollenspiel` | `archivschluessel` → Archiv |
| Funktionsspiel (Murmel) | Murmeln → Podeste, Gruppenraum II | eine Murmelbahn (`workshop`, zwei Runden) | `spiel-funktionsspiel` | `baueckeschluessel` → Bauecke |
| Draußen (Schneemann) | Garten offen | Szene Fangenspielen | `spiel-draussen` | `lichterschrankschluessel` → Lichterschrank |
| Konstruktion (Karton) | Kartons → Boxen, Bauecke | Kartonbrücke (`kartonbruecke`, `workshop`, frei bauen) und Szene Lego-Stein | `spiel-konstruktion` | `goldschluessel` → Wichteltür |

Die Schlösser verbrauchen ihren Schlüssel.

Richtig abgelegt erscheint ein Satz zur Spielform, falsch abgelegt Feedback und ein Satz von
Fridolin (`brettspieltisch-falsch`, `kleiderstange-falsch`, `boxen-falsch`, `podeste-falsch`). Jede
Ablage hat ein Feld; ein falscher Gegenstand kommt sofort zurück ins Inventar. Die Beschreibungen der
Spielsachen tragen die alten Geschenkanhänger, z. B. Hüte: „Wer mich trägt, ist König, Zauberin
oder Pirat - ganz wie es gefällt.“

### Questlog

Das Questlog besteht aus `kita-task`-Einträgen in einem Tab, „Die Feier retten“. Ein Eintrag
erscheint ab einem Flag und wird abgehakt, sobald ein zweites gesetzt ist. Weil er nur den Flags
folgt, baut ein geladener Spielstand dieselbe Liste wieder auf. Jeder Raum und jedes Spiel hat einen
Eintrag, der nur das Ziel nennt, nie Code, Antwort oder Fundort. Ein Eintrag erscheint erst, wenn er
dran ist, meist sobald der Schritt davor geschafft ist; der neueste steht oben.

| Eintrag | Sichtbar ab | Erledigt bei |
| --- | --- | --- |
| Gruppenraum I öffnen | `auftrag` | `gr1-offen` |
| Das Büro aufschließen | `gr1-offen` | `buero-offen` |
| Den Stauraum öffnen | `gr1-offen` | `stauraum-offen` |
| Das Regelspiel von Ben und Lotta in Gang bringen | `stauraum-offen` | `spiel-regelspiel` |
| Das Theater aufschließen | `spiel-regelspiel` | `theater-offen` |
| Das Rollenspiel im Theater in Gang bringen | `theater-offen` | `spiel-rollenspiel` |
| Das Archiv aufschließen | `spiel-rollenspiel` | `archiv-offen` |
| Die Gartentür öffnen | `buero-offen` | `garten-offen` |
| Gruppenraum II öffnen | `archiv-offen` | `gr2-offen` |
| Das Funktionsspiel in Gruppenraum II in Gang bringen | `gr2-offen` | `spiel-funktionsspiel` |
| Die Bauecke aufschließen | `spiel-funktionsspiel` | `bauecke-offen` |
| Das Spiel draußen im Garten in Gang bringen | `garten-offen` | `spiel-draussen` |
| Den Weihnachtsbaum zum Leuchten bringen | `spiel-draussen` | `lichterkette` |
| Das Konstruktionsspiel in der Bauecke in Gang bringen | `bauecke-offen` | `spiel-konstruktion` |
| Fridolins Reimbuch zusammenkleben | `gr1-offen` | `reime-komplett` |
| Fridolins Tür öffnen | `spiel-konstruktion` | `wichteltuer-offen` |
| Fridolin antworten | `sofa-bereit` | `fertig` |

Ein erledigter Eintrag bleibt abgehakt stehen, die Spiele mit ihrem Spielmotiv statt Häkchen. Ist
ein Erledigt-Flag schon gesetzt, erscheint der Eintrag auch ohne sein Sichtbar-Flag.

### Spielszenen

Die vier Szenen aus `szenen.md` sind Begegnungen mit Kindern (`play-scene`). Jede öffnet ein
Szenenbild mit drei Karten. Erst nach allen Beobachtungen erscheinen die vier Antworten in Ich-Form.
Jede Antwort erzählt zuerst ihre Folge, dann kommt das Feedback. Nach einer falschen Antwort stehen
die Antworten sofort wieder da. Wer dieselbe falsche Antwort noch einmal wählt, bekommt einen
Kommentar von Fridolin.

| Szene | Ort | Kinder | Station |
| --- | --- | --- | --- |
| Der Lego-Stein | Bauecke, Lego-Tisch | Ole, Finn | Konstruktion |
| Die Zauberschule | Theater, Kleiderstange | Elin, Noah, Pia, Mira | Rollenspiel |
| Remmidemmi | Piazza, Tische | Ben, Lotta (Schnipp-Schnapp), Theo (Zapfenturm) | Regelspiel |
| Fangenspielen | Garten, Sandkasten | Jonas, Ida, Femi, Karla | Draußen |

### Finale: Fridolins Reime (Merkmale des Spiels)

Vor dem Finale liegt auf dem Sofa nur Geschenkpapier. Ab `sofa-bereit` steht Fridolin davor, mit
einer kichernden Stehanimation. Beim ersten Ansprechen erzählt er sein Motiv, dann folgen die vier
Reime (`rhyme-riddle`). Nach „Später“ setzt er beim ersten ungelösten Reim fort.

1. Freitext mit Toleranzliste. Groß-/Kleinschreibung, Umlaute und Satzzeichen sind egal.
2. Nach dem ersten Fehlversuch kommt ein inhaltlicher Hinweis.
3. Nach dem zweiten Fehlversuch gibt es zwei Optionen.

| Reim | Lösung | Steht vorher auf |
| --- | --- | --- |
| „Ich bring ein Lachen, ein Kribbeln im Bauch …“ | Freude | Tagebuchseite 1 (Gruppenraum I) |
| „Kein Muss, kein Zwang, kein fremder Befehl …“ | Freiwilligkeit | Tagebuchseite 2 (Archiv) |
| „Ein Stock wird zum Schwert, ein Tuch zum Kleid …“ | Fantasie | Tagebuchseite 3 (Bauecke) |
| „Ich frag nicht: Wann bist du fertig, sag an? …“ | Prozess | Tagebuchseite 4 (Garten) |

Die vier Seiten aus **Fridolins Tagebuch** liegen versteckt in der Kita. Sie erzählen sein Motiv
und enden jeweils mit einem Reim. Wer sie gelesen hat, kennt die Reime vor dem Finale. Im Reimbuch
auf der Piazza steht nur die zerschnippelte Seite „Wie Große mitspielen“ (siehe Ablauf).

### Hilfe auf Wunsch: das Haustelefon

Im Eingang hängt ein Telefon an der Wand, rechts neben der Tür zur Piazza (`hint-phone`
`hinweis-telefon`). Es fragt zuerst: *„Möchtest du wirklich einen Hinweis? Oder knobelst du lieber
selbst weiter?“* Erst bei „Ja“ gibt Frau Tannberg einen Tipp zum ersten offenen Schritt. Jeder
Schritt hat drei Stufen: (1) das Ziel oder wo man suchen sollte, (2) auf „Noch ein Tipp, bitte“ einen
konkreteren Tipp, (3) auf „Die Lösung, bitte“ die Lösung. Die Lösung kommt also nie zuerst.
Hinweise kosten keine Zeit. Die vierzehn Schritte sind Flags in Spielreihenfolge: `gr1-offen`,
`buero-offen`, `stauraum-offen`, `theater-offen` (Regelspiel), `archiv-offen` (Rollenspiel),
`garten-offen`, `gr2-offen`, `bauecke-offen` (Funktionsspiel), `spiel-draussen`, `lichterkette`,
`spiel-konstruktion`, `reime-komplett`, `wichteltuer-offen`, `fertig`.

### Zeit abgelaufen: der traurige Schluss

Läuft der Countdown ab, schreibt Frau Tannberg, dass die Eltern da sind (Flag `zu-spaet`). Das
Spiel geht weiter. Nach dem letzten Reim wählt `ende-check` den Schluss: rechtzeitig `abschluss`,
zu spät `abschluss-spaet`. Beide beenden das Spiel als gelöst.

### Neu im Rucksack

Jeder neue Gegenstand meldet sich beim Spieler, der ihn bekommt: ein kurzer Klang und eine Karte
„Neu im Rucksack: <Name>“ mit dem Icon über dem unteren Rand; danach fliegt das Icon in die rechte
untere Ecke (die Kita hat keine Hotbar) und blendet aus. Kommen mehrere Gegenstände kurz
hintereinander, folgen die Karten einander, in derselben Schlange wie die Achievement-Popups
(`ItemNotice`, `AchievementPopupSystem`). Prefabs melden ihre Gaben über
`KitaPrefabs.give` (Adventskalender, `kita-item`, Stationsschlüssel, Päckchen), Gegenstände vom
Boden meldet der Level. Zurückgegebene Gegenstände (`KitaPrefabs.giveWithoutNotice`, z. B.
nach einem falschen Versuch an Wichteltür oder Leitsatz-Schild), Ablagen und geladene Spielstände
bleiben stumm.

### Geheimnis im Büro: der Arcade-Automat

An der Ostwand von Frau Tannbergs Büro steht ein kleiner Arcade-Automat (`kita-arcade`
`arcade-automat`, Deko `KitaArcadeMachine`). Er läuft erst, wenn das Büro offen ist
(`buero-offen`). Auf ihm läuft **Wichtel-Hüpfer**: Fridolin rennt auf der Stelle, Schneebälle,
Geschenke und ab 15 s Geschenkstapel kommen ihm immer schneller entgegen. Leertaste, Pfeil hoch
oder Klick springt, gedrückt halten springt höher (nur so kommt er über einen Stapel und an die
hohen Sterne). Ein Treffer beendet die Runde. Punkte: eins je 50 Pixel Strecke, zehn je Stern.
Eine Runde dauert 30–90 s, der Countdown läuft weiter, ESC schließt.

Die Bestenliste führt Frau Tannberg mit 880 Punkten an, dahinter drei Kinder und die beste Runde
des Spielers (im Spielstand). Eine gute Runde von 60–90 s schlägt ihren Rekord. Wer das zum
ersten Mal schafft, bekommt beim Schließen eine Handy-Nachricht von ihr. Auf ihrem Schreibtisch
klebt ein Zettel „Nur noch EINE Runde. – T.“ (`tannberg-zettel`). Der Automat meldet `played`
(erste Runde einer Öffnung) und `record-broken` (Rekord geknackt) für versteckte Achievements.
Questlog, Haustelefon und Frau Tannbergs Dialoge erwähnen ihn nicht.

### Spieldauer

Geschätzt für eine Gruppe, die den Raum nicht kennt.

| Phase | Inhalt | Dauer |
| --- | --- | --- |
| Ankunft, Spurensuche | Intro, Fridolin, Frau Tannberg, Wichteltür, Glitzerspur | 3–5 min |
| Gruppenraum I, Büro, Stauraum | Adventskalender, Bilderrahmen, Schlüssel, Zahlenschloss | 6–9 min |
| Garten | vier Bildstücke, Papierkorb, Puzzle, Pinnwand | 5–7 min |
| Gruppenraum II | drei Holzwörter, Leitsatz-Schild | 4–6 min |
| Spiele und Schlüssel | drei Päckchen, Memory, vier Ablagen, vier Szenen, Murmelbahn, Kartonbrücke, drei Schlösser | 15–20 min |
| Reimbuch | acht Zeilen finden (nebenbei), einkleben | 2–3 min |
| Lichterkette, Wichteltür | Lichterschrank, Kabel-Minigame, Goldschlüssel | 2–3 min |
| Finale | Fridolins Motiv, vier Reime | 4–6 min |
| **Summe** | | **etwa 42–58 min** |

## Minigames (Canvas)

Alle Minigames sind eigene Canvas-Node-Typen. Ihr Verhalten steckt im Node selbst, deshalb sind
sie über Prefab-Eigenschaften frei konfigurierbar. Der Server entscheidet über Belohnungen.

| Minigame | Prefab | Was man tut | Dauer |
| --- | --- | --- | --- |
| Adventskalender | `advent-calendar` | 24 Türchen in fester, gemischter Anordnung öffnen: drei Fotos, ein Bildstück, Wichtelsprüche, Spiel-Fakten. Türchen 24 öffnet erst im Finale. | 3–5 min |
| Freies Bauen | `repair` | nach einem falschen Foto auf einer leeren Wiese frei bauen, was man will: jedes Teil passt auf jedes Feld, der Knopf „Fertig gebaut“ erscheint erst ab drei Teilen. Früher legte man Begriffe in beschriftete Felder; der freie Bau ersetzt das, weil der Abschluss-Satz Bauen ohne Vorlage meint | 20–40 s |
| Hau den Fridolin | `whack-fridolin` | nach der ersten falschen Antwort einer Szene Fridolin hauen, wenn er aus einem der neun Schneehügel guckt; danach kommt die Frage erneut | 15–30 s |
| Wichtelpäckchen | `gift` | Geschenkpapier wegziehen, bis der Inhalt frei liegt; der Anhänger beschreibt die Spielform | je 20–30 s |
| Spielzeug-Memory | `memory` | 6 Paare, jedes Paar nennt seine Spielform; darunter liegen die Murmeln | 60–90 s |
| Bücherregal | `bookshelf` | Buchrücken anklicken und lesen (Bilder- und Bastelbücher, Förderplan) | 1 min |
| Murmelbahn | `workshop` | Kacheln tauschen und drehen, Murmel loslassen; zwei Bahnen, die zweite mit Zündschnur | 2–4 min |
| Kartonbrücke | `workshop` | frei eine Brücke aus beschriftungslosen Kartons über den Fluss bauen und mit dem Schlitten testen; dicke Kartons tragen immer, dünne nur über ein Feld, viele Bauten sind richtig | 45–90 s |
| Reimbuch | `rhyme-book` | gefundene Zeilen paarweise auf vier Seiten legen | 30–60 s |
| Szenenbild | `play-scene` | drei Beobachtungskarten anklicken, dann im selben Bild antworten | je 30 s |
| Wichtel-Hüpfer | `kita-arcade` | geheimes Jump-and-Run im Büro, Sterne sammeln und über Schneebälle und Geschenke springen | 30–90 s |

**Optik:** Die Minigames folgen dem Look der vorhandenen Dungeon-Minigames (z. B. Kabel):
Papier-Paneele mit Schlagschatten, dunkle Tinten-Schrift, das Spiel scheint dahinter durch. Jedes
Minigame liegt auf einem eigenen Spielbrett (Nachthimmel mit Schneehügeln, Bücherregal mit
aufgeschlagenem Buch, Kita-Boden, Schneegarten). Türchen schwingen auf. Grafiken wie Fridolin und
Stern sind kleine Pixelart-Bilder aus `rooms/christmasKita/items/`; `KitaArt` zeichnet Tafeln und
Dekoration aus Code.

Vorhandene Minigames, die wiederverwendet werden: **Bildpuzzle** (Garten), **Papierkorb**
(Archiv), **Kabel** (Lichterkette).

**Tastatur:** Alle Kita-Minigames lassen sich auch mit der Tastatur spielen (`KitaKeysNode`):
Pfeiltasten bewegen einen goldenen Rahmen zum nächsten Ziel in ihrer Richtung, Enter/Leertaste
deckt auf, schiebt weg, drückt oder hebt ein Teil auf; mit einem Teil in der Hand wandert
der Rahmen über die Plätze, ein Druck legt es ab, ein Druck auf das Teil selbst legt es an seinen Startplatz zurück.
Die Maus funktioniert weiter, das Gamepad behält seinen Cursor.

Nicht mehr im Level, aber noch im Code: die übrigen Varianten von `repair`.

### Hau den Fridolin und die Murmelbahn

**Hau den Fridolin** (`whack-fridolin`, `WhackNode`) ersetzt die Suchstreiche nach einer falschen
Szenenantwort. Fridolin guckt aus einem von neun Schneehügeln. Man haut ihn mit einem Klick oder
mit der Zahl seines Hügels (1–9, Reihe für Reihe von oben links). Bei einem Treffer saust ein
Spielzeughammer herunter, Sterne fliegen, ein Klang ertönt, und oben rechts zählen Sterne die
Treffer. Mit jedem Treffer wird Fridolin schneller. Die erste Runde braucht 3 Treffer, jede
weitere Runde derselben Person einen mehr, höchstens 5; gezählt wird über alle vier Szenen. Das
Event *Erledigt* führt zu *Erneut fragen* und ist zugleich die Stelle für ein späteres
Achievement „Fridolin gehauen“.

**Murmelbahn** (`MarbleNode`, Logik in `MarbleBoard`): Ein zufälliger Weg führt vom Start links
zum Stern; die übrigen Felder sind Schnee oder Köder, darunter immer ein T-Stück und eine
Kreuzung. Das Brett wird nur mit Tauschen und Drehen gemischt, ist also immer lösbar. Zwei lose
Kacheln nacheinander anklicken tauscht sie, ein zweiter Klick auf die gewählte Kachel dreht sie.
Start, Ziel und Schnee liegen fest; festgenagelte Kacheln tragen Nägel in den Ecken. Die Murmel
rollt geradeaus, wo sie kann, und bleibt in einem T-Stück stehen, das sie von unten erreicht.
Runde 1 (5 × 4) hat kein Zeitlimit. Runde 2 (7 × 5) hat eine Zündschnur links neben dem Brett:
Nach 75 Sekunden rollt die Murmel von selbst, und bleibt sie stecken, mischt Fridolin die Kacheln
neu und die Schnur brennt wieder. Mit der Tastatur wandert der Rahmen Kachel für Kachel über das
Brett, Enter klickt die Kachel, am Rand geht es weiter zum Knopf.

## Minispiele an den Ablagen

Nach jeder Ablage folgt ein kurzes Spiel, das zum Gegenstand passt. Erst danach gibt die Station
ihren Stempel oder die Tür öffnet sich. Das Prefab `kita-minigame` (Kita-Minispiel) steht inaktiv
an derselben Stelle und mit derselben Deko wie die Ablage. Ein `flag-and-trigger` mit
`trigger-on-restore` (`<ablage>-tausch`) auf das Ablage-Flag schaltet die Ablage ab und das
Minispiel an. Gestartet wird es direkt vom Ablegen der Ablage (*required-item-placed*), also für die
Person, die abgelegt hat. Das Minispiel steht in der Prefab-Liste hinter dem Flag-Set der Ablage,
so ist es beim Start schon aktiv. Wer abbricht (ESC oder Schließen), startet es
per Interaktion neu; der Gegenstand bleibt abgelegt, auch nach Speichern und Laden. Im
Mehrspielermodus reicht es, wenn eine Person das Spiel löst. Der Richtig-Dialog der Ablage kommt
erst nach dem Spiel.

| Ablage | Gegenstand | Minispiel | danach |
| --- | --- | --- | --- |
| Brettspieltisch | Würfel | **Würfelglück:** dreimal würfeln (2–6), jeweils genau so viele Felder ziehen; ein falsches Feld kostet nichts | Flag `wuerfelglueck` → `station-regelspiel` |
| Kleiderstange | Hüte | **Verkleiden:** Pia (Königin), Noah (Zirkusdirektor) und Elin (Zauberin) bekommen Krone, Zylinder und Zauberhut; ein falscher Hut fällt zurück | Flag `verkleidet` → `station-rollenspiel` |
| Bilderrahmen | Foto „Naturmaterial“ | **Foto zurechtrücken:** 2×2 Teile, vertauscht und verdreht; Klick dreht, Ziehen tauscht | Flag `gr1-offen`, Tür Gruppenraum I |
| Podeste | Murmeln | Murmelbahn (`workshop`), schon vorhanden | – |
| Kartons | Kartons | Kartonbrücke (`workshop`), schon vorhanden | – |
| Lichterschrank | Lichterschrank-Schlüssel | Kabel (`cables`), schon vorhanden | – |
| Pinnwand | fertiges Puzzlebild | Bildpuzzle (`image-puzzle`) kommt davor, schon vorhanden | – |

Jedes Spiel dauert 30–60 Sekunden und geht auch mit der Tastatur: Würfel und Felder drückt man
wie Knöpfe, ein Fototeil wird mit dem ersten Druck gewählt, ein zweiter Druck auf dasselbe Teil
dreht es, auf ein anderes tauscht beide. Die Würfe und die Mischung des Fotos lost der Server bei
jedem Start neu aus.

## Prefabs für den Level-Editor

Alle Rätsel sind Prefabs und im Level-Editor (`./gradlew :game:runChristmasKitaLevelEditor`, `F4`)
verdrahtet. Texte, Antworten, Bilder und Belohnungen sind Eigenschaften.

| Prefab | Zweck | Wichtige Ports |
| --- | --- | --- |
| `kita-item` (Kita-Gegenstand) | Gegenstand mit eigenem Namen, Text, Icon und Bild (beim Benutzen). Liegt in der Welt, wird von einem anderen Prefab gehalten oder direkt übergeben (Schlüssel aus den Spielen). | Aktion *Übergeben*, Ausgang *Gegenstand* |
| `kita-task` (Kita-Aufgabe) | Eintrag im Questlog, sichtbar ab einem Flag, abgehakt ab einem zweiten, mit eigenem Icon für offen und erledigt (z. B. Spielmotiv) | – |
| `kita-elf-door` (Wichteltür) | Tür mit einem Schlüsselloch für einen Gegenstand; nimmt ihn erst, wenn bis zu 8 Flags gesetzt sind, sonst kommt er mit der Antwort zur ersten fehlenden Bedingung zurück; zeigt danach die offene Tür | Slot *Schlüssel*, Events *Geöffnet*, *Falscher Gegenstand* |
| `advent-calendar` | Adventskalender mit bis zu 6 Belohnungen an frei wählbaren Türchen | Slots *Belohnung 1–6*, Aktion *Türchen 24 freigeben*, Events *Belohnung gefunden*, *Türchen 24 geöffnet* |
| `bookshelf` | Regal mit bis zu 8 Büchern (Titel und Text) | Event *Geöffnet* |
| `play-scene` (Spielszene) | Szene, bis zu 4 Beobachtungen, 2–4 Antworten mit Folge und Feedback, Kommentare bei wiederholter Antwort | Aktionen *Szene zeigen*, *Erneut fragen*, Events *Gelöst*, *Falsch beantwortet* |
| `rhyme-riddle` (Reimrätsel) | Freitext mit Toleranzliste, Hinweis, Zwei-Optionen-Fallback | Aktion *Rätsel zeigen*, *Erneut fragen*, Events *Gelöst*, *Falsch beantwortet* |
| `repair` (Wiedergutmachung) | Minigame in 9 Varianten (Legen, Schieben, Hanoi, freies Bauen), bis zu drei Stufen, nicht schließbar; im Level das freie Bauen | Aktion *Wiedergutmachung starten*, Event *Erledigt* |
| `workshop` (Werkstatt) | Murmelbahn mit einstellbarer Zahl an Runden (1–2) oder Kartonbrücke (ein freier Bau), öffnet ab einem Flag | Event *Fertig* |
| `whack-fridolin` (Hau den Fridolin) | Streich nach einer falschen Antwort, nicht schließbar; Treffer beim ersten Mal und Steigerung pro weiterer Runde einstellbar | Aktion *Hau den Fridolin starten*, Event *Erledigt* |
| `gift` (Wichtelpäckchen) | eingepackter Gegenstand mit Anhänger; Papier wegziehen, dann kommt der gehaltene Gegenstand ins Inventar | Slot *Inhalt*, Event *Ausgepackt* |
| `memory` (Memory) | 2 bis 8 Bildpaare mit je einem Satz, Preis im Slot | Slot *Preis*, Event *Gelöst* |
| `rhyme-line` (Reimzeile) | Zettel mit einer Zeile; sichtbar zum Aufheben oder unsichtbar, dann per Aktion gefunden | Aktion *Finden* |
| `rhyme-book` (Reimbuch) | legt die gefundenen Zeilen paarweise auf Seiten, setzt ein Flag | Event *Vollständig* |
| `hint-phone` (Hinweis-Telefon) | Rückfrage, dann Hinweis zum ersten offenen Schritt, auf Wunsch ein konkreterer Tipp und danach die Lösung | – |
| `kita-arcade` (Arcade-Automat) | Wichtel-Hüpfer mit Frau Tannbergs Rekord in der Bestenliste, öffnet ab einem Flag, beste Runde im Spielstand | Events *Gespielt*, *Rekord geknackt* |
| `leaving-npc` (Abgehende Figur) | Figur, die einmal anspricht, dann über bis zu 7 Wegpunkte davonläuft und am letzten Wegpunkt verschwindet, sobald sie niemand mehr sieht; liegt ein Wegpunkt auf einer geschlossenen Tür, öffnet sie sich für die Figur und schließt sich hinter ihr wieder | Aktion *Ansprechen*, Events *Ausgeredet* (nach dem letzten Dialog, bevor sie losgeht), *Gegangen* |
| `kita-child` (Kita-Kind) | eines der 13 Kinder oder Fridolin, mit Blickrichtung; ein beschäftigtes Kind zeigt seine Tätigkeit als Stehanimation in dieser Richtung | Event *Angesprochen* |
| `kita-wall-keypad` (Wand-Zahlenschloss) | Keypad mit denselben Einstellungen, als schmale Seitenansicht an einer Seitenwand ohne Schatten | Events *Correct Code*, *Wrong Code* |
| `kita-minigame` (Kita-Minispiel) | Würfelglück, Verkleiden oder Foto zurechtrücken an einer Ablage; neu startbar bis zum Erfolg, danach Erledigt-Text | Aktion *Minispiel starten*, Event *Geschafft* |

Die Spieltexte liegen in `game/assets/language/christmasKita/{de,en}.json`; Level und Raumcode
geben nur Schlüssel weiter, die `KitaText` baut und `KitaTranslator` erst auf dem anzeigenden
Client auflöst. Reimrätsel nehmen die Antworten jeder Sprache an, und Holzwörter mit Schrift haben
eine `_en`-Variante, die der Client nach seiner Sprache lädt.

Die Spielschriften der Minigames kennen keine typografischen Zeichen: Sie ersetzen „“, – und …
selbst durch `"`, `-` und `...`.

Fortschritt läuft über die vorhandenen **Flags** (`flag-set`, `flag-and-trigger`,
`flag-switch`). Die Prefab-Gruppen im Level heißen wie die Räume, so lassen sie sich im Editor
einzeln ein- und ausblenden.

## Assets

Alle Assets sind umgesetzt. Generierte Bilder stammen von PixelLab (CC0), jede Datei hat eine
`.license.md` daneben.

**Charaktere und Porträts**

| Asset | Umgesetzt |
| --- | --- |
| Spielfiguren Praktikantin und Praktikant | `character/kita_praktikantin/`, `character/kita_praktikant/` (Winterpullover und Schal; Stehen, Gehen, Umfallen), `CharacterClass` `KITA_TRAINEE_WOMAN` und `KITA_TRAINEE_MAN` |
| Kinder-NPCs | 13 benannte Kinder unter `character/kita_<name>/`, etwa zwei Drittel so groß wie die Spielfigur, mit Atmen im Stehen und Laufanimation; die vier Kinder im Garten mit Mütze und Jacke |
| Tätigkeiten der Kinder | Stehanimation in der Blickrichtung: Basteln (Ben, Lotta), Winken (Theo, Pia), Zaubern und Theaterspielen (Elin, Noah), Lego bauen (Ole, Finn), Fangenspielen (Jonas, Ida, Femi); Mira und Karla stehen nur |
| Fridolin (Wichtel) | `character/kita_fridolin/`, so groß wie die Vorschulkinder, rote Zipfelmütze; Stehen in vier Richtungen, nach vorn kichernd (sechs Bilder), Laufanimation; im `kita-child` als Figur `Fridolin` |
| Frau Tannberg (NPC) | `character/kita_tannberg/`, so groß wie die Spielfigur und schmal genug für eine Tür, mit Atmen und Laufanimation, im `leaving-npc` als `Kita-Leiterin` |
| Porträts Fridolin und Frau Tannberg, 1:1 | `rooms/christmasKita/portraits/fridolin_portrait.png`, `rooms/christmasKita/portraits/tannberg_portrait.png` |

**Dekorationen (Deco)**

Umgesetzt mit PixelLab; Bilder unter `game/assets/rooms/christmasKita/deco/`, Einträge im
`Deco`-Enum mit dem Präfix `Kita`. Maßstab: 1 Tile ist etwa 1,17 m, die Heldin etwa 0,75×1,45 Tiles, ein Kind etwa 0,7×1,1.
Die Sprites haben 16 bis 24 Pixel je Tile, meist 20. Das Sofa ist etwa 2,9×1,7 Tiles groß, ein
Kita-Tisch etwa 2×1,33, der Adventskalender etwa 0,77×0,95, die Pinnwand etwa 1,25×1,0 (sie
passt ganz auf den Wandstreifen), die Wichteltür etwa 0,56×0,75. Die Fotowand (etwa 1,25×0,96) hängt an der Nordwand der Piazza in der Ecke bei Gruppenraum I, links vom
Adventskalender; beide passen ganz auf den Wandstreifen. Der Bilderrahmen hängt an der Westwand
neben der Tür von Gruppenraum I und ist deshalb als schmale Seitenansicht gezeichnet, wie die Türen
in den Seitenwänden, etwa 0,33×0,87. Ebenso das Zahlenschloss des Stauraums (`kita-wall-keypad`,
`keypad_side_off.png` und `keypad_side_on.png`, etwa 0,4×0,7): Es hängt auf der Seite der Piazza
an der Wand direkt nördlich der Stauraumtür und wirft keinen Schatten; der Zettel dazu klebt gleich
daneben an der Nordwand.
Kinderstühle (`KitaChair<Farbe>`) sind etwa 0,5×1, der Tisch mit dem Reimbuch (`KitaWritingTable`)
etwa 1,4×1,3. Die Kinderstühle sind von der Seite gezeichnet und schauen nach rechts, sie stehen
links vom Tisch; rechts vom Tisch steht die gespiegelte Fassung (`KitaChair<Farbe>FacingLeft`).
Stuhl und Tisch nutzen die Büro-Sprites, die Büro-Einträge selbst bleiben unverändert.
Adventskalender, Wichteltür, Fotowand, Bilderrahmen, Pinnwand und Leitsatz-Schild haben keinen
Collider: Sie hängen an der Wand und werfen keinen Schatten auf den Boden. Kleine Wandobjekte mit
Büro-Sprites hängen an der Wand, dort verdeckt die Wand ihren Schatten.
Über jeder Tür liegt eine Holzzarge ohne Collider (`KitaDoorFrame` in Nord- und Südwänden,
`KitaDoorFrameSide` in Seitenwänden). Die Engine zeichnet offene Türen nur als Lücke im
Wandstreifen; die Zarge macht sie als Durchgang lesbar. Die Nord- und Südzarge gleicht Pixel für
Pixel der Zarge der geschlossenen Tür und liegt unter den Figuren, fällt auf einer geschlossenen Tür
also nicht auf und bleibt, wenn die Tür im Spiel aufgeht. In Nord- und Südwänden ist der Pfosten nur
1 Pixel breit, der Durchgang also 14 Pixel: So passt Frau Tannberg (14 Pixel) zwischen die Pfosten.
Die Zarge in Seitenwänden ist zwei Kacheln hoch: Unten liegt nur die Schwelle, oben auf der
Wandkachel über der Tür das Wandende aus dem Wandatlas. Die Engine verbindet die Wand durch die Tür
hindurch. Ohne das Wandende liefe sie über der offenen Tür ohne Abschluss weiter, und eine Leiste
quer über der Öffnung läge unter der Figur.

Die Einrichtung (Garderoben, WCs, Büro, Archiv, Stauraum, Theater, Gruppenräume, Bauecke, Garten)
nutzt Kindermöbel im selben Maßstab. Wandobjekte (Poster, Haken, Spiegel, Uhr, Wandtelefon,
Haftnotizen) haben keinen Collider; Möbel am Boden haben einen flachen Collider an ihrer Unterkante.
Frau Tannbergs Abgangsweg (Eingang x22 bis zur Gartentür, auf der Piazza x22 bis x25; ein Wegpunkt
liegt in der Gartentür, die dafür kurz aufgeht, die übrigen liegen auf dem Gartenweg; der letzte
liegt hinter der großen verschneiten Tanne, dort verschwindet sie aus dem Blick) bleibt frei
von Möbeln und Collidern, ebenso der Gang vor der Bürotür und die Felder vor dem Zahlenschloss des
Stauraums.

| Asset | Platzhalter | Umgesetzt |
| --- | --- | --- |
| Weihnachtsbaum (groß, mit/ohne Lichter) | `TreeMedium` + Fackeln | `KitaChristmasTree` (`christmas_tree.png`); `KitaChristmasTreeLit` (`christmas_tree_lit.png`) ist platzierbar, das Licht schalten zwei Sternlampen links und rechts vom Baum (`torch` mit Textur `deco/star_lamp.png`, aus und an) |
| Adventskalender (Wandobjekt) | `Board` | `KitaAdventCalendar` (`advent_calendar.png`) |
| Wichteltür (klein, an der Wand) | `Stickies` | `KitaElfDoor` (`elf_door.png`), offen `KitaElfDoorOpen` (`elf_door_open.png`) |
| Sofa Piazza, Geschenkpapier daneben | `CouchOrange` | `KitaSofa` (`sofa.png`), `KitaWrappingPaper` (`wrapping_paper.png`, ohne Collider) |
| Fotowand / Ausstellungsfläche | `Painting1` | `KitaPhotoWall` (`photo_wall.png`) |
| Bilderrahmen an der Tür, Pinnwand Gartentür | `Painting2`, `Board` | `KitaPictureFrame` (`picture_frame.png`), `KitaPinboard` (`pinboard.png`) |
| Messingschild über dem Bilderrahmen (per Skript, Seitenansicht wie der Rahmen, 24 px je Kachel) | – | `KitaBrassSign` (`brass_sign.png`) |
| Leitsatz-Schild neben Gruppenraum II, leer mit drei Haken, an zwei Nägeln | – | `KitaMottoSign` (`motto_sign.png`) |
| Tagebuchseiten und Wunschzettel | `SheetBlank`, `SheetWritten1` | flach auf Tisch, Wagen oder Hutkiste `KitaSheetOnTable`, `KitaNoteOnTable` (ohne Schatten, über der Figur gezeichnet); im Schnee `KitaSheetInSnow`; an der Wand weiter `SheetWritten1` |
| Morgenkreis auf der Piazza (Teppich mit zwölf Sitzkissen) | – | `KitaMorningCircle` (`morning_circle.png`) |
| Haken und Holzwörter am Schild | – | Die Wörter kommen über das Schild selbst (`kita-motto-sign`, Deko `KitaMottoSign`) an ihren Platz; `KitaWordHook` (`word_hook.png`) hängt nur als Schmuck darunter; die Wort-Bilder `KitaWordLernen`, `KitaWordMit`, `KitaWordFreude` nutzen die Item-Bilder `items/word_*.png` |
| Brettspieltisch rund, Lego-Tisch, Kita-Tische | `TableShort`, `TableLong` | `KitaBoardGameTable`, `KitaLegoTable`, `KitaTable` (`board_game_table.png`, `lego_table.png`, `kita_table.png`) |
| Kleiderstange, Bühne, Stuhlreihe vor der Bühne (Lehnen in vier Farben) | `LabLocker`, `ThinWallHorizontal` | `KitaClothesRack` (`clothes_rack.png`), `KitaStage` (`stage.png`), `KitaChairBack<Farbe>` (`chair_back_*.png`) |
| Podeste in verschiedenen Höhen | `StampingTable` | `KitaPodiums` (`podiums.png`) |
| Boxen mit Stöckchen und Tannenzapfen | `Cabinet` | `KitaNatureBoxes` (`nature_boxes.png`) |
| Sandkasten, Schneemann, Schlitten | `LogBig`, `Bush1`, `Bush2` | `KitaSandbox`, `KitaSnowman`, `KitaSled` (`sandbox.png`, `snowman.png`, `sled.png`) |
| Verschneite Bäume und Büsche | `TreeBig`, `TreeMedium`, `TreeSmall` | `KitaSnowyTreeBig`, `KitaSnowyTreeMedium`, `KitaSnowyBush` (`snowy_*.png`) |
| Küchenzeile Gruppenraum II | `Sink`, `CoffeeMaker` | `KitaKitchenette` (`kitchenette.png`) |
| Kinderbücherregal | `BookShelf` | `KitaBookshelf` (`kids_bookshelf.png`) |
| Tafel auf der Piazza (Kinderzeichnung einer Bausteinmauer) | `LabWhiteboard` | `KitaDrawingBoard` (`drawing_board.png`) |
| Zeugnis-Brief im Büro (Brief mit Hüttenbild) und Zeugnis-Kritzelei im Flur (vier tanzende Figuren), Wandobjekte ohne Collider | `SheetWritten1`, `Stickies` | `KitaHutLetter`, `KitaDanceScribble` (`letter_hut.png`, `dance_scribble.png`, von Hand gepixelt) |
| Zarge offener Türen | – | `KitaDoorFrame`, `KitaDoorFrameSide` (`door_frame.png`, `door_frame_side.png`) |
| Geschenke (3 Farben) | `FolderRed`, `FolderGreen`, `FolderBlue` | `KitaGiftRed`, `KitaGiftGreen`, `KitaGiftBlue` (`gift_red.png`, `gift_green.png`, `gift_blue.png`) als Wichtelpäckchen im Stauraum; ausgepackt zeigt das Prefab `gift` `KitaGiftOpen` (`gift_open.png`, offene Schachtel mit zerrissenem Papier) |
| Wandtelefon (Eingang, Hinweis-Telefon) | `Phone` (stand frei auf der Piazza) | `KitaWallPhone` (`wall_phone.png`) |
| Haftnotiz an der Wand (WC-Zettel, Stauraum-Zettel und -Schild) | `Stickies` | `KitaStickyNote` (`sticky_note.png`); der Wunschbaum behält `Stickies` |
| Garderobe Eingang, Flur, Piazza: Infotafel, Garderobe und Schuhbank als Seitenansicht, Schuhbank, Fächer, Gummistiefel, Fußmatte | – | `KitaNoticeBoard`, `KitaCoatRackSide`, `KitaShoeBenchSide`, `KitaShoeBench`, `KitaCubbies`, `KitaBootsRed`, `KitaBootsYellow`, `KitaDoormat` (`notice_board.png`, `coat_rack_side.png`, `shoe_bench_side.png`, `shoe_bench.png`, `cubbies.png`, `boots_*.png`, `doormat.png`) |
| WCs: Kindertoiletten mit Trennwand, Waschbecken mit Spiegeln, Kinderwaschrinne, Wickeltisch, Handtuchhaken, Zahnputzregal, Spiegel, Papierhandtuchspender, Mülleimer, Tritthocker | `Sink` | `KitaToilet`, `KitaToiletPartition`, `KitaBathMat` (flach am Boden, ohne Schatten), `KitaWashbasins` (zugleich das Waschbecken von `wc1-zettel`), `KitaKidsSink`, `KitaChangingTable`, `KitaTowelHooks`, `KitaToothbrushShelf`, `KitaMirrorSquare`, `KitaPaperTowelDispenser`, `KitaTrashBin`, `KitaStepStool` (`toilet.png`, `toilet_partition.png`, `bath_mat.png`, `washbasins.png`, `kids_sink.png`, `changing_table.png`, `towel_hooks.png`, `toothbrush_shelf.png`, `mirror_square.png`, `paper_towel_dispenser.png`, `trash_bin.png`, `step_stool.png`) |
| Büro und Archiv: Ordnerregal, Archivregal, Aktenkisten, Hängeregistratur, Drucker, Kaffeemaschine, Büropflanze, Wandregal, Urkunde, Wandkalender, Wanduhr | `BookshelfLarge` | `KitaBinderShelf`, `KitaArchiveShelf`, `KitaArchiveBoxes`, `KitaFilingCabinet`, `KitaPrinter`, `KitaCoffeeMachine`, `KitaOfficePlant`, `KitaOfficeWallShelf`, `KitaCertificate`, `KitaWallCalendar`, `KitaWallClock` (`binder_shelf.png`, `archive_shelf.png`, `archive_boxes.png`, `filing_cabinet.png`, `printer.png`, `coffee_machine.png`, `office_plant.png`, `office_wall_shelf.png`, `certificate.png`, `wall_calendar.png`, `wall_clock.png`) |
| Stauraum: Lagerregal, Aktenkisten, Kartonstapel, Schrank mit heraushängender Lichterkette (die Station `lichterkette`); die Kisten mit Weihnachtsschmuck sahen aus wie Geschenke und stehen nicht mehr im Level | – | `KitaStorageShelf`, `KitaArchiveBoxes`, `KitaBoxStack`, `KitaLightsCupboard`, `KitaDecorationBoxes` (`storage_shelf.png`, `archive_boxes.png`, `box_stack.png`, `lights_cupboard.png`, `decoration_boxes.png`) |
| Bauecke: Fluss aus blauen Tüchern mit Kartonbrücke und Schlitten (die Werkstatt `kartonbruecke`) | `KitaTable` | `KitaCardboardBridge` (flach am Boden, ohne Schatten; `cardboard_bridge.png`) |
| Fridolins Reimzettel: Zettel mit Buntstiftzeilen und Herz, Standard-Deko der sichtbaren Reimzeilen | `SheetWritten2` | `KitaRhymeNote` (`rhyme_note.png`) |
| Archiv: Memory-Schachtel auf dem Tisch des Memorys | – | `KitaMemoryBox` (`memory_box.png`) |
| Theater: Kostümkiste (zugleich Versteck eines Bildstücks), Kasperletheater, Standspiegel, Hutkiste, Stuhlstapel, Gruppenfoto, Sternengirlande | `Cabinet` | `KitaCostumeTrunk`, `KitaPuppetTheater`, `KitaStandingMirror`, `KitaHatCrate`, `KitaChairStack`, `KitaGroupPhoto`, `KitaStarGarland` (`costume_trunk.png`, `puppet_theater.png`, `standing_mirror.png`, `hat_crate.png`, `chair_stack.png`, `group_photo.png`, `star_garland.png`) |
| Gruppenräume und Küche: Spielteppich, Spielmatte, Spielzeugregal, Puppenhaus, Schaukelpferd, Sitzsack, Kuscheltiere, Geschirrregal, Tipi, Schaumstoffbausteine, Staffelei, Ballkorb | – | `KitaPlayRug`, `KitaPlayMat`, `KitaToyShelf`, `KitaDollHouse`, `KitaRockingHorse`, `KitaBeanbag`, `KitaStuffedAnimals`, `KitaDishShelf`, `KitaTipi`, `KitaFoamBlocks`, `KitaEasel`, `KitaBallBasket` (`play_rug.png`, `play_mat.png`, `toy_shelf.png`, `doll_house.png`, `rocking_horse.png`, `beanbag.png`, `stuffed_animals.png`, `dish_shelf.png`, `tipi.png`, `foam_blocks.png`, `easel.png`, `ball_basket.png`) |
| Kinderbilder und Poster: Bildergirlande, angepinnte Bilder, ABC-, Handabdruck-, Wetter- und Geburtstagszug-Poster, Haus- und Schneemannbild | – | `KitaDrawingsGarland`, `KitaDrawingsPinned`, `KitaAlphabetPoster`, `KitaHandprintsPoster`, `KitaWeatherPoster`, `KitaBirthdayTrainPoster`, `KitaPaintingHouse`, `KitaPaintingSnowman` (`drawings_garland.png`, `drawings_pinned.png`, `alphabet_poster.png`, `handprints_poster.png`, `weather_poster.png`, `birthday_train_poster.png`, `painting_house.png`, `painting_snowman.png`) |
| Bauecke: Werkbank, Holzstapel, Bastelkisten, Bausteinregal, Legokiste, Bastelwagen, Werkzeugleiste, Whiteboard, Bausteinteppich mit halb gebauter Burg | – | `KitaWorkbench`, `KitaWoodPile`, `KitaCraftBoxes`, `KitaBlockShelf`, `KitaBrickBin`, `KitaCraftCart`, `KitaToolRack`, `KitaWhiteboard`, `KitaBlockRug`, `KitaBlockCastle` (`workbench.png`, `wood_pile.png`, `craft_boxes.png`, `block_shelf.png`, `brick_bin.png`, `craft_cart.png`, `tool_rack.png`, `whiteboard.png`, `block_rug.png`, `block_castle.png`) |
| Garten: Rutsche, Schaukel, Federwippe, Spielhaus, Vogelhaus, Wippe, Dreirad, Klettergerüst, Schubkarre, Bobbycar, Gartenbank (alle verschneit) | – | `KitaSlide`, `KitaSwingSet`, `KitaSpringRider`, `KitaPlayhouse`, `KitaBirdhouse`, `KitaSeesaw`, `KitaTricycle`, `KitaClimbingFrame`, `KitaWheelbarrow`, `KitaBobbyCar`, `KitaGardenBench` (`slide.png`, `swing_set.png`, `spring_rider.png`, `playhouse.png`, `birdhouse.png`, `seesaw.png`, `tricycle.png`, `climbing_frame.png`, `wheelbarrow.png`, `bobby_car.png`, `garden_bench.png`) |

**Items und Bilder** (unter `rooms/christmasKita/`)

| Asset | Stand |
| --- | --- |
| Theater-, Archiv- und Bauecke-Schlüssel, Goldschlüssel (PixelLab), Lichterschrank-Schlüssel mit Lichterketten-Birnen (per Skript) | `items/key_theater.png`, `items/key_archive.png`, `items/key_bauecke.png`, `items/key_lights.png`, `items/key_gold.png` |
| Spielmotive Würfel, Krone, Karton, Murmel, Schneemann (Questlog, Erledigt-Icons) | `items/stamp_dice.png`, `items/stamp_crown.png`, `items/stamp_box.png`, `items/stamp_marble.png`, `items/stamp_snowman.png` |
| Kästchen offen und abgehakt (Questlog) | `menu/task_open.png`, `menu/task_done.png` |
| Holzwörter LERNEN, MIT, FREUDE (Brettchen mit Pixelschrift in Rot, Grün und Blau) | `items/word_lernen.png`, `items/word_mit.png`, `items/word_freude.png` |
| Leitsatz-Bilder groß (Bausteinmauer, Brief von Karla und Finn, Nuri-Tanz; Schrift im Bild auf Deutsch und mit `_en` auf Englisch, der Brief trägt nur die Namen und gilt für beide Sprachen) | `images/drawing_blocks.png`, `images/letter_hut.png`, `images/drawing_dance.png` (300 × 224 bzw. 224 × 300) |
| Murmeln, Hüte, Würfel, leere Kartons | `items/marbles.png`, `items/hats.png`, `items/dice.png`, `items/boxes.png` |
| Krone, Zylinder, Zauberhut einzeln (PixelLab, Minispiel Verkleiden) | `items/hat_crown.png`, `items/hat_top.png`, `items/hat_wizard.png` |
| Foto (3×) + Bild je Foto (Naturmaterial: Stöcke und Zapfen ohne Vorlage; Origami-Boot neben der Faltvorlage; Brettspiel mit Würfel), das Icon zeigt dasselbe Merkmal wie das Bild | Icons `items/photo_*.png`, Bilder `images/photo_*.png` |
| Puzzlebild „Kinder bauen zusammen eine Hütte“ (quadratisch, **höchstens 300 px**: das Puzzle-UI ist 3,4-mal so breit wie das Bild und passt sonst nicht ins Fenster) | `images/picture_hut.png` (256 px) |
| Büroschlüssel (Schlüssel mit rotem Anhänger) | im Level und im Inventar `items/office_key_world.png` (16 px auf 32 px Fläche, damit er als Weltobjekt schlüsselgroß bleibt), beim Benutzen `items/office_key.png` |
| Minigame-Sprites Fridolin, Stern, Schlitten der Kartonbrücke | `items/wichtel.png` (Fridolin kichert, sechs Bilder nebeneinander), `items/star.png`, `items/sled.png` (fährt nach bestandenem Test über die Brücke, dann schließt die Oberfläche) |
| Wichtel-Hüpfer: Arcade-Automat (PixelLab), Schneeball, Geschenk, Geschenkstapel (PixelLab) | `deco/arcade_machine.png`, `items/snowball.png`, `items/gift.png`, `items/gift_stack.png` |
| Hintergrund des Hauptmenüs (960 × 540, verschneite Kita am Abend, Weihnachtsbaum, Wichteltür; Mitte frei für Titel und Menü) | `menu/menu_background.png`; die Akzentfarbe des Menüs (Spieltitel) ist Goldgelb |
| Floor-Design „Kita“ (Holzboden) und Schnee draußen | `KITA` als Grunddesign (Eichendielen, Putzwände mit Holzsockel, Holztüren mit Fenster (Nord/Süd füllen die ganze Wandkachel, in den Seitenwänden sind sie ein Durchgang mit Schwelle, geschlossen mit Türblatt von oben)); per `design-label-region` `KITA_CARPET` in den Gruppenräumen, `KITA_TILES` in den WCs und der Küchenecke, `KITA_LINOLEUM` in Büro und Archiv, `SNOW` im Garten mit Holzzaun, `SNOW_PATH` als Weg, `KITA_GARDEN_DOOR` für die Gartentür (Kita-Tür, offen mit Pflaster und Schnee wie `SNOW_PATH`); Böden mit Varianten, Schachbrettmuster aus |

**Musik**: nur im Spiel (nicht im Hauptmenü): „Stille Nacht“ (Gruber, gemeinfrei) als Instrumental der Concert Band der United States Air Force Band of the Rockies, Aufnahme gemeinfrei (US-Regierungswerk). Als Mono-WAV `game/assets/sounds/kita_silent_night.wav` (Quelle und Lizenz in `kita_silent_night.license.md`), gespielt vom Prefab `background-music` (Instanz `music` im Level, Schleife, folgt den Lautstärke-Einstellungen).

**Sound (optional)**: Glöckchen beim Türchen, Papierrascheln.

## Studie: Einwilligung, Tracking, Achievements, Umfragen, Credits

Die Kita hat dieselbe Studien-Infrastruktur wie Morph & Co.; der Code liegt in `rooms/christmaskita/meta/`.

**Einwilligung und Lauf**: Das Hauptmenü fragt über `TrackingConsentFeature` (Texte aus `escapeRoom`,
Block `trackingConsent`, unverändert) nach der Einwilligung, Raum-ID `christmas-kita`. Entscheidung und
Run-ID stehen in `christmaskita-tracking.json` neben dem Spielstand (`KitaSave`); ein fortgesetzter Lauf
behält seine Run-ID, die Entscheidung gilt über jeden Neustart. Der Spielstand selbst ist unverändert,
alte Spielstände laden weiter (und bekommen eine neue Run-ID). Ohne Einwilligung gibt es weder Tracking
noch Umfragen. Die Datenschutzerklärung steht in den Einstellungen.

**Tracking** (`KitaTracking`, `KitaProgress`, nur Server): Rätsel-IDs sind die Namen aus
`KitaTracking.Puzzle` in Kleinschreibung mit Bindestrich, etwa `photo-frame`, `keypad`, `scene-lego`,
`rhyme-3`, `finale`. Ein Telefon-Rätsel gilt als begonnen, sobald der vorige Schritt des Haustelefons
erledigt ist, die übrigen über eine eigene Tabelle (Geschenke und Memory mit dem Stauraum bzw. Archiv,
`rhyme-1` mit `sofa-bereit`, jeder weitere Reim mit dem vorigen). Gelöst wird über die Flags des Levels
bzw. die Prefab-Ereignisse (Adventskalender, Memory, Geschenke, `reim-4`). Versuche: jede Szenenantwort
(`choice`, Optionsnummer), jede Reimantwort (`text` oder `choice`) und jeder Code am Zahlenschloss.
Hinweise: jede Stufe des Haustelefons als `hintUsed` mit der Hinweis-ID `<Flag des Schritts>:<Stufe>`,
etwa `gr1-offen:2`.

**Achievements** (`achievements/christmas-kita.json`, Texte unter `achievements.christmaskita_*` in den
Kita-Sprachdateien, weil das Popup dieses Präfix fest nutzt): erster Raum, Adventskalender, alle Räume,
Reimbuch, rechtzeitig, schnell (mehr als 20 Minuten übrig), ohne Haustelefon, nur erste Hinweise, alle
Reime ohne Fehler. Die Ende-Achievements gibt es nur beim rechtzeitigen Schluss. „Hau den Fridolin“,
Highscore und Tannbergs Geheimnis (die letzten beiden versteckt) schalten Minispiele und Arcade über
`KitaAchievements.X.unlock(player)` frei.

**Umfragen** (`surveys/{pre,post}-{a,b}-christmas-kita.json`): Datenerfassung, Ausbildung, Kita-Praxis,
Spielerfahrung und ein Wissenstest mit acht Fragen (vier Spielformen, Freiwilligkeit, Fantasie, Spiel als
Lernfeld, Interaktion und Integration). Vorher und nachher stehen dieselben Fragen mit anders gemischten
Antworten; Variante b stellt sie in anderer Reihenfolge. Die richtige Antwort hat jeweils die Options-ID
der Frage: `regelspiel`, `funktionsspiel`, `konstruktionsspiel`, `rollenspiel`, `freiwilligkeit`,
`fantasie`, `lernfeld`, `interaktion`. Nachher kommen Selbsteinschätzung jetzt und rückblickend,
Lernhilfe, Schwierigkeit, Spaß, eine Bewertung der einzelnen Rätsel und offenes Feedback dazu.
Die Vorher-Umfrage kommt vor dem Intro, nur bei einem neuen Lauf (`intro`, `pre-survey`).

**Ende**: `ende` (`quit-game`) zeigt nach dem Schlusstext die Credits (`credits/christmas-kita.json`),
dann die Nachher-Umfrage, dann endet das Spiel; das gilt auch für den späten Schluss.

**Uhrzeit im Schlusstext**: Beim Lösen von `reim-4` schreibt `KitaClock` die Uhrzeit in
`abschluss.page-1`: 15:00 plus die verbrauchte Zeit des Countdowns, höchstens 15:59, deutsch
„15:42 Uhr“, englisch „3:42 pm“. Der späte Schluss bleibt bei 16:00.
