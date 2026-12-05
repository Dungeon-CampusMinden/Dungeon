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
  nach 15, 30, 45 und 55 Minuten, wie es bei den wartenden Kindern aussieht. Die Minigames halten
  die Uhr nicht an. Läuft die Zeit ab, endet das Spiel nicht: Die Eltern sind da, die Feier beginnt
  verspätet. Man spielt weiter und bekommt am Ende den traurigen Schluss (siehe Spannungsbogen).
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
| Ende | Rechtzeitig: Feier und Mail von Frau Tannberg. Zu spät: Die Feier beginnt verspätet, die Kinder sind traurig, und du versprichst Fridolin, es nächstes Jahr besser zu machen. | Erleichterung oder Wehmut |

## Raumplan

Der Plan folgt der Skizze. Der Level ist 58 × 32 Kacheln groß, y = 0 ist unten.

```text
 y=31 ┌──────────────────────────────── Außengelände (Schnee) ───────────────────────────────┐
      │  Bäume       Sandkasten     Fangenspiel-Kinder       Schneefläche                    │
 y=22 ├────────────┬──────────[🔒 Puzzle-Tür]──────────────┬───────┬─────────────────────────┤
      │ Gruppen-   │ Fotowand Adventskalender Sofa (Ende)   │Stau-  │ Gruppenraum II          │
      │ raum I     │                                        │raum   │ Küche, Podeste, Bücher  │
      │ Bücherregal│  Weihnachtsbaum + Geschenke   Tische   ├───────┤                         │
      │ Brettspiel-🔒Foto            Würfeltisch            │ WC    │                         │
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

### Ankunft und verschlossene Türen

Nach dem Intro spricht Frau Tannberg dich im Eingang von selbst an (`leaving-npc`). Danach läuft
sie mittig durch die Nordtür und über die Piazza zur Gartentür los, „die Kinder im Turnraum
hinhalten“, und verschwindet, sobald sie nicht mehr im Bild ist. Nach dem Laden kommt sie nicht
wieder.

- **Büro:** Anfangs abgeschlossen (`door-lock`). Der Büroschlüssel liegt in der Kuschelecke von
  Gruppenraum I. Das Büro wird also erst nach Gruppenraum I gebraucht: für den Brief an der
  Pinnwand (Wortschloss) und das Bildstück im Schrank.
- **Stauraum:** Fridolin hat ein Zahlenschloss angebracht (`kita-wall-keypad`, Code `5914`).
  Es hängt an der Wand neben der Stauraumtür. Der Zettel daneben sagt, wo der Code steckt: die
  drei Türchen des Adventskalenders mit den Fotos, die kleinste Zahl zuerst. Wer die Fotos gesucht
  hat, kennt die Türchen 5, 9 und 14 schon. Sie stehen auch in der Beschreibung der Fotos und
  bleiben im Kalender offen.

## Rätsel: von der Vorlage zum Spiel

Die Vorlage ist inhaltlich stark, ihre Rätsel liegen aber offen: Fotos liegen bereit, der Code
steht im Buch, Gegenstände liegen auf der Piazza. Die Umsetzung **versteckt** deshalb die
Rätselzutaten in Minigames und Orten und lässt die Spielerin Zusammenhänge selbst herstellen.

### Rätsel 1 – Funktionen des Spiels (Räume erspielen)

| Raum | Funktion | Vorlage | Umsetzung |
| --- | --- | --- | --- |
| Gruppenraum I | Freiheit / Selbstentfaltung | Fotos liegen aus, richtiges wählen | Die **Fotowand** in der Ecke bei Gruppenraum I ist leer. Fridolin hat die drei Fotos im **Adventskalender** versteckt. Die Spielerin legt ein Foto in den **Bilderrahmen an der Tür** (Item-Receptacle). Ein falsches Foto bringt Feedback, warum es zu zielgerichtet ist. |
| Außengelände | Interaktion / Integration | Puzzle liegt vor der Tür | Das Bild „Kinder bauen zusammen eine Hütte“ ist in **6 Teile** zerrissen, verteilt auf Adventskalender (2), ein Geschenk, Büroschrank, Kostümkiste im Theater und Papierkorb im Archiv. Zusammengesetzt wird im vorhandenen Puzzle-UI, das fertige Bild kommt an die **Pinnwand an der Gartentür**. |
| Gruppenraum II | Lernen | Altes Buch mit Code | Das Buch steht im **Bücherregal von Gruppenraum I**, zwischen anderen Büchern (Canvas-Minigame „Bücherregal stöbern“). Den Code „Lernen mit Freude“ gibt man in die **Einloggmaske am Türcomputer** im Flur ein. |

### Rätsel 2 – Spielformen (Gegenstände in die richtigen Räume)

Die vier Gegenstände liegen nicht einfach herum, jeder steckt in einem Minigame in den beiden
Lagerräumen. Die Minigames lassen sich erst spielen, wenn der passende Raum offen ist. Vorher
liegt dort ein Glitzerzettel von Fridolin (*„Erst die Tür, dann die Schätze!“*):

| Gegenstand | Versteck | Spielbar ab | Ziel (Receptacle) | Spielform |
| --- | --- | --- | --- | --- |
| Würfel | **Weihnachts-Memory** im Stauraum | `gr1-offen` | Brettspieltisch in Gruppenraum I | Regelspiel |
| Hüte | Geschenk im Stauraum | `gr1-offen` | Kleiderstange im Theaterraum | Fantasie- und Rollenspiel |
| Murmeln | **Murmel-Memory** im Archiv | `gr2-offen` | Podeste in Gruppenraum II | Funktionsspiel |
| Leere Kartons | Geschenk im Archiv | `gr2-offen` | Boxen im Bauraum | Konstruktionsspiel |

Ist eine Ablage erledigt, öffnet sie kein Inventar mehr, sondern zeigt nur noch einen Text
(`done-text`), z. B. *„Die Würfel liegen beim Brettspiel bereit.“*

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

> Status: **umgesetzt**, bis auf den Festplan (siehe 5). Grundlage ist das frühere Konzept
> „Weihnachten im Monsterkindergarten – Reimsuche und Wiedergutmachung“. Es behandelt dieselben
> vier Fachinhalte, macht sie aber deutlich spielerischer. Die Ideen sind an Fridolin, die
> Kita-Figuren und den Countdown angepasst.

### Was das Monster-Konzept anders macht

| Prinzip | Monster-Konzept | Übertragung |
| --- | --- | --- |
| Beobachten statt lesen | Szenen öffnen erst nach drei Beobachtungen (Kind A, Gegenstand, Kind B) die Antworten | umgesetzt |
| Folgen zeigen | Jede Antwort hat eine sichtbare Folge im Spiel, nicht nur ein Feedback | umgesetzt, als Folgetext vor dem Feedback |
| Wiedergutmachung statt Strafe | Fehler führen zu einer passenden Reparatur | umgesetzt für Fotowand und Szenen |
| Herleiten statt ablesen | „Lernen mit Freude“ aus drei Kinderzeugnissen mit je zwei Wortstempeln erschließen | umgesetzt |
| Selbst tun | Spielformen danach wirklich spielen | umgesetzt: Murmelbahn, Kartonbrücke |
| Sammeln über die ganze Karte | acht Reimzeilen, im Reimbuch zu Paaren gelegt | umgesetzt |
| Synthese im Finale | Festplan: Spielbereiche nach Regeln aus den Szenen auslegen | weggelassen |
| Hilfe auf Wunsch | Festpost mit Brief und ausklappbarem Tipp | umgesetzt als Kita-Telefon |

### Ablauf und Spieldauer

Geschätzte Dauer für eine Gruppe, die den Raum nicht kennt. Gemessen ist nur, wie lange die
einzelnen Minigames im Playtest gebraucht haben. Lesen, Suchen und Laufen sind geschätzt.

| Phase | Inhalt | Dauer |
| --- | --- | --- |
| Ankunft, Spurensuche | Intro, Frau Tannberg, Wichteltür, Glitzerspur, Wunschzettel | 4–6 min |
| Schlösser | Büroschlüssel in der Kuschelecke, Zahlenschloss am Stauraum | 2–3 min |
| Gruppenraum I | Adventskalender (drei Fotos), Fotowand, Höhle bei falschem Foto | 5–8 min |
| Außengelände | Geschenk, vier Puzzleteile, Pinnwand | 4–6 min |
| Gruppenraum II | drei Wortstempel, Türcomputer | 4–6 min |
| Spielsachen | zwei Memorys und zwei Geschenke in den Lagerräumen, vier Ablagen | 7–10 min |
| Werkstätten | Murmelbahn und Kartonbrücke, je drei Runden | 7–10 min |
| Die Kinder | vier Beobachtungsszenen, Wiedergutmachungen bei Fehlern | 10–14 min |
| Lichterkette | Kabel-Minigame | 2–3 min |
| Fridolins Reime | sechs offene Zeilen finden, Reimbuch, vier Deutungen am Sofa | 8–12 min |
| Fehler und Streiche | Wichtelstreiche, Wiedergutmachungen | 2–6 min |
| **Summe** | | **etwa 50–80 min** |

Die 60 Minuten sind für eine erste Runde knapp. Das ist gewollt: Wer länger braucht, erlebt den
traurigen Schluss, aber spielt zu Ende. Soll eine typische Gruppe rechtzeitig fertig werden, ist
die einfachste Stellschraube die Dauer des `countdown` (z. B. 75 Minuten).

### 1. Drei Türen mit mehr Tiefe

**Fotowand (Gruppenraum I).** Wer ein falsches Foto in den Rahmen legt, muss erst selbst eine Höhle
bauen (`repair`, Modus *Höhle*): Tuch, zwei Äste und ein Kissen an ihren Platz legen, die
Bastelvorlage passt nirgends („Die Kinder haben ganz ohne Anleitung gebaut“). Danach darf man
erneut wählen.

**Mosaik am Gartentor (Außengelände).** Bleibt das Bildpuzzle. Zwei Stücke liegen offen auf der
Piazza, nur zwei stecken in Minigames. Der Adventskalender gibt die drei Fotos, ihre Türchen sind zugleich der Code des Stauraums.

**Wortschloss (Gruppenraum II).** Über der Tür stand „Lernen mit Freude“. Fridolin hat die Wörter
abgekratzt, übrig ist „_____ ___ ______“. Die Lösung steckt in drei **Kinderzeugnissen** mit je
zwei Wortstempeln, nur einer passt:

| Fundort | Zeugnis | Stempel | Passend |
| --- | --- | --- | --- |
| Tafel auf der Piazza | Die erste Mauer fiel um, beim zweiten Versuch legen die Kinder breite Steine unten. | LERNEN / KOPIEREN | LERNEN |
| Pinnwand im Büro | Karla hält das Dach, Finn baut die Stützen. „Finn baut das Dach ___ Karla.“ | MIT / FÜR | MIT |
| Kritzelei im Flur | Nuri erfindet einen Tanz, und die anderen machen lachend mit. | FREUDE / PFLICHT | FREUDE |

Ein falscher Stempel löst einen Wichtelstreich aus, danach darf man neu wählen. Eine falsche Eingabe
am Türcomputer quittiert ein Piepen und Kichern hinter der Tür. Das uralte Buch verrät das Passwort
nicht mehr.

### 2. Werkstätten: Spielformen selbst spielen

Liegen alle vier Spielsachen richtig (Flag `spielformen`), öffnen zwei Werkstätten
(`workshop`). Jede hat drei Runden und gibt am Ende eine versteckte Reimzeile frei.

- **Murmelbahn auf den Podesten (Funktionsspiel).** Raster mit Rinnen, ein Klick dreht eine Rinne um
  90°. „Murmel loslassen“ zeigt die Fahrt. Bleibt die Murmel hängen, sagt das Brett, wo. Drei Bahnen
  mit steigender Größe (5×3, 7×5, 8×5).
- **Kartonbrücke in der Bauecke (Konstruktionsspiel).** Kartons mit Länge und Tragkraft über einen
  Fluss aus blauen Tüchern legen. Drei Fahrten mit wachsender Last (Kuscheltier, Bausteinkiste,
  Geschenkschlitten). Ein zu schwacher Karton bricht sichtbar ein; nur ihn tauschen und neu testen.

### 3. Spielszenen als Beobachtung mit Folgen

Jede Szene öffnet ein **Szenenbild** (Canvas) mit drei anklickbaren Karten, z. B. Ole, die
Bausteinkiste, Finn. Erst nach allen Beobachtungen erscheint unter den Karten die Frage
*„Wie reagierst du?“* mit vier Antworten in Ich-Form. Alles bleibt im Canvas, die Szene bleibt
also sichtbar, während man entscheidet. Jede Antwort erzählt zuerst ihre **Folge**, dann kommt
das Feedback.

Bei einer falschen Antwort sabotiert Fridolin genau diese Situation. Die Spielenden machen sie in
einem kleinen Minigame wieder gut (`repair`) und dürfen dann neu entscheiden. Wählt man dieselbe
falsche Antwort noch einmal, gibt es kein Minigame mehr, nur einen frechen Kommentar von Fridolin.

Jede Szene hat drei Wiedergutmachungen. Die erste falsche Antwort bringt die schwerste, jede
weitere eine leichtere, ab der dritten bleibt es bei der leichtesten:

| Szene | 1. schwer | 2. mittel | 3. leicht |
| --- | --- | --- | --- |
| Der Lego-Stein | Schiebepuzzle: Kistenetikett „BAUSTEIN“ | Fahrzeugskizze legen | den blauen Stein im Bauraum suchen |
| Die Zauberschule | Schiebepuzzle: Plakat „ZAUBEREI“ | Einladung für Mira legen | Miras Umhang im Theater suchen |
| Remmidemmi | Zapfenturm (Türme von Hanoi, 4 Teile, mind. 15 Züge) | Spielbrett: Figuren zurück in ihre Häuser | den weggekickten Würfel suchen |
| Fangenspielen | Schiebepuzzle: Schild „LAUFBAHN“ | Rundkurs im Schnee legen | Karlas Mütze im Schnee suchen |

Die Schiebepuzzles starten jeweils 20 Züge vom Ziel entfernt.

Die Lege-Spiele haben ein Ablenkteil, das nirgends passt. Gelegte Teile lassen sich wieder
herausziehen und neu legen. Die allgemeinen Streiche (Chaos,
Fangen) bleiben für Ablagen, Pinnwand, Wortstempel und Reime.

### 4. Fridolins Reime: Zeilen sammeln

Fridolin hat seine vier Reime zerrissen. Die **acht Zeilen** (`rhyme-line`) liegen in der ganzen
Kita, zwei davon geben die Werkstätten frei. Gefundene Zeilen sind Flags, sie bleiben also beim
Speichern erhalten. Im **Reimbuch** auf der Piazza (`rhyme-book`) legt man je zwei Zeilen, die sich
reimen, auf eine Seite. Sind alle vier Seiten voll, ruft Fridolin zum Sofa. Dort deutet man die
Reime wie bisher im Freitext.

| Reim | Zeile 1 (Fundort) | Zeile 2 (Fundort) | Lösung |
| --- | --- | --- | --- |
| Freude | Kuschelecke, Gruppenraum I | Murmelbahn | Freude |
| Freiwilligkeit | Wunschbaum, Piazza | Baumstamm im Garten | Freiwilligkeit |
| Fantasie | Kleiderstange, Theater | Würfeltisch, Piazza | Fantasie |
| Prozess | Holzvorrat, Bauecke | Kartonbrücke | Prozess |

### 5. Festplan: weggelassen

Geplant war, dass Fridolin nach den Reimen noch einen Festplan verlangt. Das passt nicht zur Story:
Am Sofa zeigt er sich, erzählt sein Motiv und lässt sich von den Reimen überzeugen. Das ist der
Höhepunkt. Eine weitere Forderung danach wirkt wie ein angehängter Arbeitsauftrag, verlängert das
Spiel um etwa sechs Minuten und wiederholt nur die Regeln der Szenen. Das Finale endet deshalb mit
den Reimen.

### 6. Hilfe auf Wunsch: das Kita-Telefon

Im Eingang hängt ein Telefon an der Wand, rechts neben der Tür zur Piazza (`hint-phone`). Es fragt
zuerst: *„Möchtest du wirklich einen Hinweis? Oder knobelst du lieber selbst weiter?“* Erst bei „Ja“
gibt Frau Tannberg einen Tipp zum ersten offenen Schritt, auf Wunsch einen genaueren. Hinweise
kosten keine Zeit. Die Schritte sind Flags in Spielreihenfolge: `gr1-offen`, `stauraum-offen`,
`buero-offen`, `gr2-offen`, `spielformen`, `garten-offen`, `lichterkette`, `murmelbahn`,
`kartonbruecke`, `szenen`, `reime-komplett`, `fertig`.

### 7. Zeit abgelaufen: der traurige Schluss

Läuft der Countdown ab, schreibt Frau Tannberg, dass die Eltern da sind und die Feier später
beginnt (Flag `zu-spaet`). Das Spiel geht weiter. Nach dem letzten Reim wählt `ende-check` den
Schluss: rechtzeitig die Feier, zu spät der Schluss `abschluss-spaet`. Die Kinder haben zu lange
gewartet, für ihr großes Spiel bleibt kaum Zeit, und du versprichst Fridolin, es nächstes Jahr
besser zu machen. Beide Schlüsse beenden das Spiel als gelöst.

## Minigames (Canvas)

Alle Minigames sind eigene Canvas-Node-Typen. Ihr Verhalten steckt im Node selbst, deshalb sind
sie über Prefab-Eigenschaften frei konfigurierbar. Der Server entscheidet über Belohnungen.

| Minigame | Prefab | Was man tut | Dauer |
| --- | --- | --- | --- |
| Adventskalender | `advent-calendar` | 24 Türchen in fester, gemischter Anordnung öffnen: Fotos, Puzzleteile, Wichtelsprüche, Spiel-Fakten. Türchen 24 öffnet erst im Finale. | 3–5 min |
| Geschenk auspacken | `gift` | Geschenkpapierfetzen aus dem goldenen Rahmen um das Paket ziehen, bis keiner mehr darin liegt | je 1 min |
| Memory | `memory` | 6 Paare (Würfel) bzw. 8 Paare (Murmeln) aufdecken | je 2–3 min |
| Bücherregal | `bookshelf` | Buchrücken anklicken, im alten Buch steht der Code | 1–2 min |
| Wichtel-Chaos | `wichtel-prank` | Streich: Spielsachen in Bücher-, Verkleide- und Bastelkiste sortieren | 30–60 s |
| Fang den Wichtel | `wichtel-prank` | Streich: Fridolin anklicken, wenn er aus einem Schneehügel schaut | 20–40 s |
| Wiedergutmachung | `repair` | Teile legen (Höhle, Fahrzeugskizze, Einladung, Rundkurs, Spielbrett), Zapfenturm (Hanoi), Schiebepuzzles, Suchspiele | je 30–90 s |
| Murmelbahn | `workshop` | Rinnen drehen, Murmel loslassen, drei Bahnen | 3–5 min |
| Kartonbrücke | `workshop` | Kartons nach Länge und Tragkraft legen, drei Fahrten | 3–5 min |
| Szenenbild | `play-scene` | drei Beobachtungskarten anklicken, dann im selben Bild antworten | je 30 s |
| Reimbuch | `rhyme-book` | gefundene Zeilen paarweise auf vier Seiten legen | 1–2 min |

**Optik:** Die Minigames folgen dem Look der vorhandenen Dungeon-Minigames (z. B. Kabel):
Papier-Paneele mit Schlagschatten, dunkle Tinten-Schrift, das Spiel scheint dahinter durch. Jedes
Minigame liegt auf einem eigenen Spielbrett (Nachthimmel mit Schneehügeln, Holztisch, Filz,
Bücherregal mit aufgeschlagenem Buch, Kita-Boden, Schneegarten). Türchen schwingen auf, Karten
drehen sich um, aus dem Geschenk steigt der Inhalt mit Funkeln. Grafiken wie Fridolin, Schleife
und Stern sind kleine Pixelart-Bilder aus `rooms/christmasKita/items/`; `KitaArt` zeichnet Tafeln
und Dekoration aus Code.

Vorhandene Minigames, die wiederverwendet werden: **Bildpuzzle** (Außengelände),
**Papierkorb** (Archiv), **Kabel** (Lichterkette), **Text-Keypad** (Einloggmaske).

## Neue Prefabs für den Level-Editor

Alle Rätsel sind Prefabs und im Level-Editor (`./gradlew :game:runChristmasKitaLevelEditor`, `F4`)
verdrahtet. Texte, Antworten, Bilder und Belohnungen sind Eigenschaften.

| Prefab | Zweck | Wichtige Ports |
| --- | --- | --- |
| `kita-item` (Kita-Gegenstand) | Gegenstand mit eigenem Namen, Text, Icon und Bild (beim Benutzen). Liegt in der Welt oder wird von einem anderen Prefab gehalten. | Ausgang *Gegenstand* |
| `advent-calendar` | Adventskalender mit bis zu 6 Belohnungen an frei wählbaren Türchen | Slots *Belohnung 1–6*, Aktion *Türchen 24 freigeben*, Events *Belohnung gefunden*, *Türchen 24 geöffnet* |
| `gift` | Geschenk zum Auspacken mit Anhänger-Text, optional erst ab einem Flag | Slot *Inhalt*, Event *Ausgepackt* |
| `memory` | Memory mit 2–8 Paaren aus frei wählbaren Bildern, optional erst ab einem Flag | Slot *Preis*, Event *Gelöst* |
| `bookshelf` | Regal mit bis zu 8 Büchern (Titel und Text) | Event *Geöffnet* |
| `play-scene` (Spielszene) | Szene, bis zu 4 Beobachtungen, 2–4 Antworten mit Folge und Feedback, Kommentare bei wiederholter Antwort | Aktionen *Szene zeigen*, *Erneut fragen*, Events *Gelöst*, *Falsch beantwortet* |
| `rhyme-riddle` (Reimrätsel) | Freitext mit Toleranzliste, Hinweis, Zwei-Optionen-Fallback | Aktion *Rätsel zeigen*, *Erneut fragen*, Events *Gelöst*, *Falsch beantwortet* |
| `wichtel-prank` (Wichtelstreich) | Strafminigame nach falscher Antwort, abwechselnd oder fest, wird mit jedem Streich länger | Aktion *Streich spielen*, Event *Erledigt* |
| `repair` (Wiedergutmachung) | Minigame in 13 Varianten (Legen, Schieben, Hanoi, Suchen), bis zu drei Stufen, nicht schließbar | Aktion *Wiedergutmachung starten*, Event *Erledigt* |
| `workshop` (Werkstatt) | Murmelbahn oder Kartonbrücke mit drei Runden, öffnet ab einem Flag | Event *Fertig* |
| `rhyme-line` (Reimzeile) | Zeile eines Reims, sichtbar im Level (ohne Kollision, verschwindet beim Aufheben) oder versteckt | Aktion *Finden*, Event *Gefunden* |
| `rhyme-book` (Reimbuch) | paart die gefundenen Zeilen, setzt ein Flag | Event *Vollständig* |
| `hint-phone` (Hinweis-Telefon) | Rückfrage, dann Hinweis zum ersten offenen Schritt, auf Wunsch genauer | – |
| `leaving-npc` (Abgehende Figur) | Figur, die einmal anspricht, dann über Wegpunkte davonläuft und verschwindet, sobald sie niemand mehr sieht | Aktion *Ansprechen*, Event *Gegangen* |
| `kita-child` (Kita-Kind) | eines der 13 Kinder mit Blickrichtung; ein beschäftigtes Kind zeigt seine Tätigkeit als Stehanimation in dieser Richtung | Event *Angesprochen* |
| `kita-wall-keypad` (Wand-Zahlenschloss) | Keypad mit denselben Einstellungen, als schmale Seitenansicht an einer Seitenwand ohne Schatten | Events *Correct Code*, *Wrong Code* |

Die Spielschriften kennen keine typografischen Zeichen: Texte im Level nutzen deshalb `"`, `-`
und `...` statt „“, – und …. Die Minigames ersetzen solche Zeichen selbst.

