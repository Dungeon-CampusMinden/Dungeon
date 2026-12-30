# Lösungsbuch: Das Erbe der Seelenweber

> Spoilerwarnung: Dieses Buch verrät alle Lösungen des Escape Rooms „Das Erbe der Seelenweber“. Es
> richtet sich an Lehrende und Betreuende, die eine Gruppe begleiten, und an Spielende, die ohne
> Hilfe nicht weiterkommen. Stand: Dezember 2026.

![Die Schmiede von Valerius mit dem Steingolem Nox unten in der Mitte und der Spielfigur daneben](images/01-titel.png)
*Abb. 1: Die Schmiede zu Beginn. Nox steht unten in der Mitte, daneben die Spielfigur. Oben links liegen die Essenzkiste und eine blaue Rune, oben rechts die Gefäßkiste, rechts der Bindungsplan, unten links Valerius' Brief.*

## Inhalt

-   [1. Steckbrief](#1-steckbrief)
-   [2. Die Geschichte in Kürze](#2-die-geschichte-in-kürze)
-   [3. Übersichtskarte](#3-übersichtskarte)
-   [4. Ablauf auf einen Blick](#4-ablauf-auf-einen-blick)
-   [5. Bedienung](#5-bedienung)
-   [6. Hilfesystem](#6-hilfesystem)
-   [7. Lösungsweg Schritt für Schritt](#7-lösungsweg-schritt-für-schritt)
    -   [Schritt 1: Valerius' Brief lesen](#schritt-1-valerius-brief-lesen)
    -   [Schritt 2: Die Werkstattkisten öffnen](#schritt-2-die-werkstattkisten-öffnen)
    -   [Schritt 3: Den Bindungsplan lesen](#schritt-3-den-bindungsplan-lesen)
    -   [Schritt 4: Gefäße zuordnen](#schritt-4-gefäße-zuordnen)
    -   [Schritt 5: Essenzen einsetzen](#schritt-5-essenzen-einsetzen)
    -   [Schritt 6: Nox aktivieren](#schritt-6-nox-aktivieren)
    -   [Schritt 7: Runenarchiv, Kellersteuerung und Sehstein](#schritt-7-runenarchiv-kellersteuerung-und-sehstein)
    -   [Schritt 8: Räumauftrag 1, Förderbahn](#schritt-8-räumauftrag-1-förderbahn)
    -   [Schritt 9: Räumauftrag 2, Pumpenzugang](#schritt-9-räumauftrag-2-pumpenzugang)
    -   [Schritt 10: Räumauftrag 3, Kettenzug](#schritt-10-räumauftrag-3-kettenzug)
    -   [Schritt 11: Räumauftrag 4, Kühlkanal](#schritt-11-räumauftrag-4-kühlkanal)
    -   [Schritt 12: Räumauftrag 5, Torwinde](#schritt-12-räumauftrag-5-torwinde)
    -   [Schritt 13: Das Werkstattprogramm kürzen](#schritt-13-das-werkstattprogramm-kürzen)
    -   [Schritt 14: Das Labyrinth der Entscheidungen](#schritt-14-das-labyrinth-der-entscheidungen)
    -   [Schritt 15: Die Opfergabe am Herzfeuer](#schritt-15-die-opfergabe-am-herzfeuer)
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
    -   [A. Alle 24 Schleifenrunen](#a-alle-24-schleifenrunen)
    -   [B. Die sechs Entscheidungsrunen](#b-die-sechs-entscheidungsrunen)
    -   [C. Valerius' Originalprogramm](#c-valerius-originalprogramm)
    -   [D. Die Lösung der Hilfe in Akt III](#d-die-lösung-der-hilfe-in-akt-iii)
    -   [E. Ein zweiter Lösungsweg für Akt III](#e-ein-zweiter-lösungsweg-für-akt-iii)
    -   [F. Weitere Dokumente](#f-weitere-dokumente)

## 1. Steckbrief

| Merkmal | Angabe |
| --- | --- |
| Fach/Thema | Informatik, erstes Semester, Einführung in die Programmierung mit Java |
| Lernziele | Variablen und Datentypen (`int`, `double`, `String`, `char`, `boolean`), Schleifen (`while`, `do-while`, `for`), Methoden mit Parametern und Rückgabewerten, Verzweigungen mit `WENN`/`SONST`, `UND`, `ODER` |
| Zielgruppe | Studierende nach der ersten Programmiervorlesung, zur Vertiefung oder im Selbststudium |
| Spielerzahl | 1 oder 2, kooperativ (Mehrspieler siehe [Abschnitt 8](#8-mehrspieler)) |
| Dauer/Zeitlimit | kein Zeitlimit; geplant sind etwa 60 bis 65 Minuten, durch Spieltests noch nicht bestätigt |
| Sprache(n) | Deutsch (Standard); Englisch über Hauptmenü > Einstellungen > Sprache |
| Start | Release von `https://github.com/Dungeon-CampusMinden/Dungeon/releases?q=Seelenweber`: unter Windows `Soulweaver-win-x86_64.zip` entpacken und `Soulweaver/Soulweaver.exe` starten, unter Linux `Soulweaver-linux-x86_64.tar.gz` entpacken und `Soulweaver/bin/Soulweaver` starten (beide Pakete bringen Java mit), auf anderen Systemen `java -jar Soulweaver.jar` mit JDK 25; aus dem Repository mit `./gradlew :game:runSoulweaver` |
| Speichern/Fortsetzen | automatisch zu Beginn der Akte II, III und IV in `soulweaver-save.json` auf dem Rechner des Hosts; „Fortsetzen“ im Hauptmenü lädt diesen Stand |
| Tracking | nur mit Einwilligung; mit Einwilligung kommen ein Fragebogen vor und einer nach dem Spiel dazu |

## 2. Die Geschichte in Kürze

Die Gruppe steht in der verlassenen Schmiede von Aethelgard. Meister Valerius ist zum Herzfeuer
aufgebrochen und nicht zurückgekehrt. In seinem Brief steht, dass der zweite Ausgang klemmt: Schutt
blockiert die Torwinde im Keller, und aus den Leitungen tritt heißer Dampf. Für solche Arbeiten hat
Valerius den Steingolem Nox gebaut, doch dessen Seelenbindung ist erloschen.

Im ersten Akt stellt die Gruppe die Seelenbindung wieder her: Jede Eigenschaft von Nox braucht ein
passendes Gefäß und den richtigen Wert. Im zweiten Akt steuert sie Nox aus dem Archiv durch den
Keller, den nur er betreten kann. Seine Steuerprogramme sind Schleifenrunen. Beim letzten Auftrag
gibt die verrostete Halterung der Torwinde nach, und der Weg führt stattdessen durch Valerius'
Werkstatt. Dort muss die Gruppe im dritten Akt ein zu langes Programm mit Methoden kürzen. Im
vierten Akt reitet sie auf Nox durch das Labyrinth der Entscheidungen und wertet an sechs
Kreuzungen Bedingungen aus. Am Herzfeuer bringt sie die Kristalle als Opfergabe dar.

![Schwarzes Bild mit dem Text Aethelgard und dem Untertitel zur Schmiede des Meisters Valerius](images/02-intro.png)
*Abb. 2: Der Vorspann vor dem ersten Akt.*

## 3. Übersichtskarte

![Übersichtskarte aller Bereiche mit gelben Nummern von 1 bis 15](images/03-uebersichtskarte.png)
*Abb. 3: Die Spielwelt von unten nach oben: Schmiede, Archiv mit Schleuse, Werkstattgang und Labyrinth. Rechts im Einschub der Keller, den nur Nox betritt. Die gelben Nummern entsprechen der Tabelle darunter; Norden ist oben.*

| Nr. | Ort | Station/Rätsel | braucht | ergibt |
| --- | --- | --- | --- | --- |
| 1 | Schmiede, unten links | Valerius' Brief | – | Ziel der Geschichte |
| 2 | Schmiede, oben links und oben rechts | Essenzkiste und Gefäßkiste | – | Essenzfach und Gefäßvorrat an der Seelenwerkbank |
| 3 | Schmiede, rechts | Bindungsplan | – | Name und Wert jeder Eigenschaft |
| 4 | Schmiede, Nox | Gefäße zuordnen | 2 (Gefäßkiste) | sechs Gefäße in der Bindung |
| 5 | Schmiede, Nox | Essenzen einsetzen | 2 (Essenzkiste), 3, Gefäß in der Fassung | vollständige Seelenbindung |
| 6 | Schmiede, Nox | Nox aktivieren | 5 | Durchbruch ins Archiv, Nox im Keller |
| 7 | Archiv | Runen sammeln, Kellersteuerung, Sehstein | 6 | Steuerprogramme für Nox |
| 8 | Keller | Räumauftrag 1 (Förderbahn) | Rune #3 | Arbeitsposition 2 |
| 9 | Keller | Räumauftrag 2 (Pumpenzugang) | Rune #4 | Arbeitsposition 3 |
| 10 | Keller | Räumauftrag 3 (Kettenzug) | Rune #7 | Arbeitsposition 4 |
| 11 | Keller | Räumauftrag 4 (Kühlkanal) | Rune #11 | Arbeitsposition 5 |
| 12 | Keller | Räumauftrag 5 (Torwinde) | Rune #15 | Winde zerstört, Weg zur Werkstatt offen |
| 13 | Werkstattgang | Methodenwerkstatt | 12 | Nebenausgang offen |
| 14 | Labyrinth | sechs Entscheidungsrunen | 13 | Herzfeuer erreicht |
| 15 | Labyrinth, oben | Opfergabe am Herzfeuer | 14 | Ende des Spiels |

Die Spielwelt ist ein zusammenhängender Weg nach Norden. Die Schmiede liegt unten links, östlich
davon das Archiv. Der Durchgang zwischen beiden ist anfangs verschüttet; Nox bricht ihn bei seiner
Aktivierung auf. Rechts im Archiv liegt die Schleuse zum Keller. Nach dem fünften Räumauftrag öffnet
sich im Norden des Archivs das Tor zum Werkstattgang, an dessen Ende das Labyrinth beginnt. Der
Keller ist ein eigener Bereich, den die Spielenden nur über die Kellersteuerung und den Sehstein
sehen.

## 4. Ablauf auf einen Blick

| Schritt | Station | braucht | schaltet frei | parallel möglich zu |
| --- | --- | --- | --- | --- |
| 1 | Valerius' Brief | – | – (nur Geschichte) | 2–5 |
| 2 | Werkstattkisten | – | Gefäßvorrat und Essenzfach | 1, 3 |
| 3 | Bindungsplan | – | Werte für Schritt 5 | 1, 2, 4 |
| 4 | Gefäße zuordnen | Gefäßkiste offen | Fassungen für die Essenzen | 3, 5 |
| 5 | Essenzen einsetzen | Essenzkiste offen, Gefäß in der Fassung | Aktivieren | 4 |
| 6 | Nox aktivieren | 4 und 5 vollständig | Archiv, Akt II | – |
| 7 | Runen, Kellersteuerung, Sehstein | 6 (Runen schon ab Akt I) | Steuerprogramme | 8–12 |
| 8 | Räumauftrag 1 | passende Rune | Räumauftrag 2 | Runen sammeln |
| 9 | Räumauftrag 2 | 8 | Räumauftrag 3 | Runen sammeln |
| 10 | Räumauftrag 3 | 9 | Räumauftrag 4 | Runen sammeln |
| 11 | Räumauftrag 4 | 10 | Räumauftrag 5 | Runen sammeln |
| 12 | Räumauftrag 5 | 11 | Werkstatt, Akt III | Runen sammeln |
| 13 | Werkstattprogramm kürzen | 12 | Nebenausgang, Akt IV | – |
| 14 | Labyrinth | 13 | Herzfeuer | – |
| 15 | Opfergabe | 14 | Abspann | – |

Die vier Akte laufen in fester Reihenfolge. Nur in Akt I ist die Reihenfolge frei: Brief, Kisten und
Bindungsplan lassen sich in beliebiger Folge benutzen, und eine Essenz kann in jede Fassung, die
bereits ihr Gefäß hat. Die Räumaufträge im Keller kommen immer in derselben Reihenfolge. Die zwei
Runen in der Schmiede lassen sich schon in Akt I sammeln, die übrigen 22 im Archiv während Akt II.

## 5. Bedienung

### Spielstart

Das Hauptmenü zeigt „Spiel hosten“, „Spiel beitreten“, „Achievements“, „Einstellungen“ und
„Beenden“. Liegt ein Spielstand vor, steht darüber „Fortsetzen“.

![Hauptmenü mit dem Titel des Spiels und den Knöpfen Spiel hosten, Spiel beitreten, Achievements, Einstellungen und Beenden](images/04-hauptmenue.png)
*Abb. 4: Das Hauptmenü. „Fortsetzen“ erscheint erst, wenn ein Spielstand vorliegt.*

1.  „Spiel hosten“ wählen. Liegt schon ein Spielstand vor, fragt das Spiel „Das vorhandene Savegame
    wird überschrieben. Möchtest du fortfahren?“.
2.  Beim ersten Start erscheint der Dialog „Datenschutz und Tracking“. „Ohne Tracking spielen“
    startet ohne Datenerfassung, „Tracking erlauben“ mit. Die Entscheidung gilt auch für spätere
    Läufe und lässt sich unter Einstellungen > Datenschutz ändern.
3.  Einen „Spielername“ eingeben und bestätigen.
4.  Nur mit Tracking folgt ein kurzer Fragebogen.
5.  Der Vorspann läuft, danach beginnt Akt I in der Schmiede.

![Dialog Datenschutz und Tracking mit den Knöpfen Ohne Tracking spielen und Tracking erlauben](images/05-tracking.png)
*Abb. 5: Der Dialog „Datenschutz und Tracking“. Das Spiel funktioniert auch ohne Einwilligung vollständig. Die Angaben zur verantwortlichen Stelle sind hier verpixelt.*

![Eingabefeld für den Spielernamen mit dem Namen Mira](images/06-spiel-hosten.png)
*Abb. 6: Die Eingabe des Spielernamens beim Hosten.*

Eine zweite Person wählt „Spiel beitreten“ und gibt „Spielername“, „Serveradresse“ und „Port“
(Standard 7777) ein. Die Adresse des Hosts steht in dessen Pausemenü unter „Client Infos“.

### Tastenbelegung

| Aktion | Taste |
| --- | --- |
| Bewegen | W, A, S, D |
| Benutzen (Kiste, Buch, Rune, Nox, Pult) | Linksklick oder E |
| Questlog | B |
| Pausemenü, Dialog schließen | Esc |
| Fenster der Rätsel verlassen | Knopf „Zurück zum Raum“ |

Die Rätsel selbst laufen in eigenen Fenstern und werden mit der Maus bedient.

### Seelenwerkbank (Akt I)

Benutzen von Nox in Akt I öffnet „Nox · Seelenwerkbank“. Links und rechts stehen die sechs
Fassungen für Name, Lebensenergie, Mana, Aktiviert, Blickrichtung und Schritte, in der Mitte der
Seelenkern mit dem Knopf „Aktivieren“. Unten liegen „Gefäßvorrat“ und „Essenzfach“. Ein Gefäß oder
eine Essenz wird auf eine Fassung gezogen; alternativ erst den Vorrat und dann die Fassung anklicken.
Das × an einer Fassung leert sie. Die Rückmeldung steht unten in Gold. Abbildungen:
Abb. 18 bis Abb. 23.

### Kellersteuerung und Sehstein (Akt II)

Das dunkle Buch auf dem unteren Pult im Archiv öffnet „Nox · Kellersteuerung“
(Abb. 29). Es zeigt eine Karte des Kellers mit Nox, den fünf nummerierten
Wegzeichen und ihren Pfeilen, dazu den Executor und alle gesammelten Runen. Eine Rune
startet, sobald sie in den Executor gezogen wird. Hält man die Maus über eine Rune, erscheint ihr
Code. Unter „Befehle“ stehen die Bedeutungen von `schritt()`, `springen()`, `angreifen()`,
`bodenVoraus()` und `amWegzeichen()`.

Die blaue Kugel auf dem mittleren Pult ist der Sehstein. Er öffnet „Nox · Kellerbeobachtung“
(Abb. 31) und zeigt Nox im Keller, während er ein Programm abarbeitet. Fackeln im Bild
lassen sich anklicken.

### Methodenwerkstatt (Akt III)

Das Steuerbuch auf der Werkbank am Eingang der Werkstatt öffnet „Nox · Methodenwerkstatt“
(Abb. 56). Die Fenster „Hauptprogramm“, „Eigene Methode“ und „Bausteine & Runen“
liegen auf einer Arbeitsfläche. Zeilen werden gezogen; „...“ an einer Zeile öffnet ihre Werte.
„Ausführen“ startet das Hauptprogramm, „Raum ansehen“ zeigt Nox bei der Arbeit, „Zum Code“ führt
zurück. Oben stehen die sechs Prüfungen mit „Erfüllt“, „Offen“ oder „Ungeprüft“.

### Runenbuch (Akt IV)

Im Labyrinth öffnet das Benutzen von Nox das Runenbuch (Abb. 63). Es zeigt die Rune der
aktuellen Kreuzung, die Werte von Nox und über den beiden Türen die Knöpfe „LINKS“ und
„RECHTS“. „Weiter“ setzt Nox nach einer Unterbrechung fort.

### Questlog

Die Taste B oder der Knopf „Quest-Log“ in den Rätselfenstern öffnet das Questlog. Der Reiter
„Aufgaben“ nennt die aktuelle Aufgabe, je Akt gibt es einen Reiter mit allen Versuchen („Akt I ·
Seelenbindung“, „Akt II · Keller“, „Akt III · Werkstatt“, „Akt IV · Labyrinth“). Unter
„Fundstücke“ liegen gelesene Texte wie „Valerius' Brief“ oder „Hinweise aus dem Archiv“.

![Questlog mit dem Reiter Akt I und einer Liste der eingesetzten Essenzen mit ihrer Bewertung](images/07-questlog.png)
*Abb. 7: Das Questlog in Akt I. Jeder Versuch steht mit seiner Bewertung in der Liste, etwa „falscher Wert“ oder „richtig“. Abgerufene Tipps erscheinen bei der aktuellen Aufgabe.*

### Pausemenü, Speichern und Fortsetzen

Esc öffnet das Pausemenü mit „Fortsetzen“, „Questlog“, „Achievements“, „Einstellungen“,
„Client Infos“ und „Hauptmenü“.

![Pausemenü mit dem Titel PAUSIERT und sechs Knöpfen](images/08-pausenmenue.png)
*Abb. 8: Das Pausemenü.*

Das Spiel speichert automatisch zu Beginn von Akt II (Nox erreicht den Keller), Akt III (Nox
erreicht die Werkstatt) und Akt IV (Nox betritt das Labyrinth). Der Stand liegt in
`soulweaver-save.json` im Startordner des Hosts. „Fortsetzen“ im Hauptmenü beginnt am Anfang des
gespeicherten Akts; das Questlog meldet dann `Spiel ab Akt II fortgesetzt.` bzw. Akt III oder IV.
Gesammelte Runen und erledigte Räumaufträge werden nicht gespeichert: Ein Fortsetzen in Akt II
beginnt wieder bei Räumauftrag 1 und ohne Runen. Das Ende des Spiels löscht den Spielstand.

## 6. Hilfesystem

**Hinweis abrufen:** Die Seelenwerkbank, die Kellersteuerung, die Methodenwerkstatt und das
Runenbuch haben einen Knopf „Hilfe“. Er zeigt „Dein Ziel“, die bisherigen Tipps unter
`Tipps · 1 / 3` usw. und den Knopf „Nächster Tipp“. Darunter steht die „Bedienung“ des Fensters.

![Hilfe der Seelenwerkbank mit Ziel, drei Tipps und dem Knopf Rätsel lösen](images/09-hilfe-tipps.png)
*Abb. 9: Die Hilfe zu „Essenzen einsetzen“ nach drei Tipps. Unten erscheint der Knopf „Rätsel lösen ...“, oben in Gold die Rückmeldung der vereinfachten Ansicht.*

**Stufen:** Jedes Rätsel hat drei Tipps.

| Stufe | Inhalt |
| --- | --- |
| Tipp 1 | erklärt die Aufgabe und wo das Nötige liegt |
| Tipp 2 | nennt die Kernidee, etwa die Datentypen oder den Unterschied zwischen `>` und `>=` |
| Tipp 3 | schaltet eine vereinfachte Ansicht frei: In Akt I ist die nächste offene Fassung markiert und nur passende Vorräte bleiben sichtbar, in Akt II zeigt die Kellersteuerung den Weg in Gold und nur die passende Runenfamilie, in Akt III markiert die Werkbank Wiederholungen und Eingaben in Gold, in Akt IV setzt das Runenbuch die Werte von Nox in die Bedingungen ein |
| Rätsel lösen | erst nach Tipp 3: „Rätsel lösen ...“ mit der Rückfrage „Rätsel wirklich lösen?“ |

![Rückfrage Rätsel wirklich lösen mit den Knöpfen Ja, Rätsel lösen und Abbrechen](images/10-hilfe-loesen.png)
*Abb. 10: Die Rückfrage vor dem automatischen Lösen.*

Die automatische Lösung setzt in Akt I alle Gefäße bzw. Essenzen ein. In Akt II sammelt sie bei
Bedarf die passende Rune und startet sie. In Akt III ersetzt sie den Code durch eine fertige Lösung
und führt sie aus („Dein bisheriger Code wird durch die Lösung ersetzt und ausgeführt.“). In Akt IV
nimmt Nox nur an der aktuellen Kreuzung die richtige Tür; die folgenden Kreuzungen entscheidet die
Gruppe weiter selbst. Fehlt in Akt II zum dritten Tipp noch eine Rune der passenden Familie, nennt
die Hilfe ihren Fundort im Archiv.

**Kosten:** Hilfe kostet weder Zeit noch Punkte. Tipps gelten für die ganze Gruppe und stehen im
Questlog als `Essenzen einsetzen · Tipp 2` usw. Eine automatisch gelöste Aufgabe erhält dort den
Zusatz „(Hilfe)“. Einige Achievements gibt es nur ohne automatische Lösung (siehe
[Abschnitt 9](#9-optionales-und-geheimnisse)). Mit Tracking wird jeder abgerufene Tipp
aufgezeichnet.

**Questlog:** Im Reiter „Aufgaben“ stehen unter der aktuellen Aufgabe das passende gelesene
Fundstück (in Akt I der Bindungsplan, in Akt II der Arbeitsauftrag, in Akt III Valerius'
Versuchsnotizen) und die Tipps, die zu dieser Aufgabe schon abgerufen wurden. Alle Tipps stehen
außerdem im Reiter des jeweiligen Akts.

**Was Lehrende erwarten können:** Tipp 1 und 2 verraten keine Lösung. Tipp 3 lässt in Akt I und
Akt II kaum noch Fehler zu, in Akt III bleibt die eigentliche Arbeit (Methoden bauen, Aufrufe
setzen) bei der Gruppe. Wer an einer Stelle festhängt, sollte zuerst Tipp 2 lesen; er ist für jeden
Räumauftrag im Keller eigens formuliert.

## 7. Lösungsweg Schritt für Schritt

Alle Lösungen sind gegen den Code geprüft. Die Schleifenrunen tragen hier die Nummern #1 bis #24 in
der Reihenfolge, in der das Spiel sie führt; dieselbe Nummer zeigt das Questlog beim Ausführen
(`Schleifenrune 3 · for`). Den Code aller Runen enthält [Anhang A](#a-alle-24-schleifenrunen), einen
zweiten Lösungsweg für Akt III [Anhang E](#e-ein-zweiter-lösungsweg-für-akt-iii).

Zufall gibt es im Raum nicht. Gegenstände, Runen, Werte und Wege sind bei jedem Durchlauf gleich.
Nur die Startwerte im Labyrinth wechseln, und zwar fest mit der Zahl der Fehlversuche
([Schritt 14](#schritt-14-das-labyrinth-der-entscheidungen)). Eine freie Reihenfolge gibt es nur in
Akt I.

### Schritt 1: Valerius' Brief lesen

**Wo:** Nr. 1, Schmiede, unten links.

![Die Schmiede von oben mit Nox, der Spielfigur, zwei Kisten, zwei Runentischen, Bindungsplan und Brief](images/11-schmiede.png)
*Abb. 11: Die Schmiede. Oben links stehen die Essenzkiste und ein Tisch mit der blauen Rune #1, oben in der Mitte hängt die Wartungsnotiz, oben rechts stehen Spitzhackentisch, Kessel und darunter die Gefäßkiste. Links in der Mitte liegt die violette Rune #2, rechts der Bindungsplan, unten links der Brief.*

![Dieselbe Schmiede mit farbigen Kreisen, Rahmen, Punkten und grünen Beschriftungen der Debug-Anzeige](images/12-schmiede-debug.png)
*Abb. 12: Debug-Ansicht (im normalen Spiel nicht sichtbar): Cyanfarbene Kreise zeigen die Reichweite der Interaktion von Kisten, Runentischen, Wartungsnotiz, Bindungsplan und Fackeln, der große Kreis die von Nox. Rote Rahmen sind feste Kollider, weiße Rahmen um Nox und die Spielfigur durchlässige Kollider, kleine grüne Rahmen die Bildgrenzen. Orange Punkte markieren Positionen, gelbe Striche mit Querstrich am Ende die Blickrichtung, blaue Punkte abweichende Mittelpunkte. Die grünen Namen nennen Punkte aus der Leveldatei, etwa `variables-essences` (Essenzkiste), `variables-vessels` (Gefäßkiste), `variables-translation` (Bindungsplan), `variables-golem` (Nox) und `act1-gate-start` mit `act1-gate-end` am verschütteten Durchgang ins Archiv.*

**Aufgabe:** Den Brief benutzen und lesen. Er ist Geschichte, kein Rätsel.

**Lösung:** Zum Brief gehen, Linksklick oder E. Der Text beginnt mit „Falls jemand nach mir sucht:
Ich bin zum Herzfeuer gegangen.“ und endet mit dem Auftrag: „Stellt seine Seelenbindung wieder
her. Er soll die Torwinde freiräumen, damit sich der Ausgang wieder öffnen lässt.“

![Textfenster mit Valerius' Brief](images/13-brief.png)
*Abb. 13: Valerius' Brief. Er nennt die Werkstattkisten mit Gefäßen und Essenzen und das Ziel, die Torwinde im Keller freizuräumen.*

**Warum:** Der Brief erklärt, warum Nox gebraucht wird, und verweist auf die beiden Kisten. Für den
Fortschritt ist er nicht nötig.

**Alternativen:** Der Brief kann jederzeit oder gar nicht gelesen werden. Er steht danach im
Questlog unter „Fundstücke“ als „Valerius' Brief“.

**Fehlversuche:** keine.

**Hinweise im Spiel:** Oben in der Mitte der Schmiede hängt die „Wartungsnotiz“: „Die untere
Halterung ist stark verrostet. Unter Belastung gibt sie nach.“ Sie kündigt an, was in
[Schritt 12](#schritt-12-räumauftrag-5-torwinde) mit der Torwinde passiert.

**Ergebnis:** Kein Spielfortschritt. Nach dem Vorspann zeigt das Questlog bereits die Aufgabe
„Ordne jeder Eigenschaft ein passendes Gefäß zu.“

### Schritt 2: Die Werkstattkisten öffnen

**Wo:** Nr. 2, Schmiede. Die Essenzkiste steht oben links, die Gefäßkiste oben rechts unter dem
Kessel.

**Aufgabe:** Beide Kisten öffnen. Ohne sie bleiben „Gefäßvorrat“ und „Essenzfach“ an der
Seelenwerkbank leer.

**Lösung:** Jede Kiste aus höchstens drei Feldern Entfernung benutzen. Die Gefäßkiste meldet
„Seelengefäße eingepackt. Jedes Gefäß trägt eine Prägung für seinen Inhalt. Der Vorrat reicht für
mehrere Fassungen.“, die Essenzkiste „Essenzen eingepackt. Valerius' Bindungsplan nennt den Wert für
jede Fassung. Der Vorrat reicht für mehrere Fassungen.“

![Geöffnete Gefäßkiste mit der Meldung, dass die Seelengefäße eingepackt sind](images/14-gefaesskiste.png)
*Abb. 14: Die Gefäßkiste ist offen. Die Meldung erklärt, dass jedes Gefäß eine Prägung für seinen Inhalt trägt.*

![Geöffnete Essenzkiste mit der Meldung, dass die Essenzen eingepackt sind](images/15-essenzkiste.png)
*Abb. 15: Die Essenzkiste ist offen. Gefäße und Essenzen liegen jetzt an der Seelenwerkbank bereit.*

Die Gefäßkiste enthält fünf Gefäßarten:

| Gefäß | Prägung | Java-Typ |
| --- | --- | --- |
| Eisenkiste | „Ganze Zahlen“ | `int` |
| Kristallflasche | „Zahlen, auch Bruchteile“ | `double` |
| Pergament | „Wörter und Texte“ | `String` |
| Runenstein | „Ein einzelnes Zeichen“ | `char` |
| Lichtkugel | „An oder aus“ | `boolean` |

Die Essenzkiste enthält sieben Werte: `125`, `17`, `3.5`, `true`, `false`, `"Nox"` und `'O'`.

**Warum:** Gefäße stehen für Datentypen, Essenzen für Werte. Beide Vorräte sind beliebig oft
verwendbar, deshalb reicht eine Eisenkiste für zwei Eigenschaften.

**Alternativen:** Die Reihenfolge der Kisten ist frei. Die Gefäßkiste genügt, um mit Schritt 4 zu
beginnen.

**Fehlversuche:**

-   Seelenwerkbank ohne geöffnete Kisten: „Gefäße und Essenzen fehlen. Öffne die beiden
    Werkstattkisten.“ Fehlt nur eine Kiste, steht dort „Gefäßvorrat fehlt.“ oder „Essenzfach
    fehlt.“
-   Kiste ein zweites Mal öffnen: „Die Kiste ist leer.“

**Hinweise im Spiel:** Tipp 1 zu den Gefäßen: „Öffne die Gefäß-Kiste. Lies dann Valerius'
Bindungsplan und ordne die Gefäße an der Bindungsfläche zu.“

**Ergebnis:** Gefäßvorrat und Essenzfach sind gefüllt. Die Seelenwerkbank meldet „Gefäße zuordnen
und Essenzen einsetzen. Valerius' Bindungsplan liegt beim Golem.“

### Schritt 3: Den Bindungsplan lesen

**Wo:** Nr. 3, Schmiede, rechts in der Mitte.

**Aufgabe:** Die gewünschten Werte für alle sechs Eigenschaften ablesen.

**Lösung:** Den Bindungsplan aus höchstens drei Feldern benutzen. Er zeigt je Doppelseite zwei
Eigenschaften; „Weiter“ und „Zurück“ blättern.

![Bindungsplan mit den Seiten 1 und 2 für Name und Lebensenergie](images/16-bindungsplan-1.png)
*Abb. 16: „Valerius · Bindungsplan für Nox“, Seiten 1 und 2: Name `"Nox"` und Lebensenergie `125`.*

![Bindungsplan mit den Seiten 3 und 4 für Mana und Aktiviert](images/17-bindungsplan-2.png)
*Abb. 17: Seiten 3 und 4: Mana `3.5` und Aktiviert `true`.*

| Seite | Eigenschaft | Bezeichner | Wert | Notiz im Plan |
| --- | --- | --- | --- | --- |
| 1 | Name | `name` | `"Nox"` | „So habe ich ihn genannt. Der Name bleibt, auch wenn ich seinen Kern erneuere.“ |
| 2 | Lebensenergie | `lebensenergie` | `125` | „Die Ladung für seinen schweren Steinkörper. Weniger war beim letzten Versuch nicht genug.“ |
| 3 | Mana | `mana` | `3.5` | „Die Menge für die Seelenbindung. Den halben Anteil nicht weglassen.“ |
| 4 | Aktiviert | `aktiviert` | `true` | „Die Freigabe für den Antrieb. Den Seelenkern erst aktivieren, wenn die Bindung vollständig ist.“ |
| 5 | Blickrichtung | `blickrichtung` | `'O'` | „O wie Osten. Dorthin soll er sich nach dem Erwachen wenden.“ |
| 6 | Schritte | `schritte` | `17` | „Stand des Schrittzählers bei der letzten Wartung. Diesen Wert bei der Bindung wiederherstellen.“ |

**Warum:** Jede Seite verbindet einen Bezeichner mit einem Wert. Aus der Schreibweise des Werts folgt
der Typ: Anführungszeichen bedeuten Text, Hochkommas ein einzelnes Zeichen, ein Punkt eine
Kommazahl.

**Alternativen:** Der Plan kann vor oder nach den Kisten gelesen werden. Danach steht er im
Questlog unter „Fundstücke“.

**Fehlversuche:** keine.

**Hinweise im Spiel:** Tipp 1 zu den Essenzen nennt den Plan: „Lies dann die gewünschten Werte in
Valerius' Bindungsplan und setze Essenzen in die Fassungen.“

**Ergebnis:** Name und Wert jeder Eigenschaft sind bekannt.

### Schritt 4: Gefäße zuordnen

**Wo:** Nr. 4, Schmiede, an Nox. Benutzen von Nox öffnet „Nox · Seelenwerkbank“.

**Aufgabe:** „Gib jeder Eigenschaft ein Gefäß für ihren Datentyp.“

**Lösung:**

| Eigenschaft | Wert im Plan | Art des Werts | Gefäß |
| --- | --- | --- | --- |
| Name | `"Nox"` | Text | Pergament |
| Lebensenergie | `125` | ganze Zahl | Eisenkiste |
| Mana | `3.5` | Zahl mit Bruchteil | Kristallflasche |
| Aktiviert | `true` | Wahrheitswert | Lichtkugel |
| Blickrichtung | `'O'` | einzelnes Zeichen | Runenstein |
| Schritte | `17` | ganze Zahl | Eisenkiste |

Ein Gefäß aus dem „Gefäßvorrat“ auf das Feld „Gefäß ablegen“ der Fassung ziehen. Alternativ erst das
Gefäß und dann die Fassung anklicken. Jedes richtige Gefäß meldet sich, etwa mit
`Blickrichtung: Runenstein eingesetzt.`

![Seelenwerkbank mit leeren Fassungen, Gefäßvorrat, Essenzfach und einer orangen Meldung zur Kristallflasche](images/18-gefaess-falsch.png)
*Abb. 18: Die Seelenwerkbank. Links der Gefäßvorrat mit den Prägungen, in der Mitte Nox mit dem Seelenkern, links und rechts die sechs Fassungen, unten das Essenzfach. Die Kristallflasche auf Lebensenergie wird abgelehnt; die Meldung steht unten.*

![Seelenwerkbank mit fünf eingesetzten Gefäßen und einer leeren Fassung](images/19-gefaesse-eingesetzt.png)
*Abb. 19: Fünf von sechs Gefäßen sind eingesetzt, eine Fassung zeigt noch „Gefäß ablegen“.*

**Warum:** In Java legt der Datentyp fest, welche Werte eine Variable aufnehmen kann. Ein Text braucht
`String`, ein einzelnes Zeichen `char`, ein Wahrheitswert `boolean`. Für ganze Zahlen ist `int`
vorgesehen. Ein `double` könnte `125` zwar aufnehmen, Valerius verwendet ihn aber nur für Werte mit
Bruchteil, deshalb lehnt das Spiel die Kristallflasche bei Lebensenergie und Schritte ab.

**Alternativen:** Die Reihenfolge der Fassungen ist frei. Essenzen dürfen schon in Fassungen, die ihr
Gefäß haben, bevor alle Gefäße sitzen (Schritt 5 läuft also parallel).

**Fehlversuche:** Ein falsches Gefäß wird nicht eingesetzt.

-   Kristallflasche bei Lebensenergie oder Schritte: „Die Kristallflasche fasst auch ganze Zahlen.
    Valerius verwendet hier die Eisenkiste; Kristall ist für Bruchteile vorgesehen.“
-   Jedes andere falsche Gefäß nennt seine Prägung, zum Beispiel
    `Lichtkugel trägt: An oder aus. Wähle ein Gefäß, das zum benötigten Wert passt.`
-   Das Questlog führt jeden Versuch mit seiner Bewertung, etwa `Name: Lichtkugel · falscher Gefäßtyp`.

**Hinweise im Spiel:** Tipp 2: „Achte auf die Art des Wertes: Text, ganze Zahl, Bruchzahl,
Wahrheitswert oder einzelnes Zeichen. Die Gefäße tragen passende Prägungen.“ Tipp 3 markiert die
nächste offene Fassung und blendet unpassende Gefäße aus.

**Ergebnis:** „Alle Gefäße eingesetzt. Fehlende Füllungen ergänzen.“ Im Questlog folgt die Aufgabe
„Setze die Werte aus dem Bindungsplan ein.“

### Schritt 5: Essenzen einsetzen

**Wo:** Nr. 5, Schmiede, an Nox, in derselben Seelenwerkbank.

**Aufgabe:** „Fülle die Gefäße mit den Werten aus Valerius' Bindungsplan.“

**Lösung:** Jede Essenz aus dem „Essenzfach“ auf ihre Fassung ziehen. Zusammen entsprechen
Fassungen, Gefäße und Essenzen diesen Java-Deklarationen:

```java
String name = "Nox";
int lebensenergie = 125;
double mana = 3.5;
boolean aktiviert = true;
char blickrichtung = 'O';
int schritte = 17;
```

`false` bleibt übrig; die Essenz ist ein Köder.

![Seelenwerkbank mit dem Achievement Passt doch fast und einer Meldung zum falschen Datentyp](images/20-essenz-falscher-typ.png)
*Abb. 20: `3.5` passt nicht in die Eisenkiste. Beim ersten Versuch erscheint das versteckte Achievement „Passt doch fast“.*

![Seelenwerkbank mit der Meldung, dass ein Wert gespeichert wurde, die Bindung aber nicht reagiert](images/21-essenz-falscher-wert.png)
*Abb. 21: Der Typ passt, der Wert nicht: Der Wert wird gespeichert, die Bindung reagiert nicht.*

![Seelenwerkbank in der vereinfachten Ansicht mit einer markierten Fassung und wenigen sichtbaren Essenzen](images/22-bindung-vereinfacht.png)
*Abb. 22: Nach Tipp 3 ist die nächste offene Fassung markiert, und nur passende Essenzen bleiben sichtbar.*

**Warum:** Eine Variable besteht aus Typ, Name und Wert. Der Typ allein reicht nicht: `17` passt in
die Eisenkiste der Lebensenergie, ist aber nicht der Wert aus dem Plan. Eine neue Essenz überschreibt
den alten Wert wie eine neue Zuweisung in Java.

**Alternativen:** Die Reihenfolge der Fassungen ist frei. Das × an einer Fassung leert zuerst die
Essenz (`Name: Fassung geleert.`), solange noch Gefäße fehlen beim zweiten Klick auch das Gefäß.

**Fehlversuche:**

-   Falscher Typ: Die Essenz wird nicht gespeichert, zum Beispiel
    `3.5 passt nicht in Eisenkiste. Ganze Zahlen.`
-   Fassung ohne Gefäß: `"Nox" passt nicht in diese Fassung.`
-   Richtiger Typ, falscher Wert: `Lebensenergie = 17 gespeichert. Bindung reagiert nicht.` Im
    Questlog steht `Lebensenergie = 17 · falscher Wert`.
-   `false` bei Aktiviert wird gespeichert und schaltet das versteckte Achievement „Noch fünf
    Minuten“ frei. Ein gespeicherter Wert, der durch einen anderen ersetzt wird, ergibt „Neu
    befüllt“.
-   „Aktivieren“ vor vollständiger Bindung: „Seelenbindung unvollständig.“

**Hinweise im Spiel:** Tipp 2: „Ein passender Datentyp allein reicht nicht. Jeder Wert muss auch dem
Bindungsplan entsprechen. Eine neue Essenz überschreibt den alten Wert.“ Tipp 3 zeigt
`Markierte Fassung: Name · Passende Vorräte sind sichtbar.` (Abb. 22).

**Ergebnis:** „Seelenbindung vollständig. Gefäß, Name und Wert bilden eine Variable.“ Das
Achievement „Seelenweber“ erscheint, und die Aufgabe lautet „Aktiviere Nox an der Bindungsfläche.“

### Schritt 6: Nox aktivieren

**Wo:** Nr. 6, Schmiede, an Nox.

**Aufgabe:** Den Seelenkern starten.

**Lösung:** In der Seelenwerkbank „Aktivieren“ wählen. Der Knopf leuchtet golden, sobald die
Bindung vollständig ist.

![Seelenwerkbank mit allen Werten, dem Achievement Seelenweber und den Java-Zeilen der Bindung](images/23-seelenweber.png)
*Abb. 23: Die vollständige Bindung. Neben jeder Fassung steht die Java-Zeile, etwa `String name = "Nox";` und `int schritte = 17;`. Oben erscheint das Achievement „Seelenweber“, der Knopf „Aktivieren“ ist golden.*

![Nox in der Schmiede, nach Osten gewandt](images/24-nox-erwacht.png)
*Abb. 24: Nox ist erwacht und wendet sich nach Osten, wie es `blickrichtung = 'O'` verlangt.*

**Warum:** `aktiviert = true` gibt den Antrieb frei. Nox übernimmt die Werte seiner Variablen: Er
dreht sich nach Osten und bricht den verschütteten Durchgang ins Archiv auf.

**Alternativen:** keine. Jede Person kann aktivieren.

**Fehlversuche:** Steht jemand im Laufweg: „Aktivierung unterbrochen. Laufweg blockiert.“ Den Weg
freimachen und erneut aktivieren.

**Hinweise im Spiel:** Die Meldung „Die Seelenbindung ist vollständig. Aktiviere Nox.“

**Ergebnis:** „Aktivierung läuft.“ Nox bricht den Durchgang ins Archiv auf, läuft zur Schleuse und
steigt in den Keller. Dort meldet er „Keller erreicht. Räumauftrag bereit.“ Akt II beginnt, und das
Spiel speichert. Die Aufgabe lautet „Bringe Nox zur ersten Zielmarke und richte ihn aus.“

### Schritt 7: Runenarchiv, Kellersteuerung und Sehstein

**Wo:** Nr. 7, Archiv östlich der Schmiede.

![Das Archiv mit Tischreihen voller Runen, drei Pulten rechts und dem Gang zur Schleuse](images/25-archiv.png)
*Abb. 25: Das Archiv. Oben ein Block aus drei Reihen mit je zwei Tischen, unten eine Reihe aus fünf Tischen. Rechts stehen drei Pulte: oben der Arbeitsauftrag, in der Mitte der Sehstein (blaue Kugel), unten die Kellersteuerung (dunkles Buch). Ganz rechts führt der Gang zur Schleuse.*

![Das Archiv mit überlappenden Kreisen, Rahmen, Punkten und grünen Beschriftungen der Debug-Anzeige](images/26-archiv-debug.png)
*Abb. 26: Debug-Ansicht (im normalen Spiel nicht sichtbar): Die cyanfarbenen Kreise um Runentische und Pulte überlappen sich. Die Spielfigur hat einen roten Kollider in einem weißen Rahmen. Orange Punkte zeigen die Position, gelbe Striche mit Querstrich am Ende die Blickrichtung, blaue Punkte abweichende Mittelpunkte. Die grünen Namen nennen Punkte aus der Leveldatei, darunter `departure-gate-start` und `departure-gate-end` an der Schleuse sowie `act1-gate-start` und `act1-gate-end` am Durchbruch zur Schmiede.*

**Aufgabe:** Runen sammeln und Nox mit ihnen durch den Keller steuern. Der Keller selbst ist für
die Spielenden nicht betretbar.

**Lösung:**

1.  Den Arbeitsauftrag auf dem oberen Pult lesen. Er erklärt die Regeln: „Die Messingmarken sind
    seine Arbeitspositionen. Die Pfeile geben die Ausrichtung an. Das Steuerprogramm muss dort
    vollständig enden.“
2.  Runen sammeln: eine Rune auf einem Tisch aus höchstens drei Feldern benutzen. Sie verschwindet
    vom Tisch und erscheint in der Kellersteuerung, in der Reihenfolge des Sammelns. Die erste Rune
    schaltet das Achievement „Im Rhythmus“ frei.
3.  Die Kellersteuerung auf dem unteren Pult öffnen (höchstens drei Felder entfernt).
4.  Die passende Rune in den Executor ziehen. Nox führt sie sofort aus.
5.  Optional den Sehstein auf dem mittleren Pult öffnen und Nox zusehen.

![Das Archiv mit dem Achievement Im Rhythmus nach dem Sammeln der ersten Rune](images/27-erste-rune.png)
*Abb. 27: Die erste gesammelte Rune schaltet „Im Rhythmus“ frei.*

![Textfenster mit dem Arbeitsauftrag für den Maschinenkeller](images/28-arbeitsauftrag.png)
*Abb. 28: Der „Arbeitsauftrag · Maschinenkeller“ nennt die fünf Arbeitsstellen und die Regeln für Arbeitspositionen und Steuerprogramme.*

![Kellersteuerung mit Kellerkarte, leerem Executor, 24 Runen und der Befehlsliste](images/29-kellersteuerung.png)
*Abb. 29: „Nox · Kellersteuerung“ mit allen 24 Runen. Die Karte zeigt die fünf Wegzeichen mit ihren Zielrichtungen (`1^` golden, `2<`, `3^`, `4>`, `5>`) und zwei Ausrufezeichen für Eindringling und Grube. Rechts oben der leere Executor, darunter die Runen, unten die „Befehle“.*

![Kellersteuerung mit einem Tooltip, der den Code einer for-Rune zeigt](images/30-rune-tooltip.png)
*Abb. 30: Hält man die Maus über eine Rune, erscheint ihr Code, hier die for-Rune #3.*

![Kellerbeobachtung durch den Sehstein mit Nox im Keller](images/31-sehstein.png)
*Abb. 31: „Nox · Kellerbeobachtung“. Unten links steht der Befehl, den Nox gerade ausführt, hier `schritt()`. Fackeln im Bild lassen sich an- und ausschalten.*

Lage der 24 Runen (Farbe: blau = `while`, violett = `do-while`, orange = `for`):

| Ort | Tisch | linke Rune | rechte Rune |
| --- | --- | --- | --- |
| Schmiede | oben links | #1 (blau) | – |
| Schmiede | links Mitte | #2 (violett) | – |
| Archiv, untere Reihe | 1. Tisch von links | #3 | #4 |
| Archiv, untere Reihe | 2. Tisch | #5 | #6 |
| Archiv, untere Reihe | 3. Tisch | #7 | #8 |
| Archiv, untere Reihe | 4. Tisch | #9 | #10 |
| Archiv, untere Reihe | 5. Tisch | #15 | #16 |
| Archiv, oberer Block, unterste Reihe | links | #11 | #12 |
| Archiv, oberer Block, unterste Reihe | rechts | #13 | #14 |
| Archiv, oberer Block, mittlere Reihe | links | #23 | #24 |
| Archiv, oberer Block, mittlere Reihe | rechts | #18 | #17 |
| Archiv, oberer Block, oberste Reihe | links | #19 | #20 |
| Archiv, oberer Block, oberste Reihe | rechts | #21 | #22 |

Die Befehle der Runen erklärt die Kellersteuerung unter „Befehle“:

| Befehl | Bedeutung |
| --- | --- |
| `schritt()` | ein Feld vorwärts |
| `springen()` | über eine Grube, zwei Felder |
| `angreifen()` | Gegner direkt voraus |
| `bodenVoraus()` | Boden, auch mit Gegner |
| `amWegzeichen()` | aktuelles Ziel erreicht |
| `linksDrehen()`, `rechtsDrehen()` | eine Vierteldrehung |

**Warum:** Jede Rune ist ein kurzes Java-Programm mit einer Schleife. Der Keller verlangt fünf
verschiedene Schleifen. Gesammelt werden müssen nur die fünf passenden Runen, die übrigen 19 sind
Varianten mit kleinen Fehlern und eignen sich zum Vergleichen.

**Alternativen:** Die Runen lassen sich in beliebiger Reihenfolge sammeln, #1 und #2 schon in Akt I.
Wer alle 24 ohne automatische Lösung sammelt, erhält „Das ganze Archiv“. Der Sehstein ist
freiwillig; sein erstes Öffnen ergibt „Auf Sicht“.

**Fehlversuche:**

-   Eine Rune in den Executor ziehen, während Nox läuft oder zurückkehrt: Nichts passiert. Der
    Arbeitsauftrag sagt dazu: „Während er läuft oder zurückkehrt, nimmt er kein neues Programm an.“
-   Nach einem Erfolg bleibt die Rune im Executor. Für den nächsten Auftrag mit „Herausziehen“
    entfernen oder direkt durch eine andere Rune ersetzen. Nach einem Fehlversuch ist der Executor
    von selbst wieder frei.

**Hinweise im Spiel:** Tipp 1 zum Keller: „Beobachte Nox und die Zielmarke am Sehstein. Sammle
Programmrunen im Archiv und lege in der Kellersteuerung eine Rune in den Executor.“ Ohne passende
Rune meldet die Hilfe „Noch keine Rune für diesen Abschnitt gesammelt.“ und nennt nach Tipp 3 den
Fundort.

**Ergebnis:** Nox kann gesteuert werden. Die folgenden fünf Schritte sind die Räumaufträge.

### Schritt 8: Räumauftrag 1, Förderbahn

**Wo:** Nr. 8, Keller. Nox steht an Arbeitsposition 1 und schaut nach Osten. Gesteuert wird an der
Kellersteuerung im Archiv (Nr. 7).

![Orange Rune mit Schriftzeichen](images/32-rune-1-icon.png)
*Abb. 32: Rune #3, eine orange for-Rune.*

![Codefeld der Rune mit einer for-Schleife über drei Schritte und einer Linksdrehung](images/33-rune-1-code.png)
*Abb. 33: Der Code von Rune #3.*

**Aufgabe:** Nox zu Wegzeichen 1 bringen, drei Felder östlich, und dort nach Norden ausrichten
(`1^` auf der Karte).

**Lösung:** Rune #3 in den Executor ziehen. Sie liegt im Archiv auf dem ersten Tisch der unteren
Reihe links.

```java
for (int i = 0; i < 3; i++) {
    schritt();
}
linksDrehen();
```

Ablauf: drei Schritte nach Osten, dann eine Vierteldrehung links von Osten nach Norden.

**Warum:** Die Strecke ist genau drei Felder lang und frei. Eine Zählschleife mit `for` läuft genau
so oft, wie der Zähler vorgibt: `i` nimmt die Werte 0, 1 und 2 an. Danach dreht Nox einmal nach
links und steht wie verlangt.

**Alternativen:** Keine zweite Rune passt. Die Reihenfolge der Aufträge ist fest.

**Fehlversuche:**

-   Rune #1 (`while (amWegzeichen())`): Die Bedingung ist schon am Start falsch, Nox geht keinen
    Schritt. „Programm beendet.“ und „Zielmarke nicht erreicht.“
-   Rune #5 (`do { schritt(); } while (!amWegzeichen()); rechtsDrehen();`): Nox erreicht das
    Wegzeichen, dreht aber nach Süden. „Programm beendet.“ und „Blickrichtung falsch.“
-   Rune #23 (`springen()`): „Sprung ohne Grube voraus.“
-   Nach jedem Fehlversuch: „Nox kehrt zurück.“, dann „Nox ist zurück an der Arbeitsposition.“ Die
    Rune bleibt gesammelt.

![Kellersteuerung in der vereinfachten Ansicht mit goldenem Weg, drei Runen und einer Fehlermeldung](images/34-auftrag-1-tipp.png)
*Abb. 34: Nach Tipp 3 zeigt die Karte den Weg in Gold, und nur die passende Runenfamilie bleibt sichtbar. Rechts die Meldungen eines Fehlversuchs.*

**Hinweise im Spiel:** Tipp 2: „Prüfe die Zahl der Schritte und die abschließende Linksdrehung. Eine
vorab geprüfte Bedingung kann schon am Start falsch sein.“ Fundort nach Tipp 3: „Eine passende
orange for-Rune liegt im Runenarchiv auf der unteren Tischreihe ganz links.“

**Ergebnis:** „Programm beendet. Arbeitsposition bestätigt.“, dann „Räumauftrag läuft.
Steuerprogramm beendet.“ und „Räumauftrag erledigt. Nächste Arbeitsposition bereit.“ Das Questlog
vermerkt `Schleifenrune 3 · for · Ziel erreicht`. Achievement „Läuft“.

![Kellersteuerung mit der Rune im Executor, dem Knopf Herausziehen und der Erfolgsmeldung](images/35-auftrag-1-erledigt.png)
*Abb. 35: Der erste Räumauftrag ist erledigt. Die Rune bleibt im Executor, bis sie mit „Herausziehen“ entfernt oder ersetzt wird.*

### Schritt 9: Räumauftrag 2, Pumpenzugang

**Wo:** Nr. 9, Keller, Arbeitsposition 2 (Nox schaut nach Norden).

![Blaue Rune mit Schriftzeichen](images/36-rune-2-icon.png)
*Abb. 36: Rune #4, eine blaue while-Rune.*

![Codefeld der Rune mit einer while-Schleife, die Schritte macht, solange Boden voraus ist](images/37-rune-2-code.png)
*Abb. 37: Der Code von Rune #4.*

**Aufgabe:** Nox vier Felder nach Norden bis zur Wand bringen und nach Westen ausrichten (`2<`).

**Lösung:** Rune #4 in den Executor ziehen (Archiv, erster Tisch der unteren Reihe, rechts).

```java
while (bodenVoraus()) {
    schritt();
}
linksDrehen();
```

Ablauf: Boden voraus, Schritt, viermal; vor der Wand ist `bodenVoraus()` falsch. Dann links von
Norden nach Westen.

**Warum:** Eine `while`-Schleife prüft die Bedingung vor jedem Durchlauf und läuft, bis sie falsch
wird. Die Zahl der Schritte muss dafür nicht bekannt sein. `bodenVoraus()` und `amWegzeichen()`
sind verschiedene Bedingungen: Hier endet der Weg an der Wand, genau dort liegt das Wegzeichen.

**Alternativen:** Keine zweite Rune passt.

**Fehlversuche:**

-   Rune #3 (`for` mit drei Schritten): ein Feld zu kurz, „Zielmarke nicht erreicht.“
-   Rune #7 (`while (bodenVoraus())` mit `angreifen()` und `rechtsDrehen()`): Nox kommt an, schaut
    aber nach Osten. „Blickrichtung falsch.“
-   Rune #6 (`for` mit zwei Schritten): „Zielmarke nicht erreicht.“

![Kellersteuerung nach einem Fehlversuch mit der Meldung Blickrichtung falsch](images/38-auftrag-2-blickrichtung.png)
*Abb. 38: Ein Fehlversuch in Auftrag 2: Nox steht auf dem Wegzeichen, aber falsch ausgerichtet. Der Executor ist wieder frei.*

**Hinweise im Spiel:** Tipp 2: „Prüfe, wann die Bedingung ausgewertet wird und wie weit die Schleife
läuft. Boden voraus und Zielmarke sind verschiedene Bedingungen. Prüfe auch die Schlussdrehung.“
Fundort: „Eine passende blaue while-Rune liegt im Runenarchiv auf der unteren Tischreihe, an zweiter
Stelle von links.“

**Ergebnis:** Arbeitsposition 3 ist bereit.

![Kellerbeobachtung mit Nox an der dritten Arbeitsposition und der Erfolgsmeldung](images/39-auftrag-2-erledigt.png)
*Abb. 39: Der Sehstein nach Auftrag 2. Neben Nox liegt die Messingmarke mit ihrem Pfeil, unten steht „Räumauftrag erledigt. Nächste Arbeitsposition bereit.“*

### Schritt 10: Räumauftrag 3, Kettenzug

**Wo:** Nr. 10, Keller, Arbeitsposition 3 (Nox schaut nach Westen). Zwei Felder vor ihm steht ein
Eindringling (erstes Ausrufezeichen auf der Karte).

![Blaue Rune mit Schriftzeichen](images/40-rune-3-icon.png)
*Abb. 40: Rune #7, eine blaue while-Rune.*

![Codefeld der Rune mit einer while-Schleife aus Angriff und Schritt und einer Rechtsdrehung](images/41-rune-3-code.png)
*Abb. 41: Der Code von Rune #7.*

**Aufgabe:** Den Eindringling beseitigen, drei Felder nach Westen gehen und nach Norden ausrichten
(`3^`).

**Lösung:** Rune #7 in den Executor ziehen (Archiv, dritter Tisch der unteren Reihe, links).

```java
while (bodenVoraus()) {
    angreifen();
    schritt();
}
rechtsDrehen();
```

Ablauf: Im ersten Durchlauf steht der Eindringling direkt voraus; `angreifen()` besiegt ihn, dann
folgt der Schritt auf sein Feld. Zwei weitere Durchläufe führen zum Wegzeichen, wo vor der Wand kein
Boden mehr ist. Die Rechtsdrehung führt von Westen nach Norden.

**Warum:** `bodenVoraus()` zählt ein Feld mit Gegner als Boden, die Schleife startet also trotz des
Eindringlings. Entscheidend ist die Reihenfolge im Rumpf: erst angreifen, dann gehen. Ein
`angreifen()` ohne Gegner richtet keinen Schaden an.

**Alternativen:** Keine zweite Rune passt. Nach einem Fehlversuch steht der Eindringling wieder auf
seinem Feld.

**Fehlversuche:**

-   Rune #4 (nur `schritt()` im Rumpf): „Programm gestoppt.“ und „Ein Eindringling versperrt den
    Weg.“
-   Rune #8 (`do { schritt(); angreifen(); } while (bodenVoraus());`): Der erste Schritt kommt vor
    dem Angriff, ebenfalls „Ein Eindringling versperrt den Weg.“
-   Rune #9 (`for` mit zwei Durchläufen): ein Feld zu kurz, „Zielmarke nicht erreicht.“

![Kellersteuerung mit der Meldung, dass ein Eindringling den Weg versperrt](images/42-auftrag-3-eindringling.png)
*Abb. 42: Ohne Angriff stoppt das Programm vor dem Eindringling.*

**Hinweise im Spiel:** Tipp 2: „Ein Eindringling versperrt den Weg. Der Angriff muss vor dem Schritt
auf sein Feld erfolgen. Prüfe auch die Schlussdrehung.“ Fundort: „Eine passende blaue while-Rune
liegt im Runenarchiv auf dem mittleren Tisch der unteren Reihe, an dessen linkem Ende.“

**Ergebnis:** Arbeitsposition 4 ist bereit.

![Kellerbeobachtung mit Nox beim Angriff](images/43-auftrag-3-angriff.png)
*Abb. 43: Der Sehstein während Rune #7. Unten links steht der gerade ausgeführte Befehl `angreifen()`.*

### Schritt 11: Räumauftrag 4, Kühlkanal

**Wo:** Nr. 11, Keller, Arbeitsposition 4 (Nox schaut nach Norden). Direkt vor ihm liegt eine Grube
(zweites Ausrufezeichen auf der Karte).

![Violette Rune mit Schriftzeichen](images/44-rune-4-icon.png)
*Abb. 44: Rune #11, eine violette do-while-Rune.*

![Codefeld der Rune mit einer do-while-Schleife aus Sprung und Schritt und einer Rechtsdrehung](images/45-rune-4-code.png)
*Abb. 45: Der Code von Rune #11.*

**Aufgabe:** Über die Grube springen, zum Wegzeichen gehen und nach Osten ausrichten (`4>`).

**Lösung:** Rune #11 in den Executor ziehen. Sie liegt im oberen Tischblock des Archivs, in dessen
unterster Reihe auf dem linken Tisch, links.

```java
do {
    springen();
    schritt();
} while (bodenVoraus());
rechtsDrehen();
```

Ablauf: Der Sprung führt zwei Felder weit über die Grube, der Schritt auf das Wegzeichen. Danach ist
kein Boden voraus, die Schleife endet. Die Rechtsdrehung führt von Norden nach Osten.

**Warum:** Eine `do-while`-Schleife führt ihren Rumpf mindestens einmal aus und prüft erst danach.
Das ist hier nötig: Am Start liegt die Grube voraus, und eine Grube zählt nicht als Boden. Rune #10
mit derselben Schleife als `while` prüft vorher und springt deshalb nie.

**Alternativen:** Keine zweite Rune passt.

**Fehlversuche:**

-   Rune #10 (`while (bodenVoraus())`): Die Bedingung ist am Start falsch, Nox dreht nur.
    „Zielmarke nicht erreicht.“
-   Rune #3 und #6 (`for` ohne Sprung): „Programm gestoppt.“ und „Grube voraus. Schritt
    gestoppt.“
-   Rune #12 (`for` mit zwei Sprüngen): Der zweite Sprung findet keine Grube, „Sprung ohne Grube
    voraus.“

![Kellersteuerung mit der Meldung Grube voraus](images/46-auftrag-4-grube.png)
*Abb. 46: Ein Schritt in die Grube wird gestoppt.*

**Hinweise im Spiel:** Tipp 2: „Vor Nox liegt eine Grube. Springe darüber, bevor du weitergehst.
Wiederhole den passenden Bewegungsblock und prüfe die Schlussdrehung.“ Der Fundort-Hinweis „Eine
passende violette do-while-Rune liegt im Runenarchiv auf der mittleren Tischreihe ganz links.“
meint den linken Tisch der untersten Reihe im oberen Block, nicht die mittlere Reihe dieses Blocks.

**Ergebnis:** Arbeitsposition 5 ist bereit.

![Kellersteuerung mit der Meldung, dass der Räumauftrag läuft](images/47-auftrag-4-erledigt.png)
*Abb. 47: Nox hat die Grube überwunden: „Räumauftrag läuft. Steuerprogramm beendet.“*

### Schritt 12: Räumauftrag 5, Torwinde

**Wo:** Nr. 12, Keller, Arbeitsposition 5 (Nox schaut nach Osten). Der Weg zur Torwinde verläuft
treppenförmig nach Nordosten.

![Orange Rune mit Schriftzeichen](images/48-rune-5-icon.png)
*Abb. 48: Rune #15, eine orange for-Rune.*

![Codefeld der Rune mit einer for-Schleife aus Schritt, Linksdrehung, Schritt und Rechtsdrehung](images/49-rune-5-code.png)
*Abb. 49: Der Code von Rune #15.*

**Aufgabe:** Nox über zwei Stufen zum letzten Wegzeichen bringen und nach Osten ausrichten (`5>`).

**Lösung:** Rune #15 in den Executor ziehen (Archiv, fünfter Tisch der unteren Reihe, links).

```java
for (int i = 0; i < 2; i++) {
    schritt();
    linksDrehen();
    schritt();
    rechtsDrehen();
}
```

Ablauf je Durchlauf: ein Feld nach Osten, links nach Norden, ein Feld nach Norden, rechts zurück
nach Osten. Nach zwei Durchläufen steht Nox auf dem Wegzeichen und schaut nach Osten.

**Warum:** Der Weg wiederholt dasselbe Muster. Der Schleifenrumpf beschreibt eine ganze Stufe, der
Zähler die Zahl der Stufen. Weil Nox am Ende jedes Durchlaufs wieder nach Osten schaut, braucht die
Rune keine Schlussdrehung.

**Alternativen:** Keine zweite Rune passt.

**Fehlversuche:**

-   Rune #13 (`while (amWegzeichen())`): Die Bedingung ist am Start falsch, „Zielmarke nicht
    erreicht.“
-   Rune #14 (`do { … } while (amWegzeichen());`): Nach der ersten Stufe ist Nox nicht am
    Wegzeichen, die Schleife endet zu früh. „Zielmarke nicht erreicht.“
-   Rune #5 (`do { schritt(); } while (!amWegzeichen());`): Nox läuft an der ersten Stufe
    geradeaus weiter und stoppt mit „Wand oder Hindernis erreicht. Bewegung gestoppt.“ oder „Weg
    verlassen. Bewegung gestoppt.“

**Hinweise im Spiel:** Tipp 2: „Der Weg hat wiederholte Knicke. Verfolge einen ganzen Schleifenrumpf
aus Schritten und Drehungen, dann die Anzahl der Wiederholungen.“ Fundort: „Eine passende orange
for-Rune liegt im Runenarchiv auf dem rechten Tisch der unteren Reihe, links neben der letzten
Rune.“

![Kellerbeobachtung mit Nox kurz vor der Torwinde](images/50-auftrag-5-winde.png)
*Abb. 50: Nox auf dem Weg zur Torwinde (oben rechts im Bild). Unten links steht der Befehl `schritt()`.*

**Ergebnis:** Nox räumt den Schutt, dabei gibt die verrostete Halterung nach: „Der Schutt ist
beseitigt. Die Winde leider auch.“ Nox kehrt durch die Schleuse zurück, das Tor im Norden des
Archivs öffnet sich, und er geht voraus in den Werkstattgang. Achievement „Mit Nebenwirkungen“; ohne
fehlgeschlagenes Steuerprogramm und ohne automatische Lösung in allen fünf Aufträgen zusätzlich „Auf
Anhieb“. Akt III beginnt, und das Spiel speichert.

![Archiv mit der Meldung, dass der Schutt beseitigt und die Winde zerstört ist](images/51-winde-zerstoert.png)
*Abb. 51: Die Torwinde ist zerstört, der Weg führt jetzt durch die Werkstatt.*

### Schritt 13: Das Werkstattprogramm kürzen

**Wo:** Nr. 13, Werkstattgang nördlich des Archivs. Auf der Werkbank unten links am Eingang liegen
das Steuerbuch und Valerius' Werkstattjournal.

![Der Werkstattgang mit zwei Querwänden, Fackeln und einem Tisch am Eingang](images/52-werkstatt.png)
*Abb. 52: Der Werkstattgang nach Norden. Die beiden Querwände mit Durchgang sind die Tore des Werkstattprogramms. Unten links steht die Werkbank mit Steuerbuch und Journal.*

![Der Werkstattgang mit Rahmen, Punkten, Blickstrichen und grünen Namen der Debug-Anzeige](images/53-werkstatt-debug.png)
*Abb. 53: Debug-Ansicht (im normalen Spiel nicht sichtbar): In beiden Durchgängen liegen breite weiße Rahmen mit Reihen oranger und blauer Punkte und gelber Blickstriche; dort liegen die beiden Tore des Werkstattprogramms. Cyanfarbene Kreise zeigen die Reichweite von Fackeln und Werkbank. Die grünen Namen sind `methods-entry` (hier erscheint Valerius' Nachricht zur Werkstatt), `act2-gate-start` und `act2-gate-end` (Tor vom Archiv in den Gang) und `workshop-experiments` am Journal.*

**Aufgabe:** Beim Betreten erscheint Valerius' Nachricht: „Valerius' langes Programm erledigt das
bereits. Doch die Steuerung des Ausgangs fasst nur acht Befehle im Hauptprogramm. Lagere wiederholte
Abläufe in eigene Methoden aus.“ Das Ziel der Hilfe: „Erledige alle Arbeitsstellen mit höchstens acht
Hauptblöcken und wiederverwendbaren Methoden.“ Die Methodenwerkstatt prüft nach jedem Lauf sechs
Bedingungen:

| Nr. | Bedingung im Spiel |
| --- | --- |
| 1 | „Alle Arbeitsstellen erledigen: Tore, Runen und beide Altäre.“ |
| 2 | „Nox soll am Ende keine Kristalle mehr tragen.“ |
| 3 | „Die Variable kristalle muss alle gesammelten Kristalle zählen und am Ende 0 sein.“ |
| 4 | höchstens 8 Blöcke im Hauptprogramm |
| 5 | „Rufe dieselbe Methode mit Parametern mindestens zweimal auf.“ |
| 6 | „Verwende einen Rückgabewert in einer Zuweisung oder einem Ausdruck.“ |

![Textfenster mit Valerius' Werkstattjournal](images/54-werkstattjournal.png)
*Abb. 54: Valerius' Werkstattjournal. Es nennt die Unterschiede der Arbeitsstellen: zwei Richtungen bei den Runen, drei und fünf Kristalle bei Feldern und Altären.*

Das Originalprogramm hat 28 Zeilen ([Anhang C](#c-valerius-originalprogramm)). Es erledigt alle
Arbeitsstellen, verletzt aber drei Prüfungen.

![Methodenwerkstatt nach einem Lauf des Originalprogramms mit drei von sechs erfüllten Bedingungen](images/55-originalprogramm.png)
*Abb. 55: Das unveränderte Programm: `Noch nicht geschafft: 3 / 6 Bedingungen erfüllt`.*

**Lösung:** Das Steuerbuch benutzen (höchstens zwei Felder entfernt). Es öffnet „Nox ·
Methodenwerkstatt“.

![Methodenwerkstatt mit Hauptprogramm, Original, leerer eigener Methode und Bausteinen](images/56-methodenwerkstatt.png)
*Abb. 56: Die Methodenwerkstatt vor der ersten Änderung. Das Hauptprogramm zeigt 28 von 8 erlaubten Blöcken, das Fenster „Eigene Methode“ 0 von 6. Rechts „Bausteine & Runen“, oben die Prüfungen mit „Ungeprüft“.*

Vier Methoden bauen. Für jede Methode:

1.  Die Zeilen im „Hauptprogramm“ auswählen (Strg-Klick einzeln, Umschalt-Klick einen Bereich) und
    in das Fenster „Eigene Methode“ ziehen.
2.  „Name“ und „Eingaben · durch Kommas getrennt“ ausfüllen, „Methode bauen“ wählen. Das Spiel
    meldet `Methode oeffneTor gebaut. Die Rune kann jetzt aufgerufen werden.`
3.  Die neue Rune aus „Gebaute Methoden“ zweimal an die richtige Stelle im Hauptprogramm ziehen.
4.  Die übrigen Wiederholungen im Hauptprogramm über „...“ und „Baustein löschen“ entfernen.
5.  Für die nächste Methode „Neue Methode“ wählen.

Die vier Methoden:

```
oeffneTor():
    ÖFFNE()
    GEHE(4)

aktiviereRune(richtung):
    GEHE(1)
    DREHE(richtung)
    GEHE(3)
    AKTIVIERE()

sammle():
    GEHE(1)
    gesammelt = SAMMLE_ALLE()
    GEHE(1)
    GIB_ZURÜCK gesammelt

legeAb(menge):
    GEHE(1)
    LEGE_AB(menge)
    GEHE(1)
    GIB_ZURÜCK menge
```

Einzelheiten:

-   In `aktiviereRune` bei `DREHE` über „...“ das Feld „Richtung oder Parameter“ auf `richtung`
    setzen, in `legeAb` bei `LEGE_AB` das Feld „Wert oder Ausdruck“ auf `menge`.
-   Die Zeilen `kristalle = kristalle + gesammelt` und `kristalle = kristalle - 3` gehören nicht in
    die Methode; dort ist `kristalle` unbekannt. Sie werden gelöscht.
-   `GIB_ZURÜCK` kommt als Baustein „Wert zurückgeben“ aus „Bausteine & Runen“; sein „Wert oder
    Ausdruck“ ist `gesammelt` bzw. `menge`.
-   Bei jedem Aufruf über „...“ die „Argumente · durch Kommas getrennt“ eintragen (`RECHTS`, `LINKS`,
    `3`, `5`). Bei `sammle` und `legeAb` unter „Ergebnis speichern in · leer = ignorieren“
    `kristalle` eintragen und den Modus per Klick von „Ergebnis ersetzen (=)“ auf „Ergebnis
    addieren (+)“ bzw. „Ergebnis subtrahieren (-)“ stellen.

![Methodenwerkstatt mit der gebauten Methode aktiviereRune mit Parameter richtung](images/57-methode-mit-parameter.png)
*Abb. 57: Die Methode `aktiviereRune(richtung)` ist gebaut, das Hauptprogramm hat noch 20 Blöcke. Nach jeder Änderung steht oben „Code geändert. Bitte erneut ausführen.“*

Das fertige Hauptprogramm hat acht Blöcke:

```
oeffneTor()
oeffneTor()
aktiviereRune(RECHTS)
aktiviereRune(LINKS)
kristalle += sammle()
kristalle += sammle()
kristalle -= legeAb(3)
kristalle -= legeAb(5)
```

„Ausführen“ wählen. Mit „Raum ansehen“ lässt sich Nox bei der Arbeit beobachten, „Zum Code“ führt
zurück.

![Methodenwerkstatt mit einem Fehler in Zeile 5, weil die Methode sammle keinen Wert zurückgibt](images/58-fehler-ohne-rueckgabe.png)
*Abb. 58: Ein Fehlversuch: `sammle()` hat noch kein `GIB_ZURÜCK`, der Aufruf in Zeile 5 bricht ab. Rechts unter „Gebaute Methoden“ stehen alle vier Runen.*

![Methode sammle mit dem Baustein GIB_ZURÜCK gesammelt und geöffnetem Wertefeld](images/59-rueckgabe-korrigiert.png)
*Abb. 59: Die korrigierte Methode: Der Baustein „Wert zurückgeben“ liefert `gesammelt` an den Aufrufer.*

**Warum:** Eine Methode fasst eine wiederholte Folge unter einem Namen zusammen; jeder Aufruf ist
nur ein Block. Unterschiede werden zu Parametern: Die beiden Runen unterscheiden sich nur in der
Richtung, die Altäre nur in der Menge. Methoden haben eigenen Speicher, deshalb kennt `sammle` die
Variable `kristalle` nicht. Die Methode gibt die gesammelte Menge mit `GIB_ZURÜCK` zurück, und der
Aufrufer verrechnet sie. In Java entspricht das:

```java
int kristalle = 0;
kristalle += sammle();
kristalle += sammle();
kristalle -= legeAb(3);
kristalle -= legeAb(5);

static int sammle() {
    gehe(1);
    int gesammelt = sammleAlle();
    gehe(1);
    return gesammelt;
}
```

**Alternativen:**

-   Ein zweiter Weg mit Methoden, die `kristalle` als Parameter erhalten und den neuen Stand
    zurückgeben ([Anhang E](#e-ein-zweiter-lösungsweg-für-akt-iii)).
-   Die Lösung der Hilfe mit den Methoden `hilfeTor`, `hilfeRune`, `hilfeSammeln` und `hilfeAltar`
    ([Anhang D](#d-die-lösung-der-hilfe-in-akt-iii)).
-   Die Namen der Methoden und Parameter sind frei wählbar, solange sie nicht reserviert sind.

**Fehlversuche:**

-   Original unverändert ausführen: `Hauptprogramm: 28 Blöcke, höchstens 8 erlaubt. Fasse Anweisungen in Methoden zusammen.`
-   `kristalle` in einer Methode verwenden: `Unbekannte Variable: kristalle`
-   Methode ohne `GIB_ZURÜCK`, Ergebnis aber gespeichert: `Methode sammle gibt keinen Wert zurück.`
-   Beide Aufrufe von `sammle` mit „Ergebnis ersetzen (=)“: `Variable kristalle: gezählt 5, Endwert -3. Erwartet: 8 gesammelte Kristalle, dann 0. Prüfe die Rechnung beim Sammeln und Ablegen.`
-   Kristalle sammeln, bevor die Rune aktiviert ist: „Der Runenstein hat dieses Kristallfeld noch
    nicht freigegeben.“ Ablegen ohne genug Kristalle: „Nox hat nicht genug Kristalle für diese
    Ablage.“
-   Mehr als sechs Blöcke in einer Methode lehnt die Werkstatt beim Bauen ab.

**Hinweise im Spiel:** Tipp 2: „Höchstens acht Hauptblöcke und sechs Blöcke je Methode. Rufe eine
Methode mit Parametern mehrfach auf und verwende einen Rückgabewert. Beide Altäre müssen gefüllt
sein; Nox und kristalle müssen am Ende 0 haben.“ Tipp 3 markiert Wiederholungen und Eingaben in
Gold: „Gold markiert wiederholte Folgen und Bausteine für Eingaben und Rückgaben. Unterschiedliche
Mengen werden zu Eingaben.“

**Ergebnis:** „Geschafft! Nebenausgang offen.“ Alle sechs Prüfungen zeigen „Erfüllt“. Der
Nebenausgang am Ende des Gangs öffnet sich, Nox geht zum Labyrinth voraus. Ohne fehlgeschlagene
Ausführung gibt es „Aus einem Guss“, nach mindestens einer „Übung macht den Meister“; nach der
automatischen Lösung gibt es keines von beiden.

![Methodenwerkstatt mit sechs erfüllten Prüfungen und der Meldung Geschafft](images/60-werkstatt-geloest.png)
*Abb. 60: Die Werkstatt ist gelöst: sechsmal „Erfüllt“, das Hauptprogramm hat 8 von 8 Blöcken.*

### Schritt 14: Das Labyrinth der Entscheidungen

**Wo:** Nr. 14, Labyrinth nördlich des Werkstattgangs. Der START liegt am Eingang.

![Eingang des Labyrinths mit Nox, der Spielfigur und vier Fackeln](images/61-labyrinth-start.png)
*Abb. 61: Der START des Labyrinths. Nox wartet darauf, dass jemand aufsteigt.*

![Eingang des Labyrinths mit Kreisen, Rahmen, Punkten und grünen Beschriftungen der Debug-Anzeige](images/62-labyrinth-start-debug.png)
*Abb. 62: Debug-Ansicht (im normalen Spiel nicht sichtbar): Nox hat einen großen cyanfarbenen Reichweitenkreis, einen roten Kollider, einen weißen Rahmen und einen blauen Punkt. Der grüne Name `decisions-start` markiert den START, die Fackeln haben eigene Kreise. Der breite weiße Rahmen ist das Tor `act3-gate-start`/`act3-gate-end` am Ausgang der Werkstatt, daneben steht `methods-exit`.*

**Aufgabe:** „Führe die Rune mit Nox' aktuellen Werten aus und wähle die Tür des ausgeführten
Zweigs.“ Das Labyrinth hat sechs Kreuzungen. An jeder zeigt das Runenbuch eine Entscheidungsrune
mit verschachtelten `WENN`/`SONST`-Blöcken und die aktuellen Werte von Nox: Kraft, Energie und
Temperatur.

**Lösung:**

1.  Beim Betreten meldet das Spiel „Nox betritt das Labyrinth. Steige auf Nox auf.“ Akt IV beginnt,
    und das Spiel speichert.
2.  Nox benutzen. Die Person sitzt auf und das Runenbuch öffnet sich. Nox läuft zu Kreuzung 1:
    „Lies von oben nach unten. Welcher Zweig führt zu LINKS oder RECHTS?“
3.  Die Rune mit den angezeigten Werten von oben nach unten auswerten und über der Tür „LINKS“ oder
    „RECHTS“ wählen.
4.  Richtige Tür: „Die Tür führt weiter. Nox folgt dem ausgeführten Zweig.“ Auf dem Weg ändern sich
    seine Werte, an der nächsten Kreuzung stehen die neuen Werte im Runenbuch.
5.  Nach Kreuzung 6 ist das Herzfeuer erreicht.

![Runenbuch an Kreuzung 1 mit der Rune, den Werten von Nox und den Knöpfen LINKS und RECHTS](images/63-kreuzung-1.png)
*Abb. 63: Kreuzung 1 im ersten Versuch. Links die Rune, darunter KRAFT 45, ENERGIE 70, TEMPERATUR 22. Über den Türen stehen LINKS und RECHTS.*

Kreuzung 1 im ersten Versuch:

```
WENN Energie > 50:
    WENN Kraft >= 40:
        RECHTS
    SONST:
        LINKS
SONST:
    LINKS
```

Energie 70 > 50 ist wahr, also gilt der eingerückte Block. Kraft 45 >= 40 ist wahr: RECHTS.

Die richtigen Türen hängen von den Startwerten ab. Diese wechseln nicht zufällig, sondern nach der
Zahl der Fehlversuche: Versuch 1 nutzt Variante 1, nach dem ersten Fehlversuch folgt Variante 2 und
so weiter; nach Variante 4 beginnt es wieder bei 1.

| Variante | Start (K/E/T) | K1 | K2 | K3 | K4 | K5 | K6 |
| --- | --- | --- | --- | --- | --- | --- | --- |
| 1 | 45/70/22 | RECHTS | RECHTS | LINKS | LINKS | RECHTS | LINKS |
| 2 | 50/90/21 | RECHTS | LINKS | RECHTS | RECHTS | LINKS | LINKS |
| 3 | 35/70/15 | LINKS | LINKS | RECHTS | RECHTS | RECHTS | LINKS |
| 4 | 40/75/27 | RECHTS | RECHTS | LINKS | LINKS | LINKS | RECHTS |

Alle sechs Runen, die Werte an jeder Kreuzung und die Änderungen unterwegs stehen in
[Anhang B](#b-die-sechs-entscheidungsrunen).

**Warum:** Die Runen sind verschachtelte `if`/`else`-Anweisungen. Ausgewertet wird nur der Weg,
den die Bedingungen vorgeben; übersprungene Blöcke zählen nicht. Kreuzung 1 lautet in Java:

```java
if (energie > 50) {
    if (kraft >= 40) {
        rechts();
    } else {
        links();
    }
} else {
    links();
}
```

Spätere Runen prüfen `UND` (`&&`, beide Teile wahr) und `ODER` (`||`, ein Teil genügt) und
unterscheiden `>` von `>=`. Weil sich die Werte unterwegs ändern, muss an jeder Kreuzung neu
gerechnet werden.

**Alternativen:** Nur eine Person reitet; andere erhalten „Ein anderer Spieler reitet Nox.“ An jeder
Kreuzung liegt auf einem Tisch ein farbiger Kristall. Benutzt man ihn, nennt er die Änderung auf dem
folgenden Wegstück, etwa `Schwellenrune: ENERGIE -30`; der letzte meldet „Das Herzfeuer erwacht.“
Für die Lösung sind die Kristalle nicht nötig, weil das Runenbuch die aktuellen Werte zeigt.

**Fehlversuche:**

-   Falsche Tür: „Diese Tür führt zurück. Nox läuft durch den Rückgang zum START.“ Dort folgt
    „Zurück am START. Nox trägt neue Startwerte.“ Nach „Weiter“ meldet Nox „Nox setzt seinen Weg
    fort.“ und an Kreuzung 1 „Neue Werte, neue Entscheidung. Lies die Rune erneut.“
-   Das Questlog zeigt je Versuch alle Entscheidungen, etwa `Kreuzung 1 · K45 E70 T22 · RECHTS · richtig` oder mit „falsch, zurück zum START“.

![Labyrinth mit der Meldung, dass die Tür zurückführt](images/64-falsche-tuer.png)
*Abb. 64: Eine falsche Tür schickt Nox zurück zum START.*

![Runenbuch in der vereinfachten Ansicht mit eingesetzten Zahlen in den Bedingungen](images/65-tipp-werte.png)
*Abb. 65: Nach Tipp 3 setzt das Runenbuch die Werte ein, hier im zweiten Versuch: `WENN 90 > 50:` und `WENN 50 >= 40:` bei KRAFT 50, ENERGIE 90, TEMPERATUR 21.*

**Hinweise im Spiel:** Tipp 1: „Lies die Rune von oben nach unten. Setze Nox' aktuelle Werte in die
erste Bedingung ein. Ist sie wahr, gilt der eingerückte Block darunter, sonst der Block nach dem
zugehörigen SONST.“ Tipp 2: „Prüfe nur die Bedingungen auf deinem Weg; übersprungene Blöcke zählen
nicht. Bei UND müssen beide Teile wahr sein, bei ODER reicht einer. Achte auf > und >=: 50 > 50 ist
falsch, 50 >= 50 ist wahr.“ Die automatische Lösung nimmt nur an der aktuellen Kreuzung die richtige
Tür.

**Ergebnis:** „Das Herzfeuer ist erreicht. Lies die Schriftrolle vor dem Feuer, um die Opfergabe
darzubringen und den Raum abzuschließen.“ Die reitende Person steigt ab.

![Questlog mit dem Reiter Akt IV und den sechs richtigen Entscheidungen des zweiten Versuchs](images/66-questlog-labyrinth.png)
*Abb. 66: Das Questlog nach dem Labyrinth: Versuch 2 mit sechs richtigen Entscheidungen und den Werten an jeder Kreuzung.*

### Schritt 15: Die Opfergabe am Herzfeuer

**Wo:** Nr. 15, Labyrinth, ganz oben. Vor der Feuerschale liegt die Schriftrolle.

![Raum mit Nox und einer brennenden Feuerschale, an der zwei violette Kristalle liegen](images/67-herzfeuer.png)
*Abb. 67: Das Herzfeuer. Neben der Feuerschale liegen zwei violette Kristalle, darunter die Schriftrolle.*

![Das Herzfeuer mit Kreisen, Rahmen und grünen Beschriftungen der Debug-Anzeige](images/68-herzfeuer-debug.png)
*Abb. 68: Debug-Ansicht (im normalen Spiel nicht sichtbar): Um Nox liegen ein großer cyanfarbener Kreis und ein weißer Rahmen. Die Feuerschale hat einen grünen Rahmen und einen Kreis, die grünen Namen nennen an den Kristallen Punkte wie `decisions-heart-offering-42.0`. Darunter liegt die Schriftrolle mit `decisions-heart-inscription` und ihrem Reichweitenkreis.*

**Aufgabe:** „Lies die Schriftrolle vor dem Herzfeuer und bringe die Opfergabe dar.“

**Lösung:** Die Schriftrolle benutzen. Es erscheint „Am Herzfeuer“ mit dem Text „Lege die Kristalle
ins Herzfeuer.“ Dann „Opfergabe darbringen“ wählen.

![Meldung, dass das Herzfeuer erreicht ist, über Nox und der Feuerschale](images/69-herzfeuer-erreicht.png)
*Abb. 69: Nach Kreuzung 6 verweist die Meldung auf die Schriftrolle vor dem Feuer.*

![Dialog Am Herzfeuer mit dem Knopf Opfergabe darbringen](images/70-opfergabe.png)
*Abb. 70: Der Dialog „Am Herzfeuer“. Er warnt, dass das Spiel nach dem Abspann für alle endet.*

**Warum:** Die Opfergabe schließt die Geschichte ab. Ein Rätsel steckt darin nicht mehr.

**Alternativen:** Jede Person kann die Schriftrolle benutzen.

**Fehlversuche:** keine.

**Hinweise im Spiel:** Die Meldung nach Kreuzung 6 und die Aufgabe im Questlog.

**Ergebnis:** Die Kristalle verschwinden, das Herzfeuer brennt, und der Abspann beginnt für alle
([Abschnitt 10](#10-ende-des-spiels)).

## 8. Mehrspieler

Der Raum ist für eine oder zwei Personen gebaut, jede an einem eigenen Rechner im selben Netz. Über
das Internet oder zu zweit an einem Bildschirm geht es nicht. Eine Person hostet, die andere tritt
mit der Adresse aus „Client Infos“ und Port 7777 bei ([Abschnitt 5](#5-bedienung)). Der Rechner des
Hosts entscheidet über Fortschritt, Türen, Runen und Achievements; der andere Rechner zeigt an und
schickt Eingaben.

**Gemeinsam:**

-   Die Seelenwerkbank in Akt I können beide gleichzeitig öffnen. Sie sehen denselben Stand; was eine
    Person einsetzt, sieht auch die andere.
-   Eine gesammelte Rune verschwindet für beide vom Tisch und steht in der gemeinsamen
    Kellersteuerung bereit. Die Räumaufträge zählen für die Gruppe.
-   Das Questlog ist gemeinsam, ebenso die abgerufenen Tipps: Ein Tipp gilt für die ganze Gruppe.
-   Den Abspann sehen beide ([Abschnitt 10](#10-ende-des-spiels)).

**Getrennt:**

-   Jede Person hat ihre eigene Spielfigur und öffnet ihre eigenen Fenster.
-   Einige Achievements erhält nur die Person, die sie auslöst, etwa „Passt doch fast“ oder „Auf
    Sicht“; die übrigen erhalten alle ([Abschnitt 9](#9-optionales-und-geheimnisse)). Jeder Rechner
    speichert seine Achievements selbst.
-   Die Frage nach dem Tracking stellt jeder Rechner beim Start für sich.

**Gesperrt:**

-   Methodenwerkstatt (Akt III): Wer das Steuerbuch zuerst öffnet, bearbeitet den Code. Die andere
    Person sieht ihn nur und kann nicht ausführen; ihre Rückmeldung endet mit „· Ein anderer Spieler
    bearbeitet den Code.“ Die Sperre endet, wenn die bearbeitende Person das Fenster schließt, das
    Spiel verlässt oder die Verbindung verliert. Die automatische Lösung kann nur die bearbeitende
    Person einsetzen, sonst meldet das Spiel „Nur der bearbeitende Spieler kann die Lösung einsetzen.
    Warte, bis alle Änderungen gespeichert sind.“
-   Labyrinth (Akt IV): Nur eine Person reitet Nox. Aufsteigen geht aus höchstens sieben Feldern
    Abstand. Wer als Zweites aufsteigen will, erhält „Ein anderer Spieler reitet Nox.“ Der Platz wird
    frei, wenn die reitende Person das Spiel verlässt oder das Herzfeuer erreicht ist.
-   Steht eine Spielfigur im Weg, wartet Nox, bis der Weg frei ist. Die Meldungen lauten etwa „Nox
    wartet auf einen freien Rückweg.“, „Nox wartet auf einen freien Weg zur Schleuse.“ oder „Nox
    wartet auf einen freien Weg in der Werkstatt.“ Bei der Aktivierung in Akt I bricht er mit
    „Aktivierung unterbrochen. Laufweg blockiert.“ ab, im Labyrinth mit „Der Zugang ist blockiert.
    Räume den Weg frei und wähle Weiter.“

**Speichern und Tracking:** Nur der Host speichert, in `soulweaver-save.json` auf seinem Rechner.
Zum Fortsetzen startet der Host mit „Fortsetzen“, die zweite Person tritt wie zu Beginn bei. Mit
Tracking zeichnet das Spiel unter anderem jeden abgerufenen Tipp auf. Nur mit Einwilligung gibt es
einen Fragebogen vor dem Spiel und einen nach dem Spiel.

**Aufteilung:** Eine sinnvolle Arbeitsteilung zu zweit:

| Akt | Person A | Person B |
| --- | --- | --- |
| I | liest den Bindungsplan vor | setzt Gefäße und Essenzen ein |
| II | sammelt Runen im Archiv und vergleicht ihren Code | bedient die Kellersteuerung und beobachtet Nox am Sehstein |
| III | bearbeitet den Code in der Methodenwerkstatt | liest Journal und Prüfungen und rechnet die Kristalle mit |
| IV | reitet Nox und wählt die Türen | wertet die Rune unabhängig aus und liest die Kristalle |

## 9. Optionales und Geheimnisse

Der Raum hat 18 Achievements. Versteckte Achievements stehen in der Übersicht bis zur Freischaltung nur als „Verstecktes Achievement“. Die Spalte „erhält“ sagt, ob alle Personen der Gruppe das Achievement bekommen oder nur die Person, die es auslöst.

| Achievement | Beschreibung im Spiel | versteckt | erhält | So geht es |
| --- | --- | --- | --- | --- |
| Im Rhythmus | „Sammelt eure erste Rhythmusrune.“ | nein | alle | erste Rune selbst sammeln (Schritt 7) |
| Das ganze Archiv | „Sammelt alle 24 Rhythmusrunen in einem Durchlauf.“ | nein | alle | alle 24 Runen ohne automatische Lösung sammeln, #1 und #2 liegen in der Schmiede |
| Seelenweber | „Vervollständigt Nox' Seelenbindung.“ | nein | alle | Schritt 5 |
| Passt doch fast | „Versuche, eine Essenz in ein Gefäß des falschen Typs zu füllen.“ | ja | Person | etwa `3.5` auf die Eisenkiste ziehen |
| Neu befüllt | „Ersetze einen gespeicherten Wert durch einen anderen, ohne das Gefäß zu leeren.“ | ja | Person | eine andere Essenz auf eine gefüllte Fassung ziehen |
| Noch fünf Minuten | „Setze Nox' Eigenschaft Aktiviert auf false.“ | ja | Person | Essenz `false` in Aktiviert |
| Licht aus | „Lösche eine brennende Fackel.“ | ja | Person | eine Fackel benutzen |
| Ähm...? | „Lösche das Herzfeuer. Dafür sind wir den ganzen Weg hierhergekommen?“ | ja | Person | die Feuerschale am Herzfeuer benutzen |
| Blackout | „Sorgt dafür, dass alle Fackeln im Escape Room gleichzeitig aus sind. Wer braucht schon Licht?“ | ja | alle | alle Fackeln löschen, die im Keller über den Sehstein |
| Auf Sicht | „Beobachte Nox durch den Sehstein im Keller.“ | nein | Person | den Sehstein öffnen |
| Läuft | „Schließt den ersten Räumauftrag im Keller ab.“ | nein | alle | Schritt 8 |
| Fehler gefunden | „Schließt einen Keller-Auftrag nach mindestens einem Fehlversuch an derselben Arbeitsposition ab.“ | ja | alle | an einer Arbeitsposition erst eine falsche, dann die richtige Rune |
| Dreht sich im Kreis | „Lasst die endlose Drehrune bis zum Sicherheitsstopp laufen und Nox zurückkehren.“ | ja | alle | Rune #22 `archive-spin` ausführen und warten, bis Nox zurück ist |
| Mit Nebenwirkungen | „Schließt alle fünf Räumaufträge ab und öffnet den Weg aus der Werkstatt.“ | nein | alle | Schritt 12 |
| Auf Anhieb | „Schließt alle fünf Keller-Aufträge in einem Durchlauf ohne fehlgeschlagenes Steuerprogramm ab.“ | nein | alle | fünfmal sofort die passende Rune, ohne automatische Lösung |
| Aus einem Guss | „Schließt Valerius' Methodenprüfung ohne fehlgeschlagene Ausführung ab.“ | nein | alle | Schritt 13 beim ersten „Ausführen“ lösen, ohne automatische Lösung |
| Übung macht den Meister | „Schließt Valerius' Methodenprüfung nach mindestens einer fehlgeschlagenen Ausführung ab.“ | nein | alle | Schritt 13 nach mindestens einem Fehlversuch selbst lösen |
| Valerius wäre stolz | „Schalte alle anderen Achievements dieses Raums frei, auch über mehrere Durchläufe.“ | nein | Person | alle 17 anderen freischalten |

„Auf Anhieb“ und „Fehler gefunden“ schließen sich in einem Durchlauf aus, ebenso „Aus einem Guss“
und „Übung macht den Meister“. Für „Valerius wäre stolz“ sind deshalb mindestens zwei Durchläufe
nötig. Achievements bleiben über Durchläufe erhalten; jeder Rechner speichert sie in
`soulweaver-achievement-unlock.json`.

![Achievement-Übersicht mit 14 von 18 freigeschalteten Achievements](images/71-achievements.png)
*Abb. 71: Die Übersicht „Achievements“ aus dem Hauptmenü oder dem Pausemenü, hier mit „14 / 18 freigeschaltet“.*

![Das gelöschte Herzfeuer mit Nox daneben und der Einblendung Licht aus](images/72-licht-aus.png)
*Abb. 72: Das gelöschte Herzfeuer. Das erste Löschen einer Fackel ergibt „Licht aus“; beim Herzfeuer kommt „Ähm...?“ dazu.*

**Ohne Funktion für den Lösungsweg:**

-   Fackeln: Jede Fackel lässt sich durch Benutzen an- und ausschalten, die Fackeln im Keller nur im
    Bild des Sehsteins. Das Herzfeuer zählt als Fackel; die Opfergabe entzündet es wieder.
-   Die farbigen Kristalle an den Kreuzungen des Labyrinths nennen die Änderung der Werte auf dem
    folgenden Wegstück. Das Runenbuch zeigt die Werte ohnehin an.
-   Der Sehstein zeigt Nox im Keller. Die Kellersteuerung meldet Erfolg und Fehler auch ohne ihn.
-   19 der 24 Schleifenrunen passen zu keinem Auftrag. Sie eignen sich zum Vergleichen und für
    „Das ganze Archiv“ ([Anhang A](#a-alle-24-schleifenrunen)).

## 10. Ende des Spiels

**Ablauf:**

1.  Eine Person benutzt die Schriftrolle vor dem Herzfeuer und wählt im Dialog „Am Herzfeuer“ den
    Knopf „Opfergabe darbringen“ (Schritt 15).
2.  Das Spiel löscht den Spielstand. Die Kristalle verschwinden, das Herzfeuer brennt, und alle
    offenen Fenster schließen sich.
3.  Jede Person sieht den Abspann in zwei Bildern und klickt sich hindurch.
4.  Wer fertig ist, sieht „Geschafft!“ und „Warte, bis alle ihre Reise beendet haben.“
5.  Sobald alle den Abspann beendet haben, folgt mit Tracking der Fragebogen nach dem Spiel. Danach
    endet das Spiel; ohne Tracking endet es sofort.

![Schwarzes Bild mit dem Text, dass die Kristalle im Herzfeuer verglühen](images/73-abspann.png)
*Abb. 73: Das erste Bild des Abspanns: „Die Kristalle verglühen im Herzfeuer.“*

![Schwarzes Bild mit dem Abschlusstext Du hast es geschafft](images/74-abschluss.png)
*Abb. 74: Das zweite Bild nennt die vier Werkzeuge der Reise: Variablen, Schleifen, Methoden und Bedingungen.*

**Neu starten oder fortsetzen:** Nach dem Ende gibt es keinen Spielstand mehr, „Fortsetzen“ fehlt
also. Ein neuer Durchlauf beginnt mit „Spiel hosten“ wieder in der Schmiede. Achievements bleiben
erhalten.

## 11. Hinweise für Lehrende

### Spickzettel

| Schritt | Lösung |
| --- | --- |
| 1 | Brief lesen (nur Geschichte) |
| 2 | Gefäßkiste und Essenzkiste öffnen |
| 3 | Plan: Name `"Nox"`, Lebensenergie `125`, Mana `3.5`, Aktiviert `true`, Blickrichtung `'O'`, Schritte `17` |
| 4 | Pergament, Eisenkiste, Kristallflasche, Lichtkugel, Runenstein, Eisenkiste |
| 5 | Essenzen wie im Plan; `false` bleibt übrig |
| 6 | „Aktivieren“ |
| 7 | Runen #3, #4, #7, #11 und #15 sammeln |
| 8 | #3 `forge-press-for`: untere Reihe, 1. Tisch, links |
| 9 | #4 `bellows-while`: untere Reihe, 1. Tisch, rechts |
| 10 | #7 `chain-lift-while`: untere Reihe, 3. Tisch, links |
| 11 | #11 `cooling-channel-do-while`: oberer Block, unterste Reihe, linker Tisch, links |
| 12 | #15 `heart-gate-for`: untere Reihe, 5. Tisch, links |
| 13 | Methoden `oeffneTor()`, `aktiviereRune(richtung)`, `sammle()` mit Rückgabe, `legeAb(menge)` mit Rückgabe; Hauptprogramm mit acht Aufrufen, `kristalle +=` und `kristalle -=` |
| 14 | Versuch 1: RECHTS, RECHTS, LINKS, LINKS, RECHTS, LINKS; andere Versuche in [Anhang B](#b-die-sechs-entscheidungsrunen) |
| 15 | Schriftrolle benutzen, „Opfergabe darbringen“ |

### Häufige Hänger

| Woran Studierende hängen | Woran man es erkennt | Was man sagen kann |
| --- | --- | --- |
| Kristallflasche bei Lebensenergie (Schritt 4) | Das Spiel lehnt das Gefäß ab: „Valerius verwendet hier die Eisenkiste; Kristall ist für Bruchteile vorgesehen.“ | Ein `double` fasst zwar auch ganze Zahlen, die Lebensenergie ist aber ein `int`. Eine gute Gelegenheit, `int` und `double` zu besprechen. |
| Richtiger Typ, falscher Wert (Schritt 5) | `17` passt in die Eisenkiste der Lebensenergie, die Bindung reagiert aber nicht. | Der Wert muss genau dem Plan entsprechen. |
| Die Rune bleibt im Executor | Nox nimmt keine neue Rune an, solange er läuft oder zurückkehrt. | Nach einem Erfolg muss die Rune mit „Herausziehen“ entfernt oder durch die nächste ersetzt werden. |
| `while` oder `do-while` (Schritt 11) | Räumauftrag 4 gelingt mit `while` nie: Die Schleife prüft vorher und springt nicht. | Am Start liegt eine Grube voraus, `bodenVoraus()` ist also falsch. Die Aufgabe braucht deshalb `do-while`. |
| `bodenVoraus()` oder `amWegzeichen()` | Eine Schleife mit `while (amWegzeichen())` läuft am Start nicht los. | Die erste Bedingung fragt nach dem Feld voraus, die zweite nach dem aktuellen Feld. |
| Nox bewegt sich nicht | Eine Spielfigur steht im Weg. | Nox wartet, bis der Weg frei ist ([Abschnitt 8](#8-mehrspieler)). |
| `kristalle` in der Methode (Schritt 13) | Die Fehlermeldung `Unbekannte Variable: kristalle`, weil die Zeilen `kristalle = kristalle + gesammelt` mit in die Methode gezogen wurden. | Methoden kennen nur ihre Parameter und eigenen Variablen; die Menge geht per `GIB_ZURÜCK` zurück. |
| `GIB_ZURÜCK` fehlt | Ein Aufruf mit „Ergebnis speichern in“ bricht ab, etwa mit `Methode sammle gibt keinen Wert zurück.` | Eine Methode, deren Ergebnis gespeichert wird, muss einen Wert zurückgeben. |
| `=` statt `+=` | Mit „Ergebnis ersetzen (=)“ überschreibt der zweite Aufruf von `sammle` die ersten drei Kristalle; die Prüfung von `kristalle` scheitert. | Den Modus per Klick auf „Ergebnis addieren (+)“ bzw. „Ergebnis subtrahieren (-)“ stellen. |
| `>` und `>=` | Im Labyrinth entscheidet oft die Grenze. | `50 > 50` ist falsch, `50 >= 50` wahr. |
| Neue Werte nach einem Fehlversuch (Schritt 14) | Nach einer falschen Tür beginnt Nox am START mit anderen Werten. | Die alten Türen gelten nicht mehr; jede Rune muss neu ausgewertet werden. |

### Zeitbedarf

Die Richtwerte stammen aus dem Raumkonzept. Es sind Schätzungen; durch Spieltests sind sie noch
nicht bestätigt.

| Abschnitt | Schritte | Richtwert |
| --- | --- | --- |
| Einführung und Brief | 1 | 3 Min. |
| Akt I: Variablen | 2 bis 6 | 10 Min. |
| Akt II: Schleifen | 7 bis 12 | 15 Min. |
| Akt III: Methoden | 13 | 20 bis 25 Min. |
| Akt IV: Bedingungen | 14 | 10 Min. |
| Abschluss | 15 | 2 Min. |
| **Gesamt** | | **60 bis 65 Min.** |

Akt III ist der längste Abschnitt. Wer in Akt II alle 24 Runen sammelt und durchprobiert, braucht
dort deutlich länger. Das Speichern zu Beginn der Akte II, III und IV erlaubt, das Spiel auf
mehrere Termine zu verteilen.

### Technische Probleme

| Problem | Abhilfe |
| --- | --- |
| Windows blockiert das Spiel | „Weitere Informationen“ und dann „Trotzdem ausführen“ wählen |
| Das Spiel startet unter Windows nicht oder meldet fehlende Dateien | Die ZIP-Datei zuerst mit „Alle extrahieren…“ entpacken und nicht aus dem Archiv heraus starten |
| Unter macOS passiert beim Doppelklick nichts | Prüfen, ob Temurin 25 installiert ist, und das Spiel über das Terminal starten |
| Beim Hosten fragt das System nach Netzwerkzugriff | unter Windows „Zugriff zulassen“, auf dem Mac „Erlauben“ |
| Person 2 findet den Host nicht („Verbindung abgelehnt“) | Beide im selben WLAN? Adresse aus „Client Infos“ genau übernommen? Firewall des Hosts freigeben. Manche WLANs in Hochschulen oder Hotels verbieten Verbindungen zwischen Geräten; dann z. B. den Hotspot eines Handys nutzen. |
| „Fortsetzen“ fehlt | Der Spielstand liegt nur auf dem Rechner des Hosts im Startordner; nach dem Ende des Spiels ist er gelöscht |

Weitere Fehler lassen sich unter [Issues](https://github.com/Dungeon-CampusMinden/Dungeon/issues) melden.

### Debug-Ansichten

Die Abbildungen 12, 26, 53, 62 und 68 zeigen die Debug-Anzeige, die es nur in einem Entwicklerbuild mit aktivem Debugger gibt, eingeschaltet mit F3. Sie zeichnet Bildgrenzen (grüne Rahmen), Kollider (rot: fest und blockierend, weiß: durchlässig), Reichweiten der Interaktion (cyanfarbene Kreise), Positionen (orange Punkte), abweichende Mittelpunkte (blaue Punkte) und Blickrichtungen (gelbe Striche mit Querstrich am Ende) ein und nennt Punkte aus der Leveldatei mit grünen Namen (hervorgehobene in Gelb); so ist zu sehen, aus welchem Abstand sich ein Objekt benutzen lässt und wo Tore und Auslöser liegen.

## Anhang

### A. Alle 24 Schleifenrunen

Die Nummern folgen der festen Reihenfolge der Runen im Spiel; das Questlog nennt sie beim Ausführen,
etwa `Schleifenrune 3 · for · Ziel erreicht`. Farbe: blau = `while`, violett = `do-while`,
orange = `for`. Die Tabelle zeigt, was jede Rune an jedem Räumauftrag bewirkt.

| Nr. | Rune | Auftrag 1 | Auftrag 2 | Auftrag 3 | Auftrag 4 | Auftrag 5 |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | `forge-press-while` | Ziel verfehlt | Ziel verfehlt | Ziel verfehlt | Ziel verfehlt | Ziel verfehlt |
| 2 | `forge-press-do-while` | Ziel verfehlt | Ziel verfehlt | Eindringling | Grube | Ziel verfehlt |
| 3 | `forge-press-for` | **passt** | Ziel verfehlt | Eindringling | Grube | Ziel verfehlt |
| 4 | `bellows-while` | Ziel verfehlt | **passt** | Eindringling | Ziel verfehlt | Ziel verfehlt |
| 5 | `bellows-do-while` | Blickrichtung | Blickrichtung | Eindringling | Grube | Wand/Weg |
| 6 | `bellows-for` | Ziel verfehlt | Ziel verfehlt | Eindringling | Grube | Ziel verfehlt |
| 7 | `chain-lift-while` | Ziel verfehlt | Blickrichtung | **passt** | Ziel verfehlt | Ziel verfehlt |
| 8 | `chain-lift-do-while` | Ziel verfehlt | Blickrichtung | Eindringling | Grube | Ziel verfehlt |
| 9 | `chain-lift-for` | Ziel verfehlt | Ziel verfehlt | Ziel verfehlt | Grube | Ziel verfehlt |
| 10 | `cooling-channel-while` | Sprung ohne Grube | Sprung ohne Grube | Sprung ohne Grube | Ziel verfehlt | Sprung ohne Grube |
| 11 | `cooling-channel-do-while` | Sprung ohne Grube | Sprung ohne Grube | Sprung ohne Grube | **passt** | Sprung ohne Grube |
| 12 | `cooling-channel-for` | Sprung ohne Grube | Sprung ohne Grube | Sprung ohne Grube | Sprung ohne Grube | Sprung ohne Grube |
| 13 | `heart-gate-while` | Ziel verfehlt | Ziel verfehlt | Ziel verfehlt | Ziel verfehlt | Ziel verfehlt |
| 14 | `heart-gate-do-while` | Wand/Weg | Ziel verfehlt | Eindringling | Grube | Ziel verfehlt |
| 15 | `heart-gate-for` | Wand/Weg | Wand/Weg | Eindringling | Grube | **passt** |
| 16 | `archive-patrol` | Wand/Weg | Wand/Weg | Ziel verfehlt | Wand/Weg | Wand/Weg |
| 17 | `archive-turn-left` | Wand/Weg | Ziel verfehlt | Ziel verfehlt | Wand/Weg | Wand/Weg |
| 18 | `archive-turn-right` | Wand/Weg | Ziel verfehlt | Wand/Weg | Ziel verfehlt | Ziel verfehlt |
| 19 | `archive-backtrack` | Wand/Weg | Wand/Weg | Wand/Weg | Wand/Weg | Wand/Weg |
| 20 | `archive-short` | Ziel verfehlt | Ziel verfehlt | Eindringling | Grube | Ziel verfehlt |
| 21 | `archive-long` | Wand/Weg | Wand/Weg | Eindringling | Grube | Wand/Weg |
| 22 | `archive-spin` | ohne Halt | ohne Halt | ohne Halt | ohne Halt | ohne Halt |
| 23 | `archive-jump` | Sprung ohne Grube | Sprung ohne Grube | Sprung ohne Grube | Ziel verfehlt | Sprung ohne Grube |
| 24 | `archive-attack` | Ziel verfehlt | Ziel verfehlt | Ziel verfehlt | Ziel verfehlt | Ziel verfehlt |

| Kurzform | Meldung im Spiel |
| --- | --- |
| **passt** | Auftrag erledigt |
| Ziel verfehlt | „Zielmarke nicht erreicht.“ |
| Blickrichtung | „Blickrichtung falsch.“ |
| Wand/Weg | „Wand oder Hindernis erreicht. Bewegung gestoppt.“ oder „Weg verlassen. Bewegung gestoppt.“, je nachdem, ob Nox an eine Wand stößt oder auf ein Feld neben dem Weg tritt |
| Eindringling | „Ein Eindringling versperrt den Weg.“ |
| Grube | „Grube voraus. Schritt gestoppt.“ |
| Sprung ohne Grube | „Sprung ohne Grube voraus.“ |
| ohne Halt | „Ausführung ohne Halt abgebrochen.“ (Sicherheitsstopp) |

Vor der Meldung steht „Programm beendet.“ oder „Programm gestoppt.“, danach „Nox kehrt zurück.“ In
Auftrag 3 steht der Eindringling nach jedem Fehlversuch wieder auf seinem Feld.

Der Code aller Runen, wie ihn der Tooltip in der Kellersteuerung zeigt, mit Farbe und Fundort:

**#1 `forge-press-while`** (blau, `while`; Schmiede, oben links)

```java
while (amWegzeichen()) {
    schritt();
}
linksDrehen();
```

**#2 `forge-press-do-while`** (violett, `do-while`; Schmiede, links Mitte)

```java
do {
    schritt();
} while (amWegzeichen());
linksDrehen();
```

**#3 `forge-press-for`** (orange, `for`; Archiv, untere Reihe, 1. Tisch, links)

```java
for (int i = 0; i < 3; i++) {
    schritt();
}
linksDrehen();
```

**#4 `bellows-while`** (blau, `while`; Archiv, untere Reihe, 1. Tisch, rechts)

```java
while (bodenVoraus()) {
    schritt();
}
linksDrehen();
```

**#5 `bellows-do-while`** (violett, `do-while`; Archiv, untere Reihe, 2. Tisch, links)

```java
do {
    schritt();
} while (!amWegzeichen());
rechtsDrehen();
```

**#6 `bellows-for`** (orange, `for`; Archiv, untere Reihe, 2. Tisch, rechts)

```java
for (int i = 0; i < 2; i++) {
    schritt();
}
linksDrehen();
```

**#7 `chain-lift-while`** (blau, `while`; Archiv, untere Reihe, 3. Tisch, links)

```java
while (bodenVoraus()) {
    angreifen();
    schritt();
}
rechtsDrehen();
```

**#8 `chain-lift-do-while`** (violett, `do-while`; Archiv, untere Reihe, 3. Tisch, rechts)

```java
do {
    schritt();
    angreifen();
} while (bodenVoraus());
rechtsDrehen();
```

**#9 `chain-lift-for`** (orange, `for`; Archiv, untere Reihe, 4. Tisch, links)

```java
for (int i = 0; i < 2; i++) {
    angreifen();
    schritt();
}
rechtsDrehen();
```

**#10 `cooling-channel-while`** (blau, `while`; Archiv, untere Reihe, 4. Tisch, rechts)

```java
while (bodenVoraus()) {
    springen();
    schritt();
}
rechtsDrehen();
```

**#11 `cooling-channel-do-while`** (violett, `do-while`; Archiv, oberer Block, unterste Reihe, linker Tisch, links)

```java
do {
    springen();
    schritt();
} while (bodenVoraus());
rechtsDrehen();
```

**#12 `cooling-channel-for`** (orange, `for`; Archiv, oberer Block, unterste Reihe, linker Tisch, rechts)

```java
for (int i = 0; i < 2; i++) {
    springen();
    schritt();
}
rechtsDrehen();
```

**#13 `heart-gate-while`** (blau, `while`; Archiv, oberer Block, unterste Reihe, rechter Tisch, links)

```java
while (amWegzeichen()) {
    schritt();
    linksDrehen();
    schritt();
    rechtsDrehen();
}
```

**#14 `heart-gate-do-while`** (violett, `do-while`; Archiv, oberer Block, unterste Reihe, rechter Tisch, rechts)

```java
do {
    schritt();
    linksDrehen();
    schritt();
    rechtsDrehen();
} while (amWegzeichen());
```

**#15 `heart-gate-for`** (orange, `for`; Archiv, untere Reihe, 5. Tisch, links)

```java
for (int i = 0; i < 2; i++) {
    schritt();
    linksDrehen();
    schritt();
    rechtsDrehen();
}
```

**#16 `archive-patrol`** (orange, `for`; Archiv, untere Reihe, 5. Tisch, rechts)

```java
for (int i = 0; i < 2; i++) {
    linksDrehen();
    schritt();
}
```

**#17 `archive-turn-left`** (orange, `for`; Archiv, oberer Block, mittlere Reihe, rechter Tisch, rechts)

```java
for (int i = 0; i < 1; i++) {
    linksDrehen();
    schritt();
}
```

**#18 `archive-turn-right`** (orange, `for`; Archiv, oberer Block, mittlere Reihe, rechter Tisch, links)

```java
for (int i = 0; i < 1; i++) {
    rechtsDrehen();
    schritt();
}
```

**#19 `archive-backtrack`** (orange, `for`; Archiv, oberer Block, oberste Reihe, linker Tisch, links)

```java
for (int i = 0; i < 1; i++) {
    linksDrehen();
    linksDrehen();
    schritt();
}
```

**#20 `archive-short`** (orange, `for`; Archiv, oberer Block, oberste Reihe, linker Tisch, rechts)

```java
for (int i = 0; i < 1; i++) {
    schritt();
}
```

**#21 `archive-long`** (orange, `for`; Archiv, oberer Block, oberste Reihe, rechter Tisch, links)

```java
for (int i = 0; i < 9; i++) {
    schritt();
}
```

**#22 `archive-spin`** (blau, `while`; Archiv, oberer Block, oberste Reihe, rechter Tisch, rechts)

```java
while (true) {
    linksDrehen();
}
```

**#23 `archive-jump`** (orange, `for`; Archiv, oberer Block, mittlere Reihe, linker Tisch, links)

```java
for (int i = 0; i < 1; i++) {
    springen();
}
```

**#24 `archive-attack`** (orange, `for`; Archiv, oberer Block, mittlere Reihe, linker Tisch, rechts)

```java
for (int i = 0; i < 1; i++) {
    angreifen();
}
```

### B. Die sechs Entscheidungsrunen

Die Runen im Format des Runenbuchs. Sie sind in jedem Versuch gleich; nur die Startwerte von Nox
wechseln. Die Änderungen auf dem Weg wirken nur nach der richtigen Tür, denn eine falsche Tür schickt
Nox zurück zum START.

**Kreuzung 1**

```
WENN Energie > 50:
    WENN Kraft >= 40:
        RECHTS
    SONST:
        LINKS
SONST:
    LINKS
```

Auf dem Weg zur nächsten Kreuzung: `Schwellenrune: ENERGIE -30`.

**Kreuzung 2**

```
WENN Energie >= 60:
    WENN Temperatur < 25:
        LINKS
    SONST:
        RECHTS
SONST:
    WENN Kraft >= 40:
        RECHTS
    SONST:
        LINKS
```

Auf dem Weg zur nächsten Kreuzung: `Kristallquelle: ENERGIE +30`.

**Kreuzung 3**

```
WENN Energie >= 50:
    WENN Temperatur > 20:
        WENN Kraft >= 50:
            RECHTS
        SONST:
            LINKS
    SONST:
        RECHTS
SONST:
    LINKS
```

Auf dem Weg zur nächsten Kreuzung: `Kraftquelle: KRAFT +10 · Feuerrune: TEMPERATUR +5`.

**Kreuzung 4**

```
WENN Energie >= 50:
    WENN Temperatur > 25:
        WENN Kraft >= 60:
            RECHTS
        SONST:
            LINKS
    SONST:
        WENN Kraft >= 40:
            RECHTS
        SONST:
            LINKS
SONST:
    LINKS
```

Auf dem Weg zur nächsten Kreuzung: `Schmiederune: KRAFT +13 · ENERGIE -15`.

**Kreuzung 5**

```
WENN Energie >= 50:
    WENN Temperatur > 25:
        WENN Kraft > 60 UND Energie < 60:
            RECHTS
        SONST:
            LINKS
    SONST:
        RECHTS
SONST:
    LINKS
```

Auf dem Weg zur nächsten Kreuzung: `Herzglut: ENERGIE -13 · TEMPERATUR +4`.

**Kreuzung 6**

```
WENN Energie >= 40:
    WENN Kraft > 60:
        WENN Temperatur > 30 UND Energie < 50:
            WENN Kraft >= 70 ODER Temperatur > 35:
                RECHTS
            SONST:
                LINKS
        SONST:
            LINKS
    SONST:
        LINKS
SONST:
    RECHTS
```

Danach ist das Herzfeuer erreicht; der Kristall an dieser Kreuzung meldet „Das Herzfeuer erwacht.“

| Variante | K1 | K2 | K3 | K4 | K5 | K6 |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | 45/70/22 R | 45/40/22 R | 45/70/22 L | 55/70/27 L | 68/55/27 R | 68/42/31 L |
| 2 | 50/90/21 R | 50/60/21 L | 50/90/21 R | 60/90/26 R | 73/75/26 L | 73/62/30 L |
| 3 | 35/70/15 L | 35/40/15 L | 35/70/15 R | 45/70/20 R | 58/55/20 R | 58/42/24 L |
| 4 | 40/75/27 R | 40/45/27 R | 40/75/27 L | 50/75/32 L | 63/60/32 L | 63/47/36 R |

Die Tabelle nennt je Variante die Werte von Nox an jeder Kreuzung als Kraft/Energie/Temperatur und
die richtige Tür (R = RECHTS, L = LINKS). Versuch 1 nutzt Variante 1, jeder Fehlversuch schaltet zur
nächsten Variante, nach Variante 4 folgt wieder Variante 1.

### C. Valerius' Originalprogramm

So steht das Programm zu Beginn im „Hauptprogramm“ der Methodenwerkstatt (28 Blöcke):

```
ÖFFNE()
GEHE(4)
ÖFFNE()
GEHE(4)
GEHE(1)
DREHE(RECHTS)
GEHE(3)
AKTIVIERE()
GEHE(1)
DREHE(LINKS)
GEHE(3)
AKTIVIERE()
GEHE(1)
gesammelt = SAMMLE_ALLE()
GEHE(1)
kristalle = kristalle + gesammelt
GEHE(1)
gesammelt = SAMMLE_ALLE()
GEHE(1)
kristalle = kristalle + gesammelt
GEHE(1)
LEGE_AB(3)
GEHE(1)
kristalle = kristalle - 3
GEHE(1)
LEGE_AB(5)
GEHE(1)
kristalle = kristalle - 5
```

Die Wiederholungen sind gut zu erkennen: zweimal Tor öffnen, zweimal eine Rune aktivieren (nur die
Richtung unterscheidet sich), zweimal Kristalle sammeln, zweimal an einem Altar ablegen (nur die
Menge unterscheidet sich). Das erste Feld liefert drei Kristalle, das zweite fünf.

### D. Die Lösung der Hilfe in Akt III

Die automatische Lösung der Hilfe („Rätsel lösen ...“) ersetzt in der Methodenwerkstatt den Code
durch diese Lösung und führt sie aus:

```
hilfeTor():
    ÖFFNE()
    GEHE(4)

hilfeRune(richtung):
    GEHE(1)
    DREHE(richtung)
    GEHE(3)
    AKTIVIERE()

hilfeSammeln():
    GEHE(1)
    gesammelt = SAMMLE_ALLE()
    GEHE(1)
    GIB_ZURÜCK gesammelt

hilfeAltar(menge):
    GEHE(1)
    LEGE_AB(menge)
    GEHE(1)
    GIB_ZURÜCK menge
```

Hauptprogramm:

```
hilfeTor()
hilfeTor()
hilfeRune(RECHTS)
hilfeRune(LINKS)
kristalle += hilfeSammeln()
kristalle += hilfeSammeln()
kristalle -= hilfeAltar(3)
kristalle -= hilfeAltar(5)
```

Sie entspricht dem Lösungsweg aus Schritt 13 mit anderen Namen. Nach der automatischen Lösung gibt es
weder „Aus einem Guss“ noch „Übung macht den Meister“.

### E. Ein zweiter Lösungsweg für Akt III

Dieser Weg stammt aus dem früheren Walkthrough des Raums und wird weiterhin anerkannt. Statt die
gesammelte Menge zurückzugeben, erhalten die Methoden den bisherigen Stand von `kristalle` als
Parameter und geben den neuen Stand zurück. Die Aufrufe verwenden „Ergebnis ersetzen (=)“.

```
gehen():
    ÖFFNE()
    GEHE(4)

drehen(richtung):
    GEHE(1)
    DREHE(richtung)
    GEHE(3)
    AKTIVIERE()

sammeln(vorhandeneKristalle):
    GEHE(1)
    gesammelt = SAMMLE_ALLE()
    GEHE(1)
    GIB_ZURÜCK vorhandeneKristalle + gesammelt

minus(kristalle, zahl):
    GEHE(1)
    LEGE_AB(zahl)
    GEHE(1)
    GIB_ZURÜCK kristalle - zahl
```

Hauptprogramm:

```
gehen()
gehen()
drehen(RECHTS)
drehen(LINKS)
kristalle = sammeln(0)
kristalle = sammeln(kristalle)
kristalle = minus(kristalle, 3)
kristalle = minus(kristalle, 5)
```

Der Parameter `kristalle` in `minus` ist eine eigene Variable der Methode; er hat nur denselben
Namen wie die Variable im Hauptprogramm. Die Rechnung: 0 + 3 = 3, 3 + 5 = 8, 8 − 3 = 5, 5 − 5 = 0.

![Methode gehen mit den Bausteinen ÖFFNE und GEHE 4](images/75-alt-methode-gehen.png)
*Abb. 75: Die Methode `gehen()` öffnet ein Tor und geht vier Felder.*

![Methode drehen mit dem Parameter richtung](images/76-alt-methode-drehen.png)
*Abb. 76: Die Methode `drehen(richtung)`. Die Richtung kommt als Parameter in den Baustein `DREHE`.*

![Methode sammeln mit dem Parameter vorhandeneKristalle und der Rückgabe der Summe](images/77-alt-methode-sammeln.png)
*Abb. 77: Die Methode `sammeln(vorhandeneKristalle)` gibt `vorhandeneKristalle + gesammelt` zurück.*

![Methode minus mit den Parametern kristalle und zahl](images/78-alt-methode-minus.png)
*Abb. 78: Die Methode `minus(kristalle, zahl)` legt `zahl` Kristalle ab und gibt `kristalle - zahl` zurück.*

![Einstellungen des Aufrufs sammeln mit dem Argument 0 und dem Ergebnis in kristalle](images/79-alt-aufruf-erster.png)
*Abb. 79: Der erste Aufruf `kristalle = sammeln(0)`: Argument `0`, Ergebnis in `kristalle`, Modus „Ergebnis ersetzen (=)“.*

![Einstellungen des Aufrufs sammeln mit dem Argument kristalle](images/80-alt-aufruf-zweiter.png)
*Abb. 80: Der zweite Aufruf übergibt den bisherigen Stand: `kristalle = sammeln(kristalle)`.*

![Hauptprogramm mit acht Aufrufen der Methoden gehen, drehen, sammeln und minus](images/81-alt-hauptprogramm.png)
*Abb. 81: Das fertige Hauptprogramm dieses Wegs mit acht Blöcken, der erlaubten Höchstzahl.*

### F. Weitere Dokumente

-   [Raum-README mit Aufbau und Technik](../../../../game/src/rooms/soulweaver/README.md)
-   [Raumkonzept](../../room_concepts/soulweaver/soulweaver_concept.md)
-   Aktkonzepte: [Akt I, Schmiede](../../room_concepts/soulweaver/act1-golem-forge.md),
    [Akt II, Maschinenkeller](../../room_concepts/soulweaver/act2-machine-cellar.md),
    [Akt III, Methodenwerkstatt](../../room_concepts/soulweaver/act3-method-workshop.md),
    [Akt IV, Labyrinth](../../room_concepts/soulweaver/act4-decision-labyrinth.md)
-   [Pitch-Dokument](../../room_concepts/soulweaver/Pitch-Dokument_Programmieren-Einsteiger-Room.pdf)
-   [Anleitung zum Release mit Installation und Mehrspieler](../../../release/Soulweaver.md)
