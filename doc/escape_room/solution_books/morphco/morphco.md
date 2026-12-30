# Lösungsbuch: Morph & Co. KG: Die Wörterfabrik

> Dieses Buch verrät alle Lösungen. Es richtet sich an Lehrende und Betreuende, die den Raum mit
> Studierenden spielen und jede Frage dazu beantworten wollen, ohne ihn selbst durchgespielt zu
> haben. Stand: Dezember 2026.

![Hauptmenü von Morph & Co. KG mit den Einträgen Schicht beginnen, Spiel beitreten, Achievements, Credits, Einstellungen und Beenden](images/01-hauptmenue.png)

*Abb. 1: Das Hauptmenü. „Fortsetzen“ erscheint zusätzlich, sobald ein Spielstand existiert.*

## Inhalt

- [1. Steckbrief](#1-steckbrief)
- [2. Die Geschichte in Kürze](#2-die-geschichte-in-kürze)
- [3. Übersichtskarte](#3-übersichtskarte)
- [4. Ablauf auf einen Blick](#4-ablauf-auf-einen-blick)
- [5. Bedienung](#5-bedienung)
- [6. Hilfesystem](#6-hilfesystem)
- [7. Lösungsweg Schritt für Schritt](#7-lösungsweg-schritt-für-schritt)
  - [Schritt 1: Spind und Lesegerät (Eingang)](#schritt-1-spind-und-lesegerät-eingang)
  - [Schritt 2: Alarm ausschalten (Kontrollraum)](#schritt-2-alarm-ausschalten-kontrollraum)
  - [Schritt 3: Anlagenstatus am Computer (Kontrollraum)](#schritt-3-anlagenstatus-am-computer-kontrollraum)
  - [Schritt 4: Sicherungsbox verkabeln (Kontrollraum)](#schritt-4-sicherungsbox-verkabeln-kontrollraum)
  - [Schritt 5: Handbuch und Morphemtypen Teil 1 (F-04)](#schritt-5-handbuch-und-morphemtypen-teil-1-f-04)
  - [Schritt 6: Wortarten-Kisten (F-04)](#schritt-6-wortarten-kisten-f-04)
  - [Schritt 7: Schloss der Wartungsklappe (A-12)](#schritt-7-schloss-der-wartungsklappe-a-12)
  - [Schritt 8: Affixe zerschneiden und sortieren (A-12)](#schritt-8-affixe-zerschneiden-und-sortieren-a-12)
  - [Schritt 9: Eingabeschächte (A-12)](#schritt-9-eingabeschächte-a-12)
  - [Schritt 10: Zirkumfix-Teile im Haufen (A-12)](#schritt-10-zirkumfix-teile-im-haufen-a-12)
  - [Schritt 11: Zirkumfixmontagestation (A-12)](#schritt-11-zirkumfixmontagestation-a-12)
  - [Schritt 12: Magazin einsetzen und Hebel ziehen (A-12)](#schritt-12-magazin-einsetzen-und-hebel-ziehen-a-12)
  - [Schritt 13: Flexionsmaschine (F-04)](#schritt-13-flexionsmaschine-f-04)
  - [Schritt 14: Neustart und Sicherheitsfrage (Kontrollraum)](#schritt-14-neustart-und-sicherheitsfrage-kontrollraum)
- [8. Mehrspieler](#8-mehrspieler)
- [9. Optionales und Geheimnisse](#9-optionales-und-geheimnisse)
- [10. Ende des Spiels](#10-ende-des-spiels)
- [11. Hinweise für Lehrende](#11-hinweise-für-lehrende)
  - [Spickzettel](#spickzettel)
  - [Häufige Hänger](#häufige-hänger)
  - [Zeitbedarf](#zeitbedarf)
  - [Technische Probleme](#technische-probleme)
- [Anhang](#anhang)

## 1. Steckbrief

| | |
| --- | --- |
| **Fach/Thema** | Germanistische Linguistik, Morphologie |
| **Lernziele** | flektierbare und nicht flektierbare Wortarten unterscheiden; die Typen freier Morpheme kennen und das Portmanteaumorphem abgrenzen; Wörter in Morphe zerlegen, Präfixe, Suffixe und Zirkumfixe bestimmen und Wörter ohne Affix (Simplizia, Komposita) erkennen; Derivationsaffixe von Flexionsaffixen unterscheiden; Zirkumfixe aus ihren Teilen zusammensetzen; Morpheme eines Wortes zählen |
| **Zielgruppe** | Studierende in der Einführung in die germanistische Linguistik |
| **Spielerzahl** | 1 oder 2 Personen, zu zweit über das Netzwerk |
| **Dauer/Zeitlimit** | 60 Minuten aktive Spielzeit. Die Uhr startet nach dem Intro; danach greift der automatische Totalstopp und die Schicht ist gescheitert. Die Restzeit zeigt die Schichtuhr im Flur. |
| **Sprache(n)** | Deutsch (Standard) und Englisch, umstellbar unter „Einstellungen“ → „Sprache“ |
| **Start** | Noch kein Release. Aus dem Repository: `./gradlew :game:runMorphCo`; eigener Server: `./gradlew :game:runMorphCoServer` |
| **Speichern/Fortsetzen** | Automatisch nach jedem Fortschritt. Das Hauptmenü bietet dann „Fortsetzen“; die bis dahin verbrauchte Zeit bleibt verbraucht. Der Spielstand liegt in `morph-co-save.json` im Ordner, aus dem das Spiel gestartet wurde, und wird bei Erfolg oder Zeitablauf gelöscht. |
| **Tracking** | Freiwillig. Beim Start fragt das Hauptmenü im Dialog „Datenschutz und Tracking“ nach der Einwilligung („Tracking erlauben“ oder „Ohne Tracking spielen“). Mit Einwilligung zeichnet der Raum Rätselstarts, Lösungen, Versuche und genutzte Hinweise auf, und es gibt eine Vor- und eine Nachbefragung. Ohne Einwilligung läuft das Spiel genauso, nur ohne Befragungen. Änderbar unter „Einstellungen“ → „Datenschutz“. |

## 2. Die Geschichte in Kürze

Die Wörterfabrik der Morph & Co. KG stellt seit Jahrhunderten alle deutschen Wörter her: Morpheme
werden angeliefert, Wortbildungsaffixe angebaut, Flexive montiert und Komposita zusammengesetzt.
Heute Morgen spielen die Maschinen verrückt: Präfixe landen an den falschen Wörtern, Flexive werden
vertauscht, und die Qualitätskontrolle hat die Produktion um 13:37 Uhr gestoppt. Eine Stunde danach
greift der automatische Totalstopp, und die Kommunikation bricht zusammen. Die Spielenden kommen
zur Schicht, als die Sirene heult. Sie schalten den Alarm aus, finden am Computer die Ursachen,
bringen die Affix-Sortieranlage A-12 und die Flexionsstraße F-04 wieder in Gang und starten die
Produktion vor Ablauf der Stunde neu.

## 3. Übersichtskarte

![Übersichtskarte der ganzen Fabrik mit Eingang, Kontrollraum, Flur, Küche, Lager, WC und den Hallen F-04 und A-12; nummerierte und mit Buchstaben versehene Marker an den Stationen](images/02-uebersicht.png)

*Abb. 2: Die ganze Fabrik. Die Zahlen sind die Schritte aus Abschnitt 7, die Buchstaben helfende oder optionale Stationen.*

Vom Eingang führt die Tür mit dem Lesegerät in den Kontrollraum. Die Tür gegenüber vom Eingang
führt vom Kontrollraum in den Flur. Vom Flur aus erreicht man F-04 (links), A-12 (rechts) und das
WC. Küche und Lager sind verschlossen; sie gehören zur Nebenquest „Schokoriegel“
([Abschnitt 9](#9-optionales-und-geheimnisse)). Zwischen F-04 und A-12 gibt es zusätzlich eine
Verbindungstür. Im kleinen Vorraum unter dem Eingang liegt die Ausgangstür, die nie aufgeht.

| Nr. | Ort | Station/Rätsel | braucht | ergibt |
| --- | --- | --- | --- | --- |
| 1 | Eingang | Spind und Lesegerät | nichts | Tür zum Kontrollraum offen |
| 2 | Kontrollraum | Konsole | 1 | Alarm aus, Computer bedienbar |
| 3 | Kontrollraum | Computer: Anlagenstatus | 2 | Fehler 133 und 204, Aufgaben im Questlog |
| 4 | Kontrollraum | Sicherungsbox | 1 | Tür zum Flur offen |
| 5 | F-04 | Bücherregal: Handbuch und Morphemtypen Teil 1 | 4 | Kisten und Maschine bedienbar, Wissen für 7 |
| 6 | F-04 | Wortarten-Kisten | 5 | richtige Wortarten für die Flexionsmaschine |
| 7 | A-12 | Schloss der Wartungsklappe | 4, Wissen aus Teil 1 | Wartungsklappe offen |
| 8 | A-12 | Wartungsklappe: Affixe zerschneiden und sortieren | 7 | freigelegte Affixe |
| 9 | A-12 | Eingabeschächte | 8 | Affixe in den Schächten |
| 10 | A-12 | Haufen mit diversem Zeugs | 4 | sechs Zirkumfix-Teile |
| 11 | A-12 | Zirkumfixmontagestation | 10 | volles Zirkumfix-Magazin |
| 12 | A-12 | Magazin einsetzen, Hebel ziehen | 9, 11 | A-12 repariert |
| 13 | F-04 | Flexionsmaschine | 6, 12 | F-04 repariert |
| 14 | Kontrollraum | Computer: Neustart und Sicherheitsfrage | 2, 13 | Ende des Spiels |
| A | Eingang | Schichtleitung | nichts | Hinweise, Nebenquest |
| B | Kontrollraum | Tisch mit Telefon, Schichtplan und Kaffeetasse | 1 | Technik-Hotline (42), Mailbox (99) |
| C | A-12 | Bücherregal: Morphemtypen Teil 2, Hamsterbuch | 4 | Wissen für 9 |
| D | F-04 | Papierkorb am Ende des Förderbands | 4 | Mängelmeldung als Indiz |
| E | Flur | Snackautomat | 4 | Nebenquest „Schokoriegel“ |
| F | F-04 | Werkzeugwagen des Hausmeisters | 4 | Durchwahl 66 |
| G | Lager | Spindschlüssel | Hausmeister schließt auf | Nebenquest |
| H | Küche | Geldschein unter dem Tisch | Schichtleitung schließt auf | Nebenquest |
| I | Flur | Schichtuhr | 4 | verbleibende Zeit |

## 4. Ablauf auf einen Blick

| Schritt | Station | braucht | schaltet frei | parallel möglich zu |
| --- | --- | --- | --- | --- |
| 1 | Spind und Lesegerät | nichts | Kontrollraum | nichts |
| 2 | Konsole | 1 | Computer; Hinweise über den Alarm hinaus | 4 |
| 3 | Computer: Anlagenstatus | 2 | Ursachen im Questlog | 4 |
| 4 | Sicherungsbox | 1 | Tür zum Flur, beide Hallen | 2, 3 |
| 5 | Handbuch, Morphemtypen Teil 1 | 4 | Kisten und Flexionsmaschine | 7 bis 12 |
| 6 | Wortarten-Kisten | 5 | eine der zwei Bedingungen für 13 | 7 bis 12 |
| 7 | Schloss | 4 | Wartungsklappe | 5, 6, 10, 11 |
| 8 | Affixe zerschneiden und sortieren | 7 | Eingabeschächte | 5, 6, 10, 11 |
| 9 | Eingabeschächte | 8 | Hebel (zusammen mit 11) | 5, 6, 10, 11 |
| 10 | Haufen mit diversem Zeugs | 4 | Zirkumfix-Teile | 5 bis 9 |
| 11 | Zirkumfixmontagestation | 10 | Zirkumfix-Magazin | 5 bis 9 |
| 12 | Magazin einsetzen, Hebel ziehen | 9, 11 | A-12 repariert | 5, 6 |
| 13 | Flexionsmaschine | 6, 12 | F-04 repariert | nichts |
| 14 | Neustart und Sicherheitsfrage | 2, 13 | Ende | nichts |

Fest ist nur der Anfang (Schritt 1) und das Ende (Schritte 13 und 14). Die Sicherungsbox braucht
nur die Karte; Alarm und Computer können vorher oder nachher kommen. Die Hallen hängen weder vom
Alarm noch vom Computer ab, aber solange der Alarm heult, beziehen sich alle Hinweise auf den Alarm,
und den Computer für den Neustart gibt es nur ohne Alarm. F-04 (Schritte 5 und 6) und A-12
(Schritte 7 bis 12) lassen sich in beliebiger Reihenfolge oder zu zweit gleichzeitig bearbeiten;
der Haufen und die Station (Schritte 10 und 11) gehen auch vor dem Schloss, und das Magazin lässt
sich jederzeit in A-12 einsetzen. Die Flexionsmaschine läuft erst, wenn ihre Kisten stimmen und
A-12 repariert ist.

## 5. Bedienung

![Steuerungsdialog der Schichtleitung mit Tasten für Bewegen, Interagieren, Inventar, Questlog, Dialog schließen und Einstellungen](images/03-steuerung.png)

*Abb. 3: Der Steuerungsdialog direkt nach dem Intro. Er nennt auch das Questlog und die Technik-Hotline.*

| Aktion | Tastatur und Maus | Controller |
| --- | --- | --- |
| Bewegen | W, A, S, D | linker Stick |
| Interagieren | Linksklick auf das Objekt oder E | A |
| Inventar | Tab oder I | Y |
| Gegenstand im Inventar benutzen (z. B. Buch lesen) | E | X |
| Gegenstand ablegen | Q | LB |
| Questlog | B | BACK |
| Dialog schließen | Esc oder „Schließen“ oben rechts | B |
| Einstellungen | Esc (wenn kein Dialog offen ist) | START |
| Hilfe „?“ in einer Nahansicht | H | Y |
| Steuerung erneut anzeigen | F1 | |
| Vollbild | F11 | |

- **Interagieren:** Fährt man mit der Maus über ein Objekt, mit dem man interagieren kann, bekommt
  es einen Umriss. Steht die Figur nah genug davor, wird der Umriss kräftiger und der Mauszeiger
  wechselt; dann reicht ein Klick.
- **Dialoge:** Texte bestätigt man mit „OK“. In Auswahldialogen (Bücherregale) klickt man die
  gewünschte Option an. An der Konsole klickt man direkt auf einen Knopf.
- **Zuordnen:** In den Kisten, den Affix-Fächern, den Eingabeschächten, an der
  Zirkumfixmontagestation und in der Sicherungsbox zieht man ein Teil mit der Maus an sein Ziel.
  Alternativ klickt man erst das Teil und dann das Ziel an. In den Sortierdialogen legt
  „Zurücksetzen“ alles zurück, „Prüfen“ lässt die Lösung prüfen.
- **Tastaturwege der Minispiele:**
  - Lesegerät: Leertaste oder Pfeil nach rechts gedrückt halten und am Ende loslassen.
  - Hebel von A-12: Leertaste oder Pfeil nach unten gedrückt halten und unten loslassen.
  - Ziffernblöcke (Schloss von A-12, Telefon): Ziffern tippen, Enter bestätigt, die Rücktaste
    löscht die letzte Ziffer.
  - Sicherheitsfrage am Computer: Zahl ins Feld tippen und mit Enter oder „Bestätigen“ absenden.
  - Konsole, Haufen und Papierkorb: Pfeiltasten oder Tab wählen aus, Leertaste (an der Konsole
    auch Enter) löst aus.
  - Controller: Das Steuerkreuz wählt, A drückt, nimmt oder legt ab.
- **Inventar:** Gesammelte Bücher, Zirkumfix-Teile, das Zirkumfix-Magazin und die Gegenstände der
  Nebenquest landen im Inventar. Bücher lassen sich dort jederzeit mit E lesen.

![Geöffnetes Inventar mit Zirkumfix-Teilen und einem Buch](images/04-inventar.png)

*Abb. 4: Das Inventar. Bücher, Zirkumfix-Teile und das Magazin werden hier getragen.*

- **Hilfe in den Rätseln:** Jede Nahansicht außer dem Computer hat oben rechts neben „Schließen“
  einen Knopf „?“ (Taste H, am Controller Y). Er öffnet ein Fenster, das die Bedienung erklärt; an
  der Zirkumfixmontagestation und im Wartungsmodus von A-12 steht dort zuerst auch die Aufgabe.
  Esc, Enter oder „Schließen“ im Fenster schließen es, die Nahansicht bleibt offen.

![Hilfefenster des Lesegeräts mit der Anleitung zum Durchziehen der Karte](images/05-hilfefenster.png)

*Abb. 5: Das Hilfefenster „?“ am Lesegerät. Es erklärt Maus-, Tastatur- und Controllerbedienung.*

Besondere Oberflächen sind der Computer (Abb. 18, 54 bis 56), das Telefon (Abb. 65) und die Bücher
(Abb. 26, 27, 39, 60). Sie werden in den jeweiligen Schritten beschrieben.

## 6. Hilfesystem

Falsche Eingaben kosten nichts außer Zeit: Es gibt keine Zeitstrafe, nichts wird zurückgesetzt, und
jede Hilfe ist kostenlos. Die Sortierdialoge zeigen nach „Prüfen“, wie viele Teile noch falsch
liegen. Dazu kommen drei Hilfen.

### Schichtleitung

![Die Schichtleitung am Eingang mit einem Hinweis zum Neustart der Produktion](images/06-schichtleitung.png)

*Abb. 6: Die Schichtleitung gibt einen Hinweis zum ersten offenen Schritt, hier zum Neustart.*

Die Schichtleitung steht am Eingang (A). Spricht man sie an, gibt sie einen Hinweis zum ersten
offenen Schritt. Solange der Alarm läuft, versteht man sie kaum („KARTE! SPIND!“, „ZU LAUT! ALARM!
KONTROLLRAUM!“), und über ihr stehen Ausrufezeichen. Danach schickt sie die Gruppe zum Computer,
zur Sicherungsbox und in die Hallen. Hat die Gruppe A-12 schon begonnen (Schloss gesehen oder
Klappe geöffnet), beziehen sich die Hinweise zuerst auf A-12; sonst führen sie durch F-04 und dann
zum Schloss. Nach dem Neustart zeigt sie Herzchen.

### Technik-Hotline

![Warnung der Technik-Hotline vor der Lösung mit den Knöpfen Ja und Nein](images/07-hotline-warnung.png)

*Abb. 7: Vor der Lösungsstufe fragt die Hotline nach. „Nein“ kostet nichts.*

Am Telefon im Kontrollraum (B) erreicht man unter der Durchwahl **42** die Technik-Hotline. Sie
hilft bei demselben Schritt wie die Schichtleitung, in drei Stufen:

1. **Hinweis:** wohin man schauen muss.
2. **Tipp:** ein konkreter Ansatz.
3. **Lösung:** Vorher warnt die Hotline: „Ich kann dir die Lösung sagen. Dann ist das Rätsel aber
   gelöst, bevor du es gelöst hast.“ Darauf folgt die Frage „Willst du wirklich die Lösung
   hören?“ Ein „Nein“ kostet nichts. Nach einem „Ja“ wiederholt sie bei jedem weiteren Anruf die
   Lösung ohne Rückfrage.

Was die Hotline sagt, erscheint im Telefon auf dem Bildschirm unter dem Apparat. Bei der Rückfrage
stehen dort die Knöpfe „Ja“ und „Nein“; der grüne Hörer und Enter bedeuten ebenfalls „Ja“.

Jeder Anruf gibt die nächste Stufe. Ist der Schritt gelöst, beginnt der nächste wieder bei Stufe 1.
Die Stufen gelten für den ganzen Raum: Zu zweit macht die zweite Person dort weiter, wo die erste
aufgehört hat. Die Hotline hilft auch schon, solange der Alarm noch läuft. Auf sie weisen der
Steuerungsdialog zu Beginn, der Zettel am Telefon, die Bandansage unter den Fehlercodes 133 und 204
und die Schichtleitung hin. Die Texte aller Stufen stehen in Abschnitt 7 unter „Hinweise im Spiel“.

### Questlog

![Questlog mit dem Tab Hinweise und den Einträgen der Hotline](images/08-questlog-hinweise.png)

*Abb. 8: Der Tab „Hinweise“ sammelt jede gehörte Hotline-Stufe, die neueste oben. Unten die Knöpfe für Notizen.*

Das Questlog (Taste B) hat die Tabs „Auftrag“, „F-04 Flexionsstraße“, „A-12 Affix-Sortieranlage“,
„Indizien“ und „Hinweise“, nach dem ersten Besuch am Snackautomaten zusätzlich „Schokoriegel“. Jede
Aufgabe hat ein Kästchen, das abgehakt wird, sobald sie erledigt ist. In den Tabs von F-04 und A-12
stehen die Schritte der Reparatur eingerückt unter „F-04 reparieren.“ bzw. „A-12 reparieren.“.
Unter „Indizien“ stehen gefundene Hinweise: die Ausschusswörter vom Förderband, die Mängelmeldung,
das Handbuch, Verweise auf die Morphemtypen-Bände, das Display von A-12, die Frage am Schloss und die
Zirkumfix-Teile. Unter „Hinweise“ steht jede gehörte Stufe der Hotline als „Hinweis:“, „Tipp:“ oder
„Lösung:“. Mit „+ Notiz“ und „+ Private Notiz“ lassen sich eigene Notizen anlegen
([Abschnitt 8](#8-mehrspieler)).

**Was Lehrende erwarten können:** Keine Gruppe bleibt endgültig stecken, weil die Hotline zu jedem
Schritt die Lösung liefert. Das Risiko ist allein die Zeit. Ob und wie oft eine Gruppe die Hilfen
genutzt hat, steht im Tab „Hinweise“; mit Tracking-Einwilligung wird es zusätzlich aufgezeichnet.

## 7. Lösungsweg Schritt für Schritt

### Schritt 1: Spind und Lesegerät (Eingang)

**Wo:** Startpunkt am Eingang. Die Spinde stehen rechts neben der Tür mit dem Lesegerät (1), die
Schichtleitung (A) davor.

![Der Eingang mit der Schichtleitung, einem Ausrufezeichen über ihr und den Spinden rechts](images/09-eingang.png)

*Abb. 9: Der Eingang. Die Schichtleitung mit Ausrufezeichen steht vor der Tür mit dem Lesegerät, rechts die Spinde.*

![Debug-Ansicht des Eingangs mit cyanfarbenen Kreisen um die Spinde, das Lesegerät und die Schichtleitung sowie grünen und roten Rahmen um die Objekte](images/10-eingang-debug.png)

*Abb. 10: Debug-Ansicht (im normalen Spiel nicht sichtbar): Die cyanfarbenen Kreise zeigen die Reichweite der Objekte, darunter die der Spinde rechts, des Lesegeräts neben der Tür und der Schichtleitung. Ein Objekt lässt sich benutzen, solange der blaue Punkt der eigenen Figur, also die Mitte ihres roten Rahmens, in seinem Kreis liegt. Grüne Rahmen zeigen die Bildfläche der Objekte, rote Rahmen die festen (blockierenden) Kollider, weiße die durchlässigen. Orange Punkte markieren die Position der Objekte, gelbe Striche mit Querstrich am Ende daran die Blickrichtung, blaue Punkte den abweichenden Mittelpunkt, von dem aus die Reichweite gemessen wird; grüne Namen benennen Punkte aus der Leveldatei.*

**Aufgabe:** Nach dem Intro ruft die Schichtleitung gegen die Sirene an: „‚Endlich bist du da!‘,
brüllt die Schichtleitung gegen die Sirene an. Wuuuuuuh, wuuuuuh! Sie fuchtelt mit beiden Armen und
ruft weiter: ‚chDiKlä...ut!‘“ Danach: „‚ZU LAUT. ALARM!‘ Sie tippt sich ans Ohr und zeigt dann auf
die Tür mit dem Lesegerät.“ Die Sicherheitskarte liegt im Spind. Ein Klick auf die Spinde: „Dein
Spind. Zwischen Ersatzkittel und Pausenbrot liegt deine Sicherheitskarte. Du steckst sie ein.“

![Meldung beim Öffnen des Spinds: Die Sicherheitskarte wird eingesteckt](images/11-spind.png)

*Abb. 11: Im Spind liegt die Sicherheitskarte.*

Mit der Karte öffnet ein Klick auf das Lesegerät die Nahansicht „Lesegerät“ mit der Anzeige „BITTE
KARTE DURCHZIEHEN“. Die Karte wird von links nach rechts durch den Schlitz gezogen.

![Nahansicht des Lesegeräts mit der Karte links vom Schlitz](images/12-lesegeraet.png)

*Abb. 12: Das Lesegerät. Die Karte muss in einem Zug ganz nach rechts.*

**Lösung:** Die Karte in einem Zug ganz durchziehen und dafür **zwischen 0,3 und 1,2 Sekunden**
brauchen. Ohne Maus: Leertaste oder Pfeil nach rechts gedrückt halten und am Ende loslassen;
Controller: A gedrückt halten und am Ende loslassen. Das Gerät meldet „Zugang gewährt. Gute
Schicht!“

**Warum:** Ein Geschicklichkeitseinstieg ohne Fachinhalt. Er führt in die Bedienung ein (ziehen,
Hilfe „?“) und bringt die Gruppe in den Kontrollraum.

**Fehlversuche:** Ohne Karte: „Das Lesegerät blinkt rot: BITTE SICHERHEITSKARTE DURCHZIEHEN.“ Zu
schnell: „Zu schnell. Nochmal. Das Gerät ist älter als du.“ Zu langsam: „Zu langsam. Nochmal. Das
Gerät ist kurz eingenickt.“ Nicht ganz durchgezogen: „Karte nicht erkannt. Bitte ganz
durchziehen.“ Keine Strafe, beliebig viele Versuche. Ein zweiter Klick auf den Spind: „Im Spind
liegen nur noch Ersatzkittel und Pausenbrot. Die Sicherheitskarte hast du schon.“

![Lesegerät mit der Meldung Zu langsam](images/13-lesegeraet-zu-langsam.png)

*Abb. 13: Zu langsam durchgezogen. Das Gerät verlangt einen neuen Versuch.*

**Hinweise im Spiel:** Schichtleitung: „‚KARTE! SPIND!‘ Mehr verstehst du nicht. Sie zeigt auf die
Spinde neben dem Lesegerät.“ Hotline: Hinweis „Ohne Sicherheitskarte lässt dich das Lesegerät
nicht in den Kontrollraum.“, Tipp „Deine Karte liegt da, wo du morgens deine Jacke lässt.“, Lösung
„Hol deine Sicherheitskarte aus dem Spind am Eingang und zieh sie durch das Lesegerät neben der
Tür.“ Die Hotline ist erst nach diesem Schritt erreichbar; die Lösung kommt hier also praktisch
nur von der Schichtleitung oder vom Hilfefenster.

**Ergebnis:** Die Tür zum Kontrollraum öffnet sich und bleibt offen. Es gibt eine Karte für alle;
ein weiteres Durchziehen ergibt nur „Piep. Die Tür ist doch schon offen.“ Im Kontrollraum ist die
Sirene nur noch etwa halb so laut.

### Schritt 2: Alarm ausschalten (Kontrollraum)

**Wo:** Kontrollraum, Konsole (2) oben im Raum links neben dem Computer. Der Tisch mit dem Telefon
(B) steht darunter in der rechten Raumhälfte.

![Der Kontrollraum mit rotem Alarmlicht, Konsole, Computer und Sicherungsbox](images/14-kontrollraum-alarm.png)

*Abb. 14: Der Kontrollraum, solange der Alarm läuft. Das rote Alarmlicht erlischt erst mit dem richtigen Knopf.*

![Debug-Ansicht des Kontrollraums ohne Alarmlicht mit cyanfarbenen Kreisen um Konsole, Computer, Sicherungsbox und Telefon](images/15-kontrollraum-debug.png)

*Abb. 15: Debug-Ansicht (im normalen Spiel nicht sichtbar): Aufgenommen nach Schritt 2 und 4, daher ohne Alarmlicht. Die cyanfarbenen Kreise zeigen, von wo aus sich Konsole und Computer oben an der Wand, die Sicherungsbox ganz rechts und das Telefon auf dem Tisch benutzen lassen. Grüne Rahmen zeigen die Bildfläche der Objekte, rote Rahmen die festen (blockierenden) Kollider, weiße die durchlässigen. Orange Punkte markieren die Position der Objekte, gelbe Striche mit Querstrich am Ende daran die Blickrichtung, blaue Punkte den abweichenden Mittelpunkt, von dem aus die Reichweite gemessen wird; grüne Namen benennen Punkte aus der Leveldatei.*

**Aufgabe:** Ein Klick öffnet die Nahansicht „Konsole“ mit fünf beschrifteten Knöpfen, Anzeigen,
Reglern und der blinkenden Alarmlampe. Der Knopf „Nerviger Alarmton“ ist eingedrückt und zittert.
Von links nach rechts: „Förderband-Turbo“, „Nerviger Alarmton“, „Kaffeemaschine Personalküche“,
„Hintergrundmusik Flur“, „Notbeleuchtung“.

![Nahansicht der Konsole mit den fünf beschrifteten Knöpfen und der Alarmlampe](images/16-konsole.png)

*Abb. 16: Die Konsole. Nur „Nerviger Alarmton“ hat etwas mit dem Lärm zu tun.*

**Lösung:** Knopf **„Nerviger Alarmton“**. Antwort: „Endlich Stille! Oder ... fast. Irgendwo
klappert eine Maschine und aus einem Lüftungsschacht dringt ein Geräusch, das verdächtig nach einem
Drucker klingt, der gerade stirbt. Immerhin kannst du jetzt wieder klar denken.“ Ohne Maus wählen
die Pfeiltasten oder Tab einen Knopf, Leertaste oder Enter drückt ihn; mit dem Controller
Steuerkreuz und A.

![Konsole nach dem richtigen Knopf mit der Achievement-Meldung Wuuuuuuh-o, wuuuuuh-o](images/17-konsole-alarm-aus.png)

*Abb. 17: Die Sirene verstummt, und das Achievement „Wuuuuuuh-o, wuuuuuh-o“ wird freigeschaltet.*

**Warum:** Ein Leseverständnis-Einstieg ohne Morphologie: Die Beschriftungen sind ernst gemeint,
nur ein Knopf passt zum Problem. Der Schritt macht den Raum ruhig und die Schichtleitung
verständlich.

**Fehlversuche:** Die anderen Knöpfe geben nur eine Rückmeldung, die Figur zeigt ein verärgertes
Symbol:

| Knopf | Antwort |
| --- | --- |
| Förderband-Turbo | „Irgendwo ruckelt ein Förderband ein bisschen schneller. Der Alarm heult unbeeindruckt weiter.“ |
| Kaffeemaschine Personalküche | „In der Personalküche gurgelt eine Kaffeemaschine. Leider ist die Küche abgeschlossen. Der Alarm heult weiter.“ |
| Hintergrundmusik Flur | „Im Flur beginnt leise Fahrstuhlmusik zu dudeln. Gegen den Alarm hat sie keine Chance.“ |
| Notbeleuchtung | „Für einen Moment flackert die Notbeleuchtung. Dann ist alles wie vorher - inklusive Alarm.“ Nach Schritt 4: „Die Notbeleuchtung ist an, seit die Sicherungsbox wieder verkabelt ist. Grüner wird es nicht. Der Alarm heult trotzdem weiter.“ |

Keine Strafe. Nach dem Ausschalten ergibt jeder andere Knopf „Klick. Ohne Alarm hört man sogar den
Knopf. Sonst passiert nichts.“, der Alarmknopf „Der Knopf ‚Nerviger Alarmton‘ ist nicht mehr
gedrückt. Und dabei bleibt es.“ Die Antworten erscheinen unten im Display der Konsole, nur bei der
Person, die gedrückt hat; die Konsole bleibt offen, bis man sie schließt.

**Hinweise im Spiel:** Schichtleitung: „‚ZU LAUT! ALARM! KONTROLLRAUM!‘ Mehr verstehst du nicht.
Sie zeigt auf die Tür mit dem Lesegerät.“ Hotline: Hinweis „Den Alarm hör ich bis hierher.
Ausschalten lässt er sich an der Konsole im Kontrollraum.“, Tipp „Auf der Konsole ist jeder Knopf
beschriftet. Nur einer hat wirklich etwas mit dem Lärm zu tun.“, Lösung „Drück an der Konsole den
Knopf ‚Nerviger Alarmton‘. Dann ist Ruhe.“

**Ergebnis:** Die Sirene verstummt für alle, das rote Alarmlicht geht aus, und alle bekommen das
Achievement „Wuuuuuuh-o, wuuuuuh-o“. Der Computer lässt sich bedienen, und die Schichtleitung
spricht wieder in ganzen Sätzen.

### Schritt 3: Anlagenstatus am Computer (Kontrollraum)

**Wo:** Kontrollraum, Computer (3) oben rechts neben der Konsole (Abb. 14).

**Aufgabe:** Solange der Alarm läuft, meldet der Computer nur „Wuuuuuuh, wuuuuuh! Erst muss der
Alarm aus.“ Danach ist ein Bildschirmschoner „MORPH & CO. KG“ aktiv („Bildschirmschoner aktiv.
Klicke, um ihn zu beenden.“); ein Klick beendet ihn. Oben steht „MORPH & CO. KG -
PRODUKTIONSLEITSYSTEM“, „KRITISCHER SYSTEMFEHLER: MEHRFACHSTÖRUNG“ und „Automatischer
Produktionsstopp um 13:37 Uhr - Totalstopp 60 Minuten später“. Es gibt die Tabs
„[ANLAGENSTATUS]“, „[FEHLERPROTOKOLL]“ und „[NEUSTART]“.

**Lösung:** Den Tab „[ANLAGENSTATUS]“ lesen. Er meldet:

- „F-04 FLEXIONSSTRASSE - FEHLER 133: Flexionsparadigma inkonsistent. Manuelle Inspektion
  erforderlich.“
- „A-12 AFFIX-SORTIERANLAGE - FEHLER 204: Unzulässiger Morphemtyp im Materialmagazin. Manuelle
  Inspektion erforderlich.“
- „TÜRSTEUERUNG FLUR - FEHLER: Keine Spannung. Leitsystem auf Notstrom. Sicherungsbox im
  Kontrollraum prüfen.“
- „K-03 KOMPOSITIONSANLAGE - STATUS: O.K.“ und „Z-01 IC-ZERLEGEANLAGE - STATUS: O.K.“

![Anlagenstatus des Produktionsleitsystems mit Fehlern bei F-04, A-12 und der Türsteuerung Flur](images/18-pc-anlagenstatus.png)

*Abb. 18: Der Anlagenstatus vor dem Verkabeln: Fehler bei F-04, A-12 und der Türsteuerung Flur.*

Das Fehlerprotokoll zeigt „13:36:41 - A-12: Produktionsstau in Zulieferungsklappe“, „13:37:39 -
F-04: Materialfehler“ und „13:37:42 - automatischer Produktionsstopp“. Später kommen dort die
Zeilen „A-12: manuelle Reparatur abgeschlossen“ und „F-04: manuelle Reparatur abgeschlossen“ dazu.

**Warum:** Kein Fachinhalt. Der Computer verteilt die Arbeit: zwei Hallen, die repariert werden
müssen, und eine Tür ohne Strom. Konsole, Computer und Telefon laufen auf der Notstrombatterie, die
Tür zum Flur nicht.

**Alternativen:** Der Schritt ist für den Fortschritt nicht zwingend. Wer zuerst die Sicherungsbox
verkabelt, findet beim ersten Blick auf den Computer die Tür schon „STATUS: O.K.“; die Aufgaben im
Questlog erscheinen dann mit dem Verkabeln.

**Fehlversuche:** Der Tab „[NEUSTART]“ zeigt noch „Nicht verfügbar.“ und „Für den Neustart fehlt
die Produktionsfreigabe. Sie wird erst erteilt, wenn alle Anlagen repariert sind.“

![Tab NEUSTART mit der Meldung Nicht verfügbar](images/19-pc-neustart-gesperrt.png)

*Abb. 19: Der Tab „[NEUSTART]“ bleibt gesperrt, bis beide Hallen repariert sind.*

**Hinweise im Spiel:** Schichtleitung: „‚Danke! Endlich versteht man wieder sein eigenes Wort.
Schau bitte auf den Computer im Kontrollraum. Das Produktionsleitsystem weiß, was kaputt ist. Und
beeil dich, der Totalstopp kommt!‘“ Hotline: Hinweis „Was kaputt ist, weiß das
Produktionsleitsystem. Das läuft auf dem Computer im Kontrollraum.“, Tipp „Geh an den Computer im
Kontrollraum, klick den Bildschirmschoner weg und lies den Anlagenstatus.“, Lösung nennt die
Fehler 133 und 204 und die Tür, die mit der verkabelten Sicherungsbox aufgeht.

**Ergebnis:** Im Questlog steht „Ursachen des Produktionsstopps festgestellt: F-04 und A-12 melden
Fehler. Die Reihenfolge der Reparaturen ist egal.“, dazu die Aufgabe zur Sicherungsbox, „A-12
reparieren.“ und „F-04 reparieren.“ Die Schichtleitung ist zufrieden.

### Schritt 4: Sicherungsbox verkabeln (Kontrollraum)

**Wo:** Kontrollraum, ganz rechts an der Wand (4), siehe Abb. 14 und 15.

**Aufgabe:** Jemand hat alle Kabel herausgezogen. Links hängen fünf Kabel, rechts liegen fünf
Buchsen in anderer Reihenfolge. Hilfe: „Ziehe jedes Kabelende in die Buchse mit derselben
Beschriftung. Oder klicke erst ein Kabelende an und dann die Buchse.“ Die Steckerköpfe haben die
Farbe ihres Kabels.

![Sicherungsbox mit fünf gezogenen Kabeln links und fünf Buchsen rechts](images/20-sicherungsbox.png)

*Abb. 20: Die Sicherungsbox. Die Buchsen rechts stehen in anderer Reihenfolge als die Kabel links.*

**Lösung:** Jedes Kabel in die Buchse mit derselben Beschriftung:

| Kabel (Farbe, von oben) | Buchse (Position von oben) |
| --- | --- |
| F-04 (rot) | F-04 (3.) |
| A-12 (blau) | A-12 (5.) |
| Flur (gelb) | Flur (4.) |
| Kontrollraum (weiß) | Kontrollraum (1.) |
| Notlicht (grün) | Notlicht (2.) |

Mit dem letzten Kabel meldet die Box „Alle Kabel stecken.“

![Sicherungsbox mit allen fünf Kabeln in der passenden Buchse und der Achievement-Meldung Unter Strom](images/21-sicherungsbox-fertig.png)

*Abb. 21: Alle Kabel stecken. Das Achievement „Unter Strom“ erscheint.*

**Warum:** Kein Fachinhalt, ein Zuordnen nach Beschriftung als Übung für die Bedienung der
späteren Sortierrätsel (ziehen oder Klick-Klick).

**Alternativen:** Die Box lässt sich gleich nach Schritt 1 verkabeln, auch während der Alarm noch
läuft; die Tür geht trotzdem sofort auf. Die Reihenfolge der Kabel ist frei.

**Fehlversuche:** Ein Kabel in der falschen Buchse: „Passt nicht. Das Kabel springt zurück.“ Keine
Strafe. Ein Klick auf die fertige Box: „Alle Kabel stecken, alle Lämpchen leuchten, auch das für
die Tür zum Flur. So ordentlich war die Box vermutlich noch nie verkabelt. Wer die Kabel
herausgezogen hat, verrät sie dir allerdings nicht.“

**Hinweise im Spiel:** Schichtleitung: „‚Der Computer läuft nur auf Notstrom, und die Tür zum Flur
hat gar keinen. Irgendwer hat in der Sicherungsbox im Kontrollraum alle Kabel gezogen. Steck sie
wieder ein, jedes in die Buchse mit derselben Beschriftung.‘“ Hotline: Hinweis „Die Tür zum Flur
bekommt keinen Strom. Schau dir die Sicherungsbox im Kontrollraum an.“, Tipp „In der Sicherungsbox
hat jemand alle Kabel gezogen. Jedes Kabel gehört in die Buchse mit derselben Beschriftung.“,
Lösung zählt alle fünf Paare auf.

**Ergebnis:** Mit einem Türgeräusch öffnet sich die Tür zum Flur, an der Sicherungsbox geht das
grüne Notlicht an, und alle Spielenden bekommen das Achievement „Unter Strom“. Offene
Sicherungsboxen anderer Spielender schließen sich. Der Computer meldet „TÜRSTEUERUNG FLUR -
STATUS: O.K.“, und der Knopf „Notbeleuchtung“ an der Konsole meldet, dass die Notbeleuchtung an
ist. Im Questlog: „Sicherungsbox verkabelt: Die Tür zum Flur hat wieder Strom.“

![Kontrollraum mit grünem Notlicht an der Sicherungsbox und der zweiten Spielfigur](images/22-kontrollraum-notlicht.png)

*Abb. 22: Der Kontrollraum nach Alarm und Sicherungsbox: kein rotes Licht mehr, dafür das grüne Notlicht.*

### Schritt 5: Handbuch und Morphemtypen Teil 1 (F-04)

**Wo:** Durch die Tür gegenüber vom Eingang in den Flur, dann links in die Halle F-04. Beim
Betreten: „Hier sollen aus Lexemen zuverlässig die passenden Wortformen werden. Stattdessen
quietscht eine Maschine, als hätte sie Zahnschmerzen.“ Links steht die Flexionsmaschine (13),
daneben die fünf Kisten (6). Von rechts läuft das Band aus A-12 in die Maschine; unter ihr führt
das Förderband mit vier fehlerhaften Wortformen zum Papierkorb (D). Oben an der Wand stehen das
Bücherregal (5) und das Display „FEHLER 133“, links unten der Werkzeugwagen (F).

![Die Halle F-04 mit Display FEHLER 133, Bücherregal, Kisten VERB, ADJ, NOMEN, ART und PRON und dem Papierkorb](images/23-f04-halle.png)

*Abb. 23: Die Halle F-04. Die Kisten tragen die Aufschriften VERB, ADJ, NOMEN, ART und PRON.*

![Debug-Ansicht der Halle F-04 mit cyanfarbenen Kreisen um Flexionsmaschine, Kisten, Regal, Papierkorb, Werkzeugwagen und die Wortformen auf dem Förderband](images/24-f04-halle-debug.png)

*Abb. 24: Debug-Ansicht (im normalen Spiel nicht sichtbar): Die cyanfarbenen Kreise zeigen die Reichweite der Flexionsmaschine links, der Kisten, des Regals oben, des kleinen Papierkorbs am rechten Ende des unteren Förderbands und des Werkzeugwagens unten. Auch die vier Wortformen auf dem unteren Förderband haben je einen Kreis. Grüne Rahmen zeigen die Bildfläche der Objekte, rote Rahmen die festen (blockierenden) Kollider, weiße die durchlässigen. Orange Punkte markieren die Position der Objekte, gelbe Striche mit Querstrich am Ende daran die Blickrichtung, blaue Punkte den abweichenden Mittelpunkt, von dem aus die Reichweite gemessen wird; grüne Namen benennen Punkte aus der Leveldatei.*

**Aufgabe:** Das Regal fragt: „Du fährst mit dem Finger über die Buchrücken. Welches Buch schlägst
du auf?“ Zur Wahl stehen fünf Bücher. Ohne Handbuch rührt man weder Kisten noch Maschine an.

![Auswahldialog des Regals in F-04 mit fünf Buchtiteln](images/25-f04-regal.png)

*Abb. 25: Das Regal in F-04. Gebraucht werden das Handbuch und Teil 1.*

**Lösung:** Das Buch **„Handbuch: Flexionsmaschine FL3-10-9001“** lesen. Es sagt, dass nur
flektierbare Wortarten in die Maschine dürfen: **Nomen, Adjektive, Verben, Artikel und
Pronomina**. Anlieferungen mit Adverbien, Partikeln, Konjunktionen oder Präpositionen dürfen nicht
zusammen mit ihnen gelagert werden, und Präfixe gehören nicht in die Flexionsmaschine.

![Handbuch der Flexionsmaschine mit den flektierbaren Wortarten in Blau und dem Präfix-Warnhinweis in Rot](images/26-handbuch.png)

*Abb. 26: Das Handbuch. Blau die flektierbaren Wortarten, rot die Warnung vor Präfixen.*

Im selben Regal steht **„Morphemtypen und wo sie zu finden sind: Teil 1“** mit den freien
Morphemen. Dieses Buch braucht man für das Schloss in A-12 (Schritt 7).

**Warum:** Flexion bildet Wortformen eines Lexems (Deklination, Konjugation, Komparation). Nur
Nomen, Adjektive, Verben, Artikel und Pronomina haben solche Formen; Adverbien, Partikeln,
Konjunktionen und Präpositionen sind unflektierbar. Präfixe verändern im Deutschen nicht die
Wortform, sondern bilden neue Wörter (Wortbildung), deshalb gehören sie nicht in die
Flexionsstraße.

**Alternativen:** Wer ein Buch anklickt, nimmt es ins Inventar mit und kann es dort jederzeit mit
E lesen. Teil 2 steht im Regal von A-12 (C). Wer beide Bände trägt, bindet sie zum Buch
„Morphemtypen und wo sie zu finden sind: Sammelband“ mit allen Morphemtypen auf einen Blick
(Abb. 39). Wer dazu das Handbuch trägt, bindet alles zur „Handbuchsammlung: Flexionsmaschine und
Morphemtypen“. Alle Spielenden nehmen ihr eigenes Exemplar mit. Teil 1 ist zusätzlich als Handout
vorhanden ([Abschnitt 11](#technische-probleme)).

**Fehlversuche:** Die anderen Bücher helfen nicht weiter: „Das grüne Buch“ („Das Buch ist
tatsächlich grün. Innen geht es um die Satzlehre. Spannend, aber gerade nicht dein Problem.“), „Die
drei Nullmorpheme und die verlorene Form“ („Ein Krimi. Du blätterst ihn durch: Die Seiten sind
leer. Irgendwie passend.“) und „Evidentia erzählt“ („Eine Sammlung von Geschichten aus der
Wörterfabrik. Für eine Lesestunde ist gerade keine Zeit.“). Vor dem Handbuch melden die Kisten „Die
Kisten sind beschriftet, aber was gehört hinein - und was nicht?“ und die Maschine „Du streckst die
Hand nach dem ersten Knopf aus und zögerst. Wer weiß, was du hier anrichtest.“

**Hinweise im Spiel:** Schichtleitung: „‚Ohne Handbuch würde ich die Flexionsmaschine nicht
anfassen. Schau mal ins Bücherregal in F-04.‘“ Hotline: Hinweis „An der Flexionsmaschine schraubt
niemand ohne Handbuch herum. Schau ins Bücherregal in F-04.“, Tipp nennt die Maschine FL3-10-9001,
Lösung „Öffne im Regal in F-04 das ‚Handbuch: Flexionsmaschine FL3-10-9001‘ und lies es. Danach
lassen sich die Kisten neben der Maschine sortieren.“ Solange noch keine Halle begonnen ist, schickt
die Hotline („F-04 und A-12 sind gestört. In welcher Reihenfolge du sie reparierst, ist egal.“) die
Gruppe mit der Lösungsstufe nach F-04 zum Handbuch und zu Teil 1.

**Ergebnis:** Im Questlog „Handbuch gelesen.“, unter „Indizien“ eine Zusammenfassung des Handbuchs
und der Hinweis auf Teil 1. Kisten und Maschine lassen sich bedienen. Die Maschine meldet jetzt:
„Du vergleichst, was aus der Maschine kommt, mit dem Handbuch. Es scheint so, als würden hier
sowohl falsche Affixe angeliefert als auch falsche Wortarten. Finde heraus, wie das passieren
kann.“

![Morphemtypen Teil 1 mit den freien Morphemen und dem Portmanteaumorphem](images/27-morphemtypen-teil1.png)

*Abb. 27: Teil 1 der Morphemtypen: die freien Morpheme. Das Portmanteaumorphem steht gesondert.*

### Schritt 6: Wortarten-Kisten (F-04)

**Wo:** F-04, die Kisten neben der Flexionsmaschine (6), siehe Abb. 23.

**Aufgabe:** Ein Klick auf eine der Kisten öffnet „Kisten neben der Flexionsmaschine“: „Sortiere
die Wörter der folgenden Sätze nach ihrer Wortart in die passenden Kisten. Gibt es für ein Wort
keine Kiste, lass es einfach liegen. So landen nur flektierbare Wörter in den Kisten - genau die,
die in die Flexionsmaschine gehören.“ Die Kisten heißen „Verben“, „Adjektive“, „Nomen“, „Artikel“
und „Pronomina“. Die Wörter stammen aus zwei Sätzen: „Ein Hamster kommt immer zu spät“ und „Grüne
Törtchen sind äußerst lecker gewesen und diese schmecken gut“.

![Kisten-Dialog nach einem falschen Prüfen mit der Meldung Noch nicht ganz](images/28-kisten-falsch.png)

*Abb. 28: Nach „Prüfen“ nennt der Dialog nur die Anzahl falscher und fehlender Wörter, nicht welche.*

**Lösung:**

| Satz | Wort | Kiste |
| --- | --- | --- |
| 1 | Ein | Artikel |
| 1 | Hamster | Nomen |
| 1 | kommt | Verben |
| 1 | immer | bleibt liegen |
| 1 | zu | bleibt liegen |
| 1 | spät | Adjektive |
| 2 | Grüne | Adjektive |
| 2 | Törtchen | Nomen |
| 2 | sind | Verben |
| 2 | äußerst | bleibt liegen |
| 2 | lecker | Adjektive |
| 2 | gewesen | Verben |
| 2 | und | bleibt liegen |
| 2 | diese | Pronomina |
| 2 | schmecken | Verben |
| 2 | gut | Adjektive |

Dann „Prüfen“. Antwort: „Alles richtig! Nur flektierbare Wörter liegen in den Kisten. Die
Flexionsmaschine bekommt jetzt die richtigen Wortarten angeliefert.“

![Richtig sortierte Kisten; immer, zu, äußerst und und liegen noch auf dem Tisch](images/29-kisten-sortiert.png)

*Abb. 29: Richtig sortiert. „immer“, „zu“, „äußerst“ und „und“ bleiben auf dem Tisch.*

**Warum:** Gefragt ist die Wortart, nicht die Funktion im Satz. „spät“, „lecker“ und „gut“ stehen
adverbial bzw. prädikativ, bleiben aber Adjektive, weil sie sich steigern und attributiv
flektieren lassen (der späte Hamster, leckerer, gute Törtchen). „immer“ und „äußerst“ sind
Adverbien, „zu“ ist hier eine Gradpartikel, „und“ eine Konjunktion; alle vier sind unflektierbar.
„diese“ ist ein Demonstrativpronomen, „gewesen“ ein Partizip und damit eine Verbform.

**Fehlversuche:** Nach „Prüfen“ meldet der Dialog eine von drei Rückmeldungen (Zahlen je nach
Stand):

- Wörter in falschen Kisten und flektierbare Wörter auf dem Tisch: „Noch nicht ganz. In einer
  falschen Kiste: 1 · flektierbar, aber noch auf dem Tisch: 11“
- nur Wörter in falschen Kisten: „Noch nicht ganz. In einer falschen Kiste: 2“
- nur flektierbare Wörter auf dem Tisch: „Noch nicht ganz. Flektierbar, aber noch auf dem Tisch: 3“

Ein unflektierbares Wort in einer Kiste zählt als „in einer falschen Kiste“. Keine Strafe;
„Zurücksetzen“ legt alles zurück, ein Klick auf ein Wort in einer Kiste legt nur dieses zurück.
Typische Fehler: „spät“, „lecker“ oder „gut“ liegen lassen, „zu“ zu den Präpositionen denken,
„diese“ zu den Artikeln legen.

**Hinweise im Spiel:** Schichtleitung: „‚Neben der Flexionsmaschine stehen Kisten für die
flektierbaren Wortarten. Da liegt bestimmt einiges falsch.‘“ Hotline: Hinweis „Neben der
Flexionsmaschine stehen Kisten für die flektierbaren Wortarten. Darin liegt einiges falsch.“,
Tipp „In die Kisten kommen nur flektierbare Wörter: Nomen, Adjektive, Verben, Artikel und
Pronomina. Adverbien, Partikeln, Konjunktionen und Präpositionen bleiben liegen.“, Lösung zählt
beide Sätze Wort für Wort auf.

**Ergebnis:** Alle bekommen das Achievement „Kistenweise Wortarten“. Im Questlog „Flektierbare
Wortarten für die Flexionsmaschine identifiziert.“ Ein erneuter Klick auf die Kisten: „Die Kisten
sind ordentlich befüllt. In die Flexionsmaschine gelangen nur noch flektierbare Wortarten.“ Die
Maschine meldet jetzt, dass noch A-12 fehlt; im Questlog steht „Die Affix-Sortieranlage
inspizieren.“

![Meldung der Flexionsmaschine: Die Wortarten stimmen, A-12 muss repariert werden](images/30-maschine-braucht-a12.png)

*Abb. 30: Die Flexionsmaschine nach den Kisten. Weiter geht es in A-12.*

### Schritt 7: Schloss der Wartungsklappe (A-12)

**Wo:** Vom Flur rechts in die Halle A-12 oder durch die Verbindungstür aus F-04. Die
Affix-Sortieranlage steht oben links (Marker 7, 8, 9 und 12). Jede ihrer Klickflächen (Anlage,
Hebel, Wartungsklappe) öffnet dieselbe Nahansicht mit Display, Hebel, Wartungsklappe, dem
elektronischen Schloss mit seiner Frage und einem Ziffernblock. Der Bildschirm „FEHLER 204“ an der
Hallenwand zeigt dieselbe Statuszeile wie der Computer im Kontrollraum. Was das Display der Anlage
in welchem Zustand zeigt, steht im [Anhang](#anzeigen-der-affix-sortieranlage).

![Die Halle A-12 mit der Affix-Sortieranlage oben links und dem Wanddisplay FEHLER 204](images/31-a12-halle.png)

*Abb. 31: Die Halle A-12. Das Wanddisplay meldet FEHLER 204.*

![Debug-Ansicht der Halle A-12 mit überlappenden cyanfarbenen Kreisen an der Sortieranlage und weiteren Kreisen um Regal, Haufen und Zirkumfixmontagestation](images/32-a12-halle-debug.png)

*Abb. 32: Debug-Ansicht (im normalen Spiel nicht sichtbar): Oben links überlappen sich die cyanfarbenen Kreise der Sortieranlage, ihres Hebels und der Wartungsklappe (größer in Abb. 48). Weitere Kreise liegen um das Regal oben rechts, den Haufen unten links und die Zirkumfixmontagestation rechts der Hallenmitte. Grüne Rahmen zeigen die Bildfläche der Objekte, rote Rahmen die festen (blockierenden) Kollider, weiße die durchlässigen. Orange Punkte markieren die Position der Objekte, gelbe Striche mit Querstrich am Ende daran die Blickrichtung, blaue Punkte den abweichenden Mittelpunkt, von dem aus die Reichweite gemessen wird; grüne Namen benennen Punkte aus der Leveldatei.*

**Aufgabe:** Das Display zeigt „FEHLER 204“ und „Sortierfehler. Manuelle Inspektion erforderlich.
Wartungsklappe öffnen.“ Die Frage am Schloss lautet: „Wie viele unterschiedliche Typen von freien
Morphemen (ohne das Portmanteaumorphem) unterscheidet man? Wenn du dir nicht sicher bist, findest du
das passende Buch irgendwo in der Fabrik.“

![Nahansicht von A-12 mit Schloss, Ziffernblock und der Anzeige FAST](images/33-schloss-fast.png)

*Abb. 33: Nach der Eingabe 9 zeigt das Schloss „FAST“: Das Portmanteaumorphem wurde mitgezählt.*

**Lösung:** Am Ziffernblock

```
8
```

eingeben und „OK“ drücken („C“ löscht). Das Schloss zeigt „OFFEN“ und meldet „Klick! Jetzt lässt
sich die Wartungsklappe öffnen.“

![Nahansicht von A-12 mit dem Schloss OFFEN und dem Display Sortierung blockiert](images/34-schloss-offen.png)

*Abb. 34: Mit 8 zeigt das Schloss „OFFEN“; das Display verlangt jetzt die manuelle Sortierung.*

**Warum:** Teil 1 nennt acht Typen freier Morpheme, vier lexikalische und vier grammatische:

| Lexikalisch | Grammatisch |
| --- | --- |
| verbales Basismorphem {komm} | pronominales Basismorphem {ihr} |
| substantivisches Basismorphem {fisch} | präpositionales Basismorphem {auf} |
| adjektivisches Basismorphem {schön} | konjunktionales Basismorphem {und} |
| adverbiales Basismorphem {bald} | Basismorphem, Artikel {das} |

Ein freies Morphem kann allein als Wort stehen. Das verbale Basismorphem zählt nur dann zu den
freien, wenn der Stamm auch als Imperativ vorkommt ({komm}). Das Portmanteaumorphem ({im} = in dem,
{beim} = bei dem) verschmilzt zwei Morpheme zu einer Form und zählt laut Frage nicht mit. Die
Übersicht folgt Busch und Stenschke (2014), S. 83.

**Fehlversuche:** Jede falsche Zahl: Anzeige „FALSCH“ und „Das Schloss piept unwillig. Das war nicht
die richtige Zahl.“ Die 9 (mit Portmanteaumorphem): Anzeige „FAST“ und „Das Schloss piept
unwillig. Fast - aber das Portmanteaumorphem zählt nicht mit.“ Keine Strafe. Ein Klick auf die
Klappe vor dem Öffnen: „Die Klappe gibt keinen Millimeter nach.“

**Hinweise im Spiel:** Schichtleitung: „‚Die Wartungsklappe von A-12 hat ein Zahlenschloss. Die
Antwort steht in ‚Morphemtypen und wo sie zu finden sind: Teil 1‘. Das Buch steht im Regal in
F-04.‘“ Hotline: Hinweis auf die Frage in der Nahansicht, Tipp „Die Antwort steht in ‚Morphemtypen
und wo sie zu finden sind: Teil 1‘ im Regal in F-04. Zähle die Typen freier Morpheme, aber ohne das
Portmanteaumorphem.“, Lösung „Das Schloss öffnet mit 8“ samt Aufzählung der acht Typen.

**Ergebnis:** Die Wartungsklappe lässt sich öffnen. Das Display zeigt „Sortierung blockiert.
Affixe manuell sortieren.“, das Schloss leuchtet grün. Im Questlog „Affixe sortieren.“, unter
„Indizien“ das Display und die Frage am Schloss.

### Schritt 8: Affixe zerschneiden und sortieren (A-12)

**Wo:** A-12, Nahansicht der Anlage, Klick auf die Wartungsklappe (8). Beim ersten Öffnen: „Du
öffnest die Wartungsklappe. Drinnen haben sich Affixe ineinander verkeilt und blockieren die
Sortierung. Kein Wunder, dass die Zuordnungen falsch sind! Sortiere die Affixe, um die Anlage
wieder in Gang zu bekommen.“

**Aufgabe:** „Affix-Sortieranlage A-12 - Wartungsmodus“: „Entscheide, ob die folgenden Wörter
Affixe enthalten. Wenn das der Fall ist, sortiere sie korrekt.“ Links stehen sieben Wörter, rechts
die Fächer „Kein Affix“, „Präfixe“, „Suffixe“ und „Zirkumfixe“. Ein Klick zwischen zwei Buchstaben
schneidet das Wort dort; ein zweiter Klick fügt es wieder zusammen. Ein neuer Schnitt teilt nur das
Stück, in dem er liegt; schon einsortierte Teile bleiben in ihren Fächern. Die abgeschnittenen
Affixe kommen in ihre Fächer, Stämme bleiben liegen, Wörter ohne Affix kommen ins Fach „Kein
Affix“. Von einem Zirkumfix kommen beide Teile zu den Zirkumfixen.

![Wartungsmodus von A-12 mit sieben Wörtern und vier Fächern](images/35-affixe.png)

*Abb. 35: Der Wartungsmodus mit den sieben Wörtern und den vier Fächern.*

**Lösung:**

| Wort | Schnitte | Fächer |
| --- | --- | --- |
| unbezahlbar | un · be · zahl · bar | un → Präfixe, be → Präfixe, bar → Suffixe; zahl bleibt liegen |
| auf | keine | ganzes Wort → Kein Affix |
| geregnet | ge · regn · et | ge → Zirkumfixe, et → Zirkumfixe; regn bleibt liegen |
| Störung | Stör · ung | ung → Suffixe; Stör bleibt liegen |
| sagten | sag · ten | ten → Suffixe; sag bleibt liegen |
| Schornstein | keine | ganzes Wort → Kein Affix |
| Hamster | keine | ganzes Wort → Kein Affix |

Dann „Prüfen“. Antwort: „Du hast alle Affixe korrekt identifiziert! Sortiere nun die Präfixe,
Suffixe und Zirkumfixe in die Eingabeschächte für Wortbildung oder Flexion, je nachdem, wo sie
hingehören.“

![Wartungsmodus mit allen Teilen in den richtigen Fächern](images/36-affixe-sortiert.png)

*Abb. 36: Alle Teile liegen richtig. Die Markierung „noch falsch“ an „auf“ stammt vom vorigen Prüfen und verschwindet beim nächsten.*

**Warum:** Affixe sind gebundene Morpheme, die an einen Stamm treten: Präfixe davor, Suffixe
dahinter, Zirkumfixe mit einem Teil davor und einem dahinter. In *geregnet* bilden {ge-} und {-et}
gemeinsam das Partizip II, deshalb gehören beide zu den Zirkumfixen und nicht einzeln zu Präfixen
und Suffixen. *auf* ist ein freies grammatisches Morphem (Präposition), *Hamster* ein einfaches
Wort ohne Affix, *Schornstein* ein Kompositum aus zwei Stämmen; keins davon enthält ein Affix.
{-bar} und {-ung} sind Derivationssuffixe, {-ten} ein Flexionssuffix (Präteritum, Plural).

**Alternativen:** Auch die feineren Segmentierungen *ge · regne · t* (ge und t zu den Zirkumfixen)
und *sag · te · n* (te und n zu den Suffixen) gelten als richtig, weil das Handout {-t}/{-et} als
Allomorphe führt. Wörter ohne Affix dürfen zerschnitten ins Fach „Kein Affix“ (z. B. *Schorn ·
stein*), solange alle Stücke dort landen. Die Reihenfolge der Wörter ist frei.

**Fehlversuche:** Nach „Prüfen“ zeigt der Dialog „Richtig bearbeitet: … von 7 Wörtern.“ und markiert
jedes Wort mit „richtig“ oder „noch falsch“. Keine Strafe. Typische Fehler: *auf* als Präfix,
*Hamst · er* mit {-er} als Suffix, {ge-} zu den Präfixen und {-et} zu den Suffixen, *Schornstein*
liegen lassen statt ins Fach „Kein Affix“ zu legen.

![Wartungsmodus nach Prüfen mit Richtig bearbeitet: 6 von 7 Wörtern; auf ist als noch falsch markiert](images/37-affixe-falsch.png)

*Abb. 37: 6 von 7 Wörtern stimmen; „auf“ liegt noch im falschen Fach.*

**Hinweise im Spiel:** Schichtleitung: „‚Die Affixe in A-12 haben sich verkeilt. Schneide die Affixe
von den Wörtern ab und sortiere sie. Wörter ohne Affix - auch zusammengesetzte - kommen ins Fach
‚Kein Affix‘, zerschnitten oder nicht.‘“ Hotline: Hinweis auf die Klappe in der Nahansicht, Tipp
„Ein Klick zwischen zwei Buchstaben schneidet. Stämme bleiben liegen. Wörter ohne Affix, auch
zusammengesetzte wie Schornstein, kommen vollständig ins Fach ‚Kein Affix‘, zerschnitten oder
nicht. Von einem Zirkumfix kommen beide Teile zu den Zirkumfixen.“, Lösung zählt alle Wörter auf.

**Ergebnis:** Stimmt alles schon beim ersten „Prüfen“, bekommen alle das versteckte Achievement
„Schnitt sitzt“. Direkt danach öffnen sich die Eingabeschächte (Schritt 9). Schnitte und Fächer
gelten für alle Spielenden und bleiben erhalten, wenn man die Klappe schließt. Das Display zeigt
„Affixe sortiert. Eingabeschächte befüllen.“

### Schritt 9: Eingabeschächte (A-12)

**Wo:** A-12, direkt im Anschluss an Schritt 8 (9). Wer die Schächte später erneut öffnen muss,
klickt in der Nahansicht wieder auf die Wartungsklappe. Teil 2 der Morphemtypen steht im Regal von
A-12 (C) neben „Syntagma - Ein Grammatik-Abenteuer“ und dem Hamsterbuch.

![Auswahldialog des Regals in A-12 mit drei Buchtiteln](images/38-a12-regal.png)

*Abb. 38: Das Regal in A-12. Teil 2 enthält die gebundenen Morpheme.*

**Aufgabe:** „Affix-Sortieranlage A-12 - Eingabeschächte“: „Sortiere die Präfixe, Suffixe und
Zirkumfixe in die Eingabeschächte für Wortbildung oder Flexion, je nachdem, wo sie hingehören.“ Es
gibt die Schächte „Wortbildung“ und „Flexion“.

![Sammelband der Morphemtypen mit freien und gebundenen Morphemen und den Definitionen von Flexions- und Derivationsaffix](images/39-morphemtypen-sammelband.png)

*Abb. 39: Der Sammelband aus Teil 1 und Teil 2. Unten stehen die Definitionen von Flexions- und Derivationsaffix.*

**Lösung:**

| Affix | Schacht |
| --- | --- |
| {un-} | Wortbildung |
| {be-} | Wortbildung |
| {-bar} | Wortbildung |
| {-ung} | Wortbildung |
| {-ten} | Flexion |
| {ge- ... -et} | Flexion |

![Eingabeschächte mit vier Affixen im Schacht Wortbildung und zwei im Schacht Flexion](images/40-schaechte-sortiert.png)

*Abb. 40: Die Eingabeschächte, richtig befüllt.*

**Warum:** Teil 2 definiert: „Flexionsaffix: Eine neue Wortform wird gebildet. (Kind-er, turn-te)“
und „Derivationsaffix: Ein neues Wort wird gebildet. (kind-lich, Turn-er)“. *unbezahlbar*,
*bezahlen*, *bezahlbar* und *Störung* sind eigene Wörter mit eigenem Lexikoneintrag, also
Derivation. *sagten* und *geregnet* sind nur Formen von *sagen* und *regnen*, also Flexion.

**Fehlversuche:** „Noch nicht ganz. Nicht im richtigen Schacht: …“ mit der Anzahl. Keine Strafe.
Typischer Fehler: {un-} oder {be-} zur Flexion, weil sie „etwas verändern“.

**Hinweise im Spiel:** Schichtleitung: „‚Wortbildung oder Flexion? In ‚Morphemtypen und wo sie zu
finden sind: Teil 2‘ im Regal von A-12 steht es: Ein Flexionsaffix bildet eine neue Wortform, ein
Derivationsaffix ein neues Wort.‘“ Hotline: Hinweis auf die Schächte, Tipp mit Verweis auf Teil 2,
Lösung „In den Schacht Wortbildung kommen {un-}, {be-}, {-bar} und {-ung}, in den Schacht Flexion
{-ten} und {ge- ... -et}.“

**Ergebnis:** Die Nahansicht springt zum Hebel. Fehlt das Zirkumfix-Magazin noch, meldet ein
Fenster: „Alle Affixe liegen im richtigen Eingabeschacht. Trotzdem blinkt auf dem Display weiter
FEHLER 204: ‚Zirkumfix-Magazin fehlt. Zirkumfixe montieren.‘ Der Hebel sitzt fest.“ (Sind die
Zirkumfixe schon montiert, das Magazin aber noch nicht eingesetzt: „… ‚Zirkumfix-Magazin fehlt.
Magazin einsetzen.‘ Der Hebel sitzt fest.“). Steckt das Magazin schon: „Alle Affixe liegen im
richtigen Eingabeschacht. Auf dem Display blinkt: ‚Neustart erforderlich.‘“ Im Questlog
„Zirkumfixe montieren.“ bzw. „A-12 mit dem Hebel neu starten.“

![Meldung nach den Eingabeschächten: FEHLER 204, Zirkumfix-Magazin fehlt, der Hebel sitzt fest](images/41-schaechte-geloest.png)

*Abb. 41: Ohne Zirkumfix-Magazin bleibt FEHLER 204, der Hebel sitzt fest.*

### Schritt 10: Zirkumfix-Teile im Haufen (A-12)

**Wo:** A-12, Haufen mit diversem Zeugs unten links in der Halle (10).

**Aufgabe:** Fehler 204 hat die Zirkumfixe von A-12 zerlegt. Ein Klick auf den Haufen öffnet
„Haufen mit diversem Zeugs“: Obenauf liegen Hammer, Handschuhe, Kaffee, Schere, USB-Stick, Papier,
ein Donut und anderer Kram. Darunter liegen die Zirkumfix-Teile.

![Nahansicht des Haufens mit Krimskrams, unter dem Zirkumfix-Teile hervorschauen](images/42-haufen.png)

*Abb. 42: Der Haufen. Unter dem Krimskrams liegen die Zirkumfix-Teile.*

**Lösung:** Krimskrams mit einem Klick beiseitewerfen oder wegziehen, dann jedes freigelegte Teil
anklicken. Insgesamt sind es sechs Teile: {ge}, {be}, {ig}, {ge}, {e}, {en}. Beim ersten Teil:
„Du steckst {…} ein. Die Markierung der Gebundenheit fehlt - sie muss abgebrochen sein ...“, danach
„Du steckst {…} ein.“ Ohne Maus wählen Tab oder die Pfeiltasten links und rechts ein Stück, die
Leertaste wirft es weg oder steckt das Teil ein; am Controller wählt das Steuerkreuz, A wirft weg
oder steckt ein.

![Haufen mit der Meldung Du steckst {be} ein](images/43-haufen-teile.png)

*Abb. 43: Ein freigelegtes Teil wird mit einem Klick eingesteckt.*

**Warum:** In der Morphemnotation markiert der Bindestrich, auf welcher Seite ein gebundenes
Morphem an den Stamm tritt ({ge-}, {-e}). Den Teilen fehlt diese „Markierung der Gebundenheit“, die
Spielenden müssen also selbst erkennen, welches Teil vorn und welches hinten steht.

**Alternativen:** Der Haufen ist ab dem Betreten von A-12 zugänglich, auch vor dem Schloss. Zu
zweit darf jede Person wühlen; jedes Teil bekommt aber nur eine.

**Fehlversuche:** Volles Inventar: „Dein Inventar ist voll, {…} bleibt im Haufen.“ War jemand
schneller: „Zu spät, {…} hat schon jemand anderes eingesteckt.“ Ist der Haufen leer: „Hier liegt
nur noch Krimskrams, mit dem niemand etwas anfangen kann.“

**Hinweise im Spiel:** Schichtleitung (sobald die Schächte befüllt sind und das Magazin fehlt):
„‚Das Display von A-12 meldet: Zirkumfix-Magazin fehlt. Im Haufen mit diversem Zeugs liegen
zerbrochene Zirkumfixe. An der Zirkumfixmontagestation setzt du sie wieder zusammen und bekommst das
volle Magazin.‘“ Hotline: Hinweis auf den Haufen, Tipp „Nimm die Teile aus dem Haufen mit und setz
sie an der Zirkumfixmontagestation zusammen. Ein Zirkumfix wie {ge- ... -et} in geregnet hat einen
Teil vor dem Stamm und einen dahinter.“

**Ergebnis:** Die Teile liegen im Inventar. Unter „Indizien“ stehen die zerbrochenen
Zirkumfix-Teile.

### Schritt 11: Zirkumfixmontagestation (A-12)

**Wo:** A-12, Werkbank rechts der Hallenmitte (11).

**Aufgabe:** „Lege ein Teil in das linke und ein Teil in das rechte Schälchen. Passen die beiden
Teile zusammen, erscheint das montierte Zirkumfix im mittleren Schälchen.“ Oben liegen die
Zirkumfix-Teile aller Spielenden, darunter „Schälchen links“, das mittlere Schälchen und
„Schälchen rechts“, dazu der Knopf „Montieren“.

![Zirkumfixmontagestation mit ge links und ig rechts und der Meldung Diese beiden Teile passen nicht zusammen](images/44-station-falsch.png)

*Abb. 44: {ge} und {ig} passen nicht zusammen.*

**Lösung:** Drei Paare, jeweils das vordere Teil links und das hintere rechts, dann „Montieren“:

| Links | Rechts | Zirkumfix | Beispiel |
| --- | --- | --- | --- |
| {ge} | {e} | {ge- ... -e} | Gebirge |
| {be} | {ig} | {be- ... -ig} | begierig |
| {ge} | {en} | {ge- ... -en} | gelesen |

Nach jedem Paar: „Im mittleren Schälchen erscheint {…} - wie in ‚…‘.“ Nach dem dritten: „Alle drei
Zirkumfixe sind montiert! Die Station lädt sie ins Zirkumfix-Magazin. Es gehört in A-12.“

![Station mit dem ersten montierten Zirkumfix ge- ... -e im mittleren Schälchen](images/45-station-erstes.png)

*Abb. 45: Das erste Zirkumfix {ge- ... -e} erscheint im mittleren Schälchen.*

**Warum:** Ein Zirkumfix ist ein diskontinuierliches Affix, dessen Teile nur gemeinsam eine
Funktion haben. {ge- ... -e} bildet Kollektiva (Gebirge, Gerede), {be- ... -ig} Adjektive bzw.
Verben (begierig, begnadigen), {ge- ... -en} das Partizip II starker Verben (gelesen). Ein {be}
passt nur zu {ig}; die beiden {ge} sind austauschbar.

**Alternativen:** Die Reihenfolge der drei Paare ist frei. Die Station bleibt offen: Das montierte
Zirkumfix erscheint im mittleren Schälchen, die Meldung steht unten im Fenster, und man kann gleich
das nächste Paar montieren. Zu zweit verwendet die Station die Teile beider Personen.

**Fehlversuche:** Falsches Paar oder vertauschte Seiten (z. B. {e} links, {ge} rechts): „Diese beiden
Teile passen nicht zusammen.“ mit einem Fehlerton. Nur ein Schälchen belegt: „Dir fehlt eines der
beiden Teile.“ Ohne Teile: „Die drei Schälchen der Station sind leer. Dir fehlen passende Teile.“
Keine Strafe.

**Hinweise im Spiel:** Hotline-Lösung: „An der Station gehören zusammen: {ge} und {e} wie in
Gebirge, {be} und {ig} wie in begierig, {ge} und {en} wie in gelesen. Nach dem dritten Zirkumfix
gibt dir die Station das volle Magazin. Setz es in A-12 ein, dann lässt sich der Hebel ziehen.“

**Ergebnis:** Das volle Zirkumfix-Magazin kommt ins Inventar, und alle bekommen das Achievement
„Kombinatorisch 1A!“. Im Questlog „Das Zirkumfix-Magazin in A-12 einsetzen.“ Ist das Inventar
voll, meldet die Station „Die Station hält dir das volle Zirkumfix-Magazin hin, aber dein Inventar
ist voll.“ und behält es bis zum nächsten Besuch („Die Station gibt dir das volle
Zirkumfix-Magazin mit {ge- ... -e}, {be- ... -ig} und {ge- ... -en}. Es gehört in A-12.“). Hat es
schon die andere Person: „Das volle Zirkumfix-Magazin hat schon jemand aus deinem Team mitgenommen.
Es gehört in A-12.“

![Station mit allen drei Zirkumfixen und der Achievement-Meldung Kombinatorisch 1A!](images/46-station-fertig.png)

*Abb. 46: Nach dem dritten Zirkumfix gibt die Station das volle Magazin heraus.*

### Schritt 12: Magazin einsetzen und Hebel ziehen (A-12)

**Wo:** A-12, Nahansicht der Anlage, Hebel (12).

![Die Affix-Sortieranlage in A-12 mit dem Hebel links an der Anlage und den Förderbändern](images/47-sortieranlage.png)

*Abb. 47: Die Affix-Sortieranlage in der Halle. Wer das Magazin trägt, klickt sie an; der Hebel sitzt links an der Anlage.*

![Debug-Ansicht der Sortieranlage mit mehreren stark überlappenden cyanfarbenen Kreisen](images/48-sortieranlage-debug.png)

*Abb. 48: Debug-Ansicht (im normalen Spiel nicht sichtbar): Anlage, Hebel und Wartungsklappe haben je einen eigenen cyanfarbenen Kreis, und die Kreise überlappen sich stark. Alle drei öffnen dieselbe Nahansicht, es ist also gleich, welche Stelle man trifft. Grüne Rahmen zeigen die Bildfläche der Objekte, rote Rahmen die festen (blockierenden) Kollider, weiße die durchlässigen. Orange Punkte markieren die Position der Objekte, gelbe Striche mit Querstrich am Ende daran die Blickrichtung, blaue Punkte den abweichenden Mittelpunkt, von dem aus die Reichweite gemessen wird; grüne Namen benennen Punkte aus der Leveldatei.*

**Aufgabe:** Wer das Magazin trägt und A-12 anklickt, setzt es ein: „Du schiebst das volle
Zirkumfix-Magazin in A-12. Es rastet mit einem Klacken ein.“ Solange Schächte oder Magazin fehlen,
zeigt das Display, was noch fehlt; sind beide erledigt, zeigt es „NEUSTART ERFORDERLICH“ und
„Hebel ganz nach unten ziehen, erst unten loslassen.“

![Nahansicht von A-12 mit dem Display FEHLER 204 Zirkumfix-Magazin fehlt. Zirkumfixe montieren.](images/49-a12-magazin-fehlt.png)

*Abb. 49: Schächte befüllt, aber kein Magazin: Das Display verlangt die Zirkumfixe.*

![Nahansicht von A-12 mit dem Display NEUSTART ERFORDERLICH](images/50-neustart-erforderlich.png)

*Abb. 50: Mit Schächten und Magazin verlangt A-12 den Neustart über den Hebel.*

**Lösung:** Den Hebel mit der Maus ganz nach unten ziehen und erst unten loslassen. Das Tempo spielt
keine Rolle. Ohne Maus: Leertaste oder Pfeil nach unten gedrückt halten und unten loslassen;
Controller: auf dem Hebel A gedrückt halten und unten loslassen. Das Display meldet „Neustart
erfolgreich. Die Sortierung läuft!“

**Warum:** Kein Fachinhalt; der Hebel schließt die Reparatur von A-12 ab und macht hörbar, dass die
Affixe wieder richtig sortiert werden.

**Alternativen:** Das Magazin lässt sich jederzeit einsetzen, auch vor dem Schloss oder den
Schächten; dann folgt auf die Eingabeschächte direkt der Neustart.

**Fehlversuche:** Zu früh losgelassen: Fehlerton und „Abgebrochen. Hebel ganz nach unten ziehen.“
Solange die Eingabeschächte leer sind oder das Magazin fehlt, klemmt der Hebel und gibt nur ein
Stück nach. Nach fünf Zügen am klemmenden Hebel gibt es das versteckte Achievement
„Hnnnnnnnnnng“. Keine Strafe.

**Hinweise im Spiel:** Schichtleitung: „‚Die Zirkumfixe sind montiert, jetzt fehlt nur noch das
Magazin in A-12. Hol es an der Zirkumfixmontagestation, falls es noch niemand hat, und setz es in
A-12 ein.‘“ bzw. „‚A-12 muss nach der Wartung neu starten. Zieh den Hebel ganz nach unten und lass
ihn erst dort los.‘“ Hotline zum Magazin: Tipp „Das Magazin gibt die Zirkumfixmontagestation heraus.
Ist dein Inventar voll, mach erst Platz. Hat es schon jemand aus deinem Team, muss diese Person es
nach A-12 bringen.“ Hotline zum Hebel: Tipp „Der Hebel muss den ganzen Weg nach unten. Lässt du
vorher los, schnellt er zurück.“

**Ergebnis:** A-12 ist repariert: Sortierung, Display und Förderbänder laufen, ein Relais klickt,
das Display zeigt „STATUS: OK“, und alle bekommen das Achievement „Marie Kondo wäre stolz auf
dich“. Kurz danach schließt sich die Nahansicht mit der Meldung „Mit einem leisen Plop, Plop, Plop
hörst du nun wieder, wie die Affixe von der Sortiermaschine in die richtigen Kategorien sortiert
werden. Nun sollte auch die Flexionsmaschine wieder die korrekten Affixe angeliefert bekommen!“ Im
Questlog „Zur Flexionsmaschine gehen.“; der Computer meldet „A-12 AFFIX-SORTIERANLAGE - STATUS:
O.K.“

![Nahansicht von A-12 mit STATUS: OK und der Achievement-Meldung Marie Kondo wäre stolz auf dich](images/51-hebel-gezogen.png)

*Abb. 51: Hebel unten losgelassen: „STATUS: OK“.*

### Schritt 13: Flexionsmaschine (F-04)

**Wo:** Zurück in F-04, die Flexionsmaschine links (13), siehe Abb. 23.

**Aufgabe:** Die Maschine benutzen. Sie prüft, ob die Kisten stimmen und A-12 die richtigen Affixe
liefert.

**Lösung:** Stimmen die Kisten (Schritt 6) und ist A-12 repariert (Schritt 12), springt sie an:
„Du stellst testweise ein paar neue Wortformen her: grammatisches, Möwen, vergleichst. Wunderbar!
Richtige Wortarten, richtige Flexionsaffixe - keine Spur mehr von seltsamen Bildungen mit
unflektierbaren Wörtern, Wortbildungssuffixen oder Präfixen!“

![Meldung der reparierten Flexionsmaschine mit den Testwortformen grammatisches, Möwen, vergleichst](images/52-maschine-repariert.png)

*Abb. 52: Die Flexionsmaschine läuft wieder.*

**Warum:** Die Testformen zeigen die drei Flexionsarten: Deklination eines Adjektivs
(*grammatisches*), Pluralbildung eines Nomens (*Möwen*), Konjugation eines Verbs (*vergleichst*).
Die Ausschussformen vom Förderband (*du schreiben*, *Gemäuse*, *undes*, *zerkleinst*) zeigen dagegen
falsche Flexive, flektierte unflektierbare Wörter und Wortbildungsaffixe an der falschen Stelle.

**Fehlversuche:** Ohne Handbuch: „Du streckst die Hand nach dem ersten Knopf aus und zögerst. Wer
weiß, was du hier anrichtest.“ Fehlt beides: die Inspektionsmeldung aus Schritt 5. Fehlen die
Kisten: „Die Affixe stimmen jetzt. Aber in der Maschine landen immer noch falsche Wortarten.“ Fehlt
A-12: „Die Wortarten stimmen jetzt. Aber die Maschine bekommt immer noch falsche Affixe angeliefert.
Die Affix-Sortieranlage A-12 muss repariert werden.“

**Hinweise im Spiel:** Schichtleitung: „‚A-12 sortiert wieder? Dann sieh nach, ob die
Flexionsmaschine jetzt die richtigen Affixe bekommt.‘“ Hotline: Hinweis „A-12 sortiert wieder.
Jetzt ist die Flexionsmaschine in F-04 dran.“, Lösung „Geh in F-04 an die Flexionsmaschine und
benutze sie. Kisten und Affixe stimmen, also springt sie an.“

**Ergebnis:** F-04 ist repariert, alle bekommen das Achievement „In Form gebracht“. Das Display über
der Maschine zeigt „OK“; ein Klick darauf: „BEREIT. Darunter, ganz klein: ‚Danke.‘“ Danach brummt
die Maschine nur noch („Die Flexionsmaschine brummt zufrieden vor sich hin.“). Die Wörter auf dem
Förderband bleiben Ausschuss („… Dieses Ausschussprodukt bleibt Ausschuss. Die neuen Wortformen
kommen aber wieder richtig aus der Maschine.“). Im Questlog steht jetzt „Produktion vor dem
Totalstopp neu starten: Gehe zurück in den Kontrollraum an den Computer.“ mit dem Hinweis „Wenn du
dir noch etwas ansehen willst, ist jetzt der richtige Zeitpunkt. Der Neustart beendet deine
Mission.“

![Die Halle F-04 nach der Reparatur; das Wanddisplay zeigt OK](images/53-f04-bereit.png)

*Abb. 53: Das Display in F-04 zeigt jetzt „OK“.*

### Schritt 14: Neustart und Sicherheitsfrage (Kontrollraum)

**Wo:** Kontrollraum, Computer (14). Der Computer zeigt jetzt „ALLE ANLAGEN BEREIT - NEUSTART
MÖGLICH“, im Tab „[NEUSTART]“ steht „Produktionsfreigabe erteilt. Neustart möglich.“

![Computer mit der Kopfzeile ALLE ANLAGEN BEREIT - NEUSTART MÖGLICH und allen Anlagen auf O.K.](images/54-pc-alles-bereit.png)

*Abb. 54: Alle Anlagen melden O.K.; der Neustart ist freigegeben.*

**Aufgabe:** Der Knopf „NEUSTART“ öffnet die Sicherheitsfrage: „Sicherheitsfrage: Aus wie vielen
Morphemen besteht das Wort Überlegungen? Gib eine Zahl ein.“

![Sicherheitsfrage am Computer mit Eingabefeld und Knopf Bestätigen](images/55-sicherheitsfrage.png)

*Abb. 55: Die Sicherheitsfrage vor dem Neustart.*

**Lösung:** Ins Feld

```
4
```

tippen und mit Enter oder „Bestätigen“ absenden. Führende Nullen und Leerzeichen stören nicht.

![Computer mit grüner Terminalschrift: Korrekt! Initiiere Neustart ... A-1](images/56-neustart.png)

*Abb. 56: Nach der richtigen Antwort tippt der Computer die Neustartmeldungen.*

**Warum:** *Über·leg·ung·en* = {über} + {leg} + {ung} + {en}: Präfix, Stamm, Wortbildungssuffix und
Flexionssuffix (Plural). Die Frage verbindet die Themen des Raums: Ein Wort wird segmentiert, und
die Segmente gehören zu Wortbildung und Flexion.

**Fehlversuche:** Jede andere Zahl: „Überlege nochmal.“ Die Meldung sieht nur die Person, die
eingegeben hat. Keine Strafe. Typisch sind 3 (Flexionssuffix vergessen) oder 2 („Überlegung“ +
„en“).

**Hinweise im Spiel:** Schichtleitung: „‚Alles repariert? Großartig! Dann ab in den Kontrollraum und
die Produktion am Computer neu starten.‘“ Hotline: Tipp „Vor dem Neustart fragt der Computer, aus
wie vielen Morphemen das Wort Überlegungen besteht. Zähle Präfix, Stamm, Wortbildungssuffix und
Flexionssuffix.“, Lösung „Über·leg·ung·en: {über}, {leg}, {ung} und {en}, das sind 4 Morpheme.“

**Ergebnis:** Der Bildschirm wird schwarz. In grüner Terminalschrift tippt der Computer
nacheinander „Korrekt! Initiiere Neustart ...“, „A-12: online“, „Sensoren: online“, „F-04: online“
und „All systems nominal.“, dahinter blinkt der Cursor. Alle bekommen das Achievement „All systems
nominal“, und das Ende beginnt ([Abschnitt 10](#10-ende-des-spiels)).

## 8. Mehrspieler

![Dialog Spiel beitreten mit Spielername, Serveradresse 127.0.0.1 und Port 7777](images/57-spiel-beitreten.png)

*Abb. 57: „Spiel beitreten“: Name, Adresse des Servers und Port 7777.*

Der Raum ist für eine oder zwei Personen. Eine Person wählt im Hauptmenü „Schicht beginnen“ (oder
„Fortsetzen“), die zweite „Spiel beitreten“ und gibt Spielernamen, Serveradresse und Port (Standard
7777) ein. Alternativ startet `./gradlew :game:runMorphCoServer` einen eigenen Server, dem beide
beitreten. Beide wählen ihre Figur („Wähle deinen Charakter“).

**Gemeinsam:** Fortschritt, Türen, Questlog, Achievements, Hinweise der Schichtleitung und die
Stufen der Hotline gelten für beide. Alle Achievements gelten für beide Spielenden, auch wenn nur
eine Person sie auslöst; auch Pflanzen, Plakate, Bücher, Hebelzüge und Anrufe für die versteckten
Achievements zählen gemeinsam. Es gibt eine Sicherheitskarte für alle; nach dem ersten
Durchziehen bleibt die Tür offen. Schnitte und Fächer im Wartungsmodus von A-12 sind gemeinsamer
Stand. Die Zirkumfixmontagestation verwendet die Teile beider Personen. Schlüssel und Geldschein der
Nebenquest gehören dem Team. Notizen mit „+ Notiz“ sehen beide, „+ Private Notiz“ nur die
schreibende Person.

**Getrennt:** Jede Person nimmt ihr eigenes Exemplar der Bücher mit. Jedes Teil aus dem Haufen
bekommt nur eine Person, und das Magazin trägt nur eine; diese muss es nach A-12 bringen. Die
Antworten der Konsole und die Meldung „Überlege nochmal.“ am Computer sieht nur, wer gedrückt bzw.
getippt hat.

**Aufgabenteilung:** Nach Schritt 4 kann eine Person F-04 übernehmen (Schritte 5 und 6) und die
andere A-12 (Schritte 7 bis 12); in A-12 lohnt es sich, Haufen und Station parallel zu Schloss und
Affixen zu erledigen. Teil 1 aus F-04 wird für das Schloss in A-12 gebraucht, Teil 2 aus A-12 für
die Schächte; die Gruppe muss also Wissen austauschen.

**Speichern:** Nur der Host speichert. Verlässt eine Person das Spiel, gibt der Haufen ihre Teile
und die Station ihr Magazin wieder heraus.

**Tracking:** Lehnt eine der beiden Personen das Tracking ab, wird nicht aufgezeichnet.

## 9. Optionales und Geheimnisse

### Papierkorb

![Nahansicht des Papierkorbs mit zerknüllten Zetteln und einem Ausschusswort](images/58-papierkorb.png)

*Abb. 58: Der Papierkorb. Fährt die Maus über einen Zettel, zeigt er ein Ausschusswort.*

Am Ende des Förderbands unter der Flexionsmaschine steht der Papierkorb (D): „Zerknüllte
Produktionszettel bis zum Rand.“ Fährt man mit der Maus über einen zerknüllten Zettel, zeigt er
eines der Ausschusswörter *verunter*, *größsts* oder *am vermutlichsten* („Noch mehr Ausschuss: … Die
Maschine spinnt also nicht erst seit heute.“). Mit einem Klick wirft man ihn aus dem Korb, oder man
zieht ihn beiseite. Unter den obersten drei Zetteln liegt ein gefaltetes Blatt; ein Klick entfaltet
die „MÄNGELMELDUNG F-04“: „Wiederholte Fehlzuordnung von Flexionssuffixen. Technische Überprüfung
dringend empfohlen.“ Sie landet als Indiz im Questlog und bleibt für alle entfaltet. Ohne Maus
wählen Tab oder die Pfeiltasten links und rechts einen Zettel oder das Blatt, die Leertaste wirft
den Zettel hinaus oder entfaltet das Blatt.

![Entfaltete Mängelmeldung F-04](images/59-maengelmeldung.png)

*Abb. 59: Die Mängelmeldung F-04 bestätigt, dass die Flexive falsch zugeordnet werden.*

Die Ausschusswörter passen zum Thema: *verunter* hängt Präfixe an eine Präposition, *größsts*
steigert doppelt, *am vermutlichsten* steigert ein Adverb.

### Bücher und Hamsterwitze

| Regal | Buch | Inhalt |
| --- | --- | --- |
| F-04 | Das grüne Buch | Satzlehre, nicht relevant |
| F-04 | Die drei Nullmorpheme und die verlorene Form | Krimi mit leeren Seiten |
| F-04 | Handbuch: Flexionsmaschine FL3-10-9001 | Pflicht, Schritt 5 |
| F-04 | Evidentia erzählt | Geschichten aus der Fabrik |
| F-04 | Morphemtypen und wo sie zu finden sind: Teil 1 | freie Morpheme, Schritt 7 |
| A-12 | Syntagma - Ein Grammatik-Abenteuer | Abenteuerroman über Satzglieder |
| A-12 | Morphemtypen und wo sie zu finden sind: Teil 2 | gebundene Morpheme, Schritt 9 |
| A-12 | 100 anspruchsvolle Hamsterwitze für den täglichen Gebrauch | Hamsterbuch |

![Hamsterbuch mit Witz Nummer 82 und der Titelseite](images/60-hamsterbuch.png)

*Abb. 60: Das Hamsterbuch schlägt bei jedem Öffnen einen zufälligen Witz auf, hier Nr. 82.*

Das Hamsterbuch schlägt bei jedem Öffnen einen zufälligen Witz auf. Ein Witz wiederholt sich erst,
wenn alle 100 gezeigt wurden. Mit dem Pfeil „>“ blättert man zum Inhaltsverzeichnis mit sechs
Kapiteln (Intellektuelle Hamsterwitze; Büro und Berufsleben; Trockener Humor und feine Ironie;
Literarische und kulturelle Hamsterwitze; Schlagfertige Hamstersprüche für jeden Tag; Besonders
raffinierte Hamsterwitze); ein Klick auf ein Kapitel springt dorthin. Die letzte Seite ist die
„Hamsterweisheit des Tages“. Sind alle acht Bücher aufgeschlagen, gibt es das versteckte
Achievement „Leseratte“.

### Schokoriegel

![Meldung am Snackautomaten: Fach B4, kein Geld](images/61-snackautomat.png)

*Abb. 61: Der Snackautomat im Flur. Der Riegel in Fach B4 startet die Nebenquest.*

Am Westende des Flurs steht ein Snackautomat (E). Die kleine Nebenquest ist versteckt und für den
Hauptweg nicht nötig. Sie erscheint erst im Questlog (Tab „Schokoriegel“), wenn man den Automaten
zum ersten Mal benutzt.

![Ausschnitt mit dem Flur oben und darunter Personalküche, Lager und WC; im Lager liegt ein Schlüssel neben den Kisten](images/62-lager-kueche.png)

*Abb. 62: Oben links im Flur der Snackautomat (E), darunter die Personalküche mit dem Geldschein unter dem Tisch (H), daneben das Lager mit dem Spindschlüssel neben den Kisten (G), rechts das WC.*

![Debug-Ansicht desselben Ausschnitts mit grünen Rahmen und cyanfarbenen Kreisen um Snackautomat, Schlüssel und Geldschein](images/63-lager-kueche-debug.png)

*Abb. 63: Debug-Ansicht (im normalen Spiel nicht sichtbar): Grüne Rahmen (Bildfläche) und cyanfarbene Kreise (Reichweite) machen die kleinen Gegenstände sichtbar, den Spindschlüssel im Lager und den Geldschein unter dem Küchentisch. Rote Rahmen zeigen feste (blockierende) Kollider, weiße durchlässige. Orange Punkte markieren die Position der Objekte, gelbe Striche mit Querstrich am Ende daran die Blickrichtung, blaue Punkte den abweichenden Mittelpunkt, von dem aus die Reichweite gemessen wird; grüne Namen benennen Punkte aus der Leveldatei.*

1. **Automat:** „Fach B4: dein Lieblingsschokoriegel. Du klopfst deine Taschen ab. Kein Geld. Laut
   Aufkleber nimmt der Automat ohnehin nur Scheine.“
2. **Schichtleitung (A):** Im Gespräch gibt es jetzt neben „Wie komme ich weiter?“ die Frage
   „Kannst du mir Geld für den Snackautomaten leihen?“. Ihr Portemonnaie liegt im Spind, der
   Schlüssel vermutlich im Lager; aufschließen kann nur der Hausmeister, dessen Werkzeugwagen
   zuletzt in F-04 stand.
3. **Lager:** Am Werkzeugwagen in F-04 (F) klebt die Durchwahl 66. Am Telefon im Kontrollraum (B)
   wählt man 66, und der Hausmeister schließt aus der Ferne auf („Das Lager? Moment ... so, ist
   offen. Und nichts kaputt machen.“). Ruft man ihn an, bevor man die Schichtleitung um Geld gebeten
   hat, fragt er nur „Wer schickt Sie denn?“, und die Tür bleibt zu.
4. **Spindschlüssel:** liegt im Lager (G) neben den Kisten.
5. **Schichtleitung:** Man gibt ihr den Schlüssel zurück („Ich habe deinen Spindschlüssel
   gefunden.“). Das Portemonnaie ist leer, aber sie schließt die Personalküche auf.
6. **Geldschein:** liegt in der Küche (H) unter dem Tisch neben einem Zettel „Kaffeekasse. Nur für
   Notfälle.“
7. **Automat:** Er frisst den Schein, und der Riegel bleibt schräg an der Scheibe hängen. Die
   Nebenquest ist damit erledigt („Der Automat hat den Schein gefressen, der Riegel klemmt. Es war
   gut gemeint.“), und es gibt das versteckte Achievement „Klemmt“.

![Snackautomat mit der Meldung, dass der Riegel hängen bleibt, und der Achievement-Meldung Klemmt](images/64-klemmt.png)

*Abb. 64: Der Automat frisst den Schein, der Riegel klemmt.*

Schlüssel und Geldschein gehören dem ganzen Team: Wer sie zuerst aufhebt, nimmt sie für alle aus
dem Level. Alle Schritte werden gespeichert. Danach meldet der Automat nur noch „Der Riegel hängt
immer noch schräg in Fach B4. So nah.“

### Telefonnummern

![Telefon mit Ziffernblock, Mailbox-Lampe und dem Zettel Wichtige Durchwahlen](images/65-mailbox.png)

*Abb. 65: Das Telefon mit dem Zettel „Wichtige Durchwahlen“, hier beim Abhören der Mailbox (99).*

Das Telefon steht auf dem Tisch im Kontrollraum (B). Man wählt über den Ziffernblock und drückt den
grünen Hörer; der rote Hörer legt auf und löscht die Ziffern. Die Ansage erscheint auf dem
Bildschirm unter dem Telefon, danach kann man gleich die nächste Nummer wählen; ein weiterer Druck
auf den grünen Hörer wählt dieselbe Nummer noch einmal. Die Ziffern lassen sich auch tippen (Enter
wählt, die Rücktaste löscht). Über dem Telefon steht ein Ausrufezeichen, bis die Mailbox abgehört
ist.

| Nummer | Fundort | Ergebnis |
| --- | --- | --- |
| 99 | Zettel am Telefon | Mailbox: „Sie haben eine neue Nachricht. Erste neue Nachricht, empfangen um 13:31: Wuuuuuuh, wuuuuuh, wuuuuuh, wuuuuuh.“ Danach „Sie haben keine neuen Nachrichten.“ |
| 42 | Zettel am Telefon, Steuerungsdialog, Schichtleitung | Technik-Hotline mit gestuften Hinweisen |
| 11 | Zettel am Telefon | „Tuuut ... tuuut ... tuuut ... Beim Wachschutz am Eingang nimmt niemand ab.“ |
| 17 | Schichtplan auf dem Tisch | „Tuuut ... tuuut ... tuuut ... Wer auch immer Rosi ist: Sie nimmt nicht ab.“ |
| 0172 1717 4711 0815 1717 | Zettel am Telefon (Rosi, Handy) | wie 17 |
| 133, 204 | Fehlercodes am Computer | Bandansage: „Fehler … ist keine Durchwahl. Bei Störungen wenden Sie sich bitte an die Technik-Hotline, Durchwahl 42.“ |
| 66 | Werkzeugwagen des Hausmeisters in F-04 | Hausmeister: schließt das Lager auf, sobald man die Schichtleitung um Geld gebeten hat; danach „Das Lager ist doch offen. Ich mache jetzt Pause.“ |
| 555 6273 | nirgends | Bandansage der „555-NASE“ (die Nummer auf den Buchstabentasten, Anspielung auf die Serie King of Queens) |
| jede andere | | „FALSCH“ und „Kein Anschluss unter dieser Nummer.“ |

Anrufe beim Wachschutz (11) und bei Rosi (17 oder Handy) ergeben das versteckte Achievement
„Niemand zu Hause“, die Nummer 5556273 das versteckte Achievement „555-Nase“.

### Weitere Kleinigkeiten

- **Plakate:** vier im Kontrollraum (Gepäck, Sommerfest, „Sicherheit beginnt bei dir“, Einstempeln
  für die Abteilung gebundene Morpheme), zwei in F-04 („Konjugieren, deklinieren, komparieren: Wir
  bringen alles in Form.“ und „ACHTUNG: Wortbildungsmorpheme haben in der Flexionsstraße nichts
  verloren!“), eines in A-12 („WARNHINWEIS: Morpheme sind nicht genießbar! Bitte nicht essen!“). Ein
  Klick zeigt das Plakat groß. Das linke Plakat in F-04 hängt an der Rückwand links neben dem Schild
  „Seit 1785“, über der Lücke zwischen den Kisten „ADJ“ und „NOMEN“. Sind alle sieben gelesen,
  gibt es das versteckte Achievement „Aushangkundig“.
- **Topfpflanzen:** je eine im Kontrollraum, im Flur und in F-04. Die im Flur und in F-04 sagen
  „Eine Topfpflanze. Was hast du erwartet?“, die im Kontrollraum „Die Erde ist staubtrocken. Wann
  die wohl zuletzt gegossen wurde?“ Alle drei ergeben das versteckte Achievement „Was hast du
  erwartet?“.
- **Ausgangstür:** im kleinen Vorraum unter dem Eingang; dahinter ist draußen etwas Grün zu sehen.
  Die Tür geht nie auf: „Ich kann die Fabrik doch nicht im Stich lassen. Außerdem fährt der Bus erst
  später.“
- **Förderband in F-04:** „Lauter Ausschuss auf dem Band: du schreiben, Gemäuse, undes,
  zerkleinst.“ Die vier Wortformen lassen sich einzeln ansehen und kommen als Indiz ins Questlog.
- **Schichtuhr im Flur (I):** „Die Produktion steht seit 13:37 Uhr still. Die Uhr zählt bis zum
  automatischen Totalstopp herunter.“ Die Nahansicht zeigt die verbleibende Zeit.
- **Schichtplan auf dem Tisch:** nennt Rosi mit Durchwahl 17 und „Vertretung kommt (hoffentlich)“.
- **Dinge ohne Funktion, die oft für Rätsel gehalten werden:** Warnschild am Eingang, Kaffeetasse,
  Hinweisschild zur Videoüberwachung (ohne Kamera), Schild „Seit 1785“ in F-04, Kaffeemaschine in
  der Küche (nennt die aktuelle Uhrzeit), Waschbecken, Spiegel und die blaue Tonne als Toilette im
  WC, Murmeltier-Bild und leere Kisten („Präfixe - zerbrechlich!“) in A-12, die Bücher ohne
  Funktion, der Hebel von A-12 nach der Reparatur („Klack. Klack. Passiert ist trotzdem nichts.“)
  und die Knöpfe der Konsole nach dem Alarm. Die Zahlen 13:31, 13:36, 13:37 und 1785 sind keine
  Codes.

### Achievements

![Achievement-Übersicht im Hauptmenü mit 9 von 16 freigeschalteten Achievements](images/66-achievements.png)

*Abb. 66: Die Achievements im Hauptmenü. Versteckte zeigen Name und Beschreibung erst nach dem Freischalten.*

Die Achievements sind im Hauptmenü unter „Achievements“ zu sehen („… / 16 freigeschaltet“). Bei
versteckten Achievements steht dort „Verstecktes Achievement“ und „Schalte dieses Achievement frei,
um es aufzudecken.“, bis sie freigeschaltet sind.

| Name | Bedingung | Hinweis (Beschreibung im Spiel) |
| --- | --- | --- |
| Wuuuuuuh-o, wuuuuuh-o | Alarm an der Konsole ausschalten (Schritt 2) | „Alarm ausgeschaltet. Endlich.“ |
| Unter Strom | Sicherungsbox verkabeln (Schritt 4) | „Verkabele die Sicherungsbox im Kontrollraum, damit die Tür zum Flur wieder Strom hat.“ |
| Kistenweise Wortarten | Wortarten-Kisten richtig sortieren (Schritt 6) | „Sortiere alle flektierbaren Wörter in die passenden Kisten.“ |
| Marie Kondo wäre stolz auf dich | A-12 mit dem Hebel neu starten (Schritt 12) | „Alles ist richtig wegsortiert.“ |
| Kombinatorisch 1A! | alle drei Zirkumfixe montieren (Schritt 11) | „Endlich kann es wieder begierige Hamster, gelesene Bücher und Gebirge geben!“ |
| In Form gebracht | Flexionsmaschine reparieren (Schritt 13) | „Repariere die Flexionsmaschine FL3-10-9001.“ |
| All systems nominal | Produktion neu starten (Schritt 14) | „Starte die Produktion der Morph & Co. KG neu.“ |
| Schnitt sitzt (versteckt) | Affixe in A-12 beim ersten „Prüfen“ richtig (Schritt 8) | „Zerlege und sortiere alle Affixe in A-12 im ersten Versuch richtig.“ |
| Was hast du erwartet? (versteckt) | alle drei Topfpflanzen untersuchen | „Untersuche alle Topfpflanzen der Fabrik.“ |
| Hnnnnnnnnnng (versteckt) | fünfmal am klemmenden Hebel ziehen, solange Schächte oder Magazin fehlen | „Ziehe fünfmal am festsitzenden Hebel der Affix-Sortieranlage.“ |
| Niemand zu Hause (versteckt) | Wachschutz (11) und Rosi (17 oder Handy) anrufen | „Versuche, den Wachschutz und Rosi zu erreichen.“ |
| Aushangkundig (versteckt) | alle sieben Plakate lesen | „Lies alle Plakate in der Fabrik.“ |
| Leseratte (versteckt) | alle acht Bücher in den Regalen aufschlagen | „Schlage jedes Buch in den Regalen der Fabrik auf.“ |
| Klemmt (versteckt) | Schokoriegel im Snackautomaten bezahlen | „Bezahle den Schokoriegel im Snackautomaten.“ |
| 555-Nase (versteckt) | 5556273 am Telefon wählen | „Rufe eine ganz bestimmte Nase an.“ |
| Mitarbeitende des Monats | alle anderen Achievements freischalten | „Schalte alle anderen Errungenschaften der Morph & Co. KG frei.“ |

## 10. Ende des Spiels

**Erfolg:** Nach dem Terminal (Schritt 14) erlischt der Bildschirm, und es laufen die
Abschlusstexte, auch für eine Person, die nicht am Computer steht:

1. „Der Bildschirm erlischt. Mit einem lauten BRRRRRRRR, das irgendwie seltsam dankbar klingt,
   springt im Nebenraum die Flexionsmaschine wieder an.“
2. „Geschafft! Die Produktion der Morph & Co. KG kann weiterlaufen. Doch wie kam es eigentlich zu
   dem Vorfall? War es Sabotage? Ein Materialfehler? Unglückliche Zufälle? Das muss bis zum nächsten
   Abenteuer offen bleiben ...“
3. „Danke fürs Spielen!“

![Erste Seite des Abschlusstexts: Der Bildschirm erlischt, die Flexionsmaschine springt wieder an](images/67-ende.png)

*Abb. 67: Die erste Seite des Abschlusstexts.*

Danach folgt der Abspann. Mit Tracking-Einwilligung kommt anschließend die Nachbefragung. Der
Spielstand wird gelöscht; ein neues Spiel beginnt wieder mit „Schicht beginnen“.

![Abspann mit den Credits des Raums](images/68-credits.png)

*Abb. 68: Der Abspann.*

**Zeitablauf:** Nach 60 Minuten aktiver Spielzeit greift der automatische Totalstopp. Die Texte
lauten „Ein langer Piepton hallt durch die Halle. Auf der Anzeige steht: AUTOMATISCHER TOTALSTOPP.
Eine Maschine nach der anderen verstummt.“, dann „Ohne neue Wörter bricht die Kommunikation
zusammen. … Vielleicht hat die nächste Schicht mehr Glück ...“ und „Schicht gescheitert“. Es folgen
Abspann und, mit Einwilligung, die Nachbefragung. Auch hier wird der Spielstand gelöscht; ein
Spielstand, dessen Stunde abgelaufen ist, wird nicht mehr angeboten.

**Neustart/Fortsetzen:** Bricht das Spiel vorher ab, bietet das Hauptmenü „Fortsetzen“ an; es geht
mit der gespeicherten Restzeit weiter, ohne Intro. „Schicht beginnen“ fragt dann „Das vorhandene
Savegame wird überschrieben. Möchtest du fortfahren?“

## 11. Hinweise für Lehrende

### Spickzettel

| Schritt | Lösung |
| --- | --- |
| 1 Spind und Lesegerät | Karte aus dem Spind, in 0,3 bis 1,2 s ganz durchziehen |
| 2 Konsole | „Nerviger Alarmton“ |
| 3 Computer | Bildschirmschoner wegklicken, „[ANLAGENSTATUS]“ lesen |
| 4 Sicherungsbox | jedes Kabel in die gleich beschriftete Buchse |
| 5 Regal F-04 | „Handbuch: Flexionsmaschine FL3-10-9001“ lesen; Teil 1 mitnehmen |
| 6 Kisten | Ein → Artikel; Hamster, Törtchen → Nomen; kommt, sind, gewesen, schmecken → Verben; spät, Grüne, lecker, gut → Adjektive; diese → Pronomina; immer, zu, äußerst, und liegen lassen |
| 7 Schloss | 8 |
| 8 Affixe | un, be → Präfixe; bar, ung, ten → Suffixe; ge + et → Zirkumfixe; auf, Schornstein, Hamster → Kein Affix |
| 9 Schächte | un, be, bar, ung → Wortbildung; ten, ge…et → Flexion |
| 10 Haufen | Krimskrams wegklicken, sechs Teile einstecken |
| 11 Station | ge + e, be + ig, ge + en (vorderes Teil links) |
| 12 Hebel | Magazin einsetzen, Hebel ganz nach unten, unten loslassen |
| 13 Flexionsmaschine | benutzen |
| 14 Neustart | 4 |

### Häufige Hänger

| Woran Studierende hängen | Woran man es erkennt | Was man sagen kann, ohne die Lösung zu verraten |
| --- | --- | --- |
| Karte zu schnell oder zu langsam | Meldungen „Zu schnell“ bzw. „Zu langsam“ | „Zieht so, als würdet ihr eine echte Karte durchziehen: gleichmäßig, etwa eine halbe Sekunde.“ |
| Alarm bleibt an, Gruppe geht trotzdem weiter | Schichtleitung und Hotline reden nur vom Alarm, der Computer bleibt gesperrt | „Was sagt die Konsole?“ |
| Kisten: Adjektive in adverbialer oder prädikativer Stellung bleiben liegen | „flektierbar, aber noch auf dem Tisch“ ist größer als 0 | „Fragt nach der Wortart, nicht nach der Rolle im Satz. Lässt sich das Wort steigern?“ |
| Kisten: „zu“, „immer“, „äußerst“ oder „und“ in einer Kiste | „In einer falschen Kiste“ ist größer als 0 | „Kann man das Wort beugen? Wenn nicht, braucht es keine Kiste.“ |
| Schloss: 9 statt 8 | Anzeige „FAST“ | „Lest die Frage noch einmal genau.“ |
| Schloss: Buch nicht gefunden | Gruppe ist in A-12, Teil 1 fehlt im Inventar | „Die Frage verweist auf ein Buch. Welche Regale habt ihr schon durchsucht?“ |
| Affixe: Schornstein, Hamster oder auf bleiben liegen oder werden zerschnitten in Präfix/Suffix gelegt | „Richtig bearbeitet: 4 von 7“ o. ä. | „Hat jedes Wort ein Affix? Wofür ist das Fach ‚Kein Affix‘ da?“ |
| Affixe: geregnet als Präfix plus Suffix | geregnet „noch falsch“ | „Was wäre geregn-et ohne ge- oder ge-regn ohne -et?“ |
| Schächte: Wortbildung und Flexion verwechselt | „Nicht im richtigen Schacht“ | „Entsteht ein neues Wort oder eine neue Form desselben Wortes?“ (Teil 2 im Regal von A-12) |
| Hebel klemmt | Hebel gibt nur ein Stück nach, Display zeigt FEHLER 204 | „Was steht auf dem Display von A-12?“ |
| Hebel springt zurück | „Abgebrochen. Hebel ganz nach unten ziehen.“ | „Erst ganz unten loslassen.“ |
| Magazin fehlt, obwohl die Zirkumfixe montiert sind | Display „Magazin einsetzen.“ | „Wer von euch trägt das Magazin?“ |
| Station: Teile passen nicht | „Diese beiden Teile passen nicht zusammen.“ | „Welches Teil steht im Wort vorn, welches hinten? Denkt an Beispielwörter.“ |
| Flexionsmaschine springt nicht an | Meldung „Die Wortarten stimmen jetzt …“ oder „Die Affixe stimmen jetzt …“ | „Was meldet die Maschine, was fehlt noch?“ |
| Sicherheitsfrage: 3 statt 4 | „Überlege nochmal.“ | „Zerlegt das Wort ganz: Was steht vorn, was hinten, was dazwischen?“ |

In jedem dieser Fälle hilft auch der Verweis auf die Hotline (42); die ersten beiden Stufen verraten
die Lösung nicht.

### Zeitbedarf

Schätzung, nicht gemessen; Gruppen mit Vorwissen in Morphologie sind schneller.

| Abschnitt | Minuten (Schätzung) |
| --- | --- |
| Intro, Schritte 1 bis 4 | 5 bis 10 |
| F-04, Schritte 5 und 6 | 8 bis 12 |
| A-12, Schritte 7 bis 12 | 15 bis 25 |
| Schritte 13 und 14 | 3 bis 5 |
| Gesamt | etwa 35 bis 55 von 60 |
| Optionales (Nebenquest, Achievements) | zusätzlich 10 bis 20 |

Zu zweit ist die Gruppe in den Hallen schneller, wenn sie sich aufteilt. Die Nebenquest kostet
Spielzeit; Gruppen, die knapp liegen, sollten sie auslassen.

### Technische Probleme

- **Spiel hängt oder wurde geschlossen:** Spiel neu starten und im Hauptmenü „Fortsetzen“ wählen.
  Gespeichert wird nach jedem Fortschritt; die verbrauchte Zeit bleibt verbraucht. Zirkumfix-Teile
  und Magazin werden nicht gespeichert: Nach dem Laden gibt der Haufen die noch fehlenden Teile
  erneut heraus und die Station das Magazin. Bücher bekommen alle Spielenden zurück.
- **„Fortsetzen“ fehlt:** Es gibt keinen Spielstand, die Stunde war abgelaufen, oder das Spiel
  wurde aus einem anderen Ordner gestartet (der Spielstand `morph-co-save.json` liegt im
  Startordner).
- **Verbindung:** „Verbindung zum Server getrennt.“ bedeutet, dass der Host das Spiel beendet hat
  oder das Netz weg ist. Die zweite Person kann über „Spiel beitreten“ wieder dazukommen, solange
  der Host läuft. „Port … ist belegt. Läuft noch ein anderes Spiel? Beende es und versuche es
  erneut.“ erscheint, wenn auf dem Rechner noch ein Spiel läuft. Der Spielername darf nicht leer
  sein und kein „_“ enthalten.
- **Inventar voll:** Teile bleiben im Haufen, das Magazin bleibt an der Station. Einen Gegenstand
  ablegen (Q) und es erneut versuchen.
- **Falsche Sprache:** „Einstellungen“ → „Sprache“.
- **Ton:** Lautstärken unter „Einstellungen“; dort auch „Effekte reduzieren“.
- **Tracking zurücknehmen:** „Einstellungen“ → „Datenschutz“ („Tracking aktivieren/deaktivieren“,
  „Lokale Daten löschen“).

Einige Abbildungen zeigen zusätzlich die Debug-Anzeige des Spiels, die man in einem mit
`./gradlew :game:runMorphCo --args=--debug` gestarteten Spiel mit F3 einschaltet: Cyanfarbene
Kreise zeigen, wie nah man an ein Objekt heran muss, grüne Rahmen seine Bildfläche, rote und weiße
Rahmen seinen festen beziehungsweise durchlässigen Kollider. So lässt sich Studierenden zeigen, wo sie stehen müssen und wo kleine Gegenstände
liegen; im normalen Spiel ist die Anzeige nicht zu sehen.

Das Handout „Morphemtypen und wo sie zu finden sind“ (Inhalt von Teil 1 und Teil 2) liegt als PDF
im Konzeptordner: [Handout_Morphemtypen.pdf](../../room_concepts/morph_co/Handout_Morphemtypen.pdf).
Das Raumkonzept steht in [morph_co_concept.md](../../room_concepts/morph_co/morph_co_concept.md).

## Anhang

### Anzeigen der Affix-Sortieranlage

Das Display in der Nahansicht von A-12 zeigt immer den nächsten Schritt.

| Display | Zustand | Nächster Schritt |
| --- | --- | --- |
| FEHLER 204: „Sortierfehler. Manuelle Inspektion erforderlich. Wartungsklappe öffnen.“ | Schloss zu | Schloss öffnen (Schritt 7) |
| FEHLER 204: „Sortierung blockiert. Affixe manuell sortieren.“ | Schloss offen | Wartungsklappe anklicken (Schritt 8) |
| FEHLER 204: „Affixe sortiert. Eingabeschächte befüllen.“ | Affixe sortiert | Wartungsklappe anklicken (Schritt 9) |
| FEHLER 204: „Zirkumfix-Magazin fehlt. Zirkumfixe montieren.“ | Schächte befüllt, Zirkumfixe fehlen | Schritte 10 und 11 |
| FEHLER 204: „Zirkumfix-Magazin fehlt. Magazin einsetzen.“ | Schächte befüllt, Magazin montiert, nicht eingesetzt | Magazin in A-12 einsetzen (Schritt 12) |
| NEUSTART ERFORDERLICH: „Hebel ganz nach unten ziehen, erst unten loslassen.“ | Schächte und Magazin fertig | Hebel ziehen (Schritt 12) |
| STATUS: OK | repariert | Flexionsmaschine (Schritt 13) |

### Statuszeilen am Computer

| Anlage | mögliche Zeilen im Tab „[ANLAGENSTATUS]“ |
| --- | --- |
| F-04 | „F-04 FLEXIONSSTRASSE - FEHLER 133: Flexionsparadigma inkonsistent. Manuelle Inspektion erforderlich.“; nach Schritt 13 „F-04 FLEXIONSSTRASSE - STATUS: O.K.“ |
| A-12 | „A-12 AFFIX-SORTIERANLAGE - FEHLER 204: Unzulässiger Morphemtyp im Materialmagazin. Manuelle Inspektion erforderlich.“; nach den Schächten ohne Zirkumfixe „… FEHLER 204: Zirkumfix-Magazin fehlt. Zirkumfixe montieren.“ bzw. „… Magazin einsetzen.“; mit allem „A-12 AFFIX-SORTIERANLAGE - NEUSTART ERFORDERLICH: Hebel an der Anlage betätigen.“; nach Schritt 12 „A-12 AFFIX-SORTIERANLAGE - STATUS: O.K.“ |
| Tür zum Flur | „TÜRSTEUERUNG FLUR - FEHLER: Keine Spannung. Leitsystem auf Notstrom. Sicherungsbox im Kontrollraum prüfen.“; nach Schritt 4 „TÜRSTEUERUNG FLUR - STATUS: O.K.“ |
| K-03, Z-01 | immer „K-03 KOMPOSITIONSANLAGE - STATUS: O.K.“ und „Z-01 IC-ZERLEGEANLAGE - STATUS: O.K.“ |

Das Wanddisplay in A-12 zeigt dieselbe Zeile für A-12, das Wanddisplay in F-04 „FEHLER 133“ bzw.
nach der Reparatur „OK“.