Fortschritt läuft über die vorhandenen **Flags** (`flag-set`, `flag-and-trigger`,
`flag-switch`). Die Prefab-Gruppen im Level heißen wie die Räume, so lassen sie sich im Editor
einzeln ein- und ausblenden.

## Assets, die noch generiert werden müssen

Die Platzhalter sind vorhandene Texturen. Zeilen mit „umgesetzt“ sind durch generierte Assets
ersetzt.

**Charaktere und Porträts**

| Asset | Platzhalter | Hinweis |
| --- | --- | --- |
| Spielfiguren Praktikantin und Praktikant | `Wizard`, `Hunter` | umgesetzt: `character/kita_praktikantin/`, `character/kita_praktikant/` (Winterpullover und Schal; Stehen, Gehen, Umfallen), `CharacterClass` `KITA_TRAINEE_WOMAN` und `KITA_TRAINEE_MAN` |
| Kinder-NPCs (mind. 6 Varianten, Animation wie `character/char03`) | `Villager`, `Rogue` | umgesetzt: 13 benannte Kinder unter `character/kita_<name>/`, etwa zwei Drittel so groß wie die Spielfigur, mit Atmen im Stehen und Laufanimation; die vier Kinder im Außengelände mit Mütze und Jacke |
| Tätigkeiten der Kinder | – | umgesetzt als Stehanimation in der Blickrichtung: Basteln (Ben, Lotta), Winken (Theo, Pia), Zaubern und Theaterspielen (Elin, Noah), Lego bauen (Ole, Finn), Fangenspielen (Jonas, Ida, Femi); Mira und Karla stehen nur |
| Frau Tannberg (NPC) | `Knight` | umgesetzt: `character/kita_tannberg/`, so groß wie die Spielfigur und schmal genug für eine Tür, mit Atmen und Laufanimation, im `leaving-npc` als `Kita-Leiterin` |
| Porträt Fridolin (Wichtel), 1:1 | `rooms/automaton/kleene_portrait.png` | umgesetzt: `rooms/christmasKita/portraits/fridolin_portrait.png` (neu im Stil des Tannberg-Porträts) |
| Porträt Frau Tannberg, 1:1 | `rooms/ki/quinlan_portrait.png` | umgesetzt: `rooms/christmasKita/portraits/tannberg_portrait.png` |
| Neuer NPC-Typ „Kind“ | – | umgesetzt: eigenes Raum-Prefab `kita-child` (Kita-Kind) statt Einträgen in `NpcPrefab.Appearance` |

