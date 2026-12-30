# Lösungsbuch: The Last Hour

> **Vollständige Spoiler:** Dieses Buch nennt alle Lösungen, Fallen und Codes des Escape Rooms
> „The Last Hour“. Es ist für Lehrende gedacht, die den Raum vorbereiten oder eine Gruppe beim
> Spielen begleiten. Den Spielenden sollte es nicht vorliegen.
>
> Stand: Dezember 2026

![Hauptmenü von The Last Hour mit den Knöpfen Spiel hosten, Spiel beitreten, Achievements, Credits, Einstellungen und Beenden](images/01-titel.png)

*Abb. 1: Das Hauptmenü von „The Last Hour“ mit deutscher Oberfläche.*

## Inhalt

- [1. Steckbrief](#1-steckbrief)
- [2. Die Geschichte in Kürze](#2-die-geschichte-in-kürze)
- [3. Übersichtskarte](#3-übersichtskarte)
- [4. Ablauf auf einen Blick](#4-ablauf-auf-einen-blick)
- [5. Bedienung](#5-bedienung)
- [6. Hilfesystem](#6-hilfesystem)
- [7. Lösungsweg Schritt für Schritt](#7-lösungsweg-schritt-für-schritt)
  - [Schritt 1: Strom einschalten](#schritt-1-strom-einschalten)
  - [Schritt 2: Schreibtisch und Notiz A12B](#schritt-2-schreibtisch-und-notiz-a12b)
  - [Schritt 3: Profilblatt und Papierkorb](#schritt-3-profilblatt-und-papierkorb)
  - [Schritt 4: Anmeldung am PC](#schritt-4-anmeldung-am-pc)
  - [Schritt 5: E-Mails, Blog und Firmenseite](#schritt-5-e-mails-blog-und-firmenseite)
  - [Schritt 6: Spind und Virus](#schritt-6-spind-und-virus)
  - [Schritt 7: Entschlüsselungsregale](#schritt-7-entschlüsselungsregale)
  - [Schritt 8: Wiederherstellungsportal und Türcode](#schritt-8-wiederherstellungsportal-und-türcode)
  - [Schritt 9: Tastenfeld zum Lagerraum](#schritt-9-tastenfeld-zum-lagerraum)
  - [Schritt 10: Zwei Telefonanrufe](#schritt-10-zwei-telefonanrufe)
  - [Schritt 11: USB-Sticks im Lagerraum](#schritt-11-usb-sticks-im-lagerraum)
  - [Schritt 12: Blauer Stick und Raumsteuerung](#schritt-12-blauer-stick-und-raumsteuerung)
  - [Schritt 13: Klimaanlage verbinden](#schritt-13-klimaanlage-verbinden)
  - [Schritt 14: Papierfetzen-Puzzle](#schritt-14-papierfetzen-puzzle)
  - [Schritt 15: Tür 2 und Ausgang](#schritt-15-tür-2-und-ausgang)
- [8. Mehrspieler](#8-mehrspieler)
- [9. Optionales und Geheimnisse](#9-optionales-und-geheimnisse)
- [10. Ende des Spiels](#10-ende-des-spiels)
- [11. Hinweise für Lehrende](#11-hinweise-für-lehrende)
- [Anhang](#anhang)

## 1. Steckbrief

| Merkmal | Angabe |
| --- | --- |
| Fach/Thema | Cybersecurity: Social Engineering, Phishing, Umgang mit Zugangsdaten und Wechseldatenträgern, einfache Kodierungen |
| Lernziele | Phishing-Mails an Absender, Domain, Ton und Zeitdruck erkennen; vollständige Links prüfen und Tippfehler-Domains bemerken; angebliche Autorität am Telefon gegenprüfen; unbekannte USB-Sticks nicht ungeprüft anschließen; begründen, warum Passwörter nicht auf Zetteln oder im Papierkorb landen dürfen; Binär-, Hexadezimal-, ASCII- und Morsecode entschlüsseln |
| Zielgruppe | Lernende in Einführungen zur IT-Sicherheit ohne besondere Vorkenntnisse; Grundwissen zu Zahlensystemen hilft in Schritt 8 |
| Spielerzahl | 1–2, zu zweit über ein lokales Netz (Abschnitt 8) |
| Dauer/Zeitlimit | Countdown von 60 Minuten an der Wanduhr; Gruppen brauchen etwa 40–60 Minuten (Schätzung, Abschnitt 11) |
| Sprache(n) | Deutsch und Englisch. Das Spiel startet auf Englisch; einige Texte bleiben auch bei deutscher Oberfläche englisch (Abschnitt 5). |
| Start | Release: Paket von der [Release-Seite](https://github.com/Dungeon-CampusMinden/Dungeon/releases?q=The+Last+Hour) laden; unter Windows `TheLastHour/TheLastHour.exe`, unter Linux `TheLastHour/bin/TheLastHour` starten, auf anderen Systemen `java -jar TheLastHour.jar` (braucht Java 25). Aus dem Repository: `./gradlew :game:runTheLastHour`. Einzelheiten im [Raum-README](../../../../game/src/rooms/lasthour/README.md). |
| Speichern/Fortsetzen | Das Spiel speichert automatisch an festen Fortschrittspunkten, und zwar auf dem Rechner, der das Spiel hostet. Im Hauptmenü erscheint dann „Fortsetzen“. „Spiel hosten“ startet nach einer Rückfrage neu und überschreibt den Stand. |
| Tracking | Beim Start fragt das Spiel nach einer Einwilligung. Mit Zustimmung zeichnet es Versuche und Fortschritt in einer Datei auf dem Host-Rechner auf und zeigt vor und nach dem Spiel einen kurzen Fragebogen. Ohne Zustimmung entfallen Aufzeichnung und Fragebogen. |

## 2. Die Geschichte in Kürze

Dr. Elias Mertens, leitender Sicherheitsforscher bei Ciphera Labs, arbeitete an einem streng
vertraulichen Projekt. Kurz vor seinem Verschwinden meldete er ungewöhnliche Zugriffsversuche
und verdächtige Kontaktanfragen. Seit 72 Stunden fehlt jede Spur von ihm, sein Büro wurde
durchwühlt.

Die Spielenden dringen in das Büro ein. Dabei lösen sie einen Alarm aus, und die Tür verriegelt
sich hinter ihnen. Eine Uhr an der Wand zählt 60 Minuten herunter. Der Einführungsdialog nennt
den Auftrag: die letzten Schritte von Dr. Mertens nachvollziehen, an seinen PC gelangen und
seine Kommunikation untersuchen. Er warnt zugleich, dass sich unter den hilfreichen Nachrichten
„gezielte Manipulationsversuche“ befinden können.

Im Lauf des Spiels melden sich per Mail und Telefon Menschen, die angeblich helfen wollen.
Einige von ihnen lügen. Zum Schluss setzen die Spielenden einen zerrissenen Zettel mit dem
Codenamen „Mythos“ zusammen, öffnen die Bürotür und erfahren im Abspann, dass die
Projektunterlagen in einem Schließfach im 6. Stock liegen. Läuft die Zeit vorher ab, vernichtet
ein automatisches Löschprotokoll Mertens' Daten, und das Spiel endet mit einem düsteren
Abspann.

## 3. Übersichtskarte

![Draufsicht auf das ganze Level mit gelben nummerierten Markierungen an den Stationen und blauen Markierungen P und U](images/02-uebersichtskarte.png)

*Abb. 2: Das Level von oben. Unten das Büro, oben der Lagerraum. Gelbe Zahlen gehören zu den Schritten in Abschnitt 7, P ist das Profilblatt, U die Wanduhr.*

| Nr. | Ort | Station/Rätsel | braucht | ergibt |
| --- | --- | --- | --- | --- |
| 1 | Büro, Ecke links oben | Blatt am Boden mit verstecktem Schalter | nichts | Strom und Licht |
| 2 | Büro, rechts der Mitte | oberer Schreibtisch | nichts | Notiz `A12B` |
| P | Büro, rechts unten | Profilblatt am Boden | nichts | Benutzername, Hinweis auf den Papierkorb |
| 3 | Büro, links unten | Papierkorb | nichts | Notiz `34xy` |
| 4 · 5 · 8 · 12 | Büro, links der Mitte | PC von Dr. Mertens | Strom | Anmeldung, Mails, Portal, später Raumsteuerung |
| 6 | Büro, rechts oben | rechter von drei Spinden | nichts | Passphrasen gegen Viren |
| 7 | Büro, links | Bibliothek mit sechs Regalen | nichts | Umrechnungstabellen |
| U | Büro, obere Wand | Wanduhr | nichts | Restzeit |
| 9 | Büro, obere Wand | Tastenfeld an der Tür zum Lagerraum | Türcode `3758` | Lagerraum |
| 10 | Büro, oben | Telefon rechts neben der Lagertür | Lagerraum offen | zwei Anrufe |
| 11 | Lagerraum | vier USB-Sticks, Notiz eines Kollegen | Lagerraum offen | blauer Stick |
| 13 | Lagerraum, rechte Wand | Klimaanlage (Lüftungsgitter) | Lagerraum offen | Seriennummer |
| 14 | Lagerraum, vor der Klimaanlage | Papierfetzen | Klimaanlage eingeschaltet | Code für Tür 2 |
| 15 | Büro, untere Wand | Bürotür, zugleich Eingang und Ausgang | Tür 2 entsperrt und geöffnet | Ende |

Das Büro ist ein großer Raum. Links liegt die Bibliothek mit sechs Regalen in zwei Spalten,
rechts oben stehen drei Spinde. Im Büro verteilt stehen sieben Papierkörbe, zwei Schreibtische,
ein Drucker und an der oberen Wand zwei Lüftungsgitter. Durch die Tür in der Mitte der oberen
Wand (Nr. 9) geht es in den Lagerraum.

![Vergrößerter Ausschnitt des Lagerraums mit farbigen Rahmen um die Fundorte der vier USB-Sticks, die Notiz, die leeren Möbel und die Klimaanlage](images/03-lagerraum.png)

*Abb. 3: Der Lagerraum. Farbige Rahmen zeigen die Fundorte der vier USB-Sticks, grau umrandete Möbel sind leer.*

## 4. Ablauf auf einen Blick

| Schritt | Station | braucht | schaltet frei | parallel möglich zu |
| --- | --- | --- | --- | --- |
| 1 | Schalter unter dem Papierstapel | nichts | PC mit Anmeldeseite | 2, 3, 6, 7 |
| 2 | Schreibtisch | nichts | Passwortteil `A12B` | 1, 3, 6, 7 |
| 3 | Profilblatt und Papierkorb | nichts | Benutzername, Passwortteil `34xy` | 1, 2, 6, 7 |
| 4 | PC, Anmeldung | 1, 2, 3 | Mails, Browser, Blog | 6, 7 |
| 5 | PC, Mails, Blog, Firmenseite | 4 | Wiederherstellungsportal, Hinweise | 6, 7 |
| 6 | Spind (und PC bei Virus) | nichts | Passphrasen gegen Viren | 1 bis 5, 7 |
| 7 | Bibliothek | nichts | Tabellen für Binär, Hexadezimal, ASCII, Morse | 1 bis 6 |
| 8 | PC, Browser | 5, 7 | Türcode `3758` | 6 |
| 9 | Tastenfeld | 8 | Lagerraum, erster Anruf nach 30 Sekunden | keinem |
| 10 | Telefon | 9 | Hinweis auf den blauen Stick | 11, 13 (ablesen) |
| 11 | Lagerraum | 9 | blauer Stick | 10, 13 (ablesen) |
| 12 | PC, Stick und Raumsteuerung | 4, 11 | Raumsteuerung | keinem |
| 13 | Klimaanlage und Raumsteuerung | 12 | Papierfetzen | keinem |
| 14 | Puzzle | 13 | Code `214795541` | keinem |
| 15 | Raumsteuerung und Bürotür | 12, 14 | Ende | keinem |

Der Raum hat zwei Hälften. Im Büro sammeln die Spielenden Zugangsdaten und Werkzeuge; die
Schritte 1, 2, 3, 6 und 7 gehen in beliebiger Reihenfolge. Ab der Anmeldung (Schritt 4) folgt
eine feste Kette bis zum Lagerraum. Dort laufen Anrufe und Stick-Suche nebeneinander, danach geht
es wieder in fester Reihenfolge bis zum Ausgang.

Zufall gibt es nur an einer Stelle: Der Virustyp (Schritt 6) wird bei jeder Infektion neu
ausgelost. Alle Codes sind in jedem Durchgang gleich.

## 5. Bedienung

**Start und Sprache.** Beim Start fragt das Spiel zuerst nach dem Tracking. Für den Unterricht
ohne Studie genügt „Ohne Tracking spielen“; die Entscheidung lässt sich später unter
Einstellungen > Datenschutz ändern. Das Spiel startet auf Englisch. Die Sprache stellt man im
Hauptmenü unter Einstellungen (Settings) > Sprache (Language) auf Deutsch um, am besten vor dem
Spielstart.

![Dialog Datenschutz und Tracking mit den Knöpfen Tracking erlauben und Ohne Tracking spielen](images/04-tracking.png)

*Abb. 4: Die Tracking-Abfrage beim Start. Oben die Erklärung, unten die beiden Knöpfe.*

![Einstellungsmenü mit Lautstärkereglern, Sprache Deutsch, Grafik, Helligkeit, FPS-Limit und den Knöpfen Datenschutz und Zurück](images/05-einstellungen.png)

*Abb. 5: Die Einstellungen. Unter „Sprache“ steht hier bereits Deutsch.*

Auch bei deutscher Oberfläche bleiben einige Texte englisch: die Einträge im Questlog, die
Reiter „About“ und „Login“ sowie die Feldbeschriftungen „Email“ und „Password“ am PC, die
Oberfläche des Puzzles, die Tabellen in der Bibliothek und der angezeigte Virustyp.

**Figur wählen.** Mit „Spiel hosten“ beginnt ein neues Spiel. Danach wählt jede Person eine
Figur. Die beiden Figuren unterscheiden sich nur im Aussehen.

![Auswahlbildschirm Wähle deinen Charakter mit der Figur Schurke](images/06-charakterwahl.png)

*Abb. 6: Die Figurenwahl. Beide Figuren spielen sich gleich.*

**Steuerung.** Die Spielenden bewegen ihre Figur durch das Level und klicken Gegenstände an. Mit
F1 öffnet sich jederzeit die Übersicht der Tasten.

| Aktion | Tastatur und Maus | Controller |
| --- | --- | --- |
| Bewegen | W, A, S, D | linker Stick |
| Interagieren | Linksklick auf das Objekt oder E | A |
| Inventar | Tab oder I | Y |
| Questlog | B | Back |
| Pausemenü | Esc | Start |
| Dialog schließen | Esc | B |
| Gegenstand ansehen oder benutzen | E | X |
| Gegenstand in ein anderes Inventar verschieben | Rechtsklick | RB |
| Gegenstand ablegen | Q | LB |
| Tastenübersicht | F1 | |
| Vollbild | F11 | |

![Dialog mit der Tastenbelegung des Spiels](images/07-steuerung.png)

*Abb. 7: Die Tastenübersicht, die F1 öffnet.*

**Inventar.** Notizen, USB-Sticks und Puzzlestücke landen im Inventar. Die Leiste unten zeigt,
was mit dem gewählten Gegenstand möglich ist, etwa Verschieben, Ansehen, Ablegen und
Schließen. Notizen heißen im Inventar schlicht „Hinweis“; „Ansehen“ zeigt ihr Bild. Möbel mit
Inhalt (Schreibtisch, Ordner, Regal im Lagerraum) öffnen ein zweites Inventar daneben. Mit
Rechtsklick wandert ein Gegenstand von dort ins eigene Inventar.

![Inventar Mein Inventar mit einer Notiz, darunter die Beschreibung Hinweis und die Leiste Verschieben, Ansehen, Ablegen, Schließen](images/08-inventar.png)

*Abb. 8: Das eigene Inventar mit der Notiz vom Schreibtisch.*

**Pausemenü und Zeit.** Esc öffnet das Pausemenü mit Questlog, Achievements, Steuerung,
Einstellungen und Client Infos. Die Wanduhr steht nur still, solange das Pausemenü offen ist;
im Mehrspieler müssen es alle Beteiligten geöffnet haben. Dialoge, der PC oder das Inventar
halten die Zeit nicht an.

![Pausemenü mit den Einträgen Fortsetzen, Questlog, Achievements, Steuerung, Einstellungen, Client Infos und Hauptmenü](images/09-pausemenue.png)

*Abb. 9: Das Pausemenü. Nur hier steht die Uhr still.*

**Der PC.** Den PC öffnet ein Klick auf den Rechner. Er zeigt eine Oberfläche mit Reitern
oben, die Eingaben erfolgen über die Tastatur. Vor der Anmeldung gibt es nur die Reiter „About“
(Firmenseite) und „Login“. Nach der Anmeldung kommen „E-Mails“, „Browser“ und „Mein Blog“ hinzu,
später der Inhalt des USB-Sticks und die „Raumsteuerung“. Fährt man im Mail-Reiter mit der Maus
über einen Link, erscheint unten „Vollständiger Link:“ mit der echten Adresse.

![Anmeldeseite von CipheraLabs mit den Feldern Email und Password, dem Knopf Login und den Reitern About und Login](images/10-anmeldung.png)

*Abb. 10: Der PC nach dem Einschalten: die Anmeldeseite.*

## 6. Hilfesystem

Der Raum hat kein gestuftes Hilfesystem: Es gibt keinen Hilfeknopf und keine Tipps auf Abruf.
Hinweise stecken in der Welt selbst, und betreuende Lehrende helfen bei Bedarf mündlich
(Abschnitt 11, „Häufige Hänger“). Folgende Quellen gibt es im Spiel:

| Quelle | Was sie liefert |
| --- | --- |
| Einführungsdialog | Auftrag und die Warnung vor Manipulationsversuchen |
| Questlog (Taste B) | Je erreichtem Fortschritt ein kurzer Eintrag in sechs Reitern; Wortlaut im Anhang B |
| Blog am PC | Sechs Kommentare, die nach der Anmeldung nacheinander erscheinen: drei zum Erkennen von Phishing, drei zur Entschlüsselung (Anhang E) |
| Link-Vorschau | Beim Überfahren eines Links in einer Mail die vollständige Adresse |
| Profilblatt | Die Verwarnung „Unsachgemäße Entsorgung von Passwörtern“ deutet auf den Papierkorb |
| Firmenseite | Name des echten CEO und seine Lieblingsfarbe |
| Notiz des Kollegen | Anfangsbuchstaben ergeben „BLAU“ |
| Datei `hinweis.md` | Gedicht, das auf die Klimaanlage im Lagerraum zeigt |

Der Questlog ist zugleich ein gemeinsamer Notizblock. Über „+ Notiz“ legt man im gerade
gewählten Reiter eine eigene Notiz an, „+ Private Notiz“ sieht nur, wer sie geschrieben hat. Die
Einträge des Spiels erscheinen derzeit auf Englisch, auch bei deutscher Oberfläche.

![Questlog mit englischen Einträgen und den Knöpfen Notiz und Private Notiz](images/11-questlog.png)

*Abb. 11: Der Questlog. Die Einträge sind englisch, die Knöpfe für eigene Notizen deutsch.*

Die Blog-Kommentare zählen Spielzeit ab der Anmeldung. Nach sechs Minuten stehen alle sechs da.
Wer früh im Blog war, findet dort später neue Hinweise.

![Blogseite Elias Blog mit Kommentaren von TechAnalyst und SecureMind unter einem Eintrag](images/12-blog-kommentare.png)

*Abb. 12: Kommentare im Blog. Diese beiden erscheinen eine und zwei Minuten nach der Anmeldung.*

## 7. Lösungsweg Schritt für Schritt

Die Schritte folgen dem kürzesten Weg. Die Nummern entsprechen den gelben Markierungen auf der
Karte (Abb. 2). Bilder stammen aus einem Durchgang mit deutscher Oberfläche.

### Schritt 1: Strom einschalten

**Wo:** Büro, dunkle Ecke links oben neben der Bibliothek (Karte Nr. 1). Dort liegt ein
beschriebenes Blatt am Boden.

**Aufgabe:** Das Büro ist dunkel, und der PC hat keinen Strom.

**Lösung:**

1. Das Blatt in der Ecke anklicken.
2. Die Frage „Unter diesen Papierstapeln verbirgt sich ein Schalter. Möchtest du ihn umlegen?“
   mit „Ja“ beantworten.
3. Die Meldung „Du hast den Schalter umgelegt …“ schließen.

![Dunkle Ecke des Büros mit einem Blatt am Boden und der roten Wanduhr](images/13-schalterecke-dunkel.png)

*Abb. 13: Die Ecke links oben vor dem Einschalten. Die Wanduhr zeigt noch gut 58 Minuten.*

![Debug-Ansicht der Ecke links oben mit dem Punktnamen paper-switch am Blatt, cyanfarbenen Kreisen und farbigen Rahmen](images/14-debug-schalter.png)

*Abb. 14: Debug-Ansicht (im normalen Spiel nicht sichtbar): dieselbe Ecke in einem späteren Spielstand mit Licht, doppelt vergrößert. Der grüne Schriftzug „paper-switch“ quer über den beiden Blättern benennt den Punkt, an dem das rechte Blatt mit dem Schalter liegt. Cyanfarbene Kreise zeigen, wie nah die Figur zum Benutzen herankommen muss; auch das Lüftungsgitter oben rechts („r1-vent1“) hat einen, es ist eine der Attrappen aus Schritt 13. Orange Punkte markieren die Position eines Gegenstands oder der Figur, ein gelber Strich mit Querstrich am Ende die Blickrichtung, ein blauer Punkt einen abweichenden Mittelpunkt. Rote Rahmen sind feste Kollider (blockieren), weiße Rahmen durchlässige Kollider, grüne Rahmen die Bildgrenze der Grafik.*

![Dialog mit der Frage, ob der Schalter unter den Papieren umgelegt werden soll, und den Knöpfen Ja und Nein](images/15-schalter-frage.png)

*Abb. 15: Die Frage zum versteckten Schalter.*

**Warum:** Unter dem Papierstapel liegt der Stromschalter des Büros. Er versorgt den PC und einen
Teil der Lampen.

**Alternativen:** Keine. Ohne Strom geht am PC nichts.

**Fehlversuche:** „Nein“ schließt die Frage ohne Folgen; das Blatt lässt sich jederzeit erneut
anklicken. Wer zuerst den PC anklickt, liest „Das scheint Dr. Mertens Computer zu sein … Er
scheint keinen Strom zu haben...“. Nach dem Einschalten reagiert das Blatt nicht mehr.

![Dialog am PC: Der Versuch, den Computer einzuschalten, schlägt fehl](images/16-pc-ohne-strom.png)

*Abb. 16: So reagiert der PC ohne Strom.*

**Hinweise im Spiel:** Der Questlog meldet beim ersten Klick auf den stromlosen PC „Most of the
office is dark. Some devices are not responding.“ („Das Büro liegt weitgehend im Dunkeln …“).

**Ergebnis:** Ein Teil der Lampen geht an, der PC zeigt die Anmeldeseite. Achievement „Licht an“.
Der Questlog erhält zwei Einträge zum Schalter und zum wieder erreichbaren PC.

![Beleuchtete Bibliothek mit sechs Regalen und der Einblendung des Achievements Licht an](images/17-licht-an.png)

*Abb. 17: Nach dem Umlegen ist die Bibliothek beleuchtet, oben erscheint das Achievement „Licht an“.*

### Schritt 2: Schreibtisch und Notiz A12B

**Wo:** Büro, oberer der beiden Schreibtische rechts der Mitte (Karte Nr. 2).

**Aufgabe:** Den ersten Teil des Passworts finden.

**Lösung:**

1. Den Schreibtisch anklicken. Der Text „Auf dem Schreibtisch liegen überall ein Haufen Papiere
   herum. Du blätterst sie durch, bis dir eine seltsam aussehende Notiz ins Auge fällt“ erscheint.
2. Den Text schließen. Es öffnet sich das Inventar „Schreibtisch“ mit einer Notiz.
3. Die Notiz mit Rechtsklick ins eigene Inventar verschieben.
4. Im eigenen Inventar die Notiz wählen und mit E ansehen. Sie zeigt `A12B`.

![Dialog am Schreibtisch über die Papierstapel und eine seltsam aussehende Notiz](images/18-schreibtisch.png)

*Abb. 18: Der Text am Schreibtisch.*

![Inventar Schreibtisch mit einer Notiz neben dem eigenen Inventar](images/19-schreibtisch-inventar.png)

*Abb. 19: Nach dem Text öffnet sich das Inventar des Schreibtischs.*

![Gelber Zettel mit der handschriftlichen Zeichenfolge A12B](images/20-notiz-a12b.png)

*Abb. 20: Die Notiz vom Schreibtisch: der erste Teil des Passworts.*

**Warum:** Dr. Mertens notiert Passwörter auf Zetteln. Das Profilblatt (Schritt 3) bestätigt
diese Schwäche mit einer Verwarnung.

**Alternativen:** Keine.

**Fehlversuche:** Der untere Schreibtisch zeigt nur Artikel über „seltsame wissenschaftliche
Experimente“, der Drucker daneben nur einen Text. Beide haben keine Funktion.

**Hinweise im Spiel:** Keine eigenen. Der Text „seltsam aussehende Notiz“ ist der Hinweis.

**Ergebnis:** Passwortteil `A12B` im Inventar.

### Schritt 3: Profilblatt und Papierkorb

**Wo:** Profilblatt am Boden rechts unten im Büro (Karte P), Papierkorb in der Ecke links unten
(Karte Nr. 3).

**Aufgabe:** Den Benutzernamen und den zweiten Teil des Passworts finden.

**Lösung:**

1. Das Profilblatt anklicken. Es zeigt das Personalprofil von Dr. Elias Mertens mit der
   E-Mail-Adresse `dr.mertens@ciphera-labs.com` und der Verwarnung „1. Unsachgemäße Entsorgung
   von Passwörtern“.
2. Den Papierkorb links unten anklicken. Es öffnet sich ein Minispiel mit zerknüllten Papieren.
3. Die Papierknäuel mit der Maus beiseiteziehen, bis ein glatter Zettel zum Vorschein kommt, und
   den Zettel anklicken. Er wandert als „Hinweis“ ins Inventar.
4. Den Zettel ansehen. Er zeigt `34xy`.

![Profilblatt von Dr. Elias Mertens mit Position, E-Mail-Adresse, Sicherheitsstufe und Verwarnungen](images/21-profil.png)

*Abb. 21: Das Profilblatt. Die E-Mail-Adresse ist der Benutzername, die Verwarnung zeigt auf den Papierkorb.*

![Ecke links unten im Büro mit einem blauen Papierkorb vor der unteren Wand, einem blauen Wasserspender links und einem grünen Papierkorb rechts](images/22-papierkorb-ecke.png)

*Abb. 22: Die Ecke links unten. Der Zettel liegt im blauen Papierkorb vor der unteren Wand; der blaue Kasten links ist ein Wasserspender.*

![Debug-Ansicht derselben Ecke mit cyanfarbenen Kreisen um den blauen und den grünen Papierkorb und den Punktnamen trash3 und trash4](images/23-debug-papierkoerbe.png)

*Abb. 23: Debug-Ansicht (im normalen Spiel nicht sichtbar): Der Papierkorb mit dem Zettel steht am Punkt „trash3“ (grüner Name), der grüne rechts daneben am Punkt „trash4“. Beide haben einen cyanfarbenen Kreis, der zeigt, wie nah die Figur zum Benutzen herankommen muss. Der Wasserspender links hat keinen Kreis und lässt sich nicht benutzen. Orange Punkte markieren die Position eines Gegenstands oder der Figur, ein gelber Strich mit Querstrich am Ende die Blickrichtung, ein blauer Punkt einen abweichenden Mittelpunkt. Rote Rahmen sind feste Kollider (blockieren), weiße Rahmen durchlässige Kollider, grüne Rahmen die Bildgrenze der Grafik.*

![Minispiel mit vielen zerknüllten Papieren und der Einblendung des Achievements Mülltaucher](images/24-papierkorb.png)

*Abb. 24: Der Papierkorb links unten. Beim ersten Papierkorb gibt es das Achievement „Mülltaucher“.*

![Minispiel, in dem zwischen beiseitegeschobenen Papieren ein Zettel mit 34xy liegt](images/25-notiz-34xy.png)

*Abb. 25: Unter den Papieren liegt der zweite Teil des Passworts.*

**Warum:** Die Verwarnung im Profil verrät, wo Mertens Passwörter entsorgt. Die E-Mail-Adresse
ist zugleich der Benutzername für die Anmeldung.

**Alternativen:** Die Reihenfolge von Profilblatt und Papierkorb ist egal. Wer die Papierkörbe
auf gut Glück durchsucht, findet den Zettel auch ohne das Profil.

**Fehlversuche:** Im Büro stehen sieben Papierkörbe. Nur der links unten enthält den Zettel, und
zwar nur einmal. Die anderen enthalten nur Papier (3 bis 50 Knäuel) und kosten lediglich Zeit.

**Hinweise im Spiel:** Questlog-Einträge zum Profilblatt („A profile sheet about Dr. Mertens …“)
und nach dem Fund zum Zettel („A note in one of the trash cans contained part of the PC login
credentials.“).

**Ergebnis:** Benutzername `dr.mertens@ciphera-labs.com` und Passwortteil `34xy`.

### Schritt 4: Anmeldung am PC

**Wo:** PC von Dr. Mertens, links der Büromitte (Karte Nr. 4).

**Aufgabe:** Sich am PC anmelden.

**Lösung:** Im Reiter „Login“ eingeben und auf „Login“ klicken:

```text
Email:    dr.mertens@ciphera-labs.com
Password: a12b34xy
```

![PC mit der Meldung Anmeldung erfolgreich, Willkommen Dr. Mertens, und der Einblendung des Achievements PC entsperrt](images/26-anmeldung-ok.png)

*Abb. 26: Die erfolgreiche Anmeldung.*

**Warum:** Das Passwort setzt sich aus den Notizen von Schreibtisch (`A12B`) und Papierkorb
(`34xy`) zusammen. Groß- und Kleinschreibung spielen keine Rolle.

**Alternativen:** Der Reiter „About“ ist schon vor der Anmeldung lesbar. Dort steht, wer CEO von
Ciphera Labs ist und welche Farbe er mag; das brauchen die Spielenden in Schritt 10.

**Fehlversuche:** Falsche Angaben quittiert der PC mit „Ungültiger Benutzername oder ungültiges
Passwort.“ Es gibt keine Strafe und keine Sperre. Typische Fehler sind die vertauschte
Reihenfolge (`34xyA12B`) und Leerzeichen vor oder hinter der Eingabe; das Spiel entfernt sie
nicht.

![Anmeldeseite mit roter Fehlermeldung unter den Eingabefeldern](images/27-anmeldung-falsch.png)

*Abb. 27: Eine falsche Eingabe.*

**Hinweise im Spiel:** Wer den eingeschalteten PC vor der Anmeldung anklickt, bekommt den
Questlog-Eintrag „The PC is powered on, but locked.“

**Ergebnis:** Achievement „PC entsperrt“. Neue Reiter „E-Mails (9)“, „Browser“ und „Mein Blog“.
Ab jetzt erscheinen nach und nach die Blog-Kommentare.

### Schritt 5: E-Mails, Blog und Firmenseite

**Wo:** PC, Reiter „E-Mails“, „Mein Blog“ und „About“.

**Aufgabe:** Unter neun Mails die echte Hilfe finden, ohne auf eine Falle hereinzufallen.

**Lösung:**

1. Im Blog die drei Einträge lesen. Mertens hat den Zugangscode für den Nebenraum vergessen
   (Türsystem SecuGate SG-4) und um Rat gebeten. Später schreibt er, der Support habe ihm ein
   Entschlüsselungsverfahren genannt, er habe aber die Anleitung verlegt.
2. Im Posteingang die Mail von Andreas Keller öffnen (Absender `andreas.keller@secugate.com`,
   Betreff „Betreff: SG-4-Zugangscode - Kontrollierter Wiederaufbau“).
3. Mit der Maus über den Link „SecuGate-Support - Zugangswiederherstellung“ fahren. Die
   Vorschau zeigt `https://support.secugate.com/sg4/recovery-sequence`.
4. Den Link anklicken. Der Browser öffnet das Wiederherstellungsportal (Schritt 8).
5. Für später: Im Reiter „About“ steht, dass Adrian Voss CEO von Ciphera Labs ist. Im Interview
   darunter antwortet er auf die Frage nach seiner Lieblingsfarbe: „Blau.“

![Mailprogramm Lookout mit neun Mails und den Reitern About, Login, E-Mails, Browser und Mein Blog](images/28-posteingang.png)

*Abb. 28: Der Posteingang mit neun Mails.*

![Geöffnete Mail von Andreas Keller mit Linkvorschau auf support.secugate.com](images/29-mail-keller.png)

*Abb. 29: Die echte Mail. Die Vorschau unten zeigt die vollständige Adresse auf der Domain des Herstellers.*

![Blog von Elias mit dem Eintrag Unerwartetes Problem mit dem Zugangssystem](images/30-blog.png)

*Abb. 30: Mertens' Blog. Hier erfahren die Spielenden, worum es bei dem vergessenen Code geht.*

![Firmenseite von Ciphera Labs mit dem CEO Adrian Voss und einem Interview, in dem er Blau als Lieblingsfarbe nennt](images/31-ueber-uns.png)

*Abb. 31: Die Firmenseite. CEO und Lieblingsfarbe werden in den Schritten 10 und 12 wichtig.*

**Warum:** Die Mail von Keller ist die einzige, bei der alles zusammenpasst: Absender und Link
liegen auf der Domain des Herstellers (`secugate.com`), die Adresse beginnt mit `https`, der Ton
ist sachlich, die Mail bezieht sich auf Mertens' Anfrage, und die Signatur nennt Name, Abteilung
und Firma. Sie macht keinen Zeitdruck.

**Alternativen:** Die Adresse lässt sich auch von Hand in die Adresszeile des Browsers tippen und
mit „Los“ aufrufen.

**Fehlversuche:** Die anderen acht Mails sind Fallen. Ein Klick auf ihren Link, bei zwei Mails
auch auf den Anhang, infiziert den PC mit einem Virus (Lösung in Schritt 6).

| Mail | Woran man die Falle erkennt | Folge |
| --- | --- | --- |
| Prince Adewale Foundation, „Vertrauliche Unterstützung erforderlich“ | Klassischer Vorschussbetrug: Millionen gegen Kontaktdaten, kryptische Absenderdomain | Link: Virus; Anhang: harmlos, zeigt nur „Could not read file“ |
| SecuGate Support, „DRINGEND! Ihr Zugriff wurde gesperrt“ | Absender `secugate-reset247.com`, Link auf `secure-sg4-reset-now.com`, `http` statt `https`, Drohung mit Deaktivierung | Virus |
| Music Downloader, „Ihre Datei ist fertig“ | Nichts angefordert, Anhang `Linkin_Park_-_In_The_End.mp3.exe` ist ein Programm | Link und Anhang: Virus |
| Marc, „Zu Ihrem Problem mit der Tür“ | Private Gmail-Adresse, duzt, „Freiberuflicher IT-Spezialist“ | Virus |
| BTC Giveaway Team, „>> Jetzt GRATIS Bitcoin sichern! <<“ | Gewinnversprechen, Frist von 24 Stunden | Virus |
| SG4 Recovery System, „Automatische Code-Extraktion - SG-4“ | Absender sieht echt aus (`system@secugate.com`), der Link führt aber auf `support.seecugate.com` mit doppeltem „e“ | Virus |
| Global Parcel Logistics, „Paketzustellung fehlgeschlagen …“ | Drohende Gebühren, Link auf eine kryptische Domain, Anhang `Sendungsverfolgungsdetails.pdf` | Link und Anhang: Virus |
| CryptoGrowth Alerts, „Ihr Konto erfüllt die Voraussetzungen …“ | Garantierte Renditen, knappe Plätze | Virus |

![Mail von SecuGate Support mit Absender secugate-reset247.com und Linkvorschau auf secure-sg4-reset-now.com](images/32-mail-phishing.png)

*Abb. 32: Eine Phishing-Mail. Absender und Linkziel passen nicht zum Hersteller.*

**Hinweise im Spiel:** Die ersten drei Blog-Kommentare (eine, zwei und drei Minuten nach der
Anmeldung) beschreiben genau diese Prüfung: neutraler Ton, vollständige URL, keine
Dringlichkeit und keine provisorischen oder privaten Absenderadressen. Der Questlog meldet nach
der Anmeldung, dass Mails und Blog Einblick in Mertens' Kontakte geben.

**Ergebnis:** Das Wiederherstellungsportal ist im Browser geöffnet. Alle Mails im Überblick:
Anhang C.

### Schritt 6: Spind und Virus

**Wo:** Rechter der drei Spinde rechts oben im Büro (Karte Nr. 6); bei einem Virus der PC.

**Aufgabe:** Die Passphrasen gegen Viren finden und einen infizierten PC wieder freischalten.
Nötig ist das nur, wenn die Gruppe auf eine Falle hereingefallen ist.

**Lösung:**

1. Den rechten Spind anklicken. Text: „Du öffnest den Spind. Darin hängen viele weiße Kittel,
   aber in der Tasche eines davon steckt ein Zettel.“
2. Den Text schließen. Der Zettel „Über Viren“ erscheint mit drei Virusarten und je einer
   Passphrase.
3. Zeigt der PC einen Virus, den Virustyp ablesen und die passende Passphrase in das Feld
   „Sicherheitscode“ eingeben, dann „Absenden“.

| Virustyp am PC | Passphrase laut Zettel | englische Fassung, ebenfalls gültig |
| --- | --- | --- |
| Trojan | `ERST ÜBERPRÜFEN, DANN VERTRAUEN` | `verify before trust` |
| Ransomware | `SICHERN SIE IHRE DATEN` | `backup your data` |
| Adware | `VOR DEM KLICKEN LESEN` | `read before click` |

![Drei Spinde nebeneinander an der Wand](images/33-spinde.png)

*Abb. 33: Die drei Spinde. Nur der rechte enthält etwas.*

![Debug-Ansicht der drei Spinde mit den Punktnamen locker0, locker1 und locker2 und je einem cyanfarbenen Kreis](images/34-debug-spinde.png)

*Abb. 34: Debug-Ansicht (im normalen Spiel nicht sichtbar): Die Spinde stehen an den Punkten „locker0“, „locker1“ und „locker2“ (grüne Namen). Jeder hat einen cyanfarbenen Kreis, der zeigt, wie nah die Figur zum Öffnen herankommen muss; den Zettel enthält nur „locker2“ ganz rechts. Orange Punkte markieren die Position eines Gegenstands oder der Figur, ein gelber Strich mit Querstrich am Ende die Blickrichtung, ein blauer Punkt einen abweichenden Mittelpunkt. Rote Rahmen sind feste Kollider (blockieren), weiße Rahmen durchlässige Kollider, grüne Rahmen die Bildgrenze der Grafik.*

![Dialog: Im Spind hängen weiße Kittel, in einer Tasche steckt ein Zettel](images/35-spind-zettel.png)

*Abb. 35: Der Text am rechten Spind.*

![Zettel Über Viren mit den Abschnitten Trojaner, Ransomware und Adware und je einer rot hervorgehobenen Passphrase](images/36-virus-phrasen.png)

*Abb. 36: Der Zettel aus dem Spind. Die roten Sätze sind die Passphrasen.*

![PC-Bildschirm VIRUS mit Virustyp Trojan, einem Feld Sicherheitscode und dem Knopf Absenden sowie der Einblendung des Achievements Virus](images/37-virus.png)

*Abb. 37: Ein infizierter PC. Hier ist der Typ „Trojan“, also gilt die erste Passphrase.*

![Virusbildschirm mit der eingetippten Passphrase im Feld Sicherheitscode](images/38-virus-eingabe.png)

*Abb. 38: Die Passphrase muss nicht in Großbuchstaben stehen.*

**Warum:** Der Zettel ordnet jedem Virustyp genau eine Passphrase zu. Der PC prüft nur, ob die
Phrase zum aktuellen Typ passt.

**Alternativen:** Deutsch oder Englisch, Groß- und Kleinschreibung und Leerzeichen sind egal.
Der Spind lässt sich jederzeit öffnen, auch vor dem ersten Virus.

**Fehlversuche:** Eine falsche Phrase quittiert der PC nur mit einem Fehlerton; sie darf beliebig
oft wiederholt werden. Der Virustyp wird bei jeder Infektion neu ausgelost, die Phrase vom
letzten Mal passt also nicht immer. Solange der Virus aktiv ist, zeigt der PC nur den
Virusbildschirm; die anderen Reiter lassen sich nicht anwählen. Der linke und der mittlere
Spind sind leer („Es sieht so aus, als hätte ihn schon jemand durchwühlt...“).

**Hinweise im Spiel:** Nach einer Infektion meldet der Questlog „The PC was infected by a
suspicious file. Unknown downloads are apparently risky.“ Spind und Infektion fügen außerdem den
Eintrag „Some messages feel unusually urgent or manipulative …“ hinzu.

**Ergebnis:** „Virus neutralisiert!“ Der PC bleibt angemeldet, es geht dort weiter, wo die Gruppe
war. Die erste Infektion bringt das Achievement „Virus“.

### Schritt 7: Entschlüsselungsregale

**Wo:** Bibliothek im linken Teil des Büros (Karte Nr. 7), sechs Regale in zwei Spalten zu je drei.

**Aufgabe:** Die Anleitungen zum Entschlüsseln finden, die Mertens verlegt hat.

**Lösung:** Die Regale anklicken. Drei davon zeigen die Tabellen, die in Schritt 8 gebraucht
werden:

| Regal | Inhalt | gebraucht für |
| --- | --- | --- |
| oben links | Bild ohne Bezug zum Rätsel | nichts |
| oben rechts | Tabelle Binär, Dezimal, Hexadezimal | Datenblock im Portal |
| Mitte links | ASCII-Tabelle | Datenblock im Portal |
| Mitte rechts | Brailleschrift | nichts |
| unten links | Datenblatt eines Decoder-Bausteins (74155) | nichts |
| unten rechts | Morsealphabet | Türcode |

![Bibliothek mit sechs Regalen in zwei Spalten und der Spielfigur im Gang dazwischen](images/39-bibliothek.png)

*Abb. 39: Die Bibliothek mit ihren sechs Regalen.*

![Debug-Ansicht der Bibliothek mit einem cyanfarbenen Kreis um jedes der sechs Regale](images/40-debug-bibliothek.png)

*Abb. 40: Debug-Ansicht (im normalen Spiel nicht sichtbar): Jedes der sechs Regale hat einen cyanfarbenen Kreis und lässt sich anklicken, sobald die Figur darin steht. Die Blätter auf den Regalen haben keinen eigenen Kreis und sind nur Dekoration. Orange Punkte markieren die Position eines Gegenstands oder der Figur, ein gelber Strich mit Querstrich am Ende die Blickrichtung, ein blauer Punkt einen abweichenden Mittelpunkt. Rote Rahmen sind feste Kollider (blockieren), weiße Rahmen durchlässige Kollider, grüne Rahmen die Bildgrenze der Grafik.*

![Tabelle mit den Spalten Binary, Decimal und Hexadecimal für die Werte 0 bis 15](images/41-regal-binaer-hex.png)

*Abb. 41: Regal oben rechts: Binär, Dezimal und Hexadezimal.*

![ASCII-Tabelle mit den Spalten Dec, Hex, Oct und Char](images/42-regal-ascii.png)

*Abb. 42: Regal Mitte links: die ASCII-Tabelle.*

![Tafel International Morse Code mit Buchstaben und Ziffern](images/43-regal-morse.png)

*Abb. 43: Regal unten rechts: das Morsealphabet.*

**Warum:** Der Blog spricht von einer Entschlüsselungsanleitung, das PDF in Schritt 8 von einer
„zweiten Entschlüsselungsanleitung“. Beide stehen hier.

**Alternativen:** Wer Binär, Hexadezimal, ASCII und Morse beherrscht, braucht die Regale nicht.
Die Bibliothek ist ab Spielbeginn erreichbar, mit Licht aber deutlich besser zu sehen
(Abb. 17). Es hilft, die Tabellen abzuschreiben oder sich zu merken, in welchem Regal
welche steht.

**Fehlversuche:** Brailleschrift, Datenblatt und das Bild oben links führen nirgendwohin.

**Hinweise im Spiel:** Der Questlog meldet beim ersten Regal „The bookshelves contain conversion
tables and decoders for different notations.“ Die Blog-Kommentare 4 bis 6 (Schritt 8) erklären
den Rechenweg.

**Ergebnis:** Die Gruppe kennt die Tabellen für Schritt 8.

### Schritt 8: Wiederherstellungsportal und Türcode

**Wo:** PC, Reiter „Browser“ mit der Seite aus der Mail von Andreas Keller.

**Aufgabe:** Aus dem „Kodierten Datenblock“ ein vierstelliges Passwort ermitteln und danach den
Türcode aus dem PDF entschlüsseln.

**Lösung:**

1. Den Datenblock in Vierergruppen teilen, jede Gruppe in eine Hexadezimalziffer umwandeln und
   das entstehende Hex-Paar als ASCII-Zeichen lesen:

   | Datenblock | Vierergruppen | Hexadezimal | ASCII-Zeichen |
   | --- | --- | --- | --- |
   | `00110110` | `0011 0110` | 36 | 6 |
   | `00110101` | `0011 0101` | 35 | 5 |
   | `00110100` | `0011 0100` | 34 | 4 |
   | `00111000` | `0011 1000` | 38 | 8 |

2. Ins Feld „Passwort:“ eingeben und „Überprüfen“ klicken:

   ```text
   6548
   ```

3. Die Seite meldet „Überprüfung erfolgreich.“ Auf „PDF öffnen“ klicken. Ein neuer Reiter
   `unlock_code.pdf` zeigt den „Verschlüsselten Türcode“ in Morsezeichen:

   ```text
   ...-- --... ..... ---..
   ```

4. Mit dem Morsealphabet übersetzen: `...--` ist 3, `--...` ist 7, `.....` ist 5, `---..` ist 8.
   Der Türcode lautet `3758`.

![Webseite SG-4 Zugriffswiederherstellung mit dem kodierten Datenblock aus vier Binärzahlen und einem Passwortfeld](images/44-wiederherstellung.png)

*Abb. 44: Das Portal mit dem kodierten Datenblock.*

![Portal mit der Meldung Überprüfung erfolgreich und dem Knopf PDF öffnen](images/45-wiederherstellung-ok.png)

*Abb. 45: Nach der richtigen Eingabe steht das PDF bereit.*

![PDF SG-4 Türzugangscode mit dem verschlüsselten Türcode in Morsezeichen](images/46-pdf-morse.png)

*Abb. 46: Das PDF mit dem Türcode in Morsezeichen.*

**Warum:** Jede Binärzahl ist ein ASCII-Zeichen in 8 Bit. Die Ziffern 0 bis 9 haben in ASCII die
Codes 0x30 bis 0x39, daher beginnt jede Zeile mit `0011`.

**Alternativen:** Der Weg über Dezimalzahlen funktioniert genauso: `00110110` ist 54, und 54 ist
in der ASCII-Tabelle das Zeichen „6“. Wer das Muster erkennt, liest die Ziffer direkt aus den
letzten vier Bits ab.

**Fehlversuche:** Eine falsche Eingabe ergibt „Falsches Passwort. Bitte sehen Sie in Ihrer
Anleitung zur Entschlüsselung nach.“ Es gibt keine Strafe. Häufige Fehler sind die Hexwerte
`36353438`, die Dezimalwerte `54535256` oder die Binärzahlen selbst. Leerzeichen am Rand der
Eingabe sind egal.

**Hinweise im Spiel:** Die Blog-Kommentare 4 bis 6 von „BinaryCoffee“ (vier, fünf und sechs
Minuten nach der Anmeldung) beschreiben den Weg Schritt für Schritt: Achtergruppen aus Nullen und
Einsen, Vierergruppen als Hexadezimalziffer, dann ASCII. Das PDF verweist auf die „zweite
Entschlüsselungsanleitung“, also das Morsealphabet.

**Ergebnis:** Türcode `3758`.

### Schritt 9: Tastenfeld zum Lagerraum

**Wo:** Tastenfeld links neben der Tür in der Mitte der oberen Bürowand (Karte Nr. 9).

**Aufgabe:** Die Tür zum Lagerraum öffnen.

**Lösung:** Das Tastenfeld anklicken, `3758` eintippen und „Bestätigen“ drücken.

![Tastenfeld mit der Eingabe 3758 und den Knöpfen Zurück und Bestätigen](images/47-tastenfeld.png)

*Abb. 47: Das Tastenfeld mit dem richtigen Code.*

**Warum:** Der Code stammt aus dem PDF in Schritt 8.

**Alternativen:** Keine.

**Fehlversuche:** Ein falscher Code löscht die Eingabe, sonst passiert nichts. Sternchen zeigen,
dass vier Stellen erwartet werden. Nach zehn falschen vierstelligen Codes gibt es das
Achievement „Bruteforce“; durchprobieren lohnt sich bei 10 000 Möglichkeiten trotzdem nicht.

**Hinweise im Spiel:** Keine außer dem PDF.

**Ergebnis:** Die Lagertür öffnet sich. Achievement „Keypad-Code“. Der Questlog meldet die offene
Tür und den entschlüsselten Code. 30 Sekunden später klingelt das Telefon (Schritt 10).

![Geöffnete Tür in der oberen Bürowand mit einem Gang dahinter](images/48-lagertuer-offen.png)

*Abb. 48: Die offene Tür zum Lagerraum.*

![Debug-Ansicht der oberen Bürowand mit dem Tastenfeld neben dem Gang zum Lagerraum, dem Telefon und einem Lüftungsgitter, jeweils mit cyanfarbenem Kreis](images/49-debug-tastenfeld.png)

*Abb. 49: Debug-Ansicht (im normalen Spiel nicht sichtbar): Das Tastenfeld am Punkt „keypad-storage“ hat einen kleineren cyanfarbenen Kreis als die übrigen Gegenstände; die Figur muss fast direkt davor stehen. Rechts davon liegen das Telefon aus Schritt 10 (Punkt „r2-phone“) und ein Lüftungsgitter, eine der Attrappen aus Schritt 13. Orange Punkte markieren die Position eines Gegenstands oder der Figur, ein gelber Strich mit Querstrich am Ende die Blickrichtung, ein blauer Punkt einen abweichenden Mittelpunkt. Rote Rahmen sind feste Kollider (blockieren), weiße Rahmen durchlässige Kollider, grüne Rahmen die Bildgrenze der Grafik.*

### Schritt 10: Zwei Telefonanrufe

**Wo:** Telefon rechts neben der Lagertür (Karte Nr. 10).

**Aufgabe:** Die Anrufe annehmen und herausfinden, wem man trauen kann.

**Lösung:**

1. Wenn das Telefon klingelt (Klingelton, Ausrufezeichen über dem Apparat), es anklicken.
2. Erster Anruf: „Daniel Krell“ stellt sich als Geschäftsführer von Ciphera Labs vor. Er
   behauptet, Mertens habe ihm aufgetragen, den grünen USB-Stick zu benutzen.
3. Das Gespräch zu Ende lesen. 45 Sekunden danach klingelt es erneut.
4. Zweiter Anruf: Adrian Voss sagt, er habe von Krell nie gehört und Krell habe gelogen. Mertens
   habe ihm etwas übergeben wollen und dabei immer wieder gesagt: „Das würde dir gefallen, es ist
   dein Favorit“.
5. Mit der Firmenseite abgleichen (Schritt 5): Adrian Voss ist der CEO, und seine
   Lieblingsfarbe ist Blau. Gemeint ist also der blaue USB-Stick.

![Telefon im Büro mit einem Ausrufezeichen darüber](images/50-telefon-klingelt.png)

*Abb. 50: Das Telefon klingelt.*

![Dialog mit Daniel Krell, der den grünen USB-Stick empfiehlt](images/51-anruf-krell.png)

*Abb. 51: Der erste Anrufer empfiehlt den grünen Stick. Laut Firmenseite ist er nicht der CEO.*

![Dialog mit Adrian Voss und dem Satz Das würde dir gefallen, es ist dein Favorit](images/52-anruf-voss.png)

*Abb. 52: Der zweite Anrufer. „Dein Favorit“ meint seine Lieblingsfarbe.*

**Warum:** Krell beansprucht eine Autorität, die er laut Firmenseite nicht hat. Voss' Angaben
lassen sich dagegen an der Firmenseite prüfen.

**Alternativen:** Die Notiz des Kollegen im Lagerraum (Schritt 11) führt unabhängig von den
Anrufen zum blauen Stick. Die Anrufe sind daher nicht zwingend, aber der Kern des Lernziels
„Autorität gegenprüfen“.

**Fehlversuche:** Wer Krell glaubt und den grünen Stick anschließt, löst am PC einen
Sicherheitsverstoß aus (Schritt 12). Klickt man das Telefon an, während es nicht klingelt,
erscheint nur „Das Telefon scheint zu funktionieren, aber du weißt nicht, wie man einen Anruf
tätigt...“.

**Hinweise im Spiel:** Das Telefon klingelt so lange, bis jemand abnimmt. Der zweite Anruf kommt
erst, wenn der erste beendet ist.

**Ergebnis:** Hinweis auf den blauen Stick.

### Schritt 11: USB-Sticks im Lagerraum

**Wo:** Lagerraum hinter der Tür aus Schritt 9 (Karte Nr. 11, Detailbild Abb. 3).

**Aufgabe:** Die USB-Sticks finden, vor allem den blauen.

**Lösung:**

| Stick | Fundort | So kommt man heran |
| --- | --- | --- |
| Blau (der richtige) | blauer Papierkorb an der oberen Wand, Mitte | anklicken, im Minispiel etwa 30 Papierknäuel beiseiteziehen, den Stick anklicken |
| Rot | Ordner rechts oben | anklicken, den Stick per Rechtsklick ins eigene Inventar verschieben |
| Grün | rechtes der beiden Bücherregale links oben | anklicken, den Stick per Rechtsklick ins eigene Inventar verschieben |
| Gelb | Tisch links | anklicken und aufheben |

Auf dem Schreibtisch rechts unten liegt eine Nachricht eines Kollegen. Er habe sich Mertens'
USB-Stick ausgeliehen und schreibt dazu vier Zeilen. Deren Anfangsbuchstaben, im Spiel farbig
hervorgehoben, ergeben **BLAU**:

```text
- Bereits zurückgebracht und bei der Schalttafel abgelegt.
- Läuft übrigens blitzschnell - der beste Stick, den ich je benutzt habe.
- Außerdem ein nützliches kleines Ding, hat mir diese Woche wirklich geholfen.
- Und ich werde wohl bald wieder fragen, ob ich ihn mir ausleihen kann!
```

![Lagerraum mit Regalen, Ordner, Papierkorb, Tisch und Schreibtisch](images/53-lagerraum-innen.png)

*Abb. 53: Der Lagerraum beim Betreten.*

![Debug-Ansicht des Lagerraums mit cyanfarbenen Kreisen um Regale, Papierkorb, Ordner, Lüftungsgitter, Schreibtisch und Schrank](images/54-debug-lagerraum.png)

*Abb. 54: Debug-Ansicht (im normalen Spiel nicht sichtbar), aufgenommen am Ende des Spiels. Cyanfarbene Kreise markieren alles, was sich im Lagerraum benutzen lässt: die beiden Regale links oben, den blauen Papierkorb, den roten Ordner rechts oben, das eckige Lüftungsgitter rechts (Schritt 13) sowie Schreibtisch und Schrank unten. Der grüne Name „r2-usb-on-table“ zeigt, wo der gelbe Stick lag. Das runde Bodengitter links und der Wasserspender rechts unten haben keinen Kreis und sind nur Dekoration. Orange Punkte markieren die Position eines Gegenstands oder der Figur, ein gelber Strich mit Querstrich am Ende die Blickrichtung, ein blauer Punkt einen abweichenden Mittelpunkt. Rote Rahmen sind feste Kollider (blockieren), weiße Rahmen durchlässige Kollider, grüne Rahmen die Bildgrenze der Grafik. Auch der große grüne Rahmen um die Heldin ist ein solcher Grafikrahmen und kein Hindernis.*

![Minispiel mit beiseitegeschobenen Papieren und einem blauen USB-Stick sowie der Einblendung des Achievements USB-Sammler](images/55-papierkorb-blau.png)

*Abb. 55: Der blaue Stick im Papierkorb. Wer alle vier Sticks zugleich hat, bekommt „USB-Sammler“.*

![Inventar Ordner mit einem roten USB-Stick](images/56-ordner-rot.png)

*Abb. 56: Im Ordner liegt der rote Stick.*

![Inventar Bücherregal mit einem grünen USB-Stick und der Leiste Verschieben, Einlagern, Ablegen, Schließen](images/57-regal-gruen.png)

*Abb. 57: Im Bücherregal liegt der grüne Stick.*

![Nachricht eines Kollegen über den ausgeliehenen USB-Stick mit vier Stichpunkten](images/58-notiz-kollege.png)

*Abb. 58: Die Notiz des Kollegen. Die Anfangsbuchstaben der Stichpunkte ergeben BLAU.*

**Warum:** Der Stick ist Mertens' Datenträger. Anruf und Notiz verweisen beide auf Blau.

**Alternativen:** Nur der blaue Stick wird gebraucht. Die anderen drei sind Köder; einsammeln
schadet nicht, anschließen schon.

**Fehlversuche:** Das linke der beiden Regale und der Schrank neben dem Schreibtisch
sind leer. Der blaue Stick liegt nur einmal im Papierkorb.

**Hinweise im Spiel:** Der Questlog meldet beim blauen Papierkorb „There are several USB drives in
the office …“ und bei der Notiz „A note refers to the relevant USB drive indirectly through a
color.“

**Ergebnis:** Blauer USB-Stick im Inventar.

### Schritt 12: Blauer Stick und Raumsteuerung

**Wo:** PC im Büro (Karte Nr. 12).

**Aufgabe:** Den richtigen Stick anschließen und die Raumsteuerung öffnen.

**Lösung:**

1. Mit dem blauen Stick im Inventar den PC anklicken. Die Frage „Sie haben USB-Sticks dabei.
   Möchten Sie einen davon anschließen“ erscheint mit je einem Knopf pro Stick.
2. Den blauen Stick wählen. Er verschwindet aus dem Inventar, und ein neuer Reiter zeigt das
   Laufwerk „F:/ Wechseldatenträger“.
3. Den Ordner „System“ öffnen und `raumsteuerung.key` anklicken. Der Reiter „Raumsteuerung“
   öffnet sich.
4. Optional: Im Ordner „Dokumente“ liegt `hinweis.md` mit einem Gedicht, das auf die
   Klimaanlage verweist (Schritt 13).

![Dialog am PC mit der Frage, ob ein USB-Stick angeschlossen werden soll, Knöpfen für die Sticks und Auf den PC zugreifen](images/59-usb-auswahl.png)

*Abb. 59: Die Auswahl beim Anklicken des PCs mit Sticks im Inventar.*

![Dateiansicht F: Wechseldatenträger mit den Ordnern Dokumente, Projekte, Sicherungen und System](images/60-laufwerk-f.png)

*Abb. 60: Der Inhalt des blauen Sticks.*

![Datei hinweis.md mit einem Gedicht über Papierfetzen hinter einem Gitter](images/61-hinweis-datei.png)

*Abb. 61: Das Gedicht in `hinweis.md`: Fetzen hinter dem Gitter, die nur der geweckte Wind befreit.*

![Ordner System mit den Dateien autorun.inf, treiber.bin, lese_mich.txt und raumsteuerung.key](images/62-raumsteuerung-datei.png)

*Abb. 62: Im Ordner „System“ liegt der Schlüssel zur Raumsteuerung.*

![Reiter Raumsteuerung mit Bereichen für Licht, Heizung, Tür 1, Tür 2, Klimaanlage und Überwachungskameras](images/63-raumsteuerung.png)

*Abb. 63: Die Raumsteuerung. Tür 2 ist gesperrt, die Klimaanlage hat keine Verbindung.*

**Warum:** Nur der blaue Stick gehört Mertens. Die drei anderen erkennt der PC als „Unknown
Device“.

**Alternativen:** „Auf den PC zugreifen“ öffnet den PC, ohne einen Stick anzuschließen. Die
Auswahl erscheint wieder, solange noch kein Stick steckt.

**Fehlversuche:** Ein roter, grüner oder gelber Stick löst einen Sicherheitsverstoß aus: „Ein
unbekanntes Gerät wurde an den Computer angeschlossen. Das System wird gemäß den
Sicherheitsrichtlinien heruntergefahren.“ Nach 10 Sekunden fährt der PC herunter und startet
mit der Anmeldeseite neu. Die Gruppe muss sich erneut anmelden (Schritt 4). Eine Passphrase hilft
hier nicht, und der falsche Stick bleibt im Inventar. Andere Dateien auf dem blauen Stick zeigen
nur „[Zugriff verweigert]“.

![PC-Bildschirm SICHERHEIT mit Sicherheitsverstoß und Erkannt Unknown Device](images/64-usb-falsch.png)

*Abb. 64: Ein falscher Stick. Nach 10 Sekunden startet der PC neu.*

**Hinweise im Spiel:** Der Questlog meldet das Prüfen des Sticks, Spuren von Mertens' Daten und
die Datei zur Raumsteuerung.

**Ergebnis:** Reiter „Raumsteuerung“, Achievement „Control Panel“.

### Schritt 13: Klimaanlage verbinden

**Wo:** Lüftungsgitter an der rechten Wand des Lagerraums (Karte Nr. 13) und Reiter
„Raumsteuerung“ am PC.

**Aufgabe:** Die Klimaanlage mit der Raumsteuerung verbinden und einschalten.

**Lösung:**

1. Im Lagerraum das Lüftungsgitter an der rechten Wand anklicken. Die Gravur zeigt
   „Seriennummer: sv00049221“.
2. Am PC in der Raumsteuerung unter „Klimaanlage“ ins Feld hinter dem vorgegebenen `sv000`
   eingeben und „Verbinden“ klicken:

   ```text
   49221
   ```

3. Die Anzeige wechselt auf „Verbunden“. Jetzt „Einschalten“ klicken; die Klimaanlage steht auf
   „EIN“.

![Dialog am Lüftungsgitter mit der eingravierten Seriennummer sv00049221](images/65-klimaanlage.png)

*Abb. 65: Das echte Lüftungsgitter im Lagerraum.*

![Raumsteuerung mit verbundener und eingeschalteter Klimaanlage](images/66-klimaanlage-ein.png)

*Abb. 66: Die Klimaanlage ist verbunden und eingeschaltet.*

**Warum:** Das Gedicht aus `hinweis.md` beschreibt Fetzen hinter einem Gitter, die nur der
„schlafende Wind“ befreit. Die Klimaanlage bläst sie heraus.

**Alternativen:** Die Seriennummer lässt sich schon ablesen, sobald der Lagerraum offen ist,
also vor Schritt 12.

**Fehlversuche:** Die beiden Lüftungsgitter an der oberen Bürowand sind Attrappen. Ihre Nummern
sind zerkratzt (`sv00057---` und `sv00031---`). Eine falsche Nummer ergibt „Keine Verbindung“ und
einen Fehlerton. Wer die ganze Nummer `sv00049221` ins Feld tippt, scheitert ebenfalls, weil
`sv000` schon davorsteht. Der Knopf „Einschalten“ bleibt gesperrt, bis die Verbindung steht.

![Dialog an einem Lüftungsgitter im Büro mit der teilweise zerkratzten Nummer sv00057](images/67-lueftung-attrappe.png)

*Abb. 67: Eine Attrappe im Büro: Die Nummer ist unvollständig.*

**Hinweise im Spiel:** Nur das Gedicht.

**Ergebnis:** Vier Papierfetzen fliegen aus dem Lüftungsgitter in den Lagerraum.

![Lagerraum mit vier Papierfetzen am Boden vor dem Lüftungsgitter](images/68-papierfetzen.png)

*Abb. 68: Die Papierfetzen nach dem Einschalten.*

### Schritt 14: Papierfetzen-Puzzle

**Wo:** Lagerraum vor der Klimaanlage (Karte Nr. 14).

**Aufgabe:** Die vier Fetzen zu einem Zettel zusammensetzen.

**Lösung:**

1. Alle vier Fetzen aufheben. Sie landen als „Ein Puzzlestück“ im Inventar, und zwar alle bei
   derselben Person.
2. Im Inventar ein Puzzlestück wählen und mit E öffnen.
3. In der Puzzleansicht die Teile mit der Maus aneinanderziehen, bis sie einrasten. Oben steht
   „4 / 4“, nach dem Zusammensetzen „SOLVED“.
4. Die Puzzlestücke verschwinden, stattdessen liegt ein „Hinweis“ im Inventar. Er zeigt:
   „Codename: Mythos … Das ist der neue Code:“ und darunter `214 795 541`.

![Puzzleansicht mit vier verstreuten Papierstücken, Anzeige 4 von 4 und Knopf Close](images/69-puzzle.png)

*Abb. 69: Die Puzzleansicht mit allen vier Teilen.*

![Zusammengesetzter Zettel mit drei Zahlenreihen und der Anzeige SOLVED](images/70-puzzle-geloest.png)

*Abb. 70: Das gelöste Puzzle.*

![Notiz mit Codename Mythos und dem neuen Code 214 795 541](images/71-endcode.png)

*Abb. 71: Der zusammengesetzte Zettel als Notiz im Inventar.*

**Warum:** Der Zettel enthält das Passwort für Tür 2.

**Alternativen:** Keine.

**Fehlversuche:** Hat eine Person nicht alle Teile, zeigt das Puzzle nur ihre Stücke, etwa
„2 / 4“. Dann die fehlenden Teile ablegen (Q) und von derselben Person aufheben lassen.

**Hinweise im Spiel:** Der Questlog meldet „The torn clue has been reassembled. It contains the
final code.“

**Ergebnis:** Code `214795541`.

### Schritt 15: Tür 2 und Ausgang

**Wo:** Reiter „Raumsteuerung“ am PC, danach die Bürotür in der unteren Wand (Karte Nr. 15).

**Aufgabe:** Die Bürotür entsperren, öffnen und hinausgehen.

**Lösung:**

1. In der Raumsteuerung unter „Tür 2 (Büro)“ ins Feld „Passwort“ eingeben und „Entsperren“
   klicken:

   ```text
   214795541
   ```

2. Der Status wechselt von „GESPERRT“ auf „GESCHLOSSEN“, der Knopf „Öffnen“ wird aktiv. Auf
   „Öffnen“ klicken.
3. Zur Bürotür unten in der Mitte gehen und hindurchlaufen.

![Raumsteuerung mit Tür 2 im Zustand GESCHLOSSEN, verdecktem Passwort und aktivem Knopf Öffnen](images/72-tuer2-entsperrt.png)

*Abb. 72: Tür 2 ist entsperrt und kann geöffnet werden.*

![Büro mit geöffneter Tür in der unteren Wand und einem Gang nach draußen](images/73-ausgang-offen.png)

*Abb. 73: Die geöffnete Bürotür. Hindurchgehen beendet das Spiel.*

![Debug-Ansicht der Bürotür mit einem weißen Rahmen im Gang dahinter und den Punktnamen door-entry, end-trigger und end-trigger-lock-move](images/74-debug-ausgang.png)

*Abb. 74: Debug-Ansicht (im normalen Spiel nicht sichtbar): Hinter der Tür (Punkt „door-entry“) liegt im Gang ein unsichtbarer Auslöser, hier der weiße Rahmen an den Punkten „end-trigger“ und „end-trigger-lock-move“. Wer ihn betritt, kann sich nicht mehr bewegen, und der Abspann beginnt. Cyanfarbene Kreise zeigen die Reichweite zum Benutzen. Orange Punkte markieren die Position eines Gegenstands oder der Figur, ein gelber Strich mit Querstrich am Ende die Blickrichtung, ein blauer Punkt einen abweichenden Mittelpunkt. Rote Rahmen sind feste Kollider (blockieren), weiße Rahmen durchlässige Kollider, grüne Rahmen die Bildgrenze der Grafik.*

**Warum:** Tür 2 ist die Tür, durch die die Spielenden hereingekommen sind. Sie lässt sich nur
über die Raumsteuerung öffnen.

**Alternativen:** Keine im Spiel.

**Fehlversuche:** Ein falsches Passwort quittiert die Raumsteuerung nur mit einem Fehlerton.
Leerzeichen, wie sie auf dem Zettel stehen, machen das Passwort falsch.

**Hinweise im Spiel:** Keine weiteren.

**Ergebnis:** Abspann (Abschnitt 10). Achievement „Rechtzeitig entkommen“ oder „Zu spät
entkommen“.

## 8. Mehrspieler

Zu zweit spielt jede Person an einem eigenen Rechner im selben lokalen Netz. Eine Person wählt
„Spiel hosten“, die andere „Spiel beitreten“ und gibt die IP-Adresse des Hosts ein; der Port ist 7777.
Die eigene Adresse zeigt das Pausemenü unter „Client Infos“. Alternativ läuft ein eigener
Server mit `./gradlew :game:runTheLastHourServer`. Über das Internet oder zu zweit an einem Gerät
geht es derzeit nicht.

![Fenster Client Infos aus dem Pausemenü mit Verbindungsdaten, die Adressen sind ausgeblendet](images/75-client-infos.png)

*Abb. 75: Die Client Infos im Pausemenü. Die Adressen sind für dieses Buch ausgeblendet.*

**Was gemeinsam ist und was nicht:**

| Bereich | Verhalten zu zweit |
| --- | --- |
| Fortschritt | Gemeinsam. Strom, Anmeldung, Türen und Raumsteuerung gelten für beide. |
| PC | Gemeinsamer Zustand, aber jede Person hat ihr eigenes PC-Fenster. Beide können gleichzeitig lesen und klicken. |
| Notizen und Sticks | Gibt es nur einmal. Wer sie aufhebt, hat sie; die andere Person sieht sie nicht. Gegenstände lassen sich mit Q ablegen und weitergeben. |
| Puzzle | Eine Person muss alle vier Fetzen tragen. |
| Telefon | Den Anruf sieht nur, wer abnimmt. Die andere Person sollte daneben stehen oder sich erzählen lassen. |
| Questlog | Gemeinsam. „+ Private Notiz“ sieht nur, wer sie geschrieben hat. |
| Zeit | Eine gemeinsame Uhr. Sie steht nur, wenn beide das Pausemenü geöffnet haben. |
| Achievements | Gelten für beide, außer „Mülltaucher“ und „Platinum Achievement“. „USB-Sammler“ zählt die Sticks beider Personen zusammen. |
| Spielstand | Liegt nur beim Host. |
| Ende | Sobald eine Person die Bürotür durchschreitet, endet das Spiel für beide. |

**Mögliche Arbeitsteilung:** Person A geht an den PC (Schritte 4, 5 und 8), Person B sammelt
im Raum (Schritte 2, 3, 6 und 7) und liest die Tabellen vor. Im Lagerraum nimmt eine Person die
Anrufe an, die andere sucht die Sticks. Die Teilung ergibt sich aus der Mechanik; im Spiel zu
zweit geprüft ist sie für dieses Buch nicht. Dieser Abschnitt beruht auf Code und Dokumentation.

## 9. Optionales und Geheimnisse

Das Spiel kennt elf Achievements. Bis auf „Platinum Achievement“ sind sie verborgen, bis man sie
freischaltet. Die Übersicht steht im Hauptmenü und im Pausemenü unter „Achievements“.

| Name | Bedingung | Hinweis |
| --- | --- | --- |
| Licht an | den Schalter unter dem Papierstapel umlegen | Schritt 1 |
| Mülltaucher | einen beliebigen Papierkorb durchsuchen | Schritt 3 |
| PC entsperrt | sich am PC anmelden | Schritt 4 |
| Virus | einen Virus auslösen, auch mit einem falschen Stick | Schritt 6 oder 12 |
| Keypad-Code | den richtigen Code am Tastenfeld eingeben | Schritt 9 |
| Bruteforce | zehn falsche vierstellige Codes am Tastenfeld eingeben | vor Schritt 9 |
| USB-Sammler | alle vier USB-Sticks gleichzeitig besitzen | vor dem Anschließen des blauen Sticks, der danach aus dem Inventar verschwindet |
| Control Panel | den Reiter „Raumsteuerung“ öffnen | Schritt 12 |
| Rechtzeitig entkommen | vor Ablauf der Zeit hinausgehen | Schritt 15 |
| Zu spät entkommen | nach Ablauf der Zeit hinausgehen | Schritt 15 |
| Platinum Achievement | alle anderen freischalten | braucht mindestens zwei Durchgänge, weil sich die beiden Enden ausschließen |

![Achievement-Übersicht mit sieben von elf freigeschalteten Einträgen](images/76-achievements.png)

*Abb. 76: Die Achievement-Übersicht nach einem Durchgang.*

**Ohne Funktion für die Lösung:**

- der untere Schreibtisch, der Drucker, die beiden leeren Spinde und sechs der sieben
  Papierkörbe im Büro;
- drei der sechs Regale (Bild oben links, Brailleschrift, Datenblatt 74155);
- das linke Regal und der Schrank im Lagerraum, die beiden Lüftungsgitter im Büro;
- der Anhang der ersten Mail (zeigt nur „Could not read file“) und alle Dateien auf dem Stick
  außer `hinweis.md` und `raumsteuerung.key`;
- in der Raumsteuerung die Heizung (10 bis 30 Grad) und die Überwachungskameras;
- im Browser die Adresse `https://www.example.com` („Helloooo world :D“); unbekannte Adressen
  ergeben „404 - Seite nicht gefunden“.

![Dialog am Drucker über vergessene Ausdrucke](images/77-drucker.png)

*Abb. 77: Der Drucker erzählt nur eine Kleinigkeit.*

**Mit Wirkung, aber nicht nötig:** In der Raumsteuerung schaltet „Licht“ das Licht im Büro
wirklich aus und wieder an. „Tür 1 (Lagerraum)“ schließt und öffnet die Lagertür.

## 10. Ende des Spiels

**Rechtzeitig entkommen.** Wer vor Ablauf der 60 Minuten durch die Bürotür geht, sieht einen
Abspann auf schwarzem Grund: Mertens' letzte Botschaft, die Projektunterlagen lägen in einem
Schließfach im 6. Stock, und dort eine Nachricht von ihm. Die Frage, was „Mythos“ ist, bleibt
offen. Es folgen die Credits und, wenn das Tracking erlaubt ist, ein kurzer Fragebogen. Danach
ist das Spiel beendet. Achievement „Rechtzeitig entkommen“.

![Schwarzer Bildschirm mit dem ersten Abspanntext über die sich öffnende Ausgangstür](images/78-abspann.png)

*Abb. 78: Der Beginn des Abspanns nach rechtzeitiger Flucht.*

![Credits The Last Hour mit den Namen des Entwicklungsteams](images/79-credits.png)

*Abb. 79: Die Credits.*

**Zeit abgelaufen.** Bei 00:00 bleibt die Wanduhr stehen; in der letzten Minute pulsiert das Licht
im Raum rot. Bei jeder Person erscheint eine Aufzeichnung von Dr. Mertens: „Wenn Sie dies hören, ist
die Zeit abgelaufen.“ Seine Daten würden jetzt vernichtet. Das Spiel geht danach weiter, alle Rätsel
bleiben lösbar. Wer dann hinausgeht, sieht einen anderen Abspann: Die Beweise sind gelöscht, im
Spind im 6. Stock liegen nur verkohlte Reste und der Satz „Beschütze die Menschen - nicht das
Projekt.“ Achievement „Zu spät entkommen“. Bekannter Fehler im Spiel: Ab Seite 4 steht vor
jedem Text des Abspanns ein „Bad“, und es erscheinen die Texte des guten Endes statt der oben
beschriebenen (siehe Abschnitt 11, „Technische Probleme“).

**Für die Nachbesprechung** eignen sich die Fragen, an welchen Merkmalen die Gruppe die echte
Mail erkannt hat, warum der Anruf von Krell überzeugend wirkte und was im echten Leben gegen ein
unbekanntes Gerät am Firmenrechner spricht.

## 11. Hinweise für Lehrende

### Spickzettel

| Schritt | Lösung |
| --- | --- |
| 1 Strom | Blatt in der Ecke links oben anklicken, „Ja“ |
| 2 Schreibtisch | oberer Schreibtisch, Notiz verschieben: `A12B` |
| 3 Profil und Papierkorb | Profilblatt rechts unten, Papierkorb links unten: `34xy` |
| 4 Anmeldung | `dr.mertens@ciphera-labs.com` und `a12b34xy` |
| 5 Mails | Mail von Andreas Keller, Link auf `support.secugate.com`; Firmenseite: CEO Adrian Voss, Lieblingsfarbe Blau |
| 6 Virus | rechter Spind; Trojan: `verify before trust`, Ransomware: `backup your data`, Adware: `read before click` (oder deutsch) |
| 7 Regale | oben rechts Binär/Hex, Mitte links ASCII, unten rechts Morse |
| 8 Portal | `6548`, dann PDF: `...-- --... ..... ---..` |
| 9 Tastenfeld | `3758` |
| 10 Anrufe | Krell lügt, Voss: „dein Favorit“ = Blau |
| 11 Sticks | blauer Stick im blauen Papierkorb im Lagerraum |
| 12 Stick anschließen | blauer Stick am PC, System > `raumsteuerung.key` |
| 13 Klimaanlage | Gitter im Lagerraum, `49221`, Verbinden, Einschalten |
| 14 Puzzle | alle vier Fetzen zu einer Person, Puzzle öffnen: `214 795 541` |
| 15 Ausgang | Tür 2: `214795541`, Entsperren, Öffnen, durch die Bürotür gehen |

### Häufige Hänger

| Woran Studierende hängen | Woran man es erkennt | Was man sagen kann |
| --- | --- | --- |
| Strom | Die Gruppe klickt immer wieder den PC an, das Büro bleibt dunkel. | „Der PC braucht Strom. In den dunklen Ecken liegt mehr als nur Papier.“ |
| Notiz am Schreibtisch | Nur `34xy` ist bekannt. | „Nach dem Text am Schreibtisch öffnet sich ein Inventar. Was liegt darin?“ |
| Papierkorb | Das Profil ist gelesen, aber der zweite Passwortteil fehlt. | „Das Profil nennt eine Verwarnung. Wo landen entsorgte Zettel?“ |
| Anmeldung | „Ungültiger Benutzername …“ trotz beider Notizen | „Die Reihenfolge der Hälften prüfen, ohne Leerzeichen.“ |
| Phishing | Der PC zeigt einen Virus. | „Im rechten Spind hängt ein Kittel mit einem Zettel.“ Danach besprechen, woran die Mail zu erkennen war. |
| Echte Mail | Die Gruppe klickt sich durch die Mails, ohne einen Link zu öffnen, oder öffnet die falschen. | „Mit der Maus über den Link fahren. Welche Adresse gehört wirklich zum Hersteller?“ |
| Datenblock | „Falsches Passwort“, oft mit Hex- oder Binärwerten | „Der Blog hat inzwischen neue Kommentare. Das Ergebnis ist eine vierstellige Zahl.“ |
| Morse | Das PDF ist offen, die Zeichen bleiben rätselhaft. | „Zweite Anleitung: unten rechts in der Bibliothek.“ |
| Tastenfeld | Der Code ist bekannt, das Ziel nicht. | „Welche Tür im Büro hat ein Zahlenfeld?“ |
| Grüner Stick | Sicherheitsverstoß am PC, erneute Anmeldung | „Wer hat das empfohlen, und wer ist laut Firmenseite der CEO?“ |
| Blauer Stick | Rot, Grün und Gelb sind gefunden, Blau fehlt. | „Im Lagerraum steht ein Papierkorb in genau dieser Farbe.“ |
| Raumsteuerung | Der Stick steckt, aber nichts passiert. | „Auf dem Stick gibt es einen Ordner ‚System‘.“ |
| Klimaanlage | „Keine Verbindung“ | „Die Gitter im Büro sind zerkratzt. Gibt es noch ein Gitter? Und `sv000` steht schon im Feld.“ |
| Puzzle | Die Anzeige steht bei 2 / 4 oder 3 / 4. | „Alle Stücke müssen bei einer Person liegen.“ |
| Tür 2 | „Entsperren“ reagiert nur mit einem Ton. | „Ohne Leerzeichen eingeben.“ |

### Zeitbedarf

Die Werte sind eine Schätzung aus dem Aufbau der Rätsel, nicht aus Messungen mit Gruppen.

| Abschnitt | Schritte | Zeit |
| --- | --- | --- |
| Strom und Notizen | 1 bis 3 | 5–10 Minuten |
| Anmeldung, Mails und Blog | 4 bis 6 | 10–15 Minuten |
| Entschlüsseln und Tastenfeld | 7 bis 9 | 10–15 Minuten |
| Anrufe und Sticks | 10 und 11 | 5–10 Minuten |
| Raumsteuerung, Klimaanlage, Puzzle, Ausgang | 12 bis 15 | etwa 10 Minuten |
| Gesamt | | etwa 40–60 Minuten |

Jeder Virus und jeder falsche Stick kostet ein bis drei Minuten. Für Einführung und
Nachbesprechung kommen 15–20 Minuten hinzu.

### Technische Probleme

| Problem | Lösung |
| --- | --- |
| Das Spiel ist englisch. | Einstellungen > Sprache auf Deutsch stellen. Questlog, Puzzle-Oberfläche, Tabellen und der Virustyp bleiben englisch. |
| Die Raumsteuerung ist links und rechts abgeschnitten (zum Beispiel bei 1280 × 720). Betroffen sind unter anderem „Einschalten“ bei „Licht“, die Heizung, das Seriennummernfeld und der Statustext der Klimaanlage sowie Teile der Türbereiche. | Vor Schritt 12 ein größeres Fenster oder Vollbild (F11) wählen. Das Seriennummernfeld wird in Schritt 13 gebraucht, „Licht“ nach einem Ausschalten im Büro. |
| Ein Klick auf einen Gegenstand bewirkt nichts. | Die Figur steht zu weit weg. Gegenstände reagieren nur bis etwa zwei Kacheln Abstand, das Tastenfeld nur bis anderthalb; die cyanfarbenen Kreise in den Debug-Ansichten zeigen diesen Bereich. |
| Der PC zeigt nur noch den Virusbildschirm. | Es ist ein Virus aktiv. Passphrase eingeben (Schritt 6). |
| Nach dem Stick zeigt der PC wieder die Anmeldeseite. | Es war ein falscher Stick. Neu anmelden. |
| Die Lagertür ist zu. | In der Raumsteuerung „Tür 1 (Lagerraum)“ öffnen. |
| Das Büro ist plötzlich dunkel. | In der Raumsteuerung „Licht“ wieder einschalten. |
| Die zweite Person kommt nicht ins Spiel. | Beide Rechner im selben Netz? IP aus den Client Infos, Port 7777, Firewall prüfen. |
| Das Spiel ist abgestürzt. | Auf dem Host-Rechner „Fortsetzen“ wählen. Gespeichert wird beim Einschalten des Stroms, bei der Anmeldung, beim Öffnen des Lagerraums, beim Anschließen des blauen Sticks, beim Erscheinen der Fetzen, nach dem Puzzle sowie beim Entsperren und Öffnen von Tür 2. Was danach geschah, muss die Gruppe wiederholen. |
| Nach dem Abspann erscheint „Connection lost“. | Das Spiel ist regulär beendet. Die Meldung lässt sich schließen. |
| Der Abspann nach Zeitablauf zeigt ab Seite 4 „Bad…“ vor dem Text des guten Endes. | Bekannter Fehler im Spiel. Der beabsichtigte Text steht in Abschnitt 10; Lehrende können das in der Nachbesprechung auflösen. |

**Abkürzungen, die Lehrende kennen sollten:** Alle Codes sind in jedem Durchgang gleich. Gruppen,
die den Raum schon kennen oder Lösungen von anderen haben, kommen deshalb sehr schnell durch.
Mit dem Code für Tür 2 lassen sich Klimaanlage und Puzzle überspringen. Die Adresse des Portals
mit angehängtem `/download` zeigt das PDF ohne Passwort. Der Benutzername `skipp` meldet ohne
Passwort am PC an; er ist ein Testzugang im Code.

### Debug-Ansichten in diesem Buch

Die Abbildungen mit der Beschriftung „Debug-Ansicht“ stammen aus dem Entwicklungsmodus des
Spiels, den die Spielenden nicht zu sehen bekommen, und zeigen dieselben Stellen wie das normale
Bild daneben. Darin markieren orange Punkte die Position eines Gegenstands oder der Figur, ein gelber Strich
mit Querstrich am Ende die Blickrichtung, blaue Punkte einen abweichenden Mittelpunkt,
cyanfarbene Kreise die Reichweite der Interaktion, rote Rahmen feste Kollider (blockieren), weiße
Rahmen durchlässige Kollider wie unsichtbare Auslöser, grüne Rahmen die Bildgrenze der Grafiken und
grüne Namen benannte Punkte des Levels (hervorgehobene gelb).

## Anhang

### A. Alle Eingaben

| Wo | Eingabe | Herkunft |
| --- | --- | --- |
| Anmeldung, Feld „Email“ | `dr.mertens@ciphera-labs.com` | Profilblatt |
| Anmeldung, Feld „Password“ | `a12b34xy` | Schreibtisch und Papierkorb |
| Virus, Feld „Sicherheitscode“ | Passphrase zum Virustyp | rechter Spind |
| Portal, Feld „Passwort:“ | `6548` | Datenblock und Tabellen |
| Tastenfeld | `3758` | PDF und Morsealphabet |
| Raumsteuerung, Klimaanlage | `49221` | Lüftungsgitter im Lagerraum |
| Raumsteuerung, Tür 2 | `214795541` | Puzzle |

### B. Questlog-Einträge

Das Spiel zeigt die Einträge derzeit auf Englisch. Die deutsche Fassung steht in der
Sprachdatei des Raums.

| Reiter | Eintrag im Spiel | Deutsche Fassung | Auslöser |
| --- | --- | --- | --- |
| Main Quest | The office door locked behind us. The timer on the wall is running. | Die Bürotür ist hinter uns verriegelt. Der Timer an der Wand läuft. | Spielbeginn |
| Main Quest | Most of the office is dark. Some devices are not responding. | Das Büro liegt weitgehend im Dunkeln. Einige Geräte reagieren nicht. | PC ohne Strom anklicken |
| Main Quest | Dr. Mertens' PC is reachable again. It may contain traces of his final work. | Der PC von Dr. Mertens ist wieder erreichbar. Auf ihm könnten Spuren seiner letzten Arbeit liegen. | Schalter umlegen |
| Main Quest | The door to the adjacent room is open. Another part of the office lies beyond the keypad. | Die Tür zum Nebenraum ist geöffnet. Hinter dem Zahlenschloss liegt ein weiterer Teil des Büros. | Tastenfeld gelöst |
| Main Quest | We have gathered enough clues to reconstruct Mertens' final steps. Now only the way out remains. | Wir haben genug Hinweise gesammelt, um Mertens' letzte Schritte nachzuvollziehen. Jetzt bleibt nur noch der Weg nach draußen. | Bürotür durchschritten |
| Investigation | Dr. Elias Mertens has been missing for 72 hours. His research at Ciphera Labs was considered highly confidential. | Dr. Elias Mertens ist seit 72 Stunden verschwunden. Seine Forschung bei Ciphera Labs galt als streng vertraulich. | Einführung |
| Investigation | The office was ransacked. Someone was apparently searching for Mertens' project files. | Das Büro wurde durchsucht. Jemand war offenbar auf der Suche nach Mertens' Projektdateien. | Einführung |
| Investigation | Before his disappearance, Mertens reported unusual access attempts and suspicious contact requests. | Vor seinem Verschwinden berichtete Mertens von ungewöhnlichen Zugriffen und verdächtigen Kontaktaufnahmen. | Anmeldung |
| Investigation | Some messages feel unusually urgent or manipulative. Not every source seems trustworthy. | Einige Nachrichten wirken auffällig drängend oder manipulativ. Nicht jede Quelle scheint vertrauenswürdig zu sein. | rechter Spind, Virus oder falscher Stick |
| Investigation | The name "Mythos" appeared in connection with Mertens' research. Its meaning is still unclear. | Der Name "Mythos" ist im Zusammenhang mit Mertens' Forschung aufgetaucht. Die Bedeutung ist noch unklar. | Bürotür durchschritten |
| Computer | There was a hidden switch beneath a stack of papers. It activated the PC and parts of the lighting. | Unter einem Papierstapel war ein versteckter Schalter. Er hat den PC und Teile der Beleuchtung aktiviert. | Schalter umlegen |
| Computer | The PC is powered on, but locked. | Der PC ist eingeschaltet, aber gesperrt. | PC vor der Anmeldung anklicken |
| Computer | Mertens' emails and blog posts give insight into the contacts shortly before his disappearance. | Mertens' E-Mails und Blogeinträge geben einen Einblick in die Kontakte kurz vor seinem Verschwinden. | Anmeldung |
| Computer | The PC was infected by a suspicious file. Unknown downloads are apparently risky. | Der PC wurde durch eine verdächtige Datei infiziert. Unbekannte Downloads sind offenbar riskant. | Virus oder falscher Stick |
| Computer | A file connected to the control panel appeared on the USB drive. | Auf dem USB-Stick ist eine Datei aufgetaucht, die zum Control Panel gehört. | blauer Stick |
| Clues | A decrypted email contained the code for the adjacent room. | Eine entschlüsselte Mail enthielt den Code für den Nebenraum. | Tastenfeld gelöst |
| Clues | A note in one of the trash cans contained part of the PC login credentials. | In einem der Papierkörbe lag ein Zettel mit einem Teil der Zugangsdaten für den PC. | Zettel im Papierkorb gefunden |
| Clues | The bookshelves contain conversion tables and decoders for different notations. | Die Bücherregale enthalten Umrechnungstabellen und Decoder für verschiedene Notationen. | erstes Regal |
| Clues | A profile sheet about Dr. Mertens gives context about his work and identity. | Ein Profilblatt über Dr. Mertens liefert Kontext zu seiner Arbeit und Identität. | Profilblatt |
| Clues | The torn clue has been reassembled. It contains the final code. | Der zerrissene Hinweis ist wieder zusammengesetzt. Darauf steht der letzte Code. | Puzzle gelöst |
| USB Drive | There are several USB drives in the office. One of them seems connected to Mertens' work. | Im Büro gibt es mehrere USB-Sticks. Einer davon scheint zu Mertens' Arbeit zu gehören. | blauer Papierkorb im Lagerraum |
| USB Drive | A note refers to the relevant USB drive indirectly through a color. | Eine Notiz erwähnt den relevanten USB-Stick auffällig indirekt über eine Farbe. | Notiz des Kollegen |
| USB Drive | The recovered USB drive was checked on the PC. | Der gefundene USB-Stick wurde am PC überprüft. | beliebiger Stick am PC |
| USB Drive | The USB drive or the PC contains traces of Mertens' hidden data. | Auf dem USB-Stick oder dem PC befinden sich Spuren von Mertens' versteckten Daten. | blauer Stick |

### C. E-Mails

| Nr. | Absender | Betreff | Linktext und Ziel | Folge |
| --- | --- | --- | --- | --- |
| 1 | Prince Adewale Foundation, `royaloffice.transferdesk@poqwmavnakld.gl` | Vertrauliche Unterstützung erforderlich | „Bitte geben Sie sichere Kontaktdaten an“, `https://royal-transferdesk.org/secure` | Link: Virus. Anhang `Unterschreiben_Sie_hier_um_Geld_zu_erhalten.pdf`: harmlos. |
| 2 | SecuGate Support, `support@secugate-reset247.com` | DRINGEND! Ihr Zugriff wurde gesperrt | „SecuGate-Portal zur Wiederherstellung des Zugriffs“, `http://secure-sg4-reset-now.com/verify` | Virus |
| 3 | Music Downloader, `noreply@illegal-music-downloader.com` | Ihre Datei ist fertig | „Datei herunterladen“, `https://illegal-music-downloader.com/download/12345` | Link und Anhang `Linkin_Park_-_In_The_End.mp3.exe`: Virus |
| 4 | Andreas Keller, `andreas.keller@secugate.com` | Betreff: SG-4-Zugangscode - Kontrollierter Wiederaufbau | „SecuGate-Support - Zugangswiederherstellung“, `https://support.secugate.com/sg4/recovery-sequence` | richtig: Wiederherstellungsportal |
| 5 | Marc, `marc.unlockhelp@gmail.com` | Zu Ihrem Problem mit der Tür | „SG-4 Diagnostic Access Tool“, `http://quick-unlock-sg4.net/code` | Virus |
| 6 | BTC Giveaway Team, `giveaway@free-btc-giveaway.net` | >> Jetzt GRATIS Bitcoin sichern! << | „Gratis-Bitcoin sichern“, `https://free-btc-giveaway.net/claim` | Virus |
| 7 | SG4 Recovery System, `system@secugate.com` | Automatische Code-Extraktion - SG-4 | „SG-4-Diagnoseschnittstelle“, `https://support.seecugate.com/extract` | Virus |
| 8 | Global Parcel Logistics, `tracking@parcel-hold-center.info` | Paketzustellung fehlgeschlagen - sofortige Bestätigung erforderlich | „Bestätigen Sie die Zustelldetails“, `https://adq.mmcaok.com/pl10fonmxdm1asmokxx0` | Link und Anhang `Sendungsverfolgungsdetails.pdf`: Virus |
| 9 | CryptoGrowth Alerts, `alerts@cryptogrowth-daily.biz` | Ihr Konto erfüllt die Voraussetzungen für garantierte Renditen | „Aktivieren Sie Ihr Anlagekonto“, `https://cryptogrowth-daily.biz/start?si=1ujg0h1ju8mnc980mumsdnuz0` | Virus |

### D. Adressen, die einen Virus auslösen

Gleich ob angeklickt oder von Hand in den Browser getippt, diese Adressen infizieren den PC. Sie
müssen genau so geschrieben sein:

```text
https://illegal-music-downloader.com/download/12345
https://adq.mmcaok.com/pl10fonmxdm1asmokxx0
https://free-btc-giveaway.net/claim
https://royal-transferdesk.org/secure
https://cryptogrowth-daily.biz/start?si=1ujg0h1ju8mnc980mumsdnuz0
http://secure-sg4-reset-now.com/verify
http://quick-unlock-sg4.net/code
https://support.seecugate.com/extract
```

### E. Blog

Mertens' Blog „Elias Blog“ hat drei Einträge: „Unerwartetes Problem mit dem Zugangssystem“,
„Zahlreiche Reaktionen - gemischte Eindrücke“ und „Eine Art der Entschlüsselung“. Die Kommentare
erscheinen nach Spielzeit seit der Anmeldung:

| Zeit nach der Anmeldung | Name | unter dem Eintrag | Inhalt |
| --- | --- | --- | --- |
| 1 Minute | TechAnalyst | Zahlreiche Reaktionen | Echter Support schreibt neutral, ohne Drama und Druck. |
| 2 Minuten | SecureMind | Zahlreiche Reaktionen | Die vollständige URL prüfen; Hersteller nutzen einheitliche Domains, keine leicht abgewandelten. |
| 3 Minuten | CyberLab | Zahlreiche Reaktionen | Dringlichkeit, Handlungsdruck und allgemeine oder private Absender sind fast immer ein Warnsignal. |
| 4 Minuten | BinaryCoffee | Eine Art der Entschlüsselung | Die Zahlen standen in Achtergruppen und bestanden nur aus Nullen und Einsen. |
| 5 Minuten | BinaryCoffee | Eine Art der Entschlüsselung | Jede Vierergruppe entspricht einer Hexadezimalziffer. |
| 6 Minuten | BinaryCoffee | Eine Art der Entschlüsselung | Ganzer Weg: binär lesen, in Vierergruppen teilen, hexadezimal umwandeln, als ASCII lesen, ergibt den Zahlencode. |

### F. Raumsteuerung

| Bereich | Bedienung | Wirkung |
| --- | --- | --- |
| Licht | Ein- und Ausschalten | schaltet das Licht im Büro |
| Heizung | „+“ und „-“, 10 bis 30 Grad | keine |
| Tür 1 (Lagerraum) | „Schließen“ und „Öffnen“ | schließt oder öffnet die Lagertür |
| Tür 2 (Büro) | Feld „Passwort“, „Entsperren“, danach „Öffnen“ | öffnet den Ausgang (Schritt 15) |
| Klimaanlage | Feld „Seriennummer“ hinter `sv000`, „Verbinden“, danach „Einschalten“ | bläst die Papierfetzen aus dem Gitter (Schritt 13) |
| Überwachungskameras | Ein- und Ausschalten | keine |
