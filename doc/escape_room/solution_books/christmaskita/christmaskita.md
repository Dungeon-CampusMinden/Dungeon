# Lösungsbuch: Spiel der Spiele: Weihnachten in der Kita

> Spoilerwarnung: Dieses Buch verrät alle Lösungen des Escape Rooms „Spiel der Spiele: Weihnachten
> in der Kita“. Es richtet sich an Lehrende und Betreuende, die eine Gruppe begleiten, und an
> Spielende, die ohne Hilfe nicht weiterkommen. Stand: Dezember 2026.

![Hauptmenü mit dem Titel Spiel der Spiele: Weihnachten in der Kita vor einem verschneiten Holzhaus](images/01-titel.png)
*Abb. 1: Das Hauptmenü ohne vorhandenen Spielstand mit „Spiel hosten“, „Spiel beitreten“, „Achievements“, „Credits“, „Einstellungen“ und „Beenden“. Im Hintergrund die verschneite Kita mit Weihnachtsbaum und Schneemann.*

## Inhalt

-   [1. Steckbrief](#1-steckbrief)
-   [2. Die Geschichte in Kürze](#2-die-geschichte-in-kürze)
-   [3. Übersichtskarte](#3-übersichtskarte)
-   [4. Ablauf auf einen Blick](#4-ablauf-auf-einen-blick)
-   [5. Bedienung](#5-bedienung)
-   [6. Hilfesystem](#6-hilfesystem)
-   [7. Lösungsweg Schritt für Schritt](#7-lösungsweg-schritt-für-schritt)
    -   [Schritt 1: Ankunft](#schritt-1-ankunft)
    -   [Schritt 2: Gruppenraum I und der Bilderrahmen](#schritt-2-gruppenraum-i-und-der-bilderrahmen)
    -   [Schritt 3: Helens Büro](#schritt-3-helens-büro)
    -   [Schritt 4: Das Zahlenschloss am Stauraum](#schritt-4-das-zahlenschloss-am-stauraum)
    -   [Schritt 5: Die Wichtelpäckchen](#schritt-5-die-wichtelpäckchen)
    -   [Schritt 6: Regelspiel und Remmidemmi](#schritt-6-regelspiel-und-remmidemmi)
    -   [Schritt 7: Rollenspiel und Zauberschule](#schritt-7-rollenspiel-und-zauberschule)
    -   [Schritt 8: Archiv und Spielzeug-Memory](#schritt-8-archiv-und-spielzeug-memory)
    -   [Schritt 9: Die Gartentür](#schritt-9-die-gartentür)
    -   [Schritt 10: Der Leitsatz](#schritt-10-der-leitsatz)
    -   [Schritt 11: Funktionsspiel und Murmelbahn](#schritt-11-funktionsspiel-und-murmelbahn)
    -   [Schritt 12: Spiel draußen und Fangen](#schritt-12-spiel-draußen-und-fangen)
    -   [Schritt 13: Die Lichterkette](#schritt-13-die-lichterkette)
    -   [Schritt 14: Konstruktionsspiel in der Bauecke](#schritt-14-konstruktionsspiel-in-der-bauecke)
    -   [Schritt 15: Fridolins Reimbuch](#schritt-15-fridolins-reimbuch)
    -   [Schritt 16: Die Wichteltür](#schritt-16-die-wichteltür)
    -   [Schritt 17: Fridolins Reime am Sofa](#schritt-17-fridolins-reime-am-sofa)
-   [8. Mehrspieler](#8-mehrspieler)
-   [9. Optionales und Geheimnisse](#9-optionales-und-geheimnisse)
-   [10. Ende des Spiels](#10-ende-des-spiels)
-   [11. Hinweise für Lehrende](#11-hinweise-für-lehrende)
    -   [Spickzettel](#spickzettel)
    -   [Häufige Hänger](#häufige-hänger)
    -   [Zeitbedarf](#zeitbedarf)
    -   [Technische Probleme](#technische-probleme)
    -   [Debug-Ansichten](#debug-ansichten)
-   [Anhang](#anhang)
    -   [A. Haustelefon](#a-haustelefon)
    -   [B. Reimzeilen, Tagebücher und Reime](#b-reimzeilen-tagebücher-und-reime)
    -   [C. Questlog](#c-questlog)
    -   [D. Weitere Dokumente](#d-weitere-dokumente)

## 1. Steckbrief

| Merkmal | Angabe |
| --- | --- |
| Fach/Thema | Pädagogik der frühen Kindheit: Spiel in der Kita (Funktionen, Spielformen, Merkmale des Spiels, Rolle der Fachkraft im Spiel) |
| Lernziele | Funktionen des Spiels erkennen (Freiheit und Selbstentfaltung, Lernen, Interaktion und Integration); Funktions-, Konstruktions-, Rollen- und Regelspiel sowie Spiel draußen unterscheiden und Material zuordnen; die Merkmale Freude, Freiwilligkeit, Symbolhaftigkeit (Fantasie) und Prozesscharakter benennen; in vier Spielszenen eine angemessene Reaktion der Fachkraft wählen; Rollen der Erwachsenen im Spiel beschreiben (zuschauen, Zeit und Material geben, auf Einladung mitspielen, alle einbeziehen) |
| Zielgruppe | Studierende der Fachschule Sozialpädagogik und der Kindheitspädagogik, angehende Erzieherinnen und Erzieher |
| Spielerzahl | 1 oder 2, kooperativ (Mehrspieler siehe [Abschnitt 8](#8-mehrspieler)) |
| Dauer/Zeitlimit | gemeinsamer Countdown von 60 Minuten; nach Ablauf spielt die Gruppe weiter und sieht am Ende einen anderen Schluss |
| Sprache(n) | Deutsch (Standard); Englisch über Hauptmenü > Einstellungen > Sprache |
| Start | Release von der [Release-Seite](https://github.com/Dungeon-CampusMinden/Dungeon/releases?q=Weihnachten): unter Windows `ChristmasKita-win-x86_64.zip` entpacken und `ChristmasKita/ChristmasKita.exe` starten, unter Linux `ChristmasKita-linux-x86_64.tar.gz` entpacken und `ChristmasKita/bin/ChristmasKita` starten (beide mit Java); auf anderen Systemen `java -jar ChristmasKita.jar` mit JDK 25. Aus dem Repository: `./gradlew :game:runChristmasKita` |
| Speichern/Fortsetzen | Automatisch bei jedem Fortschritt; „Fortsetzen“ im Hauptmenü lädt den Spielstand mit der gespeicherten Restzeit |
| Tracking | Nur mit Einwilligung beim Start; aufgezeichnet werden Spielverlauf, Antworten und Hinweise, je nach Ausgabe lokal beim Host oder auf einem Server in Deutschland; mit Einwilligung kommen ein Vorher- und ein Nachher-Fragebogen dazu |

## 2. Die Geschichte in Kürze

Kita Sternschnuppe, 23. Dezember, 15:00 Uhr. Die Spielenden sind Praktikantin oder Praktikant in
ihrer letzten Woche. Um vier feiert die Kita Weihnachten, zum ersten Mal mit dem Träger, und die
Feier soll zeigen, wofür die Kita das Fördergeld braucht. Helen, die Kita-Leiterin, hat dafür
Vorführstationen wie „Zahlenland“ und „Schwungübungen“ geplant.

Doch Fridolin, der Wichtel, der seit dreißig Jahren hinter einer kleinen Tür auf der Piazza
wohnt, hat alle Räume abgeschlossen. Er findet, dass in der Kita nur noch Förderanträge und
Nachweise zählen und nicht mehr gespielt wird. Seine Regel: Jeder Raum, in dem wieder gespielt
wird, bringt den nächsten Schlüssel. Helen bringt die Kinder in den Turnraum und ist von dort
über das Haustelefon erreichbar.

Die Spielenden holen die Räume nacheinander zurück, bringen Spielsachen an ihren Platz und lösen
vier Konfliktszenen mit den Kindern. Am Ende stellt Fridolin vor dem Sofa vier Reime über die
Merkmale des Spiels. Wer sie deutet, rettet die Feier: Helen legt das Vorführprogramm weg, und in
jedem Raum wird gespielt.

Den Anfang im Spiel zeigen Abb. 8 und Abb. 9 in [Schritt 1](#schritt-1-ankunft), das Ende Abb. 57
in [Abschnitt 10](#10-ende-des-spiels).

## 3. Übersichtskarte

![Übersichtskarte der Kita mit nummerierten roten Markern und einem blauen Marker A](images/02-uebersichtskarte.png)
*Abb. 2: Die ganze Kita von oben. Die gelben Nummern auf roten Kreisen entsprechen der Tabelle darunter, der blaue Marker A zeigt den Spielautomaten; Norden ist oben.*

| Nr. | Ort | Station/Rätsel | braucht | ergibt |
| --- | --- | --- | --- | --- |
| 1 | Eingang | Helen, Haustelefon, Fridolin beim Start | nichts | Auftrag, Questlog |
| 2 | Piazza, Fotowand und Tür von Gruppenraum I | Adventskalender, Bilderrahmen, „Foto zurechtrücken“ | Foto hinter Türchen 9 | Gruppenraum I offen |
| 3 | Kuschelecke in Gruppenraum I, Bürotür | Büroschlüssel | Gruppenraum I offen | Büro offen |
| 4 | Stauraumtür an der Piazza | Zahlenschloss | Türchen 5, 9, 14 und 17 | Stauraum offen |
| 5 | Stauraum | drei Wichtelpäckchen | Stauraum offen | Würfel, Hüte, Kartons |
| 6 | Brettspieltisch in Gruppenraum I, Tische auf der Piazza | Würfelglück, Szene „Remmidemmi“ | Würfel | Theaterschlüssel |
| 7 | Theater | Verkleiden, Szene „Zauberschule“ | Theaterschlüssel, Hüte | Archivschlüssel |
| 8 | Archiv | Spielzeug-Memory | Archivschlüssel | Murmeln, Reimzeile |
| 9 | Pinnwand an der Gartentür | Bildpuzzle | vier Bildstücke | Garten offen |
| 10 | Leitsatz-Schild an Gruppenraum II | drei Holzwörter | drei Holzwörter (Tafel, Brief im Büro, Kritzelei im Flur) | Gruppenraum II offen |
| 11 | Gruppenraum II | Podeste, Murmelbahn | Murmeln | Bauecke-Schlüssel, Reimzeile |
| 12 | Garten | Szene „Fangen“ | Garten offen | Schlüssel für den Lichterschrank |
| 13 | Stauraum | Lichterschrank, Lichterkette | Schlüssel für den Lichterschrank | Weihnachtsbaum leuchtet |
| 14 | Bauecke | Boxen, Kartonbrücke, Szene „Lego“ | Bauecke-Schlüssel, Kartons | Goldschlüssel, Reimzeile |
| 15 | Schreibtisch auf der Piazza | Fridolins Reimbuch | acht Reimzeilen | Reimbuch heil |
| 16 | Piazza | Wichteltür | Goldschlüssel, Garten offen, Baum leuchtet, Reimbuch heil | Finale |
| 17 | Sofa auf der Piazza | Fridolins vier Reime | Finale | Ende |
| A | Helens Büro | Spielautomat „Wichtel-Hüpfer“ | Büro offen | nur Achievements |

Die Piazza ist der große Flur in der Mitte. Gruppenraum I liegt im Nordwesten, das Theater
südlich davon und ist nur durch Gruppenraum I erreichbar. Im Süden liegen der Eingang mit Flur und
WC, Helens Büro und das Archiv. Gruppenraum II liegt im Osten, die Bauecke im Südosten; sie ist nur
durch Gruppenraum II erreichbar. Der Stauraum liegt im Nordosten der Piazza, der Garten im Norden
hinter der Gartentür. An der Nordwand der Piazza hängt die rote Digitaluhr mit dem Countdown.

## 4. Ablauf auf einen Blick

| Schritt | Station | braucht | schaltet frei | parallel möglich zu |
| --- | --- | --- | --- | --- |
| 1 | Ankunft | nichts | Auftrag, Questlog, Countdown | nichts |
| 2 | Gruppenraum I | Foto hinter Türchen 9 | Gruppenraum I | 4, Szene aus 6 |
| 3 | Büro | Büroschlüssel aus Gruppenraum I | Büro, Bildstück, Holzwort MIT, Spielautomat | 4, 5 |
| 4 | Stauraum | Code aus dem Adventskalender | Stauraum | 2, 3 |
| 5 | Wichtelpäckchen | Stauraum offen | Würfel, Hüte, Kartons | 3 |
| 6 | Regelspiel | Würfel, Gruppenraum I, Szene „Remmidemmi“ | Theaterschlüssel | 3 |
| 7 | Rollenspiel | Theaterschlüssel, Hüte | Archivschlüssel, Bildstück, Reimzeile | 3 |
| 8 | Archiv | Archivschlüssel | Murmeln, Bildstück, Konzeption | 10 (Holzwörter sammeln) |
| 9 | Gartentür | vier Bildstücke | Garten | 10, 11 |
| 10 | Leitsatz | Holzwörter von Piazza, Büro und Flur | Gruppenraum II | 9 |
| 11 | Funktionsspiel | Gruppenraum II, Murmeln | Bauecke-Schlüssel | 9, 12 |
| 12 | Fangen | Garten | Schlüssel für den Lichterschrank | 10, 11, 14 |
| 13 | Lichterkette | Schlüssel für den Lichterschrank | leuchtender Baum | 14 |
| 14 | Konstruktionsspiel | Bauecke-Schlüssel, Kartons | Goldschlüssel | 12, 13 |
| 15 | Reimbuch | acht Reimzeilen | Reimbuch heil | 13 |
| 16 | Wichteltür | Goldschlüssel, Garten, Baum, Reimbuch, alle Räume offen | Fridolin am Sofa | nichts |
| 17 | Reime | Finale | Ende | nichts |

Die Kette der Räume liegt fest: Gruppenraum I, Büro, Stauraum, Theater, Archiv, dann Garten und
Gruppenraum II, zuletzt die Bauecke. Frei ist die Reihenfolge innerhalb dieser Kette. Der
Adventskalender, das Zahlenschloss und die Szene „Remmidemmi“ auf der Piazza gehen schon vor dem
Öffnen von Gruppenraum I. Garten und Gruppenraum II öffnen sich unabhängig voneinander, danach
laufen Fangen, Lichterkette und Bauecke weitgehend parallel. Die acht Reimzeilen sammelt die
Gruppe nebenbei. Zu zweit lohnt es sich, ab Schritt 8 aufzuteilen (siehe
[Abschnitt 8](#8-mehrspieler)).

## 5. Bedienung

### Spielstart

Das Hauptmenü bietet „Fortsetzen“ (nur mit vorhandenem Spielstand), „Spiel hosten“, „Spiel
beitreten“, „Achievements“, „Credits“, „Einstellungen“ und „Beenden“ (Abb. 1). Auch wer allein
spielt, wählt „Spiel hosten“. Liegt schon ein Spielstand vor, fragt das Spiel unter „Neues Spiel
starten“ nach: „Das vorhandene Savegame wird überschrieben. Möchtest du fortfahren?“.

Danach folgen:

1.  Der Dialog „Datenschutz und Tracking“ mit „Ohne Tracking spielen“ und „Tracking erlauben“.
    Er erscheint nur, solange keine Entscheidung gespeichert ist. Ändern lässt sie sich später
    unter Hauptmenü > Einstellungen > Datenschutz; dort lassen sich auch lokale Tracking-Dateien
    löschen.
2.  Die Eingabe des Spielernamens mit „Bestätigen“ (Abb. 53 in Abschnitt 8).
3.  „Wähle deinen Charakter“ mit zwei Figuren, einer Praktikantin und einem Praktikanten. Jede
    Figur lässt sich nur einmal vergeben.
4.  Nur mit Tracking: der Fragebogen „Spiel der Spiele - Vorher-Fragebogen“ (sieben Seiten).
5.  Das Intro auf fünf schwarzen Seiten, von „Kita Sternschnuppe. / 23. Dezember, 15:00 Uhr.“
    bis „Noch 60 Minuten bis zur Weihnachtsfeier.“
6.  Fridolin und Helen sprechen die Spielfigur im Eingang an (Schritt 1). Mit dem Ende des
    Intros beginnt der Countdown.

### Tastenbelegung

| Aktion | Taste |
| --- | --- |
| Bewegen | W, A, S, D |
| Interagieren | Mausklick oder E |
| Inventar | Tab oder I |
| Questlog | B |
| Steuerung anzeigen | F1 |
| Vollbild | F11 |
| Dialog schließen, Pausemenü | Esc |
| In Minispielen | Maus; alternativ Pfeiltasten und Enter oder Leertaste |

### Interagieren und Inventar

Fast alles in der Kita reagiert auf den Mauszeiger: Kinder, Wunschzettel, Tagebuchseiten,
Schränke, Ablagen, Türen und Möbel. Ein Klick oder E in der Nähe öffnet das Objekt. Viele Objekte
zeigen nur einen Text, etwa die Küche: „Die kleine Küche. Es riecht nach Zimt. Auf einem Teller
liegt ein angebissener Lebkuchen - mit winzigen Zahnabdrücken.“ Auch Reimzeilen auf dem Boden
werden so aufgenommen.

Das Inventar „Mein Inventar“ hat zwölf Plätze und gehört jeder Person allein. Neue Gegenstände
melden sich mit einer kurzen Karte „Neu im Rucksack: …“ am unteren Bildrand. Im Inventar zeigt die
Leiste am unteren Rand, was mit dem gewählten Gegenstand geht: Linksklick „Verschieben“, E
„Benutzen“ oder „Ansehen“ (etwa bei Fotos und Bildstücken), Q „Ablegen“.

### Questlog

B öffnet das Questlog mit dem Reiter „Die Feier retten“. Dort steht Helens Liste: Neue Aufgaben
erscheinen, sobald sie dran sind, erledigte werden abgehakt (Abb. 3). Die fünf Aufgaben, in denen
ein Spiel „in Gang“ gebracht wird, bekommen beim Erledigen einen Stempel. Mit „+ Notiz“ entsteht
eine gemeinsame Notiz, mit „+ Private Notiz“ eine, die nur die eigene Person sieht. Alle 17
Aufgaben stehen im [Anhang C](#c-questlog).

![Questlog mit dem Reiter Die Feier retten und vier Aufgaben](images/03-questlog.png)
*Abb. 3: Das Questlog kurz nach dem Öffnen von Gruppenraum I. „Gruppenraum I öffnen“ ist abgehakt, offen sind „Das Büro aufschließen“, „Den Stauraum öffnen“ und „Fridolins Reimbuch zusammenkleben“. Unten die Schaltflächen für Notizen.*

### Ablagen und Behälter

An vielen Stellen erwartet die Kita einen bestimmten Gegenstand: am Bilderrahmen, am
Brettspieltisch, an der Kleiderstange, an den Podesten, an den Boxen der Bauecke, an der Pinnwand
und am Leitsatz-Schild. Ein Klick öffnet einen Dialog mit einem leeren Feld über „Mein Inventar“
(Abb. 4). Der Gegenstand wird mit der Maus in das Feld gezogen oder per Rechtsklick „Einlagern“
abgelegt.

Ein falscher Gegenstand kommt sofort zurück ins Inventar. Dazu erscheint ein erklärender Text und
oft ein Satz von Fridolin, etwa an der Kleiderstange: „Pff. Als ob sich damit jemand verkleidet.“
Fehler kosten nur Zeit. Schränke und Kisten öffnen denselben Dialog; ein Rechtsklick „Nehmen“ holt
den Inhalt ins Inventar.

![Ablage-Dialog am Bilderrahmen mit leerem Feld über dem Inventar](images/04-ablage-dialog.png)
*Abb. 4: Die Ablage am Bilderrahmen von Gruppenraum I. Oben steht der Titel „Gruppenraum I - Hier entscheiden die Kinder selbst, was und wie sie spielen.“ über einem Feld, darunter „Mein Inventar“ mit zwölf Plätzen und den Fotos aus dem Adventskalender.*

### Minispiele

Die meisten Stationen öffnen ein Minispiel im Vollbild: Adventskalender, Foto zurechtrücken,
Wichtelpäckchen, Würfelglück, Verkleiden, Spielzeug-Memory, Papierkorb, Bildpuzzle, Murmelbahn,
Lichterkette, Kartonbrücke, Reimbuch und „Hau den Fridolin“. Oben stehen Titel und eine kurze
Anleitung, unten eine Meldungszeile. „Schließen“ beendet das Minispiel jederzeit, außer bei „Hau
den Fridolin“: Diese Runde muss zu Ende gespielt werden. Alle Minispiele gehen auch mit der
Tastatur: Die Pfeiltasten bewegen einen goldenen Rahmen, Enter oder Leertaste lösen die Aktion aus.

Wer ein Minispiel abbricht, verliert nichts: Ein abgelegter Gegenstand bleibt liegen, und ein
neuer Klick auf die Station startet das Spiel neu. Würfel, Foto, Memory und Murmelbahn werden dabei
neu gemischt.

### Spielszenen

Viermal begegnen die Spielenden einer Gruppe Kinder, die im Streit oder ausgeschlossen ist. Ein
Klick auf eines der Kinder öffnet „Beobachten“ mit drei Beobachtungskarten. Erst wenn alle drei
Karten angeklickt sind, erscheinen vier Antworten. Die richtige Antwort zeigt, wie die Kinder
weiterspielen, und eine kurze fachliche Rückmeldung. Eine falsche Antwort zeigt eine eigene
Rückmeldung; die gewählte Antwort wird danach grau. Fridolin reagiert auf die erste neue falsche
Antwort einer Szene mit dem Streich „Hau den Fridolin“ (Abb. 55 in Abschnitt 9).

### Countdown und Helens Nachrichten

Über der Piazza hängt eine rote Digitaluhr, die von 60:00 abwärts zählt (Abb. 11). Sie läuft in
Spielzeit, im Pausemenü steht sie still. Nach 15, 30, 45 und 55 Minuten summt das Handy mit einer
Nachricht von Helen, etwa nach 45 Minuten: „"Die ersten Autos parken vor der Tür! Noch 15
Minuten!"“. Läuft der Countdown ab, meldet sie: „16:00 Uhr. Draußen hupen die ersten Autos.“ Das
Spiel geht danach weiter, nur der Schluss ändert sich (siehe [Abschnitt 10](#10-ende-des-spiels)).

### Pausemenü, Speichern und Fortsetzen

Esc öffnet „PAUSIERT“ mit „Fortsetzen“, „Questlog“, „Achievements“, „Steuerung“,
„Einstellungen“, „Client Infos“ und „Hauptmenü“.

Das Spiel speichert automatisch, sobald es weitergeht: nach jedem gesetzten Fortschritt, jeder
gelösten Station und jedem geöffneten Türchen. Die Datei `christmaskita-save.json` liegt beim
Host im Startordner des Spiels (unter Windows im Ordner `ChristmasKita`). Gespeichert werden
Fortschritt, Restzeit, Inventare und gefundene Reimzeilen. Nicht gespeichert werden halb
gespielte Minispiele und die Zeilen, die gerade im offenen Reimbuch liegen.

„Fortsetzen“ im Hauptmenü lädt den letzten Stand mit der gespeicherten Restzeit; die Zeit
außerhalb des Spiels zählt nicht. Eine zweite Person tritt danach wie gewohnt über „Spiel
beitreten“ bei und bekommt ihr Inventar zurück, wenn sie denselben Spielernamen verwendet.

## 6. Hilfesystem

Hilfe gibt es auf drei Wegen. Die Kita selbst gibt Spuren: Wunschzettel verraten, was den Kindern
fehlt, eine Glitzerspur führt zum Adventskalender, eine Mehlspur im Büro zum Schrank. Fridolins
Sprüche nach Fehlversuchen enthalten oft einen Wink. Und im Eingang hängt das Haustelefon, über
das Helen im Turnraum erreichbar ist.

**Hinweis abrufen:** Ein Klick auf das Haustelefon zeigt „Das Haustelefon. Du könntest Helen im
Turnraum anrufen und um einen Tipp bitten. / Möchtest du wirklich einen Hinweis? Oder knobelst du
lieber selbst weiter?“ mit „Ja, bitte einen Hinweis“ und „Nein, ich knoble selbst“ (Abb. 5).

![Dialog des Haustelefons mit der Frage nach einem Hinweis](images/05-telefon-frage.png)
*Abb. 5: Die Frage des Haustelefons. Wer „Nein, ich knoble selbst“ wählt, hat nichts verbraucht.*

![Debug-Ansicht des Eingangs mit Haustelefon, Spielfigur und Möbeln](images/06-debug-telefon.png)
*Abb. 6: Debug-Ansicht (im normalen Spiel nicht sichtbar): der Eingang mit der Spielfigur vor dem Fußabtreter. Grüne Rahmen zeigen die Bildgrenzen der Objekte, rote Kästen feste (blockierende) Kollider, weiße Kästen durchlässige Kollider, cyanfarbene Kreise die Reichweite, aus der man interagieren kann. Ein oranger Punkt markiert die Position eines Objekts, der gelbe Strich mit Querstrich am Ende, der dort beginnt und hier nach unten zeigt, die Blickrichtung; blaue Punkte zeigen einen abweichenden Mittelpunkt.*

**Stufen:** Das Telefon kennt 14 Abschnitte in fester Reihenfolge, von „Gruppenraum I öffnen“ bis
zu Fridolins Reimen. Helen hilft immer beim ersten Abschnitt, der noch nicht erledigt ist. Jeder
Abschnitt hat drei Stufen:

1.  Ein erster Hinweis mit „Noch ein Tipp, bitte“ und „Danke, das reicht“.
2.  Ein genauerer Hinweis mit „Die Lösung, bitte“ und „Danke, das reicht“ (Abb. 7).
3.  Die Lösung.

Jeder neue Anruf beginnt wieder bei Stufe 1. Sind alle Abschnitte erledigt, sagt Helen: „Helen:
"Du hast alles geschafft! Ich bin so erleichtert."“

![Zweite Hinweisstufe des Haustelefons zu Gruppenraum I](images/07-telefon-hinweis.png)
*Abb. 7: Die zweite Stufe zu Gruppenraum I: „Lies das Messingschild über dem Rahmen. …“, darunter „Die Lösung, bitte“ und „Danke, das reicht“.*

**Kosten:** Hinweise kosten keine Zeit. Sie wirken nur auf zwei Achievements: „Ohne Anruf“ gibt es
nur ohne jeden Hinweis, „Nur ein kleiner Tipp“ nur, wenn nie die zweite oder dritte Stufe
abgerufen wurde. Mit Tracking wird jeder Abruf mit Abschnitt und Stufe aufgezeichnet.

**Questlog:** Die Hinweise des Telefons landen nicht im Questlog. Wer einen Hinweis festhalten
will, schreibt eine Notiz.

**Was Lehrende erwarten können:** Die erste Stufe nennt den Ort oder die Spur, die zweite die
Denkrichtung, die dritte die vollständige Lösung mit Ort und Gegenstand. Weil das Telefon immer
den ersten offenen Abschnitt erklärt, hilft es bei parallelen Aufgaben manchmal an der falschen
Stelle. Dann hilft der Spickzettel in [Abschnitt 11](#spickzettel). Alle Texte stehen im
[Anhang A](#a-haustelefon).

## 7. Lösungsweg Schritt für Schritt

Die Schritte folgen der Kette der Räume. Was parallel geht, steht unter **Alternativen**. Zitate
sind wörtlich aus dem Spiel übernommen. „/“ trennt Absätze innerhalb eines Dialogs; Zahlen und
Uhrzeiten in Meldungen sind Beispielwerte.

### Schritt 1: Ankunft

**Wo:** Eingang im Süden (Marker 1).

**Aufgabe:** Zuhören. Nach dem Intro spricht Fridolin die Spielfigur im Eingang an und läuft
dann zu seiner Tür auf der Piazza. Danach spricht Helen, die Kita-Leiterin, und geht zu
den Kindern in den Turnraum. Beide Gespräche starten von selbst.

**Lösung:** Fridolins drei und Helens vier Dialoge mit Klick oder Enter weiterschalten.

Fridolin beginnt mit „Oh. Erwischt. Hihi. Ich bin Fridolin, der Wichtel dieser Kita. Dreißig Jahre
wohne ich hinter der kleinen Tür auf der Piazza. Und das hier sind alle Schlüssel. Jede Tür ist
zu.“ (Abb. 8). Er endet mit seiner Frage, die im Finale wiederkommt: „Ich bring ein Lachen, ein
Kribbeln im Bauch, / bin niemals Pflicht, nur Freude im Brauch. / Was fühlst du, wenn du ganz in
mir steckst?“

Helen erklärt den Auftrag und endet mit: „Ich muss zu den Kindern in den Turnraum. Die
Vorschulkinder dürfen hierbleiben, die Fangen-Gruppe ist mit meiner Kollegin draußen. Hol die
Räume zurück, einen nach dem anderen. Meine Liste findest du im Questlog. Und wenn du nicht
weiterkommst: Mit dem Haustelefon hier im Eingang erreichst du mich im Turnraum.“ (Abb. 9)

![Fridolin mit Porträt im Dialog im Eingang der Kita](images/08-fridolin.png)
*Abb. 8: Fridolins erster Satz. Er trägt alle Schlüssel der Kita am Gürtel.*

![Helen im Dialog mit dem Hinweis auf Questlog und Haustelefon](images/09-helen.png)
*Abb. 9: Helens letzter Satz vor dem Aufbruch in den Turnraum: Questlog und Haustelefon.*

**Warum:** Der Einstieg stellt den Konflikt des Raums vor. Fridolin klagt: „Heute zählt nur, was
Geld bringt: Förderanträge, Förderpläne, Nachweise. Sogar eure Feier ist eine Vorführung für den
Träger.“ Helen gibt ihm leise recht: „Seit dem Antrag reden wir nur noch über Nachweise.“ Die
Spielenden sollen im Lauf des Raums zeigen, wozu die Räume da sind. Fridolins Frage ist schon der
erste der vier Reime aus Schritt 17 (Freude).

**Alternativen:** Keine. Die Dialoge laufen in fester Reihenfolge.

**Fehlversuche:** Keine.

**Hinweise im Spiel:** Helens letzter Satz nennt Questlog und Haustelefon.

**Ergebnis:** Im Questlog steht „Gruppenraum I öffnen“. Der Countdown läuft seit dem Ende des
Intros.

### Schritt 2: Gruppenraum I und der Bilderrahmen

**Wo:** Tür von Gruppenraum I an der Westseite der Piazza mit Bilderrahmen und Messingschild,
Adventskalender an der Nordwand der Piazza (beides Marker 2).

**Aufgabe:** Das Messingschild über dem Rahmen sagt: „Gruppenraum I - Hier entscheiden die Kinder
selbst, was und wie sie spielen.“ Darunter klebt ein Glitzerzettel: „Häng ein Foto davon auf, dann
geht die Tür auf. - F.“ Gesucht ist ein Foto von freiem Spiel.

**Lösung:**

1.  Den Adventskalender öffnen („Fridolins Adventskalender“, Abb. 10). Jedes Türchen öffnet sich
    mit einem Klick. Hinter den Türchen 5, 9 und 14 liegt je ein Foto („Ein Foto! Du steckst es
    ein.“), hinter Türchen 17 ein Bildstück für Schritt 9 („Ein zerrissenes Bildstück! Hinten
    steht: 17.“). Die Lage der Türchen ist fest:

    | | | | | | | | |
    | --- | --- | --- | --- | --- | --- | --- | --- |
    | 7 | 15 | 3 | 22 | 21 | 1 | 19 | **9** |
    | 13 | **5** | 20 | 24 | 8 | 16 | 2 | 12 |
    | 18 | 10 | 4 | **14** | 11 | 6 | 23 | **17** |

2.  Das „Foto: Naturmaterial“ aus Türchen 9 am Bilderrahmen ablegen (Abb. 12). Seine Beschriftung
    lautet „"Kinder bauen mit Naturmaterialien ohne vorgegebenes Ziel"“.
3.  Im Minispiel „Foto zurechtrücken“ die vier verdrehten Teile ordnen (Abb. 13): Ein Klick dreht
    ein Teil, Ziehen auf ein anderes Teil tauscht die beiden. Wenn alles stimmt, erscheint „Das
    Bild stimmt!“.

```
Adventskalender: Türchen 9 → „Foto: Naturmaterial“ → Bilderrahmen → Foto zurechtrücken
```

![Fridolins Adventskalender mit 24 Türchen, Türchen 24 golden](images/10-adventskalender.png)
*Abb. 10: Fridolins Adventskalender. Türchen 24 ist golden und bleibt bis zum Finale zu.*

![Debug-Ansicht der Nordseite der Piazza mit Uhr, Kalender, Teppich und Weihnachtsbaum](images/11-debug-piazza.png)
*Abb. 11: Debug-Ansicht (im normalen Spiel nicht sichtbar): die Nordseite der Piazza. Links die Fotowand und der rote Adventskalender, in der Mitte die Digitaluhr mit 58:33, daneben die Spielfigur vor der kleinen Wichteltür, rechts die Gartentür mit der Pinnwand und der Reimbuch-Schreibtisch; unten der runde Teppich und der Weihnachtsbaum, oben der verschneite Garten. Grüne Rahmen zeigen die Bildgrenzen, rote Kästen feste (blockierende) Kollider, cyanfarbene Kreise die Reichweite zum Interagieren. Orange Punkte markieren die Positionen, blaue Punkte abweichende Mittelpunkte; der gelbe Strich mit Querstrich am Ende zeigt die Blickrichtung.*

![Großansicht des Fotos mit zwei Kindern, die mit Ästen und Zapfen bauen](images/12-foto-natur.png)
*Abb. 12: Das „Foto: Naturmaterial“. Zwei Kinder bauen mit Ästen und Tannenzapfen, ohne Vorlage.*

![Minispiel Foto zurechtrücken mit vier verdrehten Teilen](images/13-foto-zurechtruecken.png)
*Abb. 13: „Foto zurechtrücken“. Unten steht „Drehen und tauschen, bis das Bild stimmt.“*

**Warum:** Der Raum steht für die Funktion Freiheit und Selbstentfaltung. Die drei Fotos zeigen
drei Arten von Tätigkeit: Origami nach Vorlage, Würfeln nach Regeln und Bauen ohne Ziel. Nur das
letzte ist zweckfreies, freies Spiel. Der Text nach dem Lösen sagt es so: „Das Foto passt in den
Rahmen: Kinder bauen mit Naturmaterialien - ohne Ziel, ohne Vorlage. Genau das ist freies,
zweckfreies Spiel: Freiheit und Selbstentfaltung.“

**Alternativen:** Die Türchen lassen sich in beliebiger Reihenfolge öffnen. Die übrigen Türchen
enthalten kurze Texte, etwa Türchen 7: „"Spiel braucht Zeit, Raum und jemanden, der zuschaut,
statt zu stören." – F.“. Türchen 24 zeigt „Türchen 24 klemmt. Jemand hat mit Glitzerstift "Nö."
draufgekritzelt.“

**Fehlversuche:**

-   „Foto: Origami-Boot“ (Türchen 5) oder „Foto: Brettspiel“ (Türchen 14) im Rahmen: Das Foto kommt
    zurück ins Inventar, und es erscheint „Das passt nicht in den Rahmen. Origami nach
    Bastelvorlage oder Würfeln nach Spielregeln: Da geben Vorlage oder Regeln das Ziel vor. /
    Gesucht ist ein Spiel, bei dem Kinder ganz frei und ohne Zweck entscheiden, was sie tun.“
-   Danach startet Fridolins Höhle: „Falsch! Ihr Großen wisst gar nicht mehr, wie freies Spiel
    aussieht. Bau doch selbst mal was - ganz ohne Vorlage!“ Auf neun Feldern legen die
    Spielenden Äste, Tücher und Kissen, wohin sie wollen („Leg das Material, wohin du willst.“).
    Ab drei Teilen erscheint „Fertig gebaut“. Fridolin schließt mit „Na? Hat dein Bau ein Ziel
    gebraucht? Eine Vorlage? Genau so spielen Kinder, wenn man sie lässt.“ Jedes falsche Foto
    startet die Höhle erneut. Sie kostet nur Zeit und ist für den Fortschritt ohne Bedeutung.

**Hinweise im Spiel:**

-   Die Fotowand neben Gruppenraum I: „Hier hingen Fotos aus dem Kita-Alltag, jetzt kleben nur noch
    leere Klebestreifen an der Wand.“ und „Auf dem Boden glitzert eine dünne Spur. Sie führt an der
    Wand entlang zum Adventskalender.“
-   Haustelefon Abschnitt 1 (Abb. 7, [Anhang A](#a-haustelefon)).

**Ergebnis:** „Klick! Die Tür zu Gruppenraum I springt auf.“ Im Questlog kommen „Das Büro
aufschließen“, „Den Stauraum öffnen“ und „Fridolins Reimbuch zusammenkleben“ dazu (Abb. 3). In
Gruppenraum I liegen der Büroschlüssel (Schritt 3), der Brettspieltisch mit Wunschzettel
(Schritt 6), die erste Tagebuchseite auf dem Bastelwagen und eine Reimzeile (Schritt 15).

### Schritt 3: Helens Büro

**Wo:** Kuschelecke in Gruppenraum I und Bürotür am Eingangsflur (Marker 3).

**Aufgabe:** Den Büroschlüssel finden und das Büro aufschließen.

**Lösung:**

1.  In der Kuschelecke liegt zwischen den Kissen ein Schlüssel (Abb. 14). Ein Klick hebt ihn auf:
    „Ein Schlüssel mit einem Anhänger: "Büro Helen". Er riecht nach Lebkuchen.“
2.  An der Bürotür fragt das Spiel „Möchtest du das Büro mit dem Büroschlüssel aufschließen?“
    (Abb. 15). Mit „Ja“ geht die Tür auf; der Schlüssel wird verbraucht.

![Gruppenraum I mit der Spielfigur in der Kuschelecke vor dem blauen Sofa](images/14-bueroschluessel.png)
*Abb. 14: Die Kuschelecke in Gruppenraum I, Fundort des Büroschlüssels. Unten ist das Theater zu sehen.*

![Dialog Büro mit der Frage, ob das Büro aufgeschlossen werden soll](images/15-buero-schloss.png)
*Abb. 15: Die Frage an der Bürotür mit „Ja“ und „Nein“.*

**Warum:** Die Kuschelecke zeigt noch einmal, was freies Spiel ausmacht: „Hier hat niemand eine
Aufgabe gestellt, und trotzdem ist etwas entstanden.“ Das Büro ist der Gegenort: Auf Helens
Schreibtisch liegt der Ordner „Förderantrag Weihnachtsfeier“, und Fridolin hat „UND WANN WIRD
GESPIELT?“ daraufgeklebt.

**Alternativen:** Das Büro kann vor oder nach dem Stauraum geöffnet werden.

**Fehlversuche:** Ohne Schlüssel steht an der Tür „Helens Büro. Abgeschlossen. Am Türknauf klebt
Glitzer.“

**Hinweise im Spiel:** Haustelefon Abschnitt 2: „Helen: "Mein Büro ist abgeschlossen, und mein
Schlüssel ist weg. Fridolin war bestimmt in Gruppenraum I."“

**Ergebnis:** Das Büro ist offen, und im Questlog steht „Die Gartentür öffnen“. Im Büro warten
drei Dinge für später:

-   Helens Schreibtisch mit der Liste „"Für die Feier: Foto vom Hüttenbau an die Gartentür hängen
    (liegt im Schrank)."“ und einer Mehlspur zum Aktenschrank. Im Schrank liegt ein Bildstück
    (Schritt 9).
-   Der Brief von Karla und Finn mit dem Holzwort MIT (Schritt 10).
-   Der Spielautomat „Wichtel-Hüpfer“ (Marker A, [Abschnitt 9](#9-optionales-und-geheimnisse)).

### Schritt 4: Das Zahlenschloss am Stauraum

**Wo:** Stauraumtür an der Nordostseite der Piazza, Zahlenschloss und Zettel an der Wand daneben
(Marker 4).

**Aufgabe:** Der Zettel neben dem Schloss lautet: „"Mein Code? Alle Türchen, aus denen du etwas
mitgenommen hast. Kleinste Zahl zuerst. - F."“ (Abb. 16)

**Lösung:** Etwas zum Mitnehmen lag hinter den Türchen 5, 9, 14 und 17. Das Tastenfeld prüft den
Code, sobald die sechste Ziffer getippt ist (Abb. 17):

```
591417
```

![Zettel neben dem Zahlenschloss mit Fridolins Hinweis auf den Code](images/16-stauraum-zettel.png)
*Abb. 16: Fridolins Zettel am Zahlenschloss.*

![Tastenfeld mit fünf getippten Ziffern und den Tasten Zurück, 0 und Bestätigen](images/17-tastenfeld.png)
*Abb. 17: Das Tastenfeld nach fünf von sechs Ziffern. Unten die Tasten „Zurück“, „0“ und „Bestätigen“.*

**Warum:** Der Stauraum ist das Lager für „Spielsachen für die Gruppenräume“. Ohne Material kein
Spiel: Das greift die Reimzeile „Ich stell euch Zeit und Dinge hin,“ aus Schritt 15 auf. Der Code
belohnt außerdem genaues Lesen, denn auch das Bildstück hinter Türchen 17 zählt mit.

**Alternativen:** Das Zahlenschloss funktioniert schon vor dem Öffnen von Gruppenraum I, auch wenn
die Aufgabe erst danach im Questlog steht. Es zählt, welche Türchen etwas enthalten, nicht, wer sie
geöffnet hat.

**Fehlversuche:** Ein falscher Code zeigt „Piep! Das Schloss bleibt zu. Hinter der Tür kichert
jemand.“ und leert die Anzeige. Die Zahl der Versuche ist nicht begrenzt.

**Hinweise im Spiel:** Haustelefon Abschnitt 3, in der zweiten Stufe: „Helen: "Fridolin meint die
Türchen des Adventskalenders, aus denen du etwas mitgenommen hast. Die Reihenfolge ergibt sich aus
den Zahlen."“

**Ergebnis:** Die Stauraumtür geht auf. Im Questlog erscheint „Das Regelspiel von Ben und Lotta in
Gang bringen“.

### Schritt 5: Die Wichtelpäckchen

**Wo:** Stauraum (Marker 5), drei Päckchen an der Nordwand (Abb. 18).

**Aufgabe:** Die Päckchen auspacken. Ein Schild an der Tür warnt: „Auf den Spielsachen kleben
Etiketten, aber alle vertauscht“, und Fridolin ergänzt: „"Wohin was gehört, wissen die Kinder.
Lest ihre Wunschzettel! - F."“

**Lösung:** Jedes Päckchen öffnet das Minispiel „Wichtelpäckchen“ (Abb. 20). Oben steht der
Anhänger, unten „Was da wohl drin ist? Lies den Anhänger.“ Das Geschenkpapier wird mit der Maus
weggeschoben, bis „Ausgepackt! Schau, was drin ist.“ erscheint. Der Inhalt kommt ins Inventar.

| Anhänger | Inhalt | gebraucht in |
| --- | --- | --- |
| „Erst würfeln, dann ziehen, und alle halten sich dran. Mit mir gelten Regeln, die alle kennen.“ | Würfel fürs Regelspiel | Schritt 6, Brettspieltisch |
| „Wer mich trägt, ist König, Zauberin oder Pirat, ganz wie es gefällt.“ | Hüte fürs Rollenspiel | Schritt 7, Kleiderstange |
| „Groß, leer und eckig, und trotzdem steckt in mir ein ganzes Schloss.“ | Kartons fürs Konstruktionsspiel | Schritt 14, Boxen in der Bauecke |

![Piazza mit offenem Stauraum und den drei Wichtelpäckchen](images/18-stauraum.png)
*Abb. 18: Der offene Stauraum rechts der Piazza mit den drei Päckchen.*

![Debug-Ansicht des Stauraums mit Päckchen, Lichterschrank und Zahlenschloss](images/19-debug-stauraum.png)
*Abb. 19: Debug-Ansicht (im normalen Spiel nicht sichtbar): der Stauraum mit den Päckchen in der Mitte und dem großen Lichterschrank oben rechts, links neben der Tür das dunkle Zahlenschloss; rechts die Küche von Gruppenraum II, unten das WC, links unten die Tafel der Piazza. Grüne Rahmen zeigen die Bildgrenzen, rote Kästen feste (blockierende) Kollider, weiße Kästen durchlässige Kollider, cyanfarbene Kreise die Reichweite zum Interagieren. Orange Punkte markieren die Positionen, blaue Punkte abweichende Mittelpunkte; der gelbe Strich mit Querstrich am Ende zeigt die Blickrichtung.*

![Minispiel Wichtelpäckchen mit Geschenkpapier und dem Anhänger der Würfel](images/20-geschenk.png)
*Abb. 20: Das Päckchen mit den Würfeln, noch unter Geschenkpapier. Oben der Anhänger.*

**Warum:** Jedes Päckchen gehört zu einer Spielform. Die Anhänger beschreiben das Material über
die Spielform, nicht über das Ding: Regeln, Rollen, Bauen. Die Wunschzettel der Kinder in den
Räumen sagen, was dort fehlt. Damit zeigt der Schritt, dass Kinder selbst wissen, was sie zum
Spielen brauchen.

**Alternativen:** Die Reihenfolge ist frei.

**Fehlversuche:** Keine. Ein leeres Päckchen zeigt „Nur noch zerknülltes Geschenkpapier.“

**Hinweise im Spiel:** Die Wunschzettel in Gruppenraum I, im Theater und in der Bauecke sowie
Haustelefon Abschnitte 4 und 5.

**Ergebnis:** Würfel, Hüte und Kartons liegen im Inventar der Person, die ausgepackt hat. Im
Stauraum steht außerdem der Lichterschrank (Schritt 13).

### Schritt 6: Regelspiel und Remmidemmi

**Wo:** Brettspieltisch in Gruppenraum I und die zwei Tische auf der Piazza mit Ben, Lotta und
Theo (beides Marker 6).

**Aufgabe:** Der Wunschzettel neben dem Puppenhaus lautet: „"Wir spielen so gern Mensch ärgere
dich nicht! Aber jemand hat unsere Würfel geklaut. - Ben und Lotta"“ Zwei Dinge sind nötig: die
Würfel am Brettspieltisch und eine Lösung für den Streit auf der Piazza.

**Lösung:**

1.  Die Würfel am Brettspieltisch ablegen. Es folgt „Die Würfel liegen jetzt beim Brettspiel.
    Regelspiel: Kinder halten sich an gemeinsame Regeln, warten, bis sie dran sind, gewinnen und
    verlieren. / Ben und Lotta spielen derweil auf der Piazza Karten. Erst wenn sie dort niemanden
    mehr stören, läuft das Spiel.“
2.  Im Minispiel „Würfelglück“ würfeln und die Figur genau so viele Felder ziehen: erst auf den
    Würfel klicken, dann auf das Feld, auf dem die Figur landet (Abb. 21). Nach drei Würfen ist sie
    im Ziel.
3.  Auf der Piazza Ben, Lotta oder Theo anklicken. Die Szene „Beobachten“ fragt „Am runden Tisch
    wird Karten gespielt, gleich daneben gebaut. Was passiert hier?“ und zeigt die Karten „Ben und
    Lotta“, „Die beiden Tische“ und „Theo“ (Abb. 22). Nach allen drei Karten Antwort 2 wählen:

```
Ich bitte die Gruppe mit dem Regelspiel, an einem anderen Platz weiterzuspielen.
```

![Minispiel Würfelglück mit gewürfelter 2](images/21-wuerfelglueck.png)
*Abb. 21: Würfelglück. „Eine 2! Zieh 2 Felder vor.“*

![Szene Beobachten auf der Piazza mit geöffneter Karte Theo und vier Antworten](images/22-remmidemmi.png)
*Abb. 22: Die Szene „Remmidemmi“ mit der geöffneten Karte „Theo“ und den vier Antworten.*

![Rückmeldung zur richtigen Antwort der Szene Remmidemmi mit Weiter](images/23-remmidemmi-richtig.png)
*Abb. 23: Die richtige Antwort: Ben und Lotta ziehen in die freie Ecke, Theos Tisch bleibt ruhig.*

**Warum:** Regelspiel heißt, sich an gemeinsame Regeln zu halten, zu warten, zu gewinnen und zu
verlieren; nach dem Würfelglück heißt es: „Beim Regelspiel lernen Kinder ganz nebenbei würfeln und
zählen, warten, bis sie dran sind, und sich an Regeln halten.“ Die Szene zeigt, dass lautes und
leises Spiel beide ihr Recht haben, aber nicht am selben Platz: „Richtig! Unterschiedliche
Spielformen brauchen oft unterschiedliche Räume oder Bereiche, um nebeneinander gut zu
funktionieren.“

**Alternativen:** Szene und Würfelglück gehen in beliebiger Reihenfolge. Die Szene ist schon vom
Spielstart an offen, auch vor Gruppenraum I.

**Fehlversuche:**

-   Ein falscher Gegenstand am Brettspieltisch: „Das gehört nicht auf den Brettspieltisch. Hier
    wird nach Regeln gespielt - was braucht man dafür?“ und Fridolin: „Hihi. Damit würfelt aber
    keiner.“
-   Beim Würfelglück kostet ein falsch gezähltes Feld nichts: „Zähl noch mal: genau $1 Felder.“
    ($1 ist die gewürfelte Zahl).
-   Falsche Antworten der Szene mit ihrer Rückmeldung:

| Antwort | Rückmeldung |
| --- | --- |
| 1 „Ich verbiete der lauten Gruppe das Spiel.“ | „Ein Verbot nimmt der Gruppe ihr Spiel weg. Lautes Regelspiel ist nicht falsch - nur am falschen Ort.“ |
| 3 „Ich unternehme nichts, beide spielen ja nur.“ | „Beide spielen, ja. Aber so stören sie sich gegenseitig, und Theo verliert sein Bauwerk.“ |
| 4 „Ich schicke Theo weg.“ | „Theo hat nichts falsch gemacht. Sein ruhiges Bauspiel braucht Schutz, keinen Platzverweis.“ |

Nach der ersten falschen Antwort folgt Fridolins Streich: „Verbieten, wegschicken oder gar nichts
tun? Dann mische ich auch mit und mache Remmidemmi in den Schneehügeln. Hau den Fridolin, wenn du
mich erwischst!“ Danach erklärt er: „Aua, schon gut! Laut und leise geht beides, nur nicht am
selben Platz. Eine Fachkraft gibt jeder Spielform ihren eigenen Bereich.“ Dann kommt die Frage
erneut. Wer eine Antwort wiederholt, hört etwa „Das hattest du schon. Rumms, falsch!“

**Hinweise im Spiel:** Haustelefon Abschnitt 4, Lösung: „Helen: "Leg die Würfel auf den
Brettspieltisch in Gruppenraum I. Auf der Piazza bittest du Ben und Lotta, an einem anderen Platz
weiterzuspielen, damit Theos Turm stehen bleibt. Dann liegt der Theaterschlüssel unter dem
Spielbrett."“

**Ergebnis:** „Die Würfel liegen am Brettspieltisch bereit, und Ben und Lotta spielen so, dass sie
Theos Zapfenturm auf der Piazza nicht mehr stören. Das Regelspiel läuft! / Unter dem Spielbrett
klimpert es: ein Schlüssel mit Glitzerschleife, "Theater".“ Der Theaterschlüssel liegt im Inventar,
die Questlog-Aufgabe bekommt einen Würfel-Stempel, und „Das Theater aufschließen“ erscheint.

### Schritt 7: Rollenspiel und Zauberschule

**Wo:** Theater (Marker 7), südlich von Gruppenraum I. Die Theatertür liegt in Gruppenraum I.

**Aufgabe:** Die Tür ist verschlossen: „Die Tür zum Theater. Abgeschlossen. Am Schloss glitzert
es.“ Mit dem Theaterschlüssel aus Schritt 6 fragt das Spiel „Möchtest du das Theater mit dem
Theaterschlüssel aufschließen?“; der Schlüssel wird dabei verbraucht. Auf der Hutkiste im Theater
liegt ein Wunschzettel: „"Wir wollen Könige, Zauberinnen und Piraten sein! Uns fehlt nur noch
etwas für den Kopf."“ Nötig sind zwei Dinge: die Hüte an der Kleiderstange und eine Lösung für die
Szene „Zauberschule“.

**Lösung:**

1.  Die Hüte aus dem Stauraum (Schritt 5) an der Kleiderstange ablegen. Es folgt der Satz „Pia,
    Noah und Elin wollen Theater spielen, aber wer bekommt welchen Hut?“, dann öffnet sich das
    Minispiel „Verkleiden“ (Abb. 26). Jeder Hut wird mit der Maus auf den Platz „Hut hierher“
    über dem passenden Kind gezogen:

| Kind | Rolle | Hut |
| --- | --- | --- |
| Pia | „spielt die Königin“ | Krone |
| Noah | „spielt den Zirkusdirektor“ | Zylinder |
| Elin | „spielt die Zauberin“ | Zauberhut |

2.  Eins der Kinder der Zauberschule anklicken (Elin, Noah, Pia oder Mira). Die Szene fragt „Im
    Theater läuft eine Zauberschule. Am Rand steht ein Kind. Was passiert hier?“ und zeigt die
    Karten „Elin, Noah und Pia“, „Die Kleiderstange“ und „Mira“. Nach allen drei Karten Antwort 3
    wählen (Abb. 27):

```
Ich schlage Elin vor, Mira eine Rolle im Spiel anzubieten.
```

![Theater mit Bühne, Kleiderstange, Puppentheater, Kindern und offener Kostümkiste](images/24-theater.png)
*Abb. 24: Das Theater südlich von Gruppenraum I. Links die Bühne mit rotem Vorhang, in der Mitte die Kleiderstange, davor Kinder und die Spielfigur, unten links die offene Kostümkiste; rechts das WC.*

![Debug-Ansicht des Theaters mit Bühne, Kindern, Stühlen und Kostümkiste](images/25-debug-theater.png)
*Abb. 25: Debug-Ansicht (im normalen Spiel nicht sichtbar): das Theater mit der Bühne oben links, ganz links ein Spiegel, rechts davon die Kleiderstange und oben rechts das Puppentheater; davor die Kinder der Zauberschule, rechts vier farbige Stühle, unten links die Kostümkiste, unten in der Mitte die Hutkiste mit dem Wunschzettel, am rechten Rand das WC. Grüne Rahmen zeigen die Bildgrenzen, rote Kästen feste (blockierende) Kollider, weiße Kästen durchlässige Kollider, cyanfarbene Kreise die Reichweite zum Interagieren. Orange Punkte markieren die Positionen, blaue Punkte abweichende Mittelpunkte; der gelbe Strich mit Querstrich am Ende zeigt die Blickrichtung.*

![Minispiel Verkleiden mit Krone über Pia, Zylinder über Noah und leerem Platz über Elin](images/26-verkleiden.png)
*Abb. 26: Verkleiden. Krone und Zylinder sitzen, über Elin wartet noch der Platz „Hut hierher“ auf den Zauberhut. Unten die Meldung „Passt!“.*

![Szene Beobachten im Theater mit geöffneter Karte Mira und der Rückmeldung zur richtigen Antwort](images/27-zauberschule-richtig.png)
*Abb. 27: Die richtige Antwort der Szene „Zauberschule“: Elin bietet Mira eine Rolle an. Darüber die geöffnete Karte „Mira“.*

**Warum:** Nach dem Verkleiden heißt es: „Bühne frei! Im Rollenspiel probieren Kinder aus, wie
sich andere fühlen und handeln, und üben so Sprache und Einfühlung.“ Die Kleiderstange ergänzt:
„Fantasie- und Rollenspiel: Mit Verkleidung schlüpfen Kinder in andere Rollen und tun so, als
ob.“ Die Szene zeigt, wie eine Fachkraft ein Kind in ein laufendes Spiel bringt, ohne das Spiel an
sich zu reißen: „Richtig! Kinder geben sich im Rollenspiel oft gegenseitig Regieanweisungen - das
lässt sich nutzen, um neue Mitspieler:innen einzubinden.“ Die Folge: „Elin fragt: "Magst du unsere
Sternenzauberin sein?" Noah und Pia machen Platz, Mira nimmt den Umhang mit auf die Bühne.“

**Alternativen:** Kleiderstange und Szene gehen in beliebiger Reihenfolge. Die Szene lässt sich
schon vor dem Ablegen der Hüte lösen. Nach dem Ablegen der Hüte lässt sich „Verkleiden“ an der
Kleiderstange erneut starten. In der Kostümkiste unten links liegt ein Bildstück für Schritt 9,
im Theater außerdem eine Reimzeile („Ich spiele mit, wenn ihr mich fragt,“) für Schritt 15.

**Fehlversuche:**

-   Ein falscher Gegenstand an der Kleiderstange: „Das passt nicht an die Kleiderstange. Hier
    verkleiden sich Kinder und spielen Theater - was fehlt noch?“ und Fridolin: „Pff. Als ob sich
    damit jemand verkleidet.“
-   Ein Hut über dem falschen Kind: „Der Hut passt nicht zu dieser Rolle und fällt wieder
    herunter.“ Der Versuch kostet nichts.
-   Falsche Antworten der Szene mit ihrer Rückmeldung:

| Antwort | Rückmeldung |
| --- | --- |
| 1 „Ich sage Mira, sie soll warten, bis die anderen fertig sind.“ | „Warten lässt Mira allein am Rand stehen - und so ein Spiel kann noch lange dauern.“ |
| 2 „Ich gebe Mira selbst eine feste Rolle.“ | „Eine von außen zugewiesene Rolle wirkt aufgesetzt. Die Kinder steuern ihr Spiel lieber selbst.“ |
| 4 „Ich unterbreche das Spiel und teile alle neu ein.“ | „Unterbrechen reißt alle aus ihrem Spiel. Das Spiel gehört den Kindern.“ |

Nach der ersten falschen Antwort folgt Fridolins Streich: „Mira soll warten oder bekommt eine Rolle
von außen? Dann wartest du jetzt auch: darauf, dass ich aus einem Schneehügel gucke. Hau den
Fridolin!“ Danach erklärt er: „Aua, getroffen! Eine Fachkraft teilt das Spiel nicht von außen
ein. Sie bringt die Kinder ins Gespräch, damit Elin Mira selbst eine Rolle anbietet.“ Dann kommt
die Frage erneut. Wer eine Antwort wiederholt, hört etwa „Das hattest du doch schon. Mira steht
immer noch am Rand.“

**Hinweise im Spiel:** Haustelefon Abschnitt 5, Lösung: „Helen: "Häng die Hüte an die
Kleiderstange im Theater. Mira steht am Rand: Schlag Elin vor, ihr eine Rolle im Spiel anzubieten.
Dann steckt der Archivschlüssel im Zauberhut."“

**Ergebnis:** „Die Hüte hängen an der Kleiderstange, und in der Zauberschule zaubert jetzt auch
Mira mit. Das Rollenspiel läuft! / Im Zauberhut steckt ein Schlüssel mit Glitzerschleife:
"Archiv".“ Der Archivschlüssel liegt im Inventar, die Questlog-Aufgabe bekommt einen
Kronen-Stempel, und „Das Archiv aufschließen“ erscheint.

### Schritt 8: Archiv und Spielzeug-Memory

**Wo:** Archiv (Marker 8), rechts neben Helens Büro (Abb. 30).

**Aufgabe:** Die Archivtür ist verschlossen: „Die Tür zum Archiv. Abgeschlossen. Am Schloss
glitzert es.“ Mit dem Archivschlüssel fragt das Spiel „Möchtest du das Archiv mit dem
Archivschlüssel aufschließen?“; der Schlüssel wird verbraucht. Im Archiv liegen die Murmeln für
Schritt 11, versteckt in einem Spiel.

**Lösung:** Das Spielzeug-Memory im Archiv öffnen (Abb. 28): „Finde alle Paare! Jedes Paar nennt
seine Spielform.“ Zwölf verdeckte Karten liegen in drei Reihen zu je vier. Je zwei Karten
aufdecken; ein gefundenes Paar bleibt offen und nennt unten seine Spielform, sonst heißt es „Kein
Paar. Merk dir die Bilder!“ Nach sechs Paaren folgen „Alle Paare gefunden!“ und „Vier Spielformen,
ein Memory. Und Memory selbst? Ein Regelspiel.“

| Paar | Infotext |
| --- | --- |
| Kreisel | „Kreisel: drehen, staunen, noch mal. Das ist Funktionsspiel.“ |
| Trommel | „Trommel: Wie klingt es laut, wie leise? Ausprobieren ist Funktionsspiel.“ |
| Teddy | „Teddy: gefüttert und ins Bett gebracht. Das ist Rollenspiel.“ |
| Schaukelpferd | „Schaukelpferd: Heute ist es ein echtes Pferd. Das ist Rollenspiel.“ |
| Bauklötze | „Bauklötze: Turm, Brücke, Burg. Das ist Konstruktionsspiel.“ |
| Würfel | „Würfel: würfeln, ziehen, Regeln einhalten. Das ist Regelspiel.“ |

Die Murmeln („Ein Säckchen bunter Murmeln. Wohin die wohl rollen wollen?“) kommen ins Inventar der
Person, die das Memory löst. Unter der letzten Karte liegt außerdem eine Reimzeile: „Unter der
letzten Karte klebt ein Zettel:“ mit „so werd ich aus dem Spiel erst schlau.“

![Spielzeug-Memory mit vier gefundenen Paaren und vier verdeckten Karten](images/28-memory.png)
*Abb. 28: Das Spielzeug-Memory mit vier offenen Paaren, vier Karten sind noch verdeckt. Unten der Infotext zum Würfel-Paar.*

![Papierkorb-Minispiel mit zerknüllten Papieren und dem darunter hervorschauenden Bildstück](images/29-papierkorb.png)
*Abb. 29: Der Papierkorb im Archiv. Unter den zerknüllten Papieren schaut das glatte Bildstück mit der Hütte im Schnee hervor.*

**Warum:** Das Memory ordnet Spielzeug den Spielformen des Raums zu: Funktionsspiel, Rollenspiel,
Konstruktionsspiel und Regelspiel. Die Schlusszeile macht darauf aufmerksam, dass auch das Memory
selbst eine Spielform hat. Das Archiv steht außerdem für den Gegensatz, um den es im Raum geht:
Im Regal stehen „Ordner voller Lernziel-Tabellen“, und in Fridolins Tagebuch heißt es „Seit wann
muss Spielen ein Ziel haben?“. Die alte Konzeption im selben Regal liefert die Antwort und den
Leitsatz für Schritt 10.

**Alternativen:** Die Karten werden bei jedem Öffnen neu gemischt; wer schließt, fängt mit einem
neuen Stapel an. Zu finden sind im Archiv außerdem:

-   Der Papierkorb mit einem Bildstück für Schritt 9 (Abb. 29). Zerknülltes Papier wird mit der
    Maus beiseitegezogen, bis ganz unten das glatte Bildstück zu sehen ist; ein Klick darauf legt
    es ins Inventar. Das Bildstück gibt es nur einmal.
-   Das Archivregal mit der Konzeption der Kita, darin: „Darum hängt neben der Tür von Gruppenraum
    II unser Leitsatz: Lernen mit Freude.“ Damit ist die Reihenfolge für Schritt 10 belegt.
-   Die zweite Tagebuchseite auf dem Archivtisch mit dem Reim „Kein Muss, kein Zwang, kein fremder
    Befehl, ich komm nur, wenn du selber willst.“

**Fehlversuche:** Keine Folgen; ein falsches Paar wird wieder umgedreht.

**Hinweise im Spiel:** Haustelefon Abschnitt 8 nennt das Memory: „Helen: "Fridolin hat die Murmeln
in einem Spiel versteckt. Wer es löst, bekommt sie. Er mag Spiele, bei denen man sich etwas merken
muss."“ Abschnitt 6 nennt den Papierkorb.

**Ergebnis:** Die Murmeln liegen im Inventar, die Reimzeile ist eingesteckt. Schon beim
Aufschließen des Archivs erscheint im Questlog „Gruppenraum II öffnen“.

### Schritt 9: Die Gartentür

**Wo:** Pinnwand an der Gartentür in der Nordwand der Piazza (Marker 9). Die Liste dazu liegt auf
Helens Schreibtisch im Büro.

**Aufgabe:** Auf dem Schreibtisch liegt Helens Liste: „"Für die Feier: Foto vom Hüttenbau an die
Gartentür hängen (liegt im Schrank)."“ Das Foto ist in vier Bildstücke gerissen. Sie müssen
zusammengesetzt und als Foto an die Pinnwand gehängt werden.

**Lösung:**

1.  Die vier Bildstücke sammeln, am besten alle bei einer Person:

| Bildstück | Fundort | aus Schritt |
| --- | --- | --- |
| 1 | Aktenschrank in Helens Büro | 3 |
| 2 | Kostümkiste im Theater | 7 |
| 3 | Türchen 17 im Adventskalender | 2 |
| 4 | Papierkorb im Archiv | 8 |

2.  Ein Bildstück im Inventar auswählen und mit E „Benutzen“. Das öffnet das Puzzle „Setz die
    passenden Teile im Bildbereich zusammen.“ (Abb. 32). Die Teile werden mit der Maus an ihren
    Platz gezogen; der Zähler zeigt, wie viele schon sitzen. Mit dem letzten Teil verschwinden die
    Bildstücke, und im Inventar liegt „Foto: Hüttenbau“: „Kinder bauen gemeinsam eine Hütte aus
    Ästen. Jeder hilft mit.“
3.  Das Foto an der Pinnwand an der Gartentür ablegen (Abb. 33).

![Helens Büro mit Aktenschrank, Schreibtisch und Spielautomat, links Flur und WC, rechts das Archiv](images/30-buero.png)
*Abb. 30: Helens Büro in der Mitte mit Regal, Aktenschrank, Schreibtisch und Spielautomat; links Flur und WC, rechts das Archiv mit Papierkorb und Aktenschränken.*

![Debug-Ansicht von Helens Büro mit Aktenschrank, Schreibtisch und Spielautomat](images/31-debug-buero.png)
*Abb. 31: Debug-Ansicht (im normalen Spiel nicht sichtbar): Helens Büro in der Nahansicht. Links der Flur mit Holzboden und der Bürotür, oben das Regal mit Ordnern und der Schrank mit der Kaffeemaschine, oben in der Mitte der graue Aktenschrank mit dem ersten Bildstück, in der Mitte der Schreibtisch mit Bildschirm, rechts der Spielautomat; hinter der Wand am rechten Rand ein Teil des Archivs mit dem Papierkorb und einem weiteren grauen Aktenschrank. Grüne Rahmen zeigen die Bildgrenzen, rote Linien an den Aktenschränken die Seiten fester (blockierender) Kollider, weiße Kästen durchlässige Kollider, cyanfarbene Kreise die Reichweite zum Interagieren. Orange Punkte markieren die Positionen, blaue Punkte abweichende Mittelpunkte; der gelbe Strich mit Querstrich am Ende zeigt die Blickrichtung.*

![Puzzle mit zwei gesetzten Teilen, grauer Lücke und einem weiteren Teil daneben](images/32-bildpuzzle.png)
*Abb. 32: Das Puzzle mit „2 / 4 Teile zusammengesetzt“. Rechts liegt ein weiteres Teil, das in die graue Lücke passt.*

![Rückmeldung an der Pinnwand über dem Inventar, dahinter Piazza und verschneiter Garten](images/33-pinnwand.png)
*Abb. 33: Das Foto hängt an der Pinnwand. Dahinter die Piazza mit dem Weihnachtsbaum, oben der verschneite Garten.*

**Warum:** Die Pinnwand erklärt den Bezug: „Das Foto hängt an der Pinnwand: Kinder bauen gemeinsam
eine Hütte. Interaktion und Integration: Im Spiel kommen Kinder zusammen, handeln aus, helfen sich
und gehören dazu.“ Wie die Kinder auf dem Foto müssen auch die Spielenden zusammenarbeiten: Die
Stücke liegen in vier verschiedenen Räumen.

**Alternativen:** Die Bildstücke lassen sich in beliebiger Reihenfolge sammeln und einsetzen; ein
halb fertiges Puzzle behält seinen Stand. Das Puzzle zeigt nur die Teile, die die Person im eigenen
Inventar trägt. Zu zweit gibt eine Person ihre Stücke deshalb vorher der anderen (Ablegen mit Q,
Aufheben durch die andere Person). Das Puzzle lässt sich überall öffnen, nicht nur an der Pinnwand.

**Fehlversuche:** Ein falscher Gegenstand an der Pinnwand: „Das gehört nicht an die Pinnwand. Hier
fehlt ein Foto von Kindern, die draußen zusammen spielen.“ und Fridolin: „Falsches Foto! Wer spielt
denn da draußen zusammen?“

**Hinweise im Spiel:** Haustelefon Abschnitt 6, Lösung: „Helen: "Die Stücke liegen in meinem
Büroschrank, in der Kostümkiste im Theater, hinter Türchen 17 und im Papierkorb im Archiv. Benutz
ein Stück an der Pinnwand an der Gartentür und setz das Bild zusammen."“ Dazu die Mehlspur auf dem
Schreibtisch, die am Schrank endet.

**Ergebnis:** „Die Gartentür geht auf!“ Im Questlog erscheint „Das Spiel draußen im Garten in Gang
bringen“. Die Aufgabe „Die Gartentür öffnen“ stand dort schon seit dem Öffnen des Büros.

### Schritt 10: Der Leitsatz

**Wo:** Leitsatz-Schild neben der Tür zu Gruppenraum II am Ostende der Piazza (Marker 10).

**Aufgabe:** Am Schild hängen drei leere Haken und ein Zettel: „"Die Wörter hab ich abgehängt und
neben jedes eine Fälschung gelegt. Welches echt ist, zeigen euch die Bilder der Kinder. Hängt den
Satz wieder auf, dann geht die Tür auf. - F."“ Drei Holzwörter müssen gefunden und in der richtigen
Reihenfolge aufgehängt werden.

**Lösung:**

1.  An drei Kinderbildern je das echte Holzwort wählen. Jedes Bild zeigt eine Frage mit zwei
    Wörtern; eins davon ist Fridolins Fälschung (Abb. 34):

| Bild | Ort | Auswahl | richtig |
| --- | --- | --- | --- |
| Kinderzeichnung an der Tafel | Piazza | KOPIEREN / LERNEN | LERNEN |
| Brief von Karla und Finn | Helens Büro | MIT / FÜR | MIT |
| Kritzelei an der Flurwand | Flur links neben dem Schild | PFLICHT / FREUDE | FREUDE |

2.  Am Schild öffnen sich neben dem Inventar drei Plätze; beim ersten Besuch erscheint vorher der
    Zettel. Die Wörter in dieser Reihenfolge einsetzen:

```
LERNEN MIT FREUDE
```

![Auswahl an der Tafel mit Kinderzeichnung und den Holzwörtern KOPIEREN und LERNEN](images/34-tafel.png)
*Abb. 34: Die Kinderzeichnung an der Tafel: Links fällt ein Turm um, rechts steht eine Mauer, darunter „Beim zweiten Mal hat es gehalten!“. Zur Wahl stehen KOPIEREN und LERNEN.*

![Rückmeldung nach dem dritten Holzwort über dem Inventar mit der Beschreibung des Holzworts FREUDE](images/35-leitsatz.png)
*Abb. 35: Das dritte Wort hängt. Über dem Inventar beginnt die Rückmeldung „Die drei Wörter hängen: LERNEN MIT FREUDE.“, unten steht noch die Beschreibung des Holzworts FREUDE.*

**Warum:** Jedes echte Wort beschreibt, was das Bild zeigt:

-   LERNEN: „Die Kinder haben etwas ausprobiert, verändert und aus dem ersten Versuch gelernt.“
-   MIT: „Karla und Finn bauen gemeinsam, keiner arbeitet für den anderen.“
-   FREUDE: „Niemand musste mittanzen, alle wollten.“

Die Fälschungen stehen für das Gegenteil: Nachmachen, Arbeiten im Auftrag, Pflicht. Der fertige
Satz fasst das Thema des Raums zusammen: „Im Spiel lernen Kinder, ganz ohne dass jemand eine
Aufgabe stellt. Spiel ist ihr wichtigstes Lernfeld.“ Die Konzeption im Archiv begründet das mit
„positive Gefühle und Erfolgserlebnisse sind wichtige Wegbereiter des Lernens“.

**Alternativen:** Die Holzwörter lassen sich in beliebiger Reihenfolge sammeln und einsetzen; jedes
muss nur an seinen eigenen Haken. Ein Wort am richtigen Haken bleibt dort. Das Schild braucht keine
Vorbedingung außer den Wörtern; sobald das Büro offen ist (Holzwort MIT), geht der Schritt auch
vor Schritt 8 oder 9.

**Fehlversuche:**

-   Eine Fälschung gewählt: Das Spiel erklärt den Fehler, Fridolin kichert, und die Frage bleibt
    offen. Die Fälschung bekommt niemand.

| Auswahl | Rückmeldung |
| --- | --- |
| KOPIEREN | „Abgeschaut haben die Kinder nichts. Sie haben selbst etwas verändert, als die Mauer umfiel.“ |
| FÜR | „FÜR würde aus der Zusammenarbeit einen Auftrag machen. Die beiden bauen zusammen.“ |
| PFLICHT | „Pflicht? Keiner musste mittanzen. Schau dir die Gesichter auf der Kritzelei an.“ |

-   Ein Wort am falschen Haken oder ein anderer Gegenstand kommt sofort zurück ins Inventar: „Das
    passt nicht an diesen Haken. Du nimmst es wieder an dich. Der Leitsatz besteht aus drei
    Wörtern, die zusammen einen Satz ergeben. Die Kita hat ihn in ihrer Konzeption im Archiv
    aufgeschrieben.“ und Fridolin: „Hihi. So ergibt das aber keinen Sinn.“

**Hinweise im Spiel:** Haustelefon Abschnitt 7, Lösung: „Helen: "Nimm LERNEN von der Tafel, MIT vom
Brief und FREUDE von der Kritzelei und häng die Wörter der Reihe nach an die Haken: Lernen mit
Freude."“

**Ergebnis:** „Mit einem Klicken springt die Tür zu Gruppenraum II auf.“ Das Schild zeigt danach
„Am Schild hängt der Leitsatz der Kita: LERNEN MIT FREUDE.“ Im Questlog erscheint „Das
Funktionsspiel in Gruppenraum II in Gang bringen“.

### Schritt 11: Funktionsspiel und Murmelbahn

**Wo:** Gruppenraum II (Marker 11), Podeste und Werkbank mit der Murmelbahn.

**Aufgabe:** Auf dem Gruppentisch liegt ein Wunschzettel: „"Auf unseren Podesten kann man klettern
und Sachen runterrollen lassen. Wir hätten gern etwas, das richtig schön klackert!"“ An der
Werkbank hängt ein Schild: „"Murmelbahn - erst wenn die Murmeln auf den Podesten liegen."“

**Lösung:**

1.  Die Murmeln aus dem Archiv (Schritt 8) an den Podesten ablegen.
2.  An der Werkbank die Murmelbahn öffnen (Abb. 36). Die Murmel startet links, der Stern liegt in
    der rechten Spalte. Zwei Kacheln nacheinander anklicken tauscht sie; ein zweiter Klick auf
    eine gewählte Kachel dreht sie. Start und Stern sind an den Ecken angenagelt und bleiben
    liegen. Ist ein durchgehender Weg gelegt, „Murmel loslassen“ drücken.
3.  Runde 1 hat 5 × 4 Kacheln und keine Zeitgrenze („Bahn 1 von 2: Zum Üben“). Danach öffnet sich
    Runde 2 von selbst: 7 × 5 Kacheln mit Schneefeldern, die sich nicht bewegen lassen, und einer
    Zündschnur von 75 Sekunden („Bahn 2 von 2: Die Zündschnur brennt“, Abb. 37). „Ist die
    Zündschnur abgebrannt, rollt die Murmel von selbst.“
4.  Trifft die Murmel den Stern („Klack! Die Murmel trifft den Stern.“), ist die Runde geschafft.
    Nach Runde 2 folgt „Die Murmel klackert über die Bahn, wieder und wieder. Ausprobieren,
    scheitern, ändern: Das ist Funktionsspiel.“

Eine feste Lösung gibt es nicht. Jedes Öffnen erzeugt ein neues Zufallsbrett, das am Anfang nie
gelöst und immer lösbar ist. Einzelne Kacheln wie T-Stücke und Kreuzungen sind Lockvögel.

![Murmelbahn Runde 1 mit 5 mal 4 Kacheln, der Murmel links, dem Stern rechts und der Meldung zur steckengebliebenen Murmel](images/36-murmelbahn.png)
*Abb. 36: Bahn 1 der Murmelbahn nach einem Fehlversuch. Start und Stern sind an den Ecken angenagelt; unten die Meldung, dass die Murmel stecken bleibt.*

![Murmelbahn Runde 2 mit 7 mal 5 Kacheln, drei Schneefeldern und der Zündschnur links](images/37-murmelbahn-runde2.png)
*Abb. 37: Bahn 2 mit drei Schneefeldern. Links brennt die Zündschnur, die Flamme ist etwa in der Mitte.*

**Warum:** Die Podeste erklären die Spielform: „Funktionsspiel: Kinder erproben ihren Körper und
die Dinge - aus Freude an Bewegung und Wirkung.“ Die Murmelbahn lässt die Spielenden selbst so
vorgehen: ausprobieren, rollen lassen, die Stelle finden, an der es hakt, und ändern. Die Meldung
beim Steckenbleiben zeigt genau diese Stelle und keine Lösung.

**Alternativen:** Wer die Murmelbahn schließt, bekommt beim nächsten Öffnen ein neues Brett. Die
Reihenfolge mit Schritt 9 und 12 ist frei.

**Fehlversuche:**

-   Ein falscher Gegenstand an den Podesten: „Das gehört nicht auf die Podeste. Hier wird
    geklettert, gerollt und ausprobiert - was rollt hier gern?“ und Fridolin: „Das rollt nicht,
    das rollt nicht! Hihi.“
-   Die Werkbank vor den Murmeln zeigt nur das Schild.
-   Bleibt die Murmel in Runde 1 stecken: „Die Murmel bleibt stecken. Tausch oder dreh die
    Kachel, an der sie hängt.“ Das Brett bleibt, wie es ist.
-   Bleibt sie in Runde 2 stecken: „Steckengeblieben! Fridolin mischt die Kacheln neu, und die
    Zündschnur brennt wieder.“

**Hinweise im Spiel:** Haustelefon Abschnitt 8, Lösung: „Helen: "Lös das Memory im Archiv, darunter
liegen die Murmeln. Leg sie auf die Podeste in Gruppenraum II und tausch und dreh an der Murmelbahn
die Kacheln, bis ein durchgehender Weg zum Stern führt. Wo die Murmel stecken bleibt, liegt die
falsche Kachel. Unter der Bahn liegt dann der Schlüssel zur Bauecke."“

**Ergebnis:** „Die Murmeln rollen, und die Bahn hält. Das Funktionsspiel läuft! / Unter der Bahn
liegt ein Schlüssel mit Glitzerschleife: "Bauecke".“ Der Bauecke-Schlüssel liegt im Inventar, die
Questlog-Aufgabe bekommt einen Murmel-Stempel, und „Die Bauecke aufschließen“ erscheint. Außerdem
schubst die Murmel eine Reimzeile hervor: „dann lad ich ihn zum Mitspiel ein.“

### Schritt 12: Spiel draußen und Fangen

**Wo:** Garten hinter der Gartentür (Marker 12), um den Sandkasten.

**Aufgabe:** Im Garten spielen Jonas, Ida und Femi Fangen, Karla steht am Rand. Die Szene fragt
„Im Schnee wird Fangen gespielt. Ein Kind steht am Rand. Was passiert hier?“

**Lösung:** Eins der Kinder anklicken und die Karten „Jonas, Ida und Femi“, „Der Sandkasten“ und
„Karla“ ansehen (Abb. 38). Danach Antwort 4 wählen:

```
Ich schlage eine Sonderregel vor, die Karla einbezieht.
```

![Szene Beobachten im Garten mit geöffneter Karte Karla und vier Antworten](images/38-fangen.png)
*Abb. 38: Die Szene „Fangen“ mit der geöffneten Karte „Karla“ und den vier Antworten.*

![Garten mit Kindern am Sandkasten, darüber die Rückmeldung zur Station Spiel draußen](images/39-fangen-fertig.png)
*Abb. 39: Nach der richtigen Antwort: Der Text zur Station „Spiel draußen“ baut sich auf, unten die Meldung, dass der Schlüssel für den Lichterschrank im Rucksack liegt.*

**Warum:** Karla wird abgewiesen, weil sie langsamer ist: „Du bist noch zu langsam, dich fangen
wir sofort.“ Die richtige Antwort ändert die Regeln, nicht die Gruppe: „Richtig! Sonder- und
Metaregeln ermöglichen es, jüngere oder ungeübte Kinder fair in ein Spiel zu integrieren.“ Die
Kinder finden die Regel dann selbst: „Ida schlägt eine sichere Zone an der Sandkastenkante vor.
Alle stimmen zu, und Karla darf den Startpunkt bestimmen.“ Der Wunschbaum auf der Piazza kündigt
die Szene an: „"Dass ich beim Fangen mitspielen darf. Karla"“.

**Alternativen:** Die Szene geht, sobald der Garten offen ist, parallel zu Schritt 10, 11 und 14.
Im Garten liegen außerdem eine Reimzeile („Steht jemand still am Rand allein,“) und die vierte
Tagebuchseite im Schnee unter dem großen Baum, mit dem Reim „Ich frag nicht: Wann bist du fertig,
sag an? Der Weg selbst ist's, der mich tragen kann.“

**Fehlversuche:** Falsche Antworten mit ihrer Rückmeldung:

| Antwort | Rückmeldung |
| --- | --- |
| 1 „Ich sage Karla, sie soll es einfach noch mal versuchen.“ | „Noch mal fragen ändert nichts - die Gruppe hat sie gerade abgewiesen.“ |
| 2 „Ich sage den älteren Kindern, sie sollen ein leichteres Spiel spielen.“ | „Ein anderes Spiel vorzuschreiben nimmt den Großen ihr selbst erfundenes Spiel weg.“ |
| 3 „Ich spiele selbst mit Karla abseits der Gruppe.“ | „Das ist lieb gemeint, aber Karla bleibt außerhalb der Gruppe.“ |

Nach der ersten falschen Antwort folgt Fridolins Streich: „Karla bleibt draußen? Mal sehen, wie es
ist, wenn man hinterherläuft und nie drankommt: Ich verstecke mich in den Schneehügeln. Hau den
Fridolin!“ Danach erklärt er: „Aua, erwischt! Wer am Rand steht, braucht kein Ersatzspiel abseits
der Gruppe. Eine Fachkraft hilft der Gruppe, eine Regel zu finden, mit der Karla mitspielen kann.“
Dann kommt die Frage erneut. Wer eine Antwort wiederholt, hört etwa „Das hattest du schon. Karla
friert inzwischen fest.“

**Hinweise im Spiel:** Haustelefon Abschnitt 9, Lösung: „Helen: "Schlag eine Sonderregel vor, die
Karla einbezieht. Dann tritt Karla beim Rennen den Schlüssel für den Lichterschrank aus dem
Schnee."“

**Ergebnis:** „Im Garten rennt Karla mit den anderen um den Sandkasten. Zusammen ist man weniger
allein! Das Spiel draußen läuft! / Beim Rennen tritt Karla etwas aus dem Schnee: ein Schlüssel mit
Glitzerschleife, "Lichterschrank".“ Der Schlüssel für den Lichterschrank liegt im Inventar, die
Questlog-Aufgabe bekommt einen Schneemann-Stempel, und „Den Weihnachtsbaum zum Leuchten bringen“
erscheint.

### Schritt 13: Die Lichterkette

**Wo:** Stauraum (Marker 13), der große Lichterschrank oben rechts (Abb. 19).

**Aufgabe:** Der Weihnachtsbaum auf der Piazza ist dunkel. Die Lichterkette liegt im
abgeschlossenen Lichterschrank. Den Schlüssel dafür hat Karla in Schritt 12 aus dem Schnee
getreten.

**Lösung:**

1.  Den Lichterschrank anklicken und den Schlüssel für den Lichterschrank ablegen. Das Spiel meldet
    „Der Schlüssel passt. Im Schrank liegt die Lichterkette, die Stecker wild durcheinander.“ Der
    Schlüssel wird dabei verbraucht.
2.  Den Schrank noch einmal anklicken. Es öffnet sich das Minispiel „Lichterkette“ mit dem Auftrag
    „Steck jeden Stecker in die passende Buchse!“ (Abb. 40).
3.  Jeden Stecker in die Buchse mit demselben Namen stecken: Sternenlicht, Kugelkette und
    Lichterschlauch. Ein Kabelende wird mit der Maus in die Buchse gezogen, oder man klickt erst das
    Kabelende und dann die Buchse an.

![Minispiel Lichterkette mit drei Steckern links und drei Buchsen rechts in anderer Reihenfolge](images/40-lichterkette.png)
*Abb. 40: Die Lichterkette. Links die Stecker Sternenlicht, Kugelkette und Lichterschlauch, rechts die Buchsen in gemischter Reihenfolge; oben der Auftrag, oben rechts „Schließen“.*

![Piazza mit dem Weihnachtsbaum und zwei leuchtenden Sternlampen daneben, rechts das Sofa unter Geschenkpapier](images/41-weihnachtsbaum.png)
*Abb. 41: Die Piazza nach der Lichterkette. Neben dem Weihnachtsbaum leuchten zwei Sternlampen. Links der runde Teppich, an der Wand die Digitaluhr, rechts das Sofa unter Geschenkpapier und eine Staffelei, oben der verschneite Garten.*

**Warum:** Die Lichterkette ist eine kurze Zuordnungsaufgabe ohne eigene Spielform und ohne
Szene. Sie hängt am Spiel draußen: Den Schlüssel gibt es erst, wenn im Garten wieder gespielt
wird. Dahinter steht Fridolins Regel aus dem Brief an der Wichteltür: „Jeder Raum, in dem wieder
gespielt wird, bringt den nächsten Schlüssel.“ Der leuchtende Baum ist eine der drei Bedingungen,
die Fridolin an seiner Tür prüft (Schritt 16).

**Alternativen:** Die Reihenfolge der Kabel ist frei. Die Buchsen stehen nie in der Reihenfolge
der Stecker; sie werden einmal gemischt und sind für alle Spielenden gleich. Schritt 13 läuft
parallel zu Schritt 14 und 15.

**Fehlversuche:**

-   Ein anderer Gegenstand am Lichterschrank: „Das passt nicht ins Schloss. Der Lichterschrank
    braucht seinen eigenen kleinen Schlüssel.“
-   Ein Stecker in der falschen Buchse: „Passt nicht. Das Kabel springt zurück.“ Weitere Folgen hat
    das nicht.

**Hinweise im Spiel:** Haustelefon Abschnitt 10, Lösung: „Helen: "Karla hat beim Fangen im Garten
den Schlüssel gefunden. Schließ damit den Lichterschrank im Stauraum auf und steck jeden Stecker
in die Buchse mit demselben Namen."“ Wer vorher den Goldschlüssel in die Wichteltür steckt, hört
„Nix da. Der Baum ist dunkel.“

**Ergebnis:** „Die Lichterkette funktioniert wieder! Auf der Piazza leuchtet jetzt der
Weihnachtsbaum.“ Neben dem Baum gehen zwei Sternlampen an (Abb. 41). Im Questlog ist „Den
Weihnachtsbaum zum Leuchten bringen“ abgehakt.

### Schritt 14: Konstruktionsspiel in der Bauecke

**Wo:** Bauecke (Marker 14) im Südosten, die Tür liegt in Gruppenraum II. Im Westteil der Bauecke
liegt der Fluss aus blauen Tüchern mit der Kartonbrücke, in der Mitte steht der Lego-Tisch mit Ole
und Finn, im Osten stehen die Boxen mit Stöckchen und Tannenzapfen.

**Aufgabe:** Die Tür ist verschlossen: „Die Tür zur Bauecke. Abgeschlossen. Am Schloss glitzert
es.“ Mit dem Bauecke-Schlüssel aus Schritt 11 fragt das Spiel „Möchtest du die Bauecke mit dem
Bauecke-Schlüssel aufschließen?“; der Schlüssel wird dabei verbraucht. Neben dem Whiteboard hängt
ein Wunschzettel: „"Stöckchen und Tannenzapfen haben wir genug. Wir brauchen noch etwas Großes zum
Bauen - am besten leer!"“ Nötig sind drei Dinge: die Kartons an den Boxen, eine Brücke, die hält,
und eine Lösung für die Szene „Lego“.

**Lösung:**

1.  An den Boxen mit Stöckchen und Tannenzapfen die Kartons aus dem blauen Päckchen (Schritt 5)
    ablegen.
2.  Am Tücherfluss die „Werkstatt: Kartonbrücke“ öffnen. Der Auftrag lautet „Bau eine Brücke über
    den Fluss, über die der Geschenkschlitten fahren kann. Nimm, welche Kartons du willst.“ Der
    Fluss hat sieben Felder, daneben liegen acht Kartons. Kartons mit der Maus in den Fluss ziehen
    und „Schlitten testen“ drücken (Abb. 42 und 43).
3.  Eins der beiden Kinder am Lego-Tisch anklicken, Ole oder Finn. Die Szene fragt „Am Lego-Tisch
    greifen zwei Hände gleichzeitig in die Kiste. Was passiert hier?“ und zeigt die Karten „Ole“,
    „Die Bausteinkiste“ und „Finn“. Nach allen drei Karten Antwort 1 wählen (Abb. 45):

```
Ich schlage vor, dass beide gemeinsam überlegen, wie sie den Stein nutzen.
```

Die Kartons tragen weder Zahlen noch Beschriftung. Dicke Kartons sind dunkler und höher, die Länge
zeigt sich an der Breite. Ein Karton trägt den Schlitten, wenn er dick ist oder nur ein Feld lang:

| Karton | Anzahl | trägt den Schlitten |
| --- | --- | --- |
| dick, 3 Felder | 1 | ja |
| dick, 2 Felder | 1 | ja |
| dick, 1 Feld | 1 | ja |
| dünn, 1 Feld | 2 | ja |
| dünn, 2 Felder | 2 | nein |
| dünn, 3 Felder | 1 | nein |

Sieben Felder lassen sich mit tragenden Kartons nur so füllen: der dicke Dreier, der dicke Zweier
und zwei der drei kurzen Kartons. Welche zwei kurzen und in welcher Reihenfolge, ist egal. Ein
Karton rastet in die freien Felder unter seinem linken Ende ein; ist dort kein Platz, meldet die
Werkstatt „Da liegt schon etwas.“, und der Karton springt zurück.

![Werkstatt Kartonbrücke mit einem rot markierten dünnen Karton im Fluss und der Meldung zum eingeknickten Karton](images/42-bruecke-falsch.png)
*Abb. 42: Ein Fehlversuch. Links im Fluss liegt der dünne Dreierkarton und ist rot markiert, rechts davon ein dicker Zweier, ein dicker und ein dünner kurzer Karton. Der Schlitten wartet am linken Ufer; unten die Meldung „Knack! Ein Karton knickt unter dem Schlitten ein. Probier etwas anderes.“*

![Werkstatt Kartonbrücke mit vier Kartons im Fluss, dem Schlitten auf der Brücke und der Meldung, dass er sicher hinüberrollt](images/43-bruecke-haelt.png)
*Abb. 43: Die Brücke hält: der dicke Dreier, der dicke Zweier und zwei kurze Kartons. Der Schlitten fährt hinüber, unten steht „Der Schlitten rollt sicher hinüber!“; die übrigen Kartons liegen unten.*

![Debug-Ansicht des Westteils der Bauecke mit Tücherfluss, Kartonbrücke, Bauteppich, Bausteinburg, Werkbank und Ole](images/44-debug-bruecke.png)
*Abb. 44: Debug-Ansicht (im normalen Spiel nicht sichtbar): der Westteil der Bauecke. Links der Tücherfluss mit der Kartonbrücke und dem roten Schlitten, in der Mitte rechts der Bauteppich mit der Bausteinburg, unten rechts Ole, unten links die Werkbank; oben an der Wand eine Werkzeugleiste und weitere Möbel, am linken Bildrand ein Nachbarraum mit grünem Boden und Regal. Grüne Rahmen zeigen die Bildgrenzen, rote Kästen feste (blockierende) Kollider, cyanfarbene Kreise die Reichweite zum Interagieren. Orange Punkte markieren die Positionen, blaue Punkte abweichende Mittelpunkte; der gelbe Strich mit Querstrich am Ende zeigt die Blickrichtung.*

![Szene Beobachten am Lego-Tisch mit geöffneter Karte Finn und der Rückmeldung zur richtigen Antwort](images/45-lego-richtig.png)
*Abb. 45: Die richtige Antwort der Szene „Lego“. Oben die Karten „Ole“, „Die Bausteinkiste“ und „Finn“, geöffnet ist „Finn“; darunter die Folge der Antwort, die Rückmeldung und der Knopf „Weiter“.*

**Warum:** Die Boxen benennen die Spielform: „Konstruktionsspiel: Kinder bauen, gestalten und
erschaffen etwas Neues.“ Die Kartonbrücke lässt die Spielenden selbst so bauen wie die Kinder vom
Vortag: „Sie ist dreimal eingestürzt, beim vierten Mal hat sie gehalten.“ Die Werkstatt verrät
keine Zahlen; erst Testen zeigt, welcher Karton zu schwach ist, und Fehlversuche kosten nichts
(„Bauen, testen, umbauen: so oft du willst.“).

Die Szene zeigt einen Streit um den letzten blauen Stein. Die richtige Antwort überlässt die Lösung
den Kindern: „Richtig! Konflikte im Spiel bieten Kindern die Chance, selbst
Aushandlungsprozesse zu erleben und Kompromisse zu finden.“ Die Folge: „Ole schlägt vor, zuerst
Finns Ladefläche zu testen. Danach wandert der Stein zu Oles Auto. Finn baut eine zweite Ladefläche
aus zwei kürzeren Steinen.“ Am Wunschbaum auf der Piazza steht dazu „"Mehr Zeit zum Bauen. Ole"“,
und die Tagebuchseite in der Bauecke erzählt: „Heute haben sie Ole von der Bauecke weggeholt. Er
sollte erst sein Arbeitsblatt fertig machen. Sein Turm steht immer noch halb da.“

**Alternativen:** Die Kartonbrücke geht erst, wenn die Kartons an den Boxen liegen. Die Szene ist
davon unabhängig; Brücke und Szene gehen in beliebiger Reihenfolge. In der Bauecke liegen
außerdem eine Reimzeile zwischen den Bausteinen („und was ihr draus macht, hat den Sinn.“) und die
dritte Tagebuchseite auf dem Bastelwagen mit dem Reim „Ein Stock wird zum Schwert, ein Tuch zum
Kleid, ich tu nur so - und schaff eine neue Zeit.“ Schritt 14 läuft parallel zu Schritt 12 und 13.

**Fehlversuche:**

-   Ein falscher Gegenstand an den Boxen: „Das passt nicht in die Bauecke. Hier wird gebaut und
    konstruiert - womit geht das besonders gut?“ und Fridolin: „Daraus baut doch keiner ein
    Schloss.“
-   Die Kartonbrücke ohne Kartons an den Boxen: „Zum Nachbauen fehlen noch die Kartons.“
-   Ein Feld bleibt leer: „Der Schlitten kommt nicht rüber: Da ist noch eine Lücke.“
-   Ein zu schwacher Karton: „Knack! Ein Karton knickt unter dem Schlitten ein. Probier etwas
    anderes.“ Der Test prüft von links nach rechts und markiert den ersten zu schwachen Karton rot
    (Abb. 42). Danach lässt sich umbauen und erneut testen.
-   Falsche Antworten der Szene mit ihrer Rückmeldung:

| Antwort | Rückmeldung |
| --- | --- |
| 2 „Ich entscheide, wer den Stein bekommt.“ | „Dann ist der Streit zwar vorbei - aber Ole und Finn lernen nicht, selbst eine Lösung auszuhandeln.“ |
| 3 „Ich nehme den Stein weg, damit keiner ihn hat.“ | „Wegnehmen beendet den Streit, aber beide verlieren. Und die Chance auf einen Kompromiss ist auch weg.“ |
| 4 „Ich lenke beide auf ein anderes Spiel um.“ | „Ablenken vertagt den Konflikt nur. Dabei steckt im Streit eine echte Lernchance.“ |

Nach der ersten falschen Antwort folgt Fridolins Streich: „Du bestimmst einfach, wem der Stein
gehört? Dann bestimme ich jetzt auch mal: Wir spielen mein Spiel, Hau den Fridolin! Wie fühlt sich
das an, wenn ein anderer über dein Spiel entscheidet?“ Danach erklärt er: „Aua, schon gut! Ole und
Finn brauchen niemanden, der den Stein verteilt oder wegnimmt. Eine Fachkraft schaut erst zu und
lässt die beiden selbst aushandeln, wie sie ihn nutzen.“ Dann kommt die Frage erneut. Wer eine
Antwort wiederholt, hört etwa „Das hattest du schon. Der Stein wird davon auch nicht blauer.“

**Hinweise im Spiel:** Haustelefon Abschnitt 11, Lösung: „Helen: "Die Kartons aus dem Stauraum
gehören in die Bauecke zu den Stöckchen und Zapfen. Bau die Brücke über den Tücherfluss: Wo es beim
Testen knackt, war der Karton zu schwach, dicke Kartons tragen immer, dünne nur über ein kurzes
Stück. Am Lego-Tisch schlägst du vor, dass Ole und Finn gemeinsam überlegen, wie sie den Stein
nutzen. Dann finden die beiden den Goldschlüssel."“

**Ergebnis:** An den Boxen: „Die Kartons kommen zu den Stöckchen und Tannenzapfen.“ Die Brücke
endet mit „Der Schlitten rollt über die Brücke, und die Kinder jubeln. Bauen, testen, verbessern,
bis es hält: Das ist Konstruktionsspiel.“ Danach folgt eine Reimzeile: „Unter der Brücke steckt ein
Zettel:“ mit „und folge dem, was ihr mir sagt.“ Sind Brücke und Szene geschafft, heißt es: „Die
Kartonbrücke steht, und Ole und Finn bauen wieder gemeinsam. Gebaut, getestet, verbessert: Das ist
Konstruktionsspiel. / In der Kartonburg finden die beiden einen winzigen goldenen Schlüssel und
drücken ihn dir in die Hand.“ Der Goldschlüssel liegt im Inventar, die Questlog-Aufgabe bekommt
einen Karton-Stempel, und „Fridolins Tür öffnen“ erscheint. Wer Ole oder Finn danach anspricht,
hört „"Wir haben den blauen Stein in die Mitte gebaut - als Brücke zwischen unseren Autos!"“

### Schritt 15: Fridolins Reimbuch

**Wo:** Schreibtisch auf der Nordseite der Piazza (Marker 15, Abb. 11).

**Aufgabe:** Fridolin hat eine Seite seines Reimbuchs zerschnippelt. Solange noch keine Zeile
gefunden ist, zeigt das Buch nur seinen Deckel: „Ein Buch mit grünem Einband. Auf dem Deckel in
Krakelschrift: "Fridolins Reime. FINGER WEG!" Die Seite "Wie Große mitspielen" ist zerschnippelt.
/ Auf der Innenseite steht: "Meine Reime über das Spiel klebe ich ins Tagebuch. Die Zeilen für die
Großen hab ich in der Kita verteilt. Wer sie wieder zusammenklebt, darf zu mir aufs Sofa. - F."“

**Lösung:**

1.  Alle acht Reimzeilen sammeln. Fünf liegen offen in der Kita und werden angeklickt, drei gibt es
    als Belohnung für ein Minispiel. Jeder Fund meldet sich mit einem kurzen Text, der Zeile und
    „Du steckst den Zettel ein.“

| Reim | Zeile | Fundort |
| --- | --- | --- |
| 1 | „Erst schau ich zu und hör genau,“ | Gruppenraum I (Schritt 2) |
| 1 | „so werd ich aus dem Spiel erst schlau.“ | unter der letzten Karte des Memorys im Archiv (Schritt 8) |
| 2 | „Ich stell euch Zeit und Dinge hin,“ | Piazza, unter dem Wunschbaum |
| 2 | „und was ihr draus macht, hat den Sinn.“ | Bauecke, zwischen den Bausteinen (Schritt 14) |
| 3 | „Ich spiele mit, wenn ihr mich fragt,“ | Theater (Schritt 7) |
| 3 | „und folge dem, was ihr mir sagt.“ | unter der Kartonbrücke (Schritt 14) |
| 4 | „Steht jemand still am Rand allein,“ | Garten, im Schnee (Schritt 12, Abb. 46) |
| 4 | „dann lad ich ihn zum Mitspiel ein.“ | unter der Murmelbahn (Schritt 11) |

![Garten mit Sandkasten, Schaukel und Schneemann, darüber der Dialog zum Fund des feuchten Zettels](images/46-reimzeile.png)
*Abb. 46: Der Fund der Reimzeile im Garten. Der Dialog beginnt mit „Im Schnee liegt ein feuchter Zettel.“; dahinter die Spielfigur, Sandkasten, Schaukel, Schneemann, Rutsche, Schaukelpferd und Kinder.*

![Debug-Ansicht des Gartens mit Reimzettel, Sandkasten, Baumstumpf und Schneemann](images/47-debug-garten.png)
*Abb. 47: Debug-Ansicht (im normalen Spiel nicht sichtbar): der Garten vor dem Fund. Links liegt der Reimzettel im Schnee, rechts der Sandkasten mit Eimer und Schaufel, oben rechts ein kleiner Baumstumpf, unten links der Schneemann, unten der gepflasterte Weg. Grüne Rahmen zeigen die Bildgrenzen, rote Kästen feste (blockierende) Kollider (Sandkasten und Baumstumpf), cyanfarbene Kreise die Reichweite zum Interagieren (Zettel und Sandkasten). Orange Punkte markieren die Positionen, blaue Punkte abweichende Mittelpunkte; der gelbe Strich mit Querstrich am Ende zeigt die Blickrichtung.*

2.  Am Schreibtisch das Reimbuch öffnen. Es heißt „Fridolins Reimbuch“ und sagt „Leg je zwei
    Zeilen, die sich reimen, auf eine Seite. Zeilen kannst du wieder herausnehmen. Gefunden: 8 von
    8.“ Links liegen vier leere Seiten mit je zwei Plätzen, rechts die gefundenen Zeilen in
    zufälliger Reihenfolge.
3.  Jede Zeile mit der Maus auf eine Seite ziehen: die beiden Zeilen desselben Reims aus der
    Tabelle auf dieselbe Seite. Welche Seite und welche Zeile oben steht, ist egal.
4.  Sind alle vier Seiten voll und richtig, rasten die Zeilen ein, und das Buch meldet „Alle vier
    Reime sind wieder ganz!“. Danach schließt es sich.

![Fridolins Reimbuch mit vier vollen Seiten, bei denen die Zeilen über Kreuz liegen, und der Meldung, dass sich noch nicht jede Seite reimt](images/48-reimbuch.png)
*Abb. 48: Das Reimbuch mit allen acht Zeilen, aber falsch gelegt: Auf den Seiten oben links und oben rechts liegen die Zeilen von Reim 1 und Reim 3 über Kreuz. Die beiden unteren Seiten stimmen. Oben „Gefunden: 8 von 8.“, unten die Meldung „Noch reimt sich nicht jede Seite. Nimm Zeilen heraus und tausche sie.“, oben rechts „Schließen“.*

**Warum:** Die vier Reime beschreiben, was Erwachsene im Spiel der Kinder tun. Das Buch sagt es
am Ende selbst: „Die Seite "Wie Große mitspielen" ist wieder ganz: zuschauen, Zeit und Material
geben, mitspielen, wenn die Kinder einladen, und alle einbeziehen.“ Das sind dieselben Haltungen,
die in den Szenen richtig sind: erst beobachten, dann den Kindern die Lösung überlassen und
Kinder am Rand ins Spiel holen. Das Buch nennt keine falsche Seite. Die Gruppe muss die Zeilen
deshalb lesen und nach Reim und Inhalt ordnen, statt Paare durchzuprobieren.

**Alternativen:** Das Buch lässt sich schon mit wenigen Zeilen öffnen, ein Urteil gibt es aber
erst, wenn alle acht Zeilen auf den Seiten liegen. Am einfachsten ist es daher, erst alle Zeilen
zu sammeln. Beim Schließen gehen gelegte Zeilen wieder an den Rand, und beim nächsten Öffnen sind
sie neu gemischt. Gefundene Zeilen gelten für die ganze Gruppe und bleiben im Spielstand. Ein
offen liegender Zettel verschwindet beim Aufnehmen.

**Fehlversuche:**

-   Eine Zeile auf eine volle Seite: „Diese Seite ist schon voll.“ Die Zeile springt zurück.
-   Alle vier Seiten voll, aber nicht jede reimt sich: „Noch reimt sich nicht jede Seite. Nimm
    Zeilen heraus und tausche sie.“ (Abb. 48). Eine Zeile lässt sich von ihrer Seite wieder
    wegziehen.
-   Nach jeder abgelegten Zeile, solange auf der Seite noch Platz ist: „Welche Zeile reimt sich
    darauf?“ Das ist kein Urteil über die Zeile.

**Hinweise im Spiel:** Haustelefon Abschnitt 12, Lösung: „Helen: "Die offenen Zettel liegen in
Gruppenraum I, auf der Piazza, im Garten, im Theater und in der Bauecke, die anderen gibt es für
das Memory im Archiv, die Kartonbrücke und die Murmelbahn. Kleb die Zeilen paarweise nach dem Reim
ein, zum Beispiel ‚Ich spiele mit, wenn ihr mich fragt,‘ und ‚und folge dem, was ihr mir
sagt.‘"“ Die Wichteltür antwortet vorher mit „Nix da. Mein Reimbuch ist noch kaputt.“

**Ergebnis:** „Die Seite "Wie Große mitspielen" ist wieder ganz: zuschauen, Zeit und Material
geben, mitspielen, wenn die Kinder einladen, und alle einbeziehen. / Unten auf der Seite steht:
"Abgemacht ist abgemacht. Wenn auch sonst alles fertig ist, schließ meine Tür auf. - F."“ Im
Questlog ist „Fridolins Reimbuch zusammenkleben“ abgehakt, und es gibt das Achievement
„Buchbinderei“. Wer das Buch danach öffnet, sieht vier Seiten mit Stern und „Alle vier Reime sind
wieder ganz.“

### Schritt 16: Die Wichteltür

**Wo:** Die kleine Holztür an der Nordwand der Piazza neben der Digitaluhr (Marker 16, Abb. 11).

**Aufgabe:** Vor der Tür liegt Fridolins Brief, der schon ab Spielbeginn zu lesen ist: „Eine
winzige Holztür in der Wand, kaum größer als deine Hand. Davor liegen Glitzer, Kekskrümel und ein
Brief in winziger, krakeliger Schrift: / "Liebe Große! Dreißig Jahre wohne ich in dieser Kita.
Jetzt zählen nur noch Geld und Förderungen, und gespielt wird nicht mehr. Darum hab ich eure Räume
abgeschlossen. / Meine Regel: Einen Raum bekommt zurück, wer zeigt, wozu er da ist. Jeder Raum, in
dem wieder gespielt wird, bringt den nächsten Schlüssel. Der letzte passt hier. - F." / Unter dem
Türknauf ist ein winziges Schlüsselloch.“ Der letzte Schlüssel ist der Goldschlüssel aus
Schritt 14.

**Lösung:**

1.  Vorher erledigen: Garten offen (Schritt 9), Baum leuchtet (Schritt 13), Reimbuch heil
    (Schritt 15).
2.  Die Wichteltür anklicken. Nach dem Brief öffnet sich das „Schlüsselloch der Wichteltür“ mit
    einem Platz über dem Inventar (Abb. 49). Den Goldschlüssel dort ablegen.
3.  Ein Glöckchen klingelt, und die Tür geht auf: „Die Wichteltür steht offen. Dahinter: ein
    winziges Bett, eine Dose Kekse und ein gemaltes Bild von Kindern, die spielen.“

![Ablage Schlüsselloch der Wichteltür mit leerem Platz über dem Inventar, in dem der Goldschlüssel liegt](images/49-wichteltuer.png)
*Abb. 49: Das Schlüsselloch der Wichteltür. Oben der leere Platz, darunter „Mein Inventar“ mit dem goldenen Schlüssel und zwei Bildern, rechts „Schließen“; dahinter Piazza und Garten.*

![Fridolin vor dem Sofa auf der Piazza mit Porträt und Namen im Dialog](images/50-wichteltuer-fridolin.png)
*Abb. 50: Nach dem Öffnen der Wichteltür steht Fridolin vor dem Sofa. Der Dialog mit seinem Porträt beginnt mit „Na schön. Komm her.“*

**Warum:** Die Tür verlangt drei Ergebnisse des Raums. Fridolin hat die Räume abgeschlossen, weil
„gespielt wird nicht mehr“. Er gibt sie erst zurück, wenn in jedem Raum wieder gespielt wird und
die Erwachsenen wissen, wie sie mitspielen. Jede Bedingung steht für einen Teil davon: der Garten
für das Spiel draußen, der Baum für die Lichterkette, die erst nach dem Spiel draußen möglich ist,
das Reimbuch für die Rolle der Erwachsenen.

**Alternativen:** Die Bedingungen lassen sich in beliebiger Reihenfolge erfüllen. Die Tür prüft
erst beim Ablegen des Goldschlüssels.

**Fehlversuche:** Fehlt noch etwas, gibt Fridolin den Goldschlüssel durch die Tür zurück und nennt
die erste fehlende Bedingung:

| Was fehlt | Antwort durch die Tür |
| --- | --- |
| Garten noch zu | „Nix da. Im Garten ist es noch still.“ |
| Baum dunkel | „Nix da. Der Baum ist dunkel.“ |
| Reimbuch nicht fertig | „Nix da. Mein Reimbuch ist noch kaputt.“ |

Jeder andere Gegenstand kommt sofort zurück ins Inventar.

**Hinweise im Spiel:** Haustelefon Abschnitt 13, Lösung: „Helen: "Der Garten muss offen sein, der
Baum leuchten und das Reimbuch fertig sein. Dann steckst du den Goldschlüssel ins Schlüsselloch der
Wichteltür."“

**Ergebnis:** Im Questlog ist „Fridolins Tür öffnen“ abgehakt. Weil zu diesem Zeitpunkt alle Räume
offen sind, beginnt sofort das Finale. Alle Spielenden sehen: „Auf der Piazza klingelt ein
Glöckchen, und Fridolins kleine Tür springt auf. Vor dem Sofa, neben dem Geschenkpapier, steht
plötzlich jemand und kichert.“ Dann spricht Fridolin (Abb. 50). Im Questlog erscheint „Fridolin
antworten“. Im Adventskalender klemmt Türchen 24 nicht mehr. Wer es jetzt öffnet, findet „Ein
winziger Zettel: "Na gut. Du hast es bis hierher geschafft. Mein Thron wartet. - F."“ und bekommt
das Achievement „Alle Türchen auf“. Nach dem letzten Reim in Schritt 17 geht das nicht mehr.

### Schritt 17: Fridolins Reime am Sofa

**Wo:** Vor dem Sofa auf der Piazza (Marker 17).

**Aufgabe:** Vor dem Finale ist das Sofa gesperrt: „Das Sofa ist unter Bergen von Geschenkpapier
begraben. Obendrauf steckt ein Schild aus Pappe: "Thron des Wichtelkönigs. Betreten verboten, bis
die Kita wieder spielt."“ Nach Schritt 16 steht Fridolin davor. Ein Klick auf ihn oder das Sofa
startet die Begegnung: „Vor dem Sofa steht Fridolin mit seiner roten Zipfelmütze, den
Schlüsselbund am Gürtel. Er verschränkt die Arme. / In jedem Raum wird wieder gespielt. Das hab
ich gesehen. Aber verstehst du auch, was Spiel IST? Jetzt meine Frage vom Anfang. Vier Reime,
meine eigenen. Sag mir, wovon sie erzählen, und ihr bekommt eure Feier zurück.“

**Lösung:** Die vier Reime kommen nacheinander als „Fridolins Reim 1 von 4“ bis „Fridolins Reim 4
von 4“. Die Antwort wird in das Feld „Deine Antwort“ getippt und mit „Antworten“ abgeschickt:

```
Freude
Freiwilligkeit
Fantasie
Prozess
```

| Reim | Text | Antwort | auch richtig |
| --- | --- | --- | --- |
| 1 | „Ich bring ein Lachen, ein Kribbeln im Bauch, / bin niemals Pflicht, nur Freude im Brauch. / Was fühlst du, wenn du ganz in mir steckst?“ | Freude | positive Emotionen, Emotion, Spaß, Glück, glücklich |
| 2 | „Kein Muss, kein Zwang, kein fremder Befehl, / ich komm nur, wenn du selber willst. / Wie nennt man's, wenn niemand dich treibt?“ | Freiwilligkeit | freiwillig, kein Zwang |
| 3 | „Ein Stock wird zum Schwert, ein Tuch zum Kleid, / ich tu nur so - und schaff eine neue Zeit. / Wie heißt es, wenn Dinge zu anderem werden?“ | Fantasie | Symbolhaftigkeit, Phantasie, Als-ob, So-tun-als-ob, Symbolspiel |
| 4 | „Ich frag nicht: Wann bist du fertig, sag an? / Der Weg selbst ist's, der mich tragen kann. / Wie nennt man's, wenn nicht das Ziel, sondern das Tun zählt?“ | Prozess | Prozesscharakter, Weg statt Ziel |

Gewertet wird großzügig: Groß- und Kleinschreibung, Umlaute, „ß“, Leer- und Satzzeichen spielen
keine Rolle, und es reicht, wenn die Antwort einen der Begriffe enthält. Auch die Begriffe der
englischen Fassung zählen. Nach jeder richtigen Antwort erklärt Fridolin den Begriff:

| Reim | Erklärung |
| --- | --- |
| 1 | „Freude! Spielen geht mit positiven Gefühlen einher - Kinder spielen, weil es Spaß macht.“ |
| 2 | „Freiwilligkeit! Echtes Spiel lässt sich nicht verordnen.“ |
| 3 | „Fantasie! Im Als-ob-Spiel werden Dinge zu Symbolen für etwas anderes.“ |
| 4 | „Prozess! Beim Spielen zählt das Tun, nicht das fertige Ergebnis.“ |

![Reimrätsel Fridolins Reim 1 von 4 mit Hinweis unter dem Reim, Antwortfeld und den Knöpfen Antworten und Später](images/51-finale-hinweis.png)
*Abb. 51: „Fridolins Reim 1 von 4“ nach einer falschen Antwort. Unter dem Reim steht der Hinweis, darunter das Feld „Deine Antwort“ und die Knöpfe „Antworten“ und „Später“.*

![Fridolin vor dem Sofa neben der Spielfigur, der Weihnachtsbaum leuchtet, darüber Fridolins Erklärung zur Freude](images/52-finale-reim.png)
*Abb. 52: Die richtige Antwort auf Reim 1. Fridolin steht vor dem Sofa neben der Spielfigur, der Baum leuchtet; der Dialog beginnt mit „Freude!“.*

**Warum:** Die Reime fragen nach vier Merkmalen des Spiels: Freude, Freiwilligkeit, Symbolhaftigkeit
(Fantasie) und Prozesscharakter. Helen fasst sie am Schluss zusammen: „Spiel ist freiwillig, voller
Fantasie und Freude, und es geht ums Tun, nicht ums Ergebnis. Gerade deshalb ist es das wichtigste
Lernfeld unserer Kinder.“ Den ersten Reim hören die Spielenden schon in Schritt 1. Alle vier
stehen außerdem auf Fridolins Tagebuchseiten in Gruppenraum I, im Archiv, in der Bauecke und im
Garten, je ein Reim pro Seite ([Anhang B](#b-reimzeilen-tagebücher-und-reime)). Wer aufmerksam
gelesen hat, kennt die Reime also vor dem Finale.

**Alternativen:** „Später“ schließt das Rätsel. Ein neuer Klick auf Fridolin oder das Sofa macht
beim ersten ungelösten Reim weiter; die Begegnung kommt nur einmal.

**Fehlversuche:** Es gibt keinen Streich. Falsche Antworten führen in drei Stufen zur Lösung:

1.  Erste falsche Antwort: „Das ist es nicht. Hier ein Hinweis: …“ mit dem Hinweis des Reims.
    Danach steht der Hinweis unter dem Reim (Abb. 51).
2.  Zweite falsche Antwort: „Hm, noch nicht. Ich mach's dir leichter - such dir eins aus!“ Danach
    gibt es statt des Felds zwei Begriffe in zufälliger Reihenfolge.
3.  Falsche Auswahl: „Nein, das Gegenteil! Lies den Reim noch einmal.“ Dann kommt die Auswahl
    erneut.

| Reim | Hinweis | Auswahl |
| --- | --- | --- |
| 1 | „Denk an das Gefühl, das ein Kind hat, wenn es beim Spielen lacht und strahlt.“ | Freude oder Langeweile |
| 2 | „Denk an den Unterschied zwischen 'ich will' und 'ich muss'.“ | Freiwilligkeit oder Verpflichtung |
| 3 | „Denk an das Kind, das aus einem Stock ein Schwert macht oder aus einem Tuch einen Umhang.“ | Fantasie oder Nachahmung |
| 4 | „Denk daran, dass es beim Bauen eines Turms nicht nur um den fertigen Turm geht, sondern ums Bauen selbst.“ | Prozess oder Ergebnis |

Hinweis und Auswahl richten sich nach den Fehlern der jeweiligen Person. Schon eine falsche
Antwort, gleich von wem, kostet das Achievement „Reim dich“.

**Hinweise im Spiel:** Haustelefon Abschnitt 14, Lösung: „Helen: "Seine Reime erzählen von vier
Merkmalen des Spiels: Freude, Freiwilligkeit, Fantasie und dem Prozess. Die Tagebuchseiten liegen
in Gruppenraum I, im Archiv, in der Bauecke und im Garten."“

**Ergebnis:** Nach dem vierten Reim stoppt der Countdown, und Helens Nachrichten bleiben aus. Im
Questlog ist „Fridolin antworten“ abgehakt. Je nach Restzeit und Spielweise gibt es weitere
Achievements ([Abschnitt 9](#9-optionales-und-geheimnisse)). Dann folgen die Schlussseiten und der
Abspann ([Abschnitt 10](#10-ende-des-spiels)). Das Sofa sagt danach nur noch „Ein gemütliches
Sofa. Frohe Weihnachten!“

## 8. Mehrspieler

Die Kita lässt sich allein oder zu zweit spielen. Zu zweit braucht es zwei Rechner im selben Netz,
etwa im selben WLAN; über das Internet oder zu zweit an einem Bildschirm geht es nicht. Eine Person
startet das Spiel als Host, die andere tritt bei. Die
[Release-Anleitung](../../../release/ChristmasKita.md) beschreibt das zusätzlich mit Bildern.

**Verbinden:**

1.  Der Host wählt „Spiel hosten“, gibt einen Spielernamen ein (Abb. 53) und startet wie beim
    Alleinspielen. Fragt das Betriebssystem nach dem Netzwerkzugriff, ist unter Windows „Zugriff
    zulassen“ zu wählen, auf dem Mac „Erlauben“.
2.  Im Spiel öffnet der Host mit Esc das Pausemenü und wählt „Client Infos“. Dort steht die
    Adresse des Rechners mit Port 7777. Bei mehreren Adressen ist es meist die, die mit `192.168.`,
    `10.` oder `172.16.` bis `172.31.` beginnt. Diese Adresse bekommt die zweite Person.
3.  Die zweite Person wählt „Spiel beitreten“ und gibt einen eigenen Spielernamen ein. Unter
    „Serveradresse“ ersetzt sie die vorgegebene `127.0.0.1` durch die Adresse des Hosts; bei
    „Port“ bleibt `7777` stehen.
4.  Nach „Bestätigen“ wählt sie ihre Figur. Jede der beiden Figuren gibt es nur einmal.

![Dialog Spiel hosten mit dem Spielernamen Mia vor dem Hauptmenü](images/53-spiel-hosten.png)
*Abb. 53: Der Dialog „Spiel hosten“ mit dem Feld „Spielername“, hier „Mia“, und den Schaltflächen „Zurück“ und „Bestätigen“. Dahinter das Hauptmenü mit dem verschneiten Holzhaus, Schneemann, Baum, Geschenken und Schlitten.*

Klappt das Beitreten nicht, nennt das Spiel den Grund:

| Meldung | Bedeutung |
| --- | --- |
| „Verbindung abgelehnt. Prüfe die Serveradresse und versuche es erneut.“ | Unter der Adresse läuft kein Spiel, die Firewall des Hosts blockiert, oder das WLAN verbietet Verbindungen zwischen Geräten. Dann hilft der Hotspot eines Handys. |
| „Ungültige Serveradresse oder ungültiger Port.“ | Tippfehler in Adresse oder Port |
| „Ungültiger Name (darf nicht leer sein oder '_' enthalten).“ | Spielername leer oder mit Unterstrich |
| „Dieser Spielername wird bereits verwendet.“ | Beide haben denselben Namen gewählt. |
| „Alle Charaktere sind bereits belegt.“ | Beide Figuren sind vergeben; mehr als zwei Personen gehen nicht. |
| „Diese Spielversion ist nicht mit dem Server kompatibel.“ | Host und zweite Person spielen verschiedene Versionen. |
| „Port 7777 ist belegt. Läuft noch ein anderes Spiel? Beende es und versuche es erneut.“ | Beim Hosten: Auf dem Rechner läuft noch ein Spiel. |
| „Verbindung verloren“ | Der Host hat das Spiel geschlossen, oder das Netz ist weg. Nach dem Abspann ist die Meldung harmlos. |

**Gemeinsam:** die Uhr, der Fortschritt mit allen Türen, Stationen und Szenen, die gefundenen
Reimzeilen, das Questlog mit den gemeinsamen Notizen und die Achievements, die für beide
freigeschaltet werden. Auch das Haustelefon zählt für beide: Ruft eine Person einen Hinweis ab,
gibt es „Ohne Anruf“ für niemanden mehr, und eine falsche Antwort am Sofa kostet beide „Reim
dich“. Helens Nachrichten, die Ankündigung des Finales, die Meldung um 16:00 Uhr und die
Schlussseiten sehen alle. Alle anderen Dialoge sieht nur die Person, die sie auslöst.

**Getrennt:** Jede Person hat ein eigenes Inventar mit zwölf Plätzen und eigene private Notizen.
Gegenstände aus Türchen, Päckchen, Behältern und Minispielen bekommt die Person, die sie öffnet
oder spielt; ist ihr Inventar voll, fällt der Gegenstand auf den Boden. Weitergeben geht mit Q
„Ablegen“ und Aufheben. Das Bildpuzzle der Gartentür zeigt nur die eigenen Bildstücke, deshalb
sammelt eine Person alle vier ([Schritt 9](#schritt-9-die-gartentür)). „Hau den Fridolin“ spielt
nur, wer falsch geantwortet hat, und die Zahl der nötigen Treffer zählt je Person. Auch Hinweis
und Auswahl am Sofa richten sich nach den Fehlern der jeweiligen Person. Helens Nachricht nach
einem Rekord am Spielautomaten bekommt nur, wer gespielt hat.

**Gesperrt:** Keine Station ist einer Person vorbehalten.

**Speichern und Tracking:** Nur der Rechner des Hosts speichert. Weitergespielt wird mit
„Fortsetzen“ am selben Rechner; die zweite Person tritt danach wieder bei und bekommt mit
demselben Spielernamen ihr Inventar zurück. Über das Tracking entscheidet jede Person an ihrem
eigenen Rechner. Die Fragebögen gibt es nur mit Tracking.

**Aufteilung:** Eine sinnvolle Aufteilung ab Schritt 8: Person A sammelt die vier Bildstücke
(Aktenschrank im Büro, Kostümkiste im Theater, Türchen 17, Papierkorb im Archiv) und übernimmt
danach Gartentür, Fangen und Lichterkette (Schritte 9, 12 und 13). Trägt Person B schon ein
Bildstück, legt sie es für Person A ab. Person B spielt das Memory im Archiv, holt die drei
Holzwörter an der Tafel, im Büro und an der Flurwand und übernimmt Leitsatz, Murmelbahn und Bauecke
(Schritte 10, 11 und 14). Für die Bauecke braucht Person B die Kartons aus Schritt 5; wer sie
ausgepackt hat, legt sie ab. Reimzeilen sammeln beide nebenbei. Die Uhr hält nur an, wenn alle im
Pausemenü sind.

## 9. Optionales und Geheimnisse

Neben dem Lösungsweg gibt es zwei Minispiele, die für das Ende keine Rolle spielen, und zwölf
Achievements.

**Spielautomat „Wichtel-Hüpfer“:** In Helens Büro steht ein Spielautomat (Marker A in Abb. 2).
Sobald das Büro offen ist, startet ein Klick den „Wichtel-Hüpfer“ (Abb. 54): „Leertaste, Pfeil
hoch oder Klick: springen. Gedrückt halten springt höher. Sammle Sterne und weich Schneebällen und
Geschenken aus.“ Jeder Stern bringt 10 Punkte, dazu kommen Punkte für die gelaufene Strecke. Die
Bestenliste zeigt HEL 880, MIA 610, BEN 420 und ELI 260, nach der ersten Runde mit Punkten auch
„DU“ mit dem eigenen besten Ergebnis. Auf dem Schreibtisch daneben steht ein Hinweis: „Auf dem
Schreibtisch klebt ein gelber Zettel: / "Nur noch EINE Runde. – H."“

Schon die erste Runde schaltet das versteckte Achievement „Helens Geheimnis“ frei. Wer mehr als
880 Punkte schafft, liest „… Punkte! Helens Rekord ist geknackt!“ und bekommt „Neuer Rekord“.
Nach dem Schließen kommt einmal Helens Nachricht: „Dein Handy summt. Eine Nachricht von Helen: /
"Ich habe gehört, mein Rekord am Automaten ist gefallen. Das bleibt unter uns, ja? Und jetzt
zurück an die Arbeit!"“ Die Uhr läuft während des Spiels weiter.

![Minispiel Wichtel-Hüpfer mit Punkten, Sternen, Bestenliste und dem laufenden Wichtel](images/54-arcade.png)
*Abb. 54: Der „Wichtel-Hüpfer“ während einer Runde: „Punkte: 17“ und „Sterne: 0“, die Bestenliste mit „DU“, der Wichtel mit roter Mütze, ein Schneeball und die Meldung „Lauf, Wichtel, lauf!“. Rechts oben „Schließen“.*

**Hau den Fridolin:** So heißt Fridolins Streich nach der ersten falschen Antwort einer Szene
(Schritte 6, 7, 12 und 14). Fridolin guckt aus einem von neun nummerierten Schneehügeln (Abb. 55):
„Hau den Fridolin, wenn er aus einem Schneehügel guckt: Klick ihn an oder drück die Zahl seines
Hügels.“ Die Meldungszeile sagt „Triff ihn 3-mal. Mit jedem Treffer wird er schneller!“ Ein
Treffer zeigt „Bong! Treffer 1 von 3.“, ein Fehlklick „Daneben! Da guckt er gerade nicht raus.“
und kostet nichts. Nach dem letzten Treffer folgt „Aua! Fridolin gibt auf.“, danach erklärt
Fridolin den Fehler, und die Szene fragt erneut. Die erste Runde einer Person verlangt drei
Treffer, jede weitere einen mehr, höchstens fünf. Die Runde lässt sich nicht schließen. Die erste
beendete Runde schaltet das Achievement „Hau den Fridolin“ frei; wer es haben will, wählt in einer
Szene einmal eine falsche Antwort.

![Minispiel Hau den Fridolin mit neun nummerierten Schneehügeln, Fridolin guckt aus Hügel 8](images/55-hau-den-fridolin.png)
*Abb. 55: „Hau den Fridolin“. Oben drei graue Sterne für die nötigen Treffer, darunter neun nummerierte Schneehügel; Fridolin guckt aus Hügel 8. Unten „Triff ihn 3-mal. …“.*

**Achievements:** Im Hauptmenü und im Pausemenü zeigt „Achievements“ alle zwölf Achievements
(Abb. 56). Sie werden dauerhaft in `christmas-kita-achievement-unlock.json` gespeichert und gelten
über mehrere Durchgänge. Die beiden versteckten stehen bis zum Freischalten nur als „Verstecktes
Achievement“ mit „Schalte dieses Achievement frei, um es aufzudecken.“ in der Liste.

![Achievements mit vier von zwölf freigeschalteten Einträgen](images/56-achievements.png)
*Abb. 56: Die Übersicht mitten im Spiel: „4 / 12 freigeschaltet“. Zu sehen sind die ersten vier Einträge; „Wieder ein Raum“ und „Alle Türen offen“ sind freigeschaltet und schwarz, „Alle Türchen auf“ und „Reim dich“ noch grau.*

| Name | Bedingung | Hinweis |
| --- | --- | --- |
| Wieder ein Raum | „Gruppenraum I ist wieder offen.“ | Schritt 2 |
| Alle Türchen auf | „Das letzte Türchen des Adventskalenders ist offen.“ | Türchen 24 nach Schritt 16 und vor dem letzten Reim öffnen |
| Alle Türen offen | „Jeder Raum der Kita ist wieder zugänglich.“ | alle acht Räume offen; kommt im Lösungsweg von selbst |
| Reim dich | „Alle Reime am Sofa ohne falsche Antwort gelöst.“ | keine falsche Antwort in Schritt 17, gleich von wem |
| Buchbinderei | „Fridolins Reimbuch ist wieder heil.“ | Schritt 15 |
| Pünktlich um vier | „Die Feier vor 16 Uhr gerettet.“ | letzter Reim vor Ablauf des Countdowns |
| Zeit für Kakao | „Die Feier mit mehr als 20 Minuten Vorsprung gerettet.“ | beim letzten Reim mehr als 20:00 auf der Uhr |
| Ohne Anruf | „Die Feier ohne das Haustelefon gerettet.“ | kein Hinweis abgerufen; „Nein, ich knoble selbst“ zählt nicht |
| Nur ein kleiner Tipp | „Die Feier nur mit ersten Hinweisen vom Haustelefon gerettet.“ | mindestens ein Hinweis, aber nie Stufe 2 oder 3 |
| Hau den Fridolin | „Fridolin im Spiel ‚Hau den Fridolin‘ erwischt.“ | eine Runde des Streichs zu Ende spielen |
| Neuer Rekord | „Den Highscore am Spielautomaten geknackt.“ | Versteckt; mehr als 880 Punkte |
| Helens Geheimnis | „Helens Geheimnis am Spielautomaten entdeckt.“ | Versteckt; eine Runde am Spielautomaten |

„Pünktlich um vier“, „Zeit für Kakao“, „Reim dich“, „Ohne Anruf“ und „Nur ein kleiner Tipp“ gibt
es nur, wenn der letzte Reim vor Ablauf des Countdowns gelöst wird. „Ohne Anruf“ und „Nur ein
kleiner Tipp“ schließen sich aus; alle zwölf brauchen also mindestens zwei Durchgänge.

**Ohne Funktion für den Lösungsweg:**

-   Das Bücherregal in Gruppenraum I: „Klick ein Buch an, um darin zu blättern.“ Sechs Bücher
    lassen sich lesen, in einem steht „Tabellen, Kästchen, Lernziele. Fridolin hat ein trauriges
    Gesicht daneben gemalt.“
-   Die Bühne im Theater: „Die Bühne. Ein Vorhang aus roten Tüchern, ein Stern aus Pappe. Hier
    wird jeden Tag ein anderes Stück gespielt.“
-   Die Küche in Gruppenraum II: „Die kleine Küche. Es riecht nach Zimt. Auf einem Teller liegt
    ein angebissener Lebkuchen - mit winzigen Zahnabdrücken.“
-   Der Lego-Tisch in der Bauecke: „Der Lego-Tisch. Zwei halbfertige Fahrzeuge, eine Kiste mit
    sortierten Steinen.“
-   Der Sandkasten im Garten: „Der Sandkasten, heute unter einer Schneedecke. Jemand hat eine Burg
    aus Schnee gebaut.“
-   Die beiden WCs: „Ein Waschbecken auf Kinderhöhe. Im Becken liegt Glitzer. Viel Glitzer.“ und
    „Neben dem Handtuch hängt ein zweites, winziges Handtuch. Kaum größer als eine Briefmarke. Es
    ist noch feucht.“
-   Die Türchen des Adventskalenders ohne Belohnung (Belohnungen liegen nur hinter 5, 9, 14 und
    17), etwa Türchen 1 „Ein Schokoladentaler. Lecker! Fridolin hat schon reingebissen.“ oder
    Türchen 11 „Wusstest du? Im Rollenspiel üben Kinder, die Welt mit anderen Augen zu sehen.“
-   Fridolins Höhle nach einem falschen Foto
    ([Schritt 2](#schritt-2-gruppenraum-i-und-der-bilderrahmen)).
-   Der Spielautomat „Wichtel-Hüpfer“.

## 10. Ende des Spiels

Nach dem vierten Reim am Sofa stoppt der Countdown. Alle Spielenden sehen fünf Schlussseiten
(Abb. 57). Die Uhrzeit auf der ersten Seite ist 15:00 Uhr plus die verbrauchte Spielzeit:

1.  „15:51 Uhr. Fridolin klatscht in die Hände. Die Türen springen auf, der Baum leuchtet, und aus
    dem Turnraum stürmen die Kinder zu ihren Spielbereichen.“
2.  „Helen legt das Vorführprogramm weg und hängt stattdessen Fridolins Festplan auf: "In jedem
    Raum: spielen". Als der Träger kommt, sieht er überall spielende Kinder. Helen lächelt: "Dann
    zeigen wir eben, wie Kinder im Spiel lernen."“
3.  „Später sagt sie zu dir: "Spiel ist freiwillig, voller Fantasie und Freude, und es geht ums
    Tun, nicht ums Ergebnis. Gerade deshalb ist es das wichtigste Lernfeld unserer Kinder."“
4.  „"Im neuen Jahr schaffen wir mehr Zeit für freies Spiel, mehr Material für Rollen-, Bau- und
    Bewegungsspiele und eigene Bereiche für laute und leise Spiele. Und deine Praxisaufgabe hast du
    mit Bravour bestanden."“
5.  „Hinter der kleinen Tür auf der Piazza kichert es. / Frohe Weihnachten!“

![Erste Schlussseite mit der Uhrzeit 15:51](images/57-abschluss.png)
*Abb. 57: Die erste Schlussseite nach dem letzten Reim. Die Uhrzeit ergibt sich aus der verbrauchten Spielzeit.*

Danach folgen die Credits „Spiel der Spiele: Weihnachten in der Kita“ unter anderem mit den
Abschnitten „Entwicklung“ und „Grafik, Musik und Sound“ und der Schaltfläche „Bestätigen“
(Abb. 58), mit Tracking der „Spiel der Spiele - Nachher-Fragebogen“ mit 16 Seiten und dann das
Hauptmenü. Dort kann der Hinweis „Verbindung verloren“ erscheinen; er ist harmlos.

![Credits von Spiel der Spiele: Weihnachten in der Kita mit der Schaltfläche Bestätigen](images/58-abspann.png)
*Abb. 58: Die Credits nennen Entwicklung sowie Grafik, Musik und Sound. „Bestätigen“ führt weiter.*

**Zeit abgelaufen:** Helen meldet sich viermal, bevor die Uhr abläuft:

| nach | Nachricht |
| --- | --- |
| 15 Minuten | „Dein Handy summt. Eine Nachricht von Helen: / "Die Kinder fragen, warum sie nicht in ihre Gruppenräume dürfen. Ich lese ihnen im Turnraum noch eine Geschichte vor. Wie viele Räume hast du schon zurück?"“ |
| 30 Minuten | „Dein Handy summt. Eine Nachricht von Helen: / "Halbzeit! Die ersten Eltern rufen an. Im Turnraum fließen die ersten Tränen."“ |
| 45 Minuten | „Dein Handy summt. Eine Nachricht von Helen: / "Die ersten Autos parken vor der Tür! Noch 15 Minuten!"“ |
| 55 Minuten | „Dein Handy summt. Eine Nachricht von Helen: / "Fünf Minuten! Ich höre die Kinder im Turnraum schon singen ..."“ |

Erreicht die Uhr 0:00, sehen alle „16:00 Uhr. Draußen hupen die ersten Autos. / Dein Handy summt.
Helen: / "Die Eltern sind da und die Kinder werden unruhig. Wir fangen später an. Bitte beeil
dich!"“ Das Spiel geht weiter, und alle Schritte lassen sich noch lösen. Nach dem letzten Reim
kommen dann fünf andere Schlussseiten:

1.  „Fridolin klatscht in die Hände. Das Geschenkpapier fliegt vom Sofa, die Türen springen auf,
    und der Baum leuchtet.“
2.  „Doch es ist längst nach vier. Im Turnraum sitzen die Kinder seit einer halben Ewigkeit auf
    ihren Jacken. Viele Kinder haben geweint, die Kleinsten sind auf dem Schoß ihrer Eltern
    eingeschlafen.“
3.  „Die Feier beginnt viel zu spät. Die Kinder zeigen ihre Spielbereiche, aber zum Spielen bleibt
    kaum noch Zeit.“
4.  „Als die letzten Eltern gehen, steht Fridolin vor dem Sofa und sieht dich an. Du versprichst
    ihm: Nächstes Jahr machen wir es besser. Mit mehr Zeit zum Spielen. Für alle.“
5.  „Fridolin nickt. "Ich werde euch beobachten." / Frohe Weihnachten.“

Credits, Fragebogen und Hauptmenü folgen wie beim pünktlichen Ende. Die Achievements für das
pünktliche Ende gibt es nicht ([Abschnitt 9](#9-optionales-und-geheimnisse)).

**Neu starten oder fortsetzen:** „Fortsetzen“ im Hauptmenü lädt den letzten Stand mit der
gespeicherten Restzeit. „Spiel hosten“ beginnt von vorn und überschreibt nach Rückfrage den
Spielstand. Mit dem Ende, pünktlich oder zu spät, wird der Spielstand gelöscht; danach gibt es
kein „Fortsetzen“ mehr. Die Achievements bleiben erhalten.

## 11. Hinweise für Lehrende

### Spickzettel

| Schritt | Lösung |
| --- | --- |
| 1 Ankunft | Dialoge von Fridolin und Helen weiterklicken |
| 2 Gruppenraum I | Türchen 9 → „Foto: Naturmaterial“ an den Bilderrahmen → „Foto zurechtrücken“ |
| 3 Büro | Büroschlüssel aus der Kuschelecke in Gruppenraum I → Bürotür, „Ja“ |
| 4 Stauraum | **591417** |
| 5 Wichtelpäckchen | drei Päckchen auspacken: Würfel, Hüte, Kartons |
| 6 Regelspiel | Würfel an den Brettspieltisch, Würfelglück; Szene Antwort 2 „Ich bitte die Gruppe mit dem Regelspiel, an einem anderen Platz weiterzuspielen.“ → Theaterschlüssel |
| 7 Rollenspiel | Theater aufschließen; Hüte an die Kleiderstange: Pia Krone, Noah Zylinder, Elin Zauberhut; Antwort 3 „Ich schlage Elin vor, Mira eine Rolle im Spiel anzubieten.“ → Archivschlüssel |
| 8 Archiv | Archiv aufschließen; Memory → Murmeln und Reimzeile; Papierkorb → Bildstück |
| 9 Gartentür | vier Bildstücke bei einer Person → Puzzle → „Foto: Hüttenbau“ an die Pinnwand |
| 10 Leitsatz | LERNEN (Tafel), MIT (Brief im Büro), FREUDE (Kritzelei im Flur) → **LERNEN MIT FREUDE** |
| 11 Murmelbahn | Murmeln an die Podeste, Murmelbahn zwei Runden (Runde 2 mit 75 s Zündschnur) → Bauecke-Schlüssel |
| 12 Fangen | Antwort 4 „Ich schlage eine Sonderregel vor, die Karla einbezieht.“ → Lichterschrank-Schlüssel |
| 13 Lichterkette | Schlüssel an den Lichterschrank, Stecker in die gleichnamigen Buchsen (Sternenlicht, Kugelkette, Lichterschlauch) |
| 14 Bauecke | Bauecke aufschließen, Kartons an die Boxen; Brücke aus dickem Dreier, dickem Zweier und zwei kurzen; Antwort 1 „Ich schlage vor, dass beide gemeinsam überlegen, wie sie den Stein nutzen.“ → Goldschlüssel |
| 15 Reimbuch | acht Zeilen paarweise nach Reim auf die vier Seiten |
| 16 Wichteltür | Garten offen, Baum leuchtet, Reimbuch heil → Goldschlüssel ins Schlüsselloch der Wichteltür |
| 17 Reime | **Freude**, **Freiwilligkeit**, **Fantasie**, **Prozess** |

### Häufige Hänger

| Woran Studierende hängen | Woran man es erkennt | Was man sagen kann, ohne die Lösung zu verraten |
| --- | --- | --- |
| Falsches Foto am Bilderrahmen | „Das passt nicht in den Rahmen. …“, danach Fridolins Höhle | „Was steht auf dem Messingschild? Welches Foto zeigt ein Spiel ohne Vorlage und ohne Regeln?“ |
| Büroschlüssel nicht gefunden | Gruppe steht vor der Bürotür | „Wo machen es sich Kinder in Gruppenraum I gemütlich?“ |
| Code am Stauraum | „Piep! Das Schloss bleibt zu. Hinter der Tür kichert jemand.“ | „Welche Türchen hatten etwas zum Mitnehmen? Auch das Bildstück zählt.“ |
| Würfel liegen, Theater bleibt zu | Würfelglück gespielt, kein Theaterschlüssel | „Am Brettspieltisch läuft es. Und auf der Piazza bei Ben und Lotta?“ |
| Szene ohne Antworten | Die Szene „Beobachten“ zeigt noch keine Antworten. | „Habt ihr alle drei Karten angesehen?“ |
| Gartentür bleibt zu | Puzzle zeigt weniger als vier Teile | „Wer trägt welche Bildstücke? Im Archiv steht auch ein Papierkorb.“ |
| Fälschung am Leitsatz | Fridolin kichert, die Frage bleibt offen. | „Was haben die Kinder auf dem Bild selbst getan?“ |
| Murmelbahn, Runde 2 | „Steckengeblieben! Fridolin mischt die Kacheln neu, und die Zündschnur brennt wieder.“ | „Erst den Weg vom Stern zurück planen, dann tauschen.“ |
| Lichterschrank geht nicht auf | „Das passt nicht ins Schloss. Der Lichterschrank braucht seinen eigenen kleinen Schlüssel.“ | „Draußen im Garten wird noch nicht gespielt.“ |
| Kartonbrücke | „Knack! Ein Karton knickt unter dem Schlitten ein. Probier etwas anderes.“ | „Welche Kartons sind dick genug?“ |
| Reimbuch voll, aber falsch | „Noch reimt sich nicht jede Seite. Nimm Zeilen heraus und tausche sie.“ | „Lest die Zeilenenden laut vor.“ |
| Reimzeilen fehlen | „Gefunden: 6 von 8.“ oder weniger | „Drei Zeilen gibt es als Belohnung: Memory, Kartonbrücke, Murmelbahn.“ |
| Wichteltür bleibt zu | „Nix da. Im Garten ist es noch still.“, „Nix da. Der Baum ist dunkel.“ oder „Nix da. Mein Reimbuch ist noch kaputt.“ | „Fridolin sagt genau, was noch fehlt.“ |
| Reimantwort | „Das ist es nicht. Hier ein Hinweis: …“ | „Wie heißt das Merkmal des Spiels, um das es auf der Tagebuchseite geht?“ |
| Telefon hilft an der falschen Stelle | Helens Hinweis passt nicht zur Station, an der die Gruppe steht. | Den Spickzettel nutzen (das Telefon erklärt immer den ersten offenen Abschnitt). |

### Zeitbedarf

Die Werte sind eine Schätzung aus dem eigenen Durchspielen, übertragen auf eine Gruppe ohne
Vorkenntnis des Raums. Sie sind nicht gemessen.

| Schritt | Minuten (geschätzt) |
| --- | --- |
| 1 Ankunft | 2 |
| 2 Gruppenraum I | 5 |
| 3 Büro | 2 |
| 4 Stauraum | 3 |
| 5 Wichtelpäckchen | 2 |
| 6 Regelspiel | 4 |
| 7 Rollenspiel | 4 |
| 8 Archiv | 4 |
| 9 Gartentür | 4 |
| 10 Leitsatz | 4 |
| 11 Murmelbahn | 5 |
| 12 Fangen | 3 |
| 13 Lichterkette | 2 |
| 14 Bauecke | 5 |
| 15 Reimbuch | 3 |
| 16 Wichteltür | 1 |
| 17 Reime | 2 |
| **Summe** | **etwa 55** |

Gruppen, die nach 30 Minuten noch vor Schritt 8 stehen, schaffen das Zeitlimit ohne Hilfe kaum.
Dann lohnen gezielte Hinweise aus der Tabelle [„Häufige Hänger“](#häufige-hänger).

### Technische Probleme

-   **Spiel abgestürzt oder versehentlich beendet:** neu starten und „Fortsetzen“ wählen. Zu zweit
    hostet dieselbe Person wieder, die andere tritt mit demselben Spielernamen bei.
-   **Minispiel versehentlich geschlossen:** Bereits Gelöstes bleibt erhalten; ein neuer Klick auf
    die Station öffnet das Minispiel wieder. Im Reimbuch gehen gelegte Zeilen beim Schließen an den
    Rand zurück.
-   **„Hau den Fridolin“ lässt sich nicht schließen:** Das ist gewollt; die Runde endet nach den
    nötigen Treffern.
-   **Eine zweite Person kann nicht beitreten:** Meldungen und Ursachen stehen in
    [Abschnitt 8](#8-mehrspieler).
-   **Kein „Fortsetzen“ nach dem Ende:** Mit dem Abspann wird der Spielstand gelöscht. Ein neuer
    Durchgang beginnt mit „Spiel hosten“.
-   **„Verbindung verloren“ nach dem Abspann:** harmlos, das Spiel ist regulär beendet.
-   **Tracking falsch gewählt:** Hauptmenü > Einstellungen > Datenschutz; dort lassen sich die
    Entscheidung ändern und lokale Tracking-Dateien löschen.
-   **Englische Texte:** Hauptmenü > Einstellungen > Sprache.

### Debug-Ansichten

Die Abbildungen 6, 11, 19, 25, 31, 44 und 47 zeigen das Spiel mit der Debug-Anzeige. Sie erscheint
nur, wenn im Quellcode `DEBUG_MODE` in `ChristmasKita.java` auf `true` steht, und dann mit der
Taste F3; in der veröffentlichten Fassung gibt es sie nicht. Grüne Rahmen markieren darin die
Bildgrenzen der Objekte, rote Kästen feste (blockierende) und weiße Kästen durchlässige Kollider,
cyanfarbene Kreise die Reichweite zum Interagieren. Orange Punkte zeigen die Positionen, blaue
Punkte abweichende Mittelpunkte; der gelbe Strich mit Querstrich am Ende zeigt die Blickrichtung.

## Anhang

### A. Haustelefon

Das Haustelefon im Eingang ([Abschnitt 6](#6-hilfesystem)) fragt zuerst nach „Ja, bitte einen
Hinweis“ oder „Nein, ich knoble selbst“. Danach folgen die Stufen mit „Noch ein Tipp, bitte“, „Die
Lösung, bitte“ und „Danke, das reicht“. Helen hilft immer beim ersten Abschnitt, der noch nicht
erledigt ist:

| Abschnitt | erledigt, sobald | Hinweise zu Schritt |
| --- | --- | --- |
| 1 | Gruppenraum I offen | 2 |
| 2 | Büro offen | 3 |
| 3 | Stauraum offen | 4 |
| 4 | Theater aufgeschlossen | 6 |
| 5 | Archiv aufgeschlossen | 7 |
| 6 | Garten offen | 9 |
| 7 | Gruppenraum II offen | 10 |
| 8 | Bauecke aufgeschlossen | 11 |
| 9 | Spiel draußen läuft | 12 |
| 10 | Baum leuchtet | 13 |
| 11 | Konstruktionsspiel läuft | 14 |
| 12 | Reimbuch heil | 15 |
| 13 | Wichteltür offen | 16 |
| 14 | letzter Reim gelöst | 17 |

Sind alle Abschnitte erledigt, sagt Helen: „Helen: "Du hast alles geschafft! Ich bin so
erleichtert."“ Die drei Stufen je Abschnitt lauten:

**1. Gruppenraum I öffnen** (Schritt 2)

1.  „Helen: "Gruppenraum I geht nicht auf. Hast du dir die Tür schon genau angesehen? Daneben hängt
    ein leerer Bilderrahmen."“
2.  „Helen: "Lies das Messingschild über dem Rahmen. Die Fotos von unserer Fotowand sind
    verschwunden, und die Glitzerspur dort führt zum Adventskalender."“
3.  „Helen: "Hinter den Türchen 5, 9 und 14 stecken Fotos. In den Rahmen gehört das Foto hinter
    Türchen 9: Kinder bauen mit Ästen und Zapfen, ganz ohne Ziel und Vorlage."“

**2. Das Büro aufschließen** (Schritt 3)

1.  „Helen: "Mein Büro ist abgeschlossen, und mein Schlüssel ist weg. Fridolin war bestimmt in
    Gruppenraum I."“
2.  „Helen: "Such in Gruppenraum I dort, wo die Kinder es sich gemütlich machen."“
3.  „Helen: "Der Büroschlüssel liegt in der Kuschelecke von Gruppenraum I, zwischen den Kissen.
    Damit schließt du die Bürotür auf."“

**3. Den Stauraum öffnen** (Schritt 4)

1.  „Helen: "Der Stauraum neben der Piazza hat plötzlich ein Zahlenschloss. Lies mal den Zettel
    daneben."“
2.  „Helen: "Fridolin meint die Türchen des Adventskalenders, aus denen du etwas mitgenommen hast.
    Die Reihenfolge ergibt sich aus den Zahlen."“
3.  „Helen: "Etwas zum Mitnehmen lag hinter den Türchen 5, 9, 14 und 17. Der Code ist 591417."“

**4. Das Theater aufschließen** (Schritt 6)

1.  „Helen: "Das Theater ist zu. Den Schlüssel gibt es, sobald auf der Piazza wieder richtig
    gespielt wird. Lies die Wunschzettel der Kinder."“
2.  „Helen: "Ben und Lotta fehlt etwas für ihr Brettspiel. Fridolin hat die Spielsachen als Päckchen
    im Stauraum versteckt, die Anhänger verraten, was drin ist. Und schau, warum es auf der Piazza
    Streit gibt."“
3.  „Helen: "Leg die Würfel auf den Brettspieltisch in Gruppenraum I. Auf der Piazza bittest du Ben
    und Lotta, an einem anderen Platz weiterzuspielen, damit Theos Turm stehen bleibt. Dann liegt
    der Theaterschlüssel unter dem Spielbrett."“

**5. Das Archiv aufschließen** (Schritt 7)

1.  „Helen: "Das Archiv ist zu. Im Theater spielen die Kinder Zauberschule. Schau mal, was dort
    fehlt."“
2.  „Helen: "Auf der Hutkiste im Theater liegt ein Wunschzettel, das passende Päckchen steht im
    Stauraum. Und achte auf das Kind am Rand."“
3.  „Helen: "Häng die Hüte an die Kleiderstange im Theater. Mira steht am Rand: Schlag Elin vor, ihr
    eine Rolle im Spiel anzubieten. Dann steckt der Archivschlüssel im Zauberhut."“

**6. Die Gartentür öffnen** (Schritt 9)

1.  „Helen: "An der Gartentür fehlt das Foto von unserem Hüttenbau. Auf meinem Schreibtisch liegt
    die Liste dazu."“
2.  „Helen: "Das Foto ist in vier Stücke gerissen. Eins liegt dort, wo ich es aufbewahrt habe, eins
    im Adventskalender und zwei in Räumen, die du gerade erst aufgeschlossen hast."“
3.  „Helen: "Die Stücke liegen in meinem Büroschrank, in der Kostümkiste im Theater, hinter Türchen
    17 und im Papierkorb im Archiv. Benutz ein Stück an der Pinnwand an der Gartentür und setz das
    Bild zusammen."“

**7. Gruppenraum II öffnen** (Schritt 10)

1.  „Helen: "Neben der Tür zu Gruppenraum II hing unser Leitsatz aus drei Holzwörtern. Lies den
    Zettel am Schild."“
2.  „Helen: "Neben jedes Holzwort hat Fridolin eine Fälschung gelegt. Das echte erkennst du an den
    Bildern der Kinder: auf der Tafel auf der Piazza, am Brief in meinem Büro und an der Kritzelei
    im Flur. Die Reihenfolge steht in unserer Konzeption im Archiv."“
3.  „Helen: "Nimm LERNEN von der Tafel, MIT vom Brief und FREUDE von der Kritzelei und häng die
    Wörter der Reihe nach an die Haken: Lernen mit Freude."“

**8. Die Bauecke aufschließen** (Schritt 11)

1.  „Helen: "Die Bauecke ist zu. In Gruppenraum II wünschen sich die Kinder etwas, das richtig schön
    klackert."“
2.  „Helen: "Fridolin hat die Murmeln in einem Spiel versteckt. Wer es löst, bekommt sie. Er mag
    Spiele, bei denen man sich etwas merken muss."“
3.  „Helen: "Lös das Memory im Archiv, darunter liegen die Murmeln. Leg sie auf die Podeste in
    Gruppenraum II und tausch und dreh an der Murmelbahn die Kacheln, bis ein durchgehender Weg zum
    Stern führt. Wo die Murmel stecken bleibt, liegt die falsche Kachel. Unter der Bahn liegt dann
    der Schlüssel zur Bauecke."“

**9. Das Spiel draußen im Garten in Gang bringen** (Schritt 12)

1.  „Helen: "Im Garten spielen die Kinder Fangen. Schau mal, ob wirklich alle mitspielen dürfen."“
2.  „Helen: "Karla steht am Rand, die anderen finden sie zu langsam. Überleg, wie alle zusammen
    spielen können."“
3.  „Helen: "Schlag eine Sonderregel vor, die Karla einbezieht. Dann tritt Karla beim Rennen den
    Schlüssel für den Lichterschrank aus dem Schnee."“

**10. Den Weihnachtsbaum zum Leuchten bringen** (Schritt 13)

1.  „Helen: "Der Weihnachtsbaum auf der Piazza ist noch dunkel. Die Lichterkette liegt im
    Lichterschrank."“
2.  „Helen: "Der Lichterschrank steht im Stauraum. Den Schlüssel dafür bekommst du, wenn draußen
    wieder gespielt wird."“
3.  „Helen: "Karla hat beim Fangen im Garten den Schlüssel gefunden. Schließ damit den
    Lichterschrank im Stauraum auf und steck jeden Stecker in die Buchse mit demselben Namen."“

**11. Das Konstruktionsspiel in der Bauecke in Gang bringen** (Schritt 14)

1.  „Helen: "Fridolins Tür auf der Piazza hat ein winziges Schlüsselloch. Der Schlüssel dafür steckt
    irgendwo in der Bauecke."“
2.  „Helen: "Die Bauecke wünscht sich etwas Großes und Leeres zum Bauen. Und am Lego-Tisch streiten
    sich Ole und Finn."“
3.  „Helen: "Die Kartons aus dem Stauraum gehören in die Bauecke zu den Stöckchen und Zapfen. Bau
    die Brücke über den Tücherfluss: Wo es beim Testen knackt, war der Karton zu schwach, dicke
    Kartons tragen immer, dünne nur über ein kurzes Stück. Am Lego-Tisch schlägst du vor, dass Ole
    und Finn gemeinsam überlegen, wie sie den Stein nutzen. Dann finden die beiden den
    Goldschlüssel."“

**12. Fridolins Reimbuch zusammenkleben** (Schritt 15)

1.  „Helen: "Fridolin hat eine Seite aus seinem Reimbuch zerschnippelt. Das Buch liegt auf dem
    Schreibtisch auf der Piazza."“
2.  „Helen: "Es sind acht Zettel. Fünf liegen offen in der Kita herum, drei bekommst du, wenn du ein
    Spiel geschafft hast. Zwei Zeilen, die sich reimen, gehören auf dieselbe Seite."“
3.  „Helen: "Die offenen Zettel liegen in Gruppenraum I, auf der Piazza, im Garten, im Theater und
    in der Bauecke, die anderen gibt es für das Memory im Archiv, die Kartonbrücke und die
    Murmelbahn. Kleb die Zeilen paarweise nach dem Reim ein, zum Beispiel ‚Ich spiele mit, wenn ihr
    mich fragt,‘ und ‚und folge dem, was ihr mir sagt.‘"“

**13. Fridolins Tür öffnen** (Schritt 16)

1.  „Helen: "Fridolin wartet hinter seiner Tür auf der Piazza. Hast du seinen Brief davor gelesen?"“
2.  „Helen: "Fridolin nimmt den Goldschlüssel erst, wenn wirklich überall wieder gespielt wird. Gibt
    er ihn zurück, sagt er dir, was noch fehlt."“
3.  „Helen: "Der Garten muss offen sein, der Baum leuchten und das Reimbuch fertig sein. Dann
    steckst du den Goldschlüssel ins Schlüsselloch der Wichteltür."“

**14. Fridolin antworten** (Schritt 17)

1.  „Helen: "Fridolin wartet am Sofa. Hör genau hin, was seine Reime beschreiben."“
2.  „Helen: "Fridolin hat seine Reime auch in sein Tagebuch geschrieben. Die vier Seiten sind gut
    versteckt, aber alle hier in der Kita."“
3.  „Helen: "Seine Reime erzählen von vier Merkmalen des Spiels: Freude, Freiwilligkeit, Fantasie
    und dem Prozess. Die Tagebuchseiten liegen in Gruppenraum I, im Archiv, in der Bauecke und im
    Garten."“

### B. Reimzeilen, Tagebücher und Reime

Jeder Fund einer Reimzeile zeigt zuerst einen Fundtext, dann die Zeile in Anführungszeichen und
„Du steckst den Zettel ein.“ Ist die Zeile schon eingesteckt, erscheint stattdessen „Diesen Zettel
hast du schon eingesteckt: / "…"“. Die Fundorte stehen in
[Schritt 15](#schritt-15-fridolins-reimbuch).

| Reim | Zeile | Fundtext |
| --- | --- | --- |
| 1 | „Erst schau ich zu und hör genau,“ | „Ein Zettel in Fridolins Krakelschrift, ausgeschnitten wie ein Schneestern:“ |
| 1 | „so werd ich aus dem Spiel erst schlau.“ | „Unter der letzten Karte klebt ein Zettel:“ |
| 2 | „Ich stell euch Zeit und Dinge hin,“ | „Unter dem Wunschbaum liegt ein Zettel in Fridolins Krakelschrift:“ |
| 2 | „und was ihr draus macht, hat den Sinn.“ | „Zwischen den Bausteinen liegt ein Zettel in Fridolins Krakelschrift:“ |
| 3 | „Ich spiele mit, wenn ihr mich fragt,“ | „Im Theater liegt ein Zettel, über und über mit Glitzer beklebt:“ |
| 3 | „und folge dem, was ihr mir sagt.“ | „Unter der Brücke steckt ein Zettel:“ |
| 4 | „Steht jemand still am Rand allein,“ | „Im Schnee liegt ein feuchter Zettel. Die Schrift ist noch zu lesen:“ |
| 4 | „dann lad ich ihn zum Mitspiel ein.“ | „Die Murmel hat einen Zettel unter der letzten Kachel hervorgeschubst:“ |

Die vier Seiten aus Fridolins Wichteltagebuch liegen offen in der Kita. Jede endet mit einem der
Reime, nach denen Fridolin am Sofa fragt ([Schritt 17](#schritt-17-fridolins-reime-am-sofa)):

1.  Bastelwagen in Gruppenraum I, Reim 1 (Freude): „Oben auf dem Bastelwagen liegt ein winziges,
    eng beschriebenes Blatt: / "Wichteltagebuch, 1. Dezember. Dreißig Jahre wohne ich jetzt hinter
    der kleinen Tür. Ich habe Ritter gesehen und Prinzessinnen, Raketen aus Kartons und Burgen aus
    Sand. Ich liebe diese Kita." / Darunter, in Schönschrift: "Ein Reim für mein Buch: Ich bring
    ein Lachen, ein Kribbeln im Bauch, bin niemals Pflicht, nur Freude im Brauch."“
2.  Archivtisch, Reim 2 (Freiwilligkeit): „Auf dem Archivtisch liegt ein winziges Blatt, als wäre
    es zwischen zwei Ordnern herausgerutscht: / "Wichteltagebuch, 8. Dezember. Neue Ordner.
    'Förderplan Bauecke'. 'Lernziel Rollenspiel'. Seit wann muss Spielen ein Ziel haben?" /
    Darunter, in Schönschrift: "Ein Reim für mein Buch: Kein Muss, kein Zwang, kein fremder
    Befehl, ich komm nur, wenn du selber willst."“
3.  Bastelwagen der Bauecke, Reim 3 (Fantasie): „Oben auf dem Bastelwagen der Bauecke liegt ein
    winziges Blatt: / "Wichteltagebuch, 15. Dezember. Heute haben sie Ole von der Bauecke
    weggeholt. Er sollte erst sein Arbeitsblatt fertig machen. Sein Turm steht immer noch halb
    da." / Darunter, in Schönschrift: "Ein Reim für mein Buch: Ein Stock wird zum Schwert, ein Tuch
    zum Kleid, ich tu nur so - und schaff eine neue Zeit."“
4.  Garten, Reim 4 (Prozess): „Im Schnee unter dem großen Baum steckt ein nasses, winziges Blatt:
    / "Wichteltagebuch, 22. Dezember. Morgen ist die Feier. Alle reden von Programmpunkten und
    Vorführungen. Keiner fragt die Kinder, was sie spielen wollen. / Wenn die Großen vergessen
    haben, warum Kinder spielen, dann erinnere ich sie eben. Auf meine Art." / Darunter, in
    Schönschrift: "Ein Reim für mein Buch: Ich frag nicht: Wann bist du fertig, sag an? Der Weg
    selbst ist's, der mich tragen kann."“

### C. Questlog

Das Questlog (Taste B) hat den Reiter „Die Feier retten“ mit 17 Aufgaben. Sie erscheinen nach und
nach in dieser Reihenfolge. Erledigte Aufgaben werden abgehakt; die fünf Aufgaben zu den
Spielformen bekommen zusätzlich einen Stempel.

| Aufgabe | erscheint, sobald | erledigt, sobald | Stempel | Schritt |
| --- | --- | --- | --- | --- |
| Gruppenraum I öffnen | Helen den Auftrag gegeben hat | Gruppenraum I offen | | 2 |
| Das Büro aufschließen | Gruppenraum I offen | Büro offen | | 3 |
| Den Stauraum öffnen | Gruppenraum I offen | Stauraum offen | | 4 |
| Fridolins Reimbuch zusammenkleben | Gruppenraum I offen | Reimbuch heil | | 15 |
| Die Gartentür öffnen | Büro offen | Garten offen | | 9 |
| Das Regelspiel von Ben und Lotta in Gang bringen | Stauraum offen | Regelspiel läuft | Würfel | 6 |
| Das Theater aufschließen | Regelspiel läuft | Theater offen | | 7 |
| Das Rollenspiel im Theater in Gang bringen | Theater offen | Rollenspiel läuft | Krone | 7 |
| Das Archiv aufschließen | Rollenspiel läuft | Archiv offen | | 8 |
| Gruppenraum II öffnen | Archiv offen | Gruppenraum II offen | | 10 |
| Das Funktionsspiel in Gruppenraum II in Gang bringen | Gruppenraum II offen | Murmelbahn geschafft | Murmel | 11 |
| Die Bauecke aufschließen | Murmelbahn geschafft | Bauecke offen | | 14 |
| Das Spiel draußen im Garten in Gang bringen | Garten offen | Spiel draußen läuft | Schneemann | 12 |
| Den Weihnachtsbaum zum Leuchten bringen | Spiel draußen läuft | Baum leuchtet | | 13 |
| Das Konstruktionsspiel in der Bauecke in Gang bringen | Bauecke offen | Konstruktionsspiel läuft | Karton | 14 |
| Fridolins Tür öffnen | Konstruktionsspiel läuft | Wichteltür offen | | 16 |
| Fridolin antworten | Finale beginnt | letzter Reim gelöst | | 17 |

### D. Weitere Dokumente

-   [KONZEPT](../../../../game/src/rooms/christmaskita/KONZEPT.md): Konzept des Raums mit Story,
    Raumplan, Ablauf, Minispielen und Studie. Es beschreibt den geplanten Stand; wo es in
    einzelnen Texten und Bezeichnungen vom Spiel abweicht, gilt dieses Buch.
-   [Release-Anleitung](../../../release/ChristmasKita.md): Installation, alleine und zu zweit
    spielen, Weiterspielen, Hilfe bei Problemen.