**Dekorationen (Deco)**

Umgesetzt mit PixelLab; Bilder unter `game/assets/rooms/christmasKita/deco/`, Einträge im
`Deco`-Enum mit dem Präfix `Kita`. Maßstab: 1 Tile ist etwa 1 m, die Heldin etwa 1×2 Tiles. Das Sofa
ist etwa 2,9×1,7 Tiles groß, ein Basteltisch etwa 2×0,95, der Adventskalender etwa 0,7×0,9, die
Pinnwand etwa 0,8×0,9 (sie passt ganz auf den Wandstreifen), die Wichteltür etwa 0,55×0,7. Die
Fotowand (etwa 1,35×0,9) hängt an der Nordwand der Piazza in der Ecke bei Gruppenraum I, links vom
Adventskalender; beide passen ganz auf den Wandstreifen. Der Bilderrahmen hängt an der Westwand
neben der Tür von Gruppenraum I und ist deshalb als schmale Seitenansicht gezeichnet, wie die Türen
in den Seitenwänden, etwa 0,33×0,87. Ebenso das Zahlenschloss des Stauraums (`kita-wall-keypad`,
`keypad_side_off.png` und `keypad_side_on.png`, etwa 0,4×0,7): Es hängt auf der Seite der Piazza
an der Wand direkt nördlich der Stauraumtür und wirft keinen Schatten; der Zettel dazu klebt gleich
daneben an der Nordwand.
Kinderstühle (`KitaChair<Farbe>`) sind etwa 0,5×1, der Tisch mit dem Reimbuch (`KitaWritingTable`)
etwa 1,4×1,3. Beide nutzen die Büro-Sprites, die Büro-Einträge selbst bleiben unverändert.
Adventskalender, Wichteltür, Fotowand, Bilderrahmen und Pinnwand haben keinen Collider: Sie hängen
an der Wand und werfen keinen Schatten auf den Boden. Kleine Wandobjekte mit Büro-Sprites hängen an
der Wand, dort verdeckt die Wand ihren Schatten.
Über jeder Tür liegt eine Holzzarge ohne Collider (`KitaDoorFrame` in Nord- und Südwänden,
`KitaDoorFrameSide` in Seitenwänden). Die Engine zeichnet offene Türen nur als Lücke im
Wandstreifen; die Zarge macht sie als Durchgang lesbar. Sie gleicht Pixel für Pixel der Zarge der
geschlossenen Tür und liegt unter den Figuren, fällt auf einer geschlossenen Tür also nicht auf und
bleibt, wenn die Tür im Spiel aufgeht. In Nord- und Südwänden ist der Pfosten nur 1 Pixel breit,
der Durchgang also 14 Pixel: So passt Frau Tannberg (14 Pixel) zwischen die Pfosten.

Die Einrichtung (Garderoben, WCs, Büro, Archiv, Stauraum, Theater, Gruppenräume, Bauraum, Garten)
nutzt Kindermöbel im selben Maßstab. Wandobjekte (Poster, Haken, Spiegel, Uhr, Wandtelefon,
Haftnotizen) haben keinen Collider; Möbel am Boden haben einen flachen Collider an ihrer Unterkante.
Frau Tannbergs Abgangsweg (Eingang x22 bis zur Gartentür, auf der Piazza x22 bis x25) bleibt frei
von Möbeln und Collidern, ebenso der Gang vor der Bürotür und die Felder vor dem Zahlenschloss des
Stauraums.

| Asset | Platzhalter | Umgesetzt |
| --- | --- | --- |
| Weihnachtsbaum (groß, mit/ohne Lichter) | `TreeMedium` + Fackeln | `KitaChristmasTree` (`christmas_tree.png`); `KitaChristmasTreeLit` (`christmas_tree_lit.png`) ist platzierbar, das Licht schalten weiter die Fackeln |
| Geschenke (3 Farben) | `FolderRed`, `FolderGreen`, `FolderBlue` | `KitaGiftRed`, `KitaGiftGreen`, `KitaGiftBlue` (`gift_*.png`) |
| Adventskalender (Wandobjekt) | `Board` | `KitaAdventCalendar` (`advent_calendar.png`) |
| Wichteltür (klein, an der Wand) | `Stickies` | `KitaElfDoor` (`elf_door.png`) |
| Sofa Piazza | `CouchOrange` | `KitaSofa` (`sofa.png`) |
| Fotowand / Ausstellungsfläche | `Painting1` | `KitaPhotoWall` (`photo_wall.png`) |
| Bilderrahmen an der Tür, Pinnwand Gartentür | `Painting2`, `Board` | `KitaPictureFrame` (`picture_frame.png`), `KitaPinboard` (`pinboard.png`) |
| Brettspieltisch rund, Lego-Tisch, Kita-Tische | `TableShort`, `TableLong` | `KitaBoardGameTable`, `KitaLegoTable`, `KitaTable` (`board_game_table.png`, `lego_table.png`, `kita_table.png`) |
| Kleiderstange, Bühne | `LabLocker`, `ThinWallHorizontal` | `KitaClothesRack` (`clothes_rack.png`), `KitaStage` (`stage.png`) |
| Podeste in verschiedenen Höhen | `StampingTable` | `KitaPodiums` (`podiums.png`) |
| Boxen mit Stöckchen und Tannenzapfen | `Cabinet` | `KitaNatureBoxes` (`nature_boxes.png`) |
| Sandkasten, Schneemann, Schlitten | `LogBig`, `Bush1`, `Bush2` | `KitaSandbox`, `KitaSnowman`, `KitaSled` (`sandbox.png`, `snowman.png`, `sled.png`) |
| Verschneite Bäume und Büsche | `TreeBig`, `TreeMedium`, `TreeSmall` | `KitaSnowyTreeBig`, `KitaSnowyTreeMedium`, `KitaSnowyBush` (`snowy_*.png`) |
| Küchenzeile Gruppenraum II | `Sink`, `CoffeeMaker` | `KitaKitchenette` (`kitchenette.png`) |
| Kinderbücherregal | `BookShelf` | `KitaBookshelf` (`kids_bookshelf.png`) |
| Tafel auf der Piazza (Kinderzeichnung einer Bausteinmauer) | `LabWhiteboard` | `KitaDrawingBoard` (`drawing_board.png`) |
| Zarge offener Türen | – | `KitaDoorFrame`, `KitaDoorFrameSide` (`door_frame.png`, `door_frame_side.png`) |
| Wandtelefon (Eingang, Hinweis-Telefon) | `Phone` (stand frei auf der Piazza) | `KitaWallPhone` (`wall_phone.png`) |
| Haftnotiz an der Wand (WC-Zettel, Türcomputer-Schild, Zeugnis-Kritzelei, Stauraum-Zettel und -Schild) | `Stickies` | `KitaStickyNote` (`sticky_note.png`); der Wunschbaum behält `Stickies` |
| Garderobe Eingang, Flur, Piazza: Infotafel, Garderobe und Schuhbank als Seitenansicht, Hutleiste, Schuhbank, Fächer, Gummistiefel, Fußmatte | – | `KitaNoticeBoard`, `KitaCoatRackSide`, `KitaShoeBenchSide`, `KitaHatHooks`, `KitaShoeBench`, `KitaCubbies`, `KitaBootsRed`, `KitaBootsYellow`, `KitaDoormat` (`notice_board.png`, `coat_rack_side.png`, `shoe_bench_side.png`, `hat_hooks.png`, `shoe_bench.png`, `cubbies.png`, `boots_*.png`, `doormat.png`) |
| WCs: Kindertoiletten mit Trennwand, Waschbecken mit Spiegeln, Kinderwaschrinne, Wickeltisch, Handtuchhaken, Zahnputzregal, Spiegel, Papierhandtuchspender, Mülleimer, Tritthocker | `Sink` | `KitaToilets`, `KitaWashbasins` (zugleich das Waschbecken von `wc1-zettel`), `KitaKidsSink`, `KitaChangingTable`, `KitaTowelHooks`, `KitaToothbrushShelf`, `KitaMirrorSquare`, `KitaPaperTowelDispenser`, `KitaTrashBin`, `KitaStepStool` (`toilets.png`, `washbasins.png`, `kids_sink.png`, `changing_table.png`, `towel_hooks.png`, `toothbrush_shelf.png`, `mirror_square.png`, `paper_towel_dispenser.png`, `trash_bin.png`, `step_stool.png`) |
| Büro und Archiv: Ordnerregal, Archivregal, Aktenkisten, Hängeregistratur, Drucker, Kaffeemaschine, Büropflanze, Wandregal, Urkunde, Wandkalender, Wanduhr | `BookshelfLarge` | `KitaBinderShelf`, `KitaArchiveShelf`, `KitaArchiveBoxes`, `KitaFilingCabinet`, `KitaPrinter`, `KitaCoffeeMachine`, `KitaOfficePlant`, `KitaOfficeWallShelf`, `KitaCertificate`, `KitaWallCalendar`, `KitaWallClock` (`binder_shelf.png`, `archive_shelf.png`, `archive_boxes.png`, `filing_cabinet.png`, `printer.png`, `coffee_machine.png`, `office_plant.png`, `office_wall_shelf.png`, `certificate.png`, `wall_calendar.png`, `wall_clock.png`) |
| Stauraum: Lagerregal, Kisten mit Weihnachtsschmuck, Kartonstapel | – | `KitaStorageShelf`, `KitaDecorationBoxes`, `KitaBoxStack` (`storage_shelf.png`, `decoration_boxes.png`, `box_stack.png`) |
| Theater: Kostümkiste (zugleich Versteck eines Bildstücks), Kasperletheater, Standspiegel, Hutkiste, Stuhlstapel, Gruppenfoto, Sternengirlande | `Cabinet` | `KitaCostumeTrunk`, `KitaPuppetTheater`, `KitaStandingMirror`, `KitaHatCrate`, `KitaChairStack`, `KitaGroupPhoto`, `KitaStarGarland` (`costume_trunk.png`, `puppet_theater.png`, `standing_mirror.png`, `hat_crate.png`, `chair_stack.png`, `group_photo.png`, `star_garland.png`) |
| Gruppenräume und Küche: Spielteppich, Spielmatte, Spielzeugregal, Puppenhaus, Schaukelpferd, Sitzsack, Kuscheltiere, Geschirrregal, Tipi, Schaumstoffbausteine, Staffelei, Ballkorb | – | `KitaPlayRug`, `KitaPlayMat`, `KitaToyShelf`, `KitaDollHouse`, `KitaRockingHorse`, `KitaBeanbag`, `KitaStuffedAnimals`, `KitaDishShelf`, `KitaTipi`, `KitaFoamBlocks`, `KitaEasel`, `KitaBallBasket` (`play_rug.png`, `play_mat.png`, `toy_shelf.png`, `doll_house.png`, `rocking_horse.png`, `beanbag.png`, `stuffed_animals.png`, `dish_shelf.png`, `tipi.png`, `foam_blocks.png`, `easel.png`, `ball_basket.png`) |
| Kinderbilder und Poster: Bildergirlande, angepinnte Bilder, ABC-, Handabdruck-, Wetter- und Geburtstagszug-Poster, Haus- und Schneemannbild | – | `KitaDrawingsGarland`, `KitaDrawingsPinned`, `KitaAlphabetPoster`, `KitaHandprintsPoster`, `KitaWeatherPoster`, `KitaBirthdayTrainPoster`, `KitaPaintingHouse`, `KitaPaintingSnowman` (`drawings_garland.png`, `drawings_pinned.png`, `alphabet_poster.png`, `handprints_poster.png`, `weather_poster.png`, `birthday_train_poster.png`, `painting_house.png`, `painting_snowman.png`) |
| Bauraum: Werkbank, Holzstapel, Bastelkisten, Bausteinregal, Legokiste, Bastelwagen, Werkzeugleiste, Whiteboard | – | `KitaWorkbench`, `KitaWoodPile`, `KitaCraftBoxes`, `KitaBlockShelf`, `KitaBrickBin`, `KitaCraftCart`, `KitaToolRack`, `KitaWhiteboard` (`workbench.png`, `wood_pile.png`, `craft_boxes.png`, `block_shelf.png`, `brick_bin.png`, `craft_cart.png`, `tool_rack.png`, `whiteboard.png`) |
| Garten: Rutsche, Schaukel, Federwippe, Spielhaus, Vogelhaus, Wippe, Dreirad, Klettergerüst, Schubkarre, Bobbycar, Gartenbank (alle verschneit) | – | `KitaSlide`, `KitaSwingSet`, `KitaSpringRider`, `KitaPlayhouse`, `KitaBirdhouse`, `KitaSeesaw`, `KitaTricycle`, `KitaClimbingFrame`, `KitaWheelbarrow`, `KitaBobbyCar`, `KitaGardenBench` (`slide.png`, `swing_set.png`, `spring_rider.png`, `playhouse.png`, `birdhouse.png`, `seesaw.png`, `tricycle.png`, `climbing_frame.png`, `wheelbarrow.png`, `bobby_car.png`, `garden_bench.png`) |

**Items und Bilder**

| Asset | Stand |
| --- | --- |
| Item: Murmeln, Hüte, Würfel, leere Kartons | umgesetzt: `rooms/christmasKita/items/marbles.png`, `rooms/christmasKita/items/hats.png`, `rooms/christmasKita/items/dice.png`, `rooms/christmasKita/items/boxes.png` |
| Item: Foto (3×) + Bild je Foto (Naturmaterial, Origami-Boot, Brettspiel) | umgesetzt: Icons `rooms/christmasKita/items/photo_*.png`, Bilder `rooms/christmasKita/images/photo_*.png` |
| Puzzlebild „Kinder bauen zusammen eine Hütte“ (quadratisch, **höchstens 300 px**: das Puzzle-UI ist 3,4-mal so breit wie das Bild und passt sonst nicht ins Fenster) | umgesetzt: `rooms/christmasKita/images/picture_hut.png` (256 px) |
| Memory-Motive (6×: Plätzchen, Stern, Glocke, Kerze, Mütze, Geschenk) | umgesetzt: `rooms/christmasKita/items/memory_*.png`, `rooms/christmasKita/items/star.png`; Murmel-Memory mit Spielzeug-Motiven `rooms/christmasKita/items/toy_*.png` |
| Büroschlüssel (Item-Icon, Schlüssel mit rotem Anhänger) | umgesetzt: `rooms/christmasKita/items/office_key.png` |
| Altes Buch (Item-Icon) | Icon erzeugt: `rooms/christmasKita/items/old_book.png` (noch nicht eingebunden: das Buch ist ein Canvas-Buch im Bücherregal) |
| Minigame-Sprites Fridolin, Schleife, Stern | umgesetzt: `rooms/christmasKita/items/wichtel.png` (Fridolin kichert, sechs Bilder nebeneinander), `rooms/christmasKita/items/bow.png`, `rooms/christmasKita/items/star.png` statt Pixel-Sprites aus Code |
| Hintergrund des Hauptmenüs (960 × 540, verschneite Kita am Abend, Weihnachtsbaum, Wichteltür; Mitte frei für Titel und Menü) | umgesetzt: `rooms/christmasKita/menu/menu_background.png`; die Akzentfarbe des Menüs (Spieltitel) ist Goldgelb |
| Floor-Design „Kita“ (Holzboden) und Schnee draußen | umgesetzt: `KITA` als Grunddesign (Eichendielen, Putzwände mit Holzsockel, Holztüren mit Fenster (Nord/Süd füllen die ganze Wandkachel, in den Seitenwänden sind sie ein Durchgang mit Schwelle, geschlossen mit Türblatt von oben)); per `design-label-region` `KITA_CARPET` in den Gruppenräumen, `KITA_TILES` in den WCs und der Küchenecke, `KITA_LINOLEUM` in Büro und Archiv, `SNOW` im Garten mit Holzzaun, `SNOW_PATH` als Weg; Böden mit Varianten, Schachbrettmuster aus |

**Musik**: umgesetzt, nur im Spiel (nicht im Hauptmenü): „Stille Nacht“ (Gruber, gemeinfrei) als Instrumental der Concert Band der United States Air Force Band of the Rockies, Aufnahme gemeinfrei (US-Regierungswerk). Als Mono-WAV `game/assets/sounds/kita_silent_night.wav` (Quelle und Lizenz in `kita_silent_night.license.md`), gespielt vom Prefab `background-music` (Instanz `music` im Level, Schleife, folgt den Lautstärke-Einstellungen).

**Sound (optional)**: Glöckchen beim Türchen, Papierrascheln.
