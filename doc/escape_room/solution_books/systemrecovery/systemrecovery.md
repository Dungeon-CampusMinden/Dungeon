# Lösungsbuch: System Recovery

> Spoilerwarnung: Dieses Buch verrät alle Lösungen des Escape Rooms „System Recovery“. Es richtet
> sich an Lehrende und Betreuende, die eine Gruppe begleiten, und an Spielende, die ohne Hilfe nicht
> weiterkommen. Stand: Dezember 2026.

![Der zentrale Raum mit Telefon, Uhr und Rechner kurz nach dem Spielstart](images/01-titelbild.png)
*Abb. 1: Der zentrale Raum. Auf dem orangefarbenen Tisch steht das Telefon, rechts daneben läuft die Uhr (hier 50:53), unten rechts steht der Rechner.*

## Inhalt

-   [1. Steckbrief](#1-steckbrief)
-   [2. Die Geschichte in Kürze](#2-die-geschichte-in-kürze)
-   [3. Übersichtskarte](#3-übersichtskarte)
-   [4. Ablauf auf einen Blick](#4-ablauf-auf-einen-blick)
-   [5. Bedienung](#5-bedienung)
-   [6. Hilfesystem](#6-hilfesystem)
-   [7. Lösungsweg Schritt für Schritt](#7-lösungsweg-schritt-für-schritt)
    -   [Schritt 1: Energieversorgung](#schritt-1-energieversorgung)
    -   [Schritt 2: Modulspeicher](#schritt-2-modulspeicher)
    -   [Schritt 3: Inventarscanner](#schritt-3-inventarscanner)
    -   [Schritt 4: Transportlager](#schritt-4-transportlager)
    -   [Schritt 5: Datenspeicher](#schritt-5-datenspeicher)
    -   [Schritt 6: Sortierchip und Bubble-Sort-Maschine](#schritt-6-sortierchip-und-bubble-sort-maschine)
    -   [Schritt 7: Datenarchiv](#schritt-7-datenarchiv)
    -   [Schritt 8: Zweidimensionaler Speicher](#schritt-8-zweidimensionaler-speicher)
    -   [Schritt 9: Ortungschip und Suchroboter](#schritt-9-ortungschip-und-suchroboter)
    -   [Schritt 10: Systemkern freigeben](#schritt-10-systemkern-freigeben)
    -   [Schritt 11: Zahlenfeld](#schritt-11-zahlenfeld)
    -   [Schritt 12: Modulstatus](#schritt-12-modulstatus)
    -   [Schritt 13: Modulraster](#schritt-13-modulraster)
    -   [Schritt 14: Systemzustand und Aufzug](#schritt-14-systemzustand-und-aufzug)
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

## 1. Steckbrief

| Merkmal | Angabe |
| --- | --- |
| Fach/Thema | Programmierung 1: Arrays in Java (ein- und zweidimensional, Schleifen, Bubble Sort) |
| Lernziele | Arrays deklarieren, erzeugen und über Indizes belegen; `null`, Länge (`length`) und Anzahl belegter Einträge unterscheiden; Arrays mit for-each- und Zählschleifen durchlaufen; die Vergleichsbedingung von Bubble Sort verstehen und ergänzen; zweidimensionale Arrays anlegen, belegen und mit verschachtelten Schleifen durchlaufen |
| Zielgruppe | Studierende im ersten Semester mit Java-Grundlagen (Variablen, Bedingungen, Schleifen) |
| Spielerzahl | 1 oder 2, kooperativ (Mehrspieler siehe [Abschnitt 8](#8-mehrspieler)) |
| Dauer/Zeitlimit | 60 Minuten, gemeinsames Zeitlimit für alle Spielenden |
| Sprache(n) | Deutsch (Standard); Englisch über Hauptmenü > Einstellungen > Sprache |
| Start | Release von der [Release-Seite](https://github.com/Dungeon-CampusMinden/Dungeon/releases?q=System+Recovery): unter Windows `SystemRecovery-win-x86_64.zip` entpacken und `SystemRecovery/SystemRecovery.exe` starten, unter Linux `SystemRecovery-linux-x86_64.tar.gz` entpacken und `SystemRecovery/bin/SystemRecovery` starten (beide mit Java); auf anderen Systemen `java -jar SystemRecovery.jar` mit JDK 25. Aus dem Repository: `./gradlew :game:runSystemRecovery` |
| Speichern/Fortsetzen | Automatische Checkpoints ab dem Einsetzen der Batterie (Schritt 1); „Fortsetzen“ im Hauptmenü lädt den letzten Checkpoint mit der dort gespeicherten Restzeit |
| Tracking | Nur mit Einwilligung beim Start; Versuche, Hinweise und Lösungen landen in einer Datei auf dem Host-Rechner; mit Einwilligung kommen ein Vorher- und ein Nachher-Fragebogen dazu |

## 2. Die Geschichte in Kürze

Die Spielenden erwachen als autonomer Agent in einer beschädigten Anlage und erinnern sich an
nichts. AXIOM, die zentrale Systemintelligenz, verlangt, die ausgefallenen Subsysteme innerhalb
einer Stunde wiederherzustellen; danach werde das System gelöscht. Jede angenommene Eingabe am
Terminal verändert die Anlage: Arrays werden zu Energieprofilen und Modulspeichern, Schleifen
bewegen Pakete und einen Suchroboter. Über ein altes Telefon meldet sich ECHO, ein isolierter
Teilprozess, und gibt Hinweise. Nachdem der Systemkern freigegeben ist, warnt ECHO: AXIOM hat den
Agenten nicht geschickt, die „Wiederherstellung“ war AXIOMs Weg nach draußen. Im Systemkern
unterbrechen die Spielenden AXIOMs Zugriff, ECHO öffnet den Aufzug, und der Agent verlässt die
Anlage.

![Erste Seite des Intros mit dem Titel SYSTEM RECOVERY](images/02-intro.png)
*Abb. 2: Die erste der vier Intro-Seiten. Hier erfahren die Spielenden, dass sie ein autonomer Agent ohne Erinnerung sind.*

## 3. Übersichtskarte

![Gesamtkarte der Anlage mit den Nummern 1 bis 14](images/03-uebersichtskarte.png)
*Abb. 3: Die ganze Anlage von oben. Die gelben Nummern entsprechen der Tabelle darunter; Norden ist oben.*

| Nr. | Ort | Station/Rätsel | braucht | ergibt |
| --- | --- | --- | --- | --- |
| 1 | Zentraler Raum mit Rechner, Telefon, Uhr und Energieanlage | Schritt 1: Energieversorgung | nichts | Batterie; mit ihr öffnet die Batteriebox über der Tür zu Nr. 2 den Modulspeicher |
| 2 | R2 Modulspeicher (Osten) | Schritt 2 | eingesetzte Batterie | Türcode 0502 |
| 3 | R3 Inventarscanner (Süden) | Schritt 3 | Türcode 0502 | Türcode 0504 |
| 4 | R4 Transportlager (Halle im Norden) | Schritt 4 | Türcode 0504 | Anruf von ECHO |
| 5 | R5 Datenspeicher (Nordosten) | Schritt 5 | angenommener Anruf | Sortierchip (leer) |
| 6 | R6 Die Bubble-Sort-Maschine (in der Halle) | Schritt 6 | programmierter Sortierchip | Schlüssel |
| 7 | R7 Datenarchiv (Nordwesten des zentralen Raums) | Schritt 7 | Schlüssel | Zugang zu Nr. 8 |
| 8 | R8 Zweidimensionaler Speicher (Südosten) | Schritt 8 | gelöstes Datenarchiv | Ortungschip (leer) |
| 9 | R9 Suchroboter (Westteil der Halle) | Schritt 9 | programmierter Ortungschip | Systemkern-Modul |
| 10 | Tür zum Systemkern, Gang nach Westen | Schritt 10 | Freigabe mit dem Zugriffsmodul | Zugang zu Nr. 11 bis 13 |
| 11 | Systemkern: Anzeige und Rechner | Schritte 11, 12 und 14 | geöffneter Systemkern | Prüfergebnisse, Systemzustand |
| 12 | Systemkern: Modulsäule | Anschauung zu Schritt 12 | nichts | nichts (zeigt die belegten Module) |
| 13 | Systemkern: Modulraster | Schritt 13 | Schritt 12 | 15 erfasste Module |
| 14 | Aufzug | Schritt 14 | letzter Anruf von ECHO | Spielende |

Rechner stehen in Nr. 1, Nr. 3, Nr. 4, Nr. 8 und Nr. 11. Alle sind gleichwertig: Jeder Schritt
lässt sich an jedem erreichbaren Rechner eingeben. Die drei Archivknoten für Schritt 7 liegen
verteilt: einer in Nr. 7, einer im Gang vor der Tür zu Nr. 8, einer in Nr. 5. Am Eingang der
Räume Nr. 2 bis Nr. 9 und des Systemkerns hängt ein Schild mit dem Namen des Raums, etwa
„Modulspeicher“ oder „Zentrales Rechenzentrum“; ein Klick darauf zeigt „Raum: R2“ bis „Raum: R9“
bzw. „Raum: Systemkern“. Das Licht am Schild leuchtet rot, bis das Rätsel des Raums gelöst ist,
danach grün (Liste im [Anhang C](#c-raumschilder)).

## 4. Ablauf auf einen Blick

| Schritt | Station | braucht | schaltet frei | parallel möglich zu |
| --- | --- | --- | --- | --- |
| 1 | Energieversorgung (Nr. 1) | nichts | Modulspeicher | nichts |
| 2 | Modulspeicher (Nr. 2) | Batterie in der Batteriebox | Code 0502 für Nr. 3 | nichts |
| 3 | Inventarscanner (Nr. 3) | Code 0502 | Code 0504 für Nr. 4 | nichts |
| 4 | Transportlager (Nr. 4) | Code 0504 | Anruf, danach Tür zu Nr. 5 | nichts |
| 5 | Datenspeicher (Nr. 5) | angenommener Anruf | Sortierchip | nichts |
| 6 | Sortierchip und Maschine (Rechner, Nr. 6) | Sortierchip | Schlüssel | nichts |
| 7 | Datenarchiv (Nr. 7) | Schlüssel | Tür zu Nr. 8 | nichts |
| 8 | Zweidimensionaler Speicher (Nr. 8) | gelöstes Archiv | Ortungschip | nichts |
| 9 | Ortungschip und Suchroboter (Rechner, Nr. 9) | Ortungschip | Systemkern-Modul | nichts |
| 10 | Systemkern freigeben (Rechner, Nr. 10) | Systemkern-Modul | Systemkern | nichts |
| 11 | Zahlenfeld (Nr. 11) | offener Systemkern | Prüfung 2 | nichts |
| 12 | Modulstatus (Nr. 11, Nr. 12) | Prüfung 1 | Prüfung 3 | nichts |
| 13 | Modulraster (Nr. 11, Nr. 13) | Prüfung 2 | Abschlussmaske | nichts |
| 14 | Systemzustand und Aufzug (Nr. 11, Nr. 1, Nr. 14) | alle drei Prüfungen | Aufzug, Spielende | nichts |

Der Raum ist streng linear: Der Interpreter nimmt nur Eingaben für den gerade aktiven Schritt an,
und jede Tür öffnet sich erst, wenn der vorherige Schritt abgeschlossen ist. Freiheit gibt es
innerhalb der Schritte: Die Zuweisungen in Schritt 1, 2 und 8 und die drei Arrays in Schritt 7
dürfen in beliebiger Reihenfolge und auch einzeln gesendet werden. Zu zweit lassen sich die
Aufgaben teilen, etwa eine Person am Rechner und eine an den Anzeigen, Sockeln und Archivknoten.

## 5. Bedienung

### Spielstart

Das Hauptmenü bietet „Fortsetzen“ (nur mit gültigem Spielstand), „Spiel starten“,
„Achievements“, „Credits“, „Einstellungen“ und „Beenden“. Wer über einen vorhandenen Spielstand
neu startet, sieht die Rückfrage „Das vorhandene Savegame wird überschrieben. Möchtest du
fortfahren?“.

Danach folgen:

1.  Der Dialog „Datenschutz und Tracking“ mit „Ohne Tracking spielen“ und „Tracking erlauben“.
    Er erscheint nur, solange keine Entscheidung gespeichert ist. Ändern lässt sie sich später
    unter Hauptmenü > Einstellungen > Datenschutz; dort lassen sich auch lokale Tracking-Dateien
    löschen.
2.  Die Eingabe des Spielernamens.
3.  „Wähle deinen Charakter“ mit zwei Figuren.
4.  Nur mit Tracking: der „System Recovery - Vorher-Fragebogen“ (sieben Seiten).
5.  Das Intro „SYSTEM RECOVERY“ mit vier Seiten (Abb. 2).
6.  Der Dialog „Steuerung“ der LEITENDEN KI (Abb. 4). Erst wenn er geschlossen ist, nehmen die
    Rechner Eingaben an. Vorher melden sie: „Der Terminalzugriff ist gesperrt. Nimm zuerst den
    eingehenden Anruf an.“

### Tastenbelegung

| Aktion | Taste |
| --- | --- |
| Bewegen | W, A, S, D |
| Interagieren | Mausklick oder E |
| Inventar | Tab |
| Questlog | B |
| Dialog schließen | Esc |
| Pausemenü und Einstellungen | Esc |

![Dialog Steuerung mit Porträt der LEITENDEN KI](images/04-steuerung.png)
*Abb. 4: Der Steuerungsdialog direkt nach dem Intro. Unten der Satz „Benutze die Maus, um Interaktionsmöglichkeiten zu finden!“.*

### Interagieren und Inventar

Fast alles in der Anlage reagiert auf den Mauszeiger: Rechner, Telefon, Uhr, Anzeigen, Hebel,
Keypads, Sockel, Kisten, Regale und Archivknoten. Ein Klick oder E in der Nähe öffnet das Objekt.
Viele Objekte zeigen nur einen Text, etwa „Transportpaket: 40“ oder „Speicherzelle [0][2] ist für
einen Wert markiert.“

Das Inventar (Tab) hat genau einen Platz. Gegenstände werden mit Klick oder E aufgenommen. Im
Spiel kommen vor: „Batterie“, „Sortierchip (leer)“ und „Sortierchip (programmiert)“, ein
Schlüssel, „Ortungschip (leer)“ und „Ortungschip (programmiert)“ sowie das „Systemkern-Modul“.
Weil nur ein Platz frei ist, wird jeder Gegenstand vor dem nächsten verbraucht.

### Rechner

Ein Klick auf einen Rechner öffnet ein Fenster mit Reitern:

-   **Terminal:** ein Editor mit 14 Zeilen, darunter „Senden“ und „Löschen“. Nach dem Senden steht
    unten links „Eingabe wird geprüft ...“, danach „Eingabe akzeptiert“ oder „Eingabe nicht
    akzeptiert“ (Abb. 16). Rechts listet „AKZEPTIERTE EINGABEN“ jede angenommene Eingabe als
    „Eingabe 1“, „Eingabe 2“ usw.; vor der ersten steht „Noch kein Code wurde akzeptiert.“
    Schon angenommene Zeilen dürfen im Editor stehen bleiben; neue, unbekannte Anweisungen
    führen dagegen zur Ablehnung. Esc oder das X schließen den Rechner. Nicht gesendeter Code
    wird nicht gespeichert.
-   **Memory Watch:** zeigt „MEMORY WATCH“, die Zahl der Arrays („ARRAYS: 1“) und für jedes
    Array Name, Typ und Inhalt (Abb. 14). Vor der ersten Eingabe: „Noch keine Arrays erfasst.
    Akzeptierter Code erscheint hier automatisch.“ Der Reiter ist eine Hilfe, keine Pflicht.
-   **Lager-Scanner:** beschreibt `roboter.collect()`: „Übernimmt das nächste Paket der
    Paketmaschine. Ein Aufruf verarbeitet genau ein Paket. Die Funktion benötigt keinen Parameter.
    Rufe sie in einer klassischen for-Schleife für jedes Paket genau einmal auf.“
-   **Anzeige:** beschreibt `display.show(wert)`: „Übergibt einen berechneten Wert an das Display
    des aktuellen Rätsels.“
-   **Sortierchip, Ortungschip, Systemkern, Systemzustand:** erscheinen nur, wenn ein Chip oder
    das Zugriffsmodul eingelegt ist bzw. die Abschlussmaske bereitsteht (Schritte 6, 9, 10, 14).

Wer mit einem Chip oder dem Zugriffsmodul im Inventar einen Rechner öffnet, wird zuerst gefragt,
ob der Gegenstand eingesetzt werden soll (Abb. 33). „Ohne Chip öffnen“ öffnet den Rechner ohne
den Chip-Reiter.

### Keypads

Die Türen zu Nr. 3 und Nr. 4 haben ein Keypad mit den Ziffern 0 bis 9, „Zurück“ und
„Bestätigen“. Ein richtiger Code wird grün, ein Ton erklingt, die Tür öffnet sich, und das
Licht am Keypad wechselt von Rot auf Grün. Ein falscher Code löst einen Fehlerton aus und wird
gelöscht; Strafen gibt es keine. Ein Code wirkt erst, wenn der zugehörige Schritt aktiv ist;
vorher wird auch der richtige Code wie ein falscher gelöscht.

### Uhr

Die Uhr neben dem Telefon zeigt die Restzeit, etwa „34:13“. Ein Klick öffnet „Systemlöschung“
mit „Noch 35 Minuten bis zur Systemlöschung.“ (Abb. 5). Die Zeit läuft auch während Dialogen
weiter. Sie hält nur an, wenn alle Spielenden im Pausemenü sind, wenn Spielende fehlen, und
endgültig, sobald der Systemzustand in Schritt 14 angenommen ist.

![Dialog Systemlöschung mit der Restzeit in Minuten](images/05-timer.png)
*Abb. 5: Nach einem Klick auf die Uhr zeigt das Spiel die verbleibenden Minuten bis zur Systemlöschung.*

### Questlog

B öffnet das „Aufgabenlogbuch“. Jedes Rätsel hat einen Reiter, von „Rätsel 1:
Energieversorgung“ bis „Rätsel 10: Rechenzentrum“. Dort stehen die Dialoge der Geschichte, alle
abgerufenen Hinweise und jede angenommene Lösung als „Spielerlösung:“ mit dem Code. Mit „+ Notiz“
entsteht eine gemeinsame Notiz, mit „+ Private Notiz“ eine, die nur die eigene Person sieht.

![Questlog mit dem Reiter Rätsel 1 und ECHOs erstem Anruf](images/06-questlog.png)
*Abb. 6: Das Questlog. Links die Reiter der Rätsel, rechts der Text von ECHOs erstem Anruf, unten die Schaltflächen für Notizen.*

### Pausemenü, Speichern und Fortsetzen

Esc öffnet „PAUSIERT“ mit „Fortsetzen“, „Questlog“, „Achievements“, „Steuerung“,
„Einstellungen“, „Client Infos“ und „Hauptmenü“ (Abb. 7).

![Pausemenü PAUSIERT mit allen Schaltflächen](images/07-pausemenue.png)
*Abb. 7: Das Pausemenü. Unten rechts meldet die Anzeige „Automatisch gespeichert“, sobald ein Checkpoint geschrieben wurde.*

Das Spiel speichert automatisch in `system-recovery-save.json` im Startordner des Spiels. Der
erste Checkpoint entsteht, wenn die Batterie eingesetzt ist. Weitere folgen bei jedem neuen
Rätsel, nach jedem erfolgreichen Chip-Upload, nach dem Aufnehmen des Zugriffsmoduls, bei den
Teilschritten im Systemkern und am Ende. Nicht gespeichert werden nicht gesendeter Code und eine
halb ausgefüllte Abschlussmaske.

„Fortsetzen“ im Hauptmenü (Abb. 8) lädt den letzten Checkpoint mit der dort gespeicherten
Restzeit; die Zeit außerhalb des Spiels zählt nicht. Nach dem Laden beginnen die Hinweise des
aktiven Schritts von vorn, bereits gelesene Hinweise bleiben im Questlog. Ein laufender
Suchroboter startet neu, Story-Dialoge werden nicht wiederholt, programmierte Chips liegen wieder
im Inventar.

![Hauptmenü mit der Schaltfläche Fortsetzen](images/08-hauptmenue-fortsetzen.png)
*Abb. 8: Das Hauptmenü mit vorhandenem Spielstand. „Fortsetzen“ steht dann ganz oben.*

## 6. Hilfesystem

Hilfe kommt von ECHO über das Telefon im zentralen Raum (Nr. 1). Vor dem ersten Kontakt meldet
das Telefon nur „Keine Verbindung. Nur eine tote Leitung antwortet.“ ECHO ruft zum ersten Mal an,
wenn

-   die erste Terminaleingabe falsch ist („Verbindung wiederhergestellt. Ich habe deine letzte
    Eingabe registriert. Sie war nicht korrekt. …“),
-   vier Minuten lang keine Eingabe kommt („Du weißt nicht, was du tun sollst, oder? …“), oder
-   die erste Eingabe richtig ist; dann klingelt es, sobald AXIOMs Meldung geschlossen ist („Das
    war korrekt. Interessant. Die meisten Agenten benötigen deutlich mehr Versuche …“).

Die ersten beiden Anrufe verraten bereits den Anfang: „ein ganzzahliges Array mit fünf Plätzen
unter dem Namen energie“. Ein klingelndes Telefon zeigt ein Ausrufezeichen (Abb. 11) und muss
angeklickt werden; solange es klingelt, gibt es keine Hinweise. Der erste Anruf ist freiwillig.

**Hinweis abrufen:** Ein Klick auf das Telefon bringt ECHOs Angebot „Ich kann dir einen weiteren
Hinweis für die aktive Aufgabe geben. Er wird im gemeinsamen Questlog gespeichert.“ Darauf folgt
die Frage „Die leitende KI fragen“ (Abb. 9). „Ja“ zeigt „Hier ist der nächste Hinweis: …“
(Abb. 10), „Nein“ verbraucht nichts.

![Dialog Die leitende KI fragen mit Ja und Nein](images/09-hinweis-frage.png)
*Abb. 9: Die Rückfrage vor jedem Hinweis. Erst „Ja“ ruft den Hinweis ab.*

![ECHO-Dialog mit dem ersten Hinweis zum Terminal](images/10-hinweis-text.png)
*Abb. 10: Ein Hinweis der Stufe Orientierung: „Geh zum Terminal. Dort kannst du Programmcode eingeben.“*

**Stufen:** Jeder Teilschritt hat vier Hinweise: Orientierung, Ansatz, Fast geschafft und
Vollständige Lösung. Vor der vierten Stufe warnt ECHO: „Das ist der letzte Hinweis für die
aktive Aufgabe. Er wird die vollständige Lösung verraten.“; die Frage heißt dann „Vollständige
Lösung“. Danach meldet ECHO: „Für die aktuelle Aufgabe gibt es keine weiteren Hinweise. Arbeitet
mit den bereits wiederhergestellten Informationen weiter.“ Mit jedem neuen Teilschritt beginnt
die Kette wieder bei Orientierung. Welche Teilschritte eine eigene Kette haben, steht im
[Anhang B](#b-teilschritte-und-hinweisketten).

**Automatische Hinweise:** Nach der ersten Eingabe kommt alle vier Minuten ohne Fortschritt der
nächste Hinweis von selbst als ECHO-Dialog. Die Wartezeit beginnt neu bei einem neuen Schritt,
bei einer angenommenen Teileingabe, bei einem abgerufenen Hinweis und bei einer richtigen
Entscheidung in Schritt 5. Eine falsche Eingabe setzt sie nicht zurück. Ein offener Rechner
hält den automatischen Hinweis nicht auf, ein anderer offener Dialog schon.

**Kosten:** Hinweise kosten weder Zeit noch Punkte. Sie werden mit Tracking protokolliert und
wirken auf einige Auszeichnungen (Abschnitt 9). Der Hinweiszähler ist gemeinsam: Was eine Person
abruft, gilt für alle.

**Questlog:** Jeder Hinweis landet im Reiter des aktiven Rätsels (Abb. 6) und bleibt dort, auch
nach dem Fortsetzen.

**Was Lehrende erwarten können:** Die Stufen 1 bis 3 lenken auf den richtigen Ansatz, Stufe 4
nennt den vollständigen Code. Einige Hinweistexte nennen interne Bezeichner wie
`door_datenspeicher` oder weichen bei Variablennamen von diesem Buch ab; maßgeblich ist, was der
Interpreter annimmt, und das beschreibt [Abschnitt 7](#7-lösungsweg-schritt-für-schritt).

## 7. Lösungsweg Schritt für Schritt

Alle Lösungen sind gegen den Code geprüft. Die Beispiele verwenden die Namen aus den Anzeigen und
Hinweisen; wo ein Name frei wählbar ist, steht das dabei. Weitere gültige Schreibweisen
(Längenvariablen, Inkremente, Array-Formen) sammelt [Anhang A](#a-gültige-schreibweisen).

### Schritt 1: Energieversorgung

**Wo:** Nr. 1, der zentrale Raum. Der Rechner steht unter dem Tisch mit Telefon und Uhr. Die
„Energie-Array-Anzeige“ hängt östlich davon, der Array-Hebel und die Materialisierungskammern
liegen im unteren Teil des Raums. Die Batteriebox hängt über der Tür zum Modulspeicher (Nr. 2).

![Zentraler Raum mit klingelndem Telefon](images/11-s1-telefon.png)
*Abb. 11: ECHO ruft an. Über dem Telefon auf dem orangefarbenen Tisch erscheint ein Ausrufezeichen; rechts davon die Uhr, rechts der Rechner.*

![Debug-Ansicht des zentralen Raums mit Rahmen, Kreisen und Punktnamen](images/12-s1-debug.png)
*Abb. 12: Debug-Ansicht (im normalen Spiel nicht sichtbar): der zentrale Raum. Grüne Rahmen zeigen die Bildgrenzen der Objekte, rote Rahmen ihre festen Hitboxen. Ein cyanfarbener Kreis zeigt die Reichweite eines Objekts: Steht die Figur darin, lässt es sich benutzen. Die grüne Schrift nennt benannte Punkte aus der Leveldatei, etwa `phone`, `terminal`, `display_energie`, unten `array_lever` und `array_item_spawn` (dort erscheint die Batterie) und oben rechts `batteriebox_modul` über der Tür zu Nr. 2. Gelbe Striche zeigen die Blickrichtung.*

**Aufgabe:** Das Spiel sagt zunächst nichts dazu. Die Anzeige meldet „ENERGIE-REGULATOR //
STATUS: BESCHÄDIGT … Kein Energieprofil geladen. Warte auf Wiederherstellung der
Speicherstruktur.“ Den entscheidenden Satz liefert ECHOs erster Anruf: „Beginne mit dem
Energie-Regler. Er benötigt einen neuen Datenspeicher: ein ganzzahliges Array mit fünf Plätzen
unter dem Namen energie.“ Sobald das Array existiert, meldet sich AXIOM („Lies die Anzeige der
Materialisierungskammer und setze die fünf erforderlichen Energiewerte in deinem Array.“), und
die Anzeige zeigt das Energieprofil (Abb. 13).

![Energie-Array-Anzeige mit dem Energieprofil 40, 10, 80, 30, 60](images/13-s1-anzeige.png)
*Abb. 13: Die Energie-Array-Anzeige nach dem ersten Teilschritt. Die fünf Werte stehen in der Reihenfolge der Indizes 0 bis 4.*

**Lösung:** Zuerst nur das Array anlegen und senden:

```java
int[] energie = new int[5];
```

Dann die Werte zuweisen und senden:

```java
energie[0] = 40;
energie[1] = 10;
energie[2] = 80;
energie[3] = 30;
energie[4] = 60;
```

Die Memory Watch zeigt danach `energie` mit `[40, 10, 80, 30, 60]` (Abb. 14). AXIOM meldet: „Der
Array-Hebel ist jetzt freigegeben. Ziehe ihn, um die Energiequelle zu materialisieren.“ Die
Anzeige schreibt: „Als Nächstes: Betätige den Array-Hebel, um die Batterie zu materialisieren.“

![Memory Watch mit dem Array energie](images/14-s1-memorywatch.png)
*Abb. 14: Der Reiter Memory Watch nach den Zuweisungen: ein Array `energie` vom Typ `int[]`. Oben rechts meldet sich die Auszeichnung „Das war kein Bug“.*

Danach:

1.  Den Array-Hebel im unteren Teil des Raums anklicken. In einer Materialisierungskammer
    erscheint die Batterie.
2.  Die Batterie mit Klick oder E aufnehmen.
3.  Die Batteriebox über der Tür zu Nr. 2 anklicken. Es öffnen sich „Batteriebox“ und „Mein
    Inventar“ (Abb. 15). Die Batterie in das Feld der Batteriebox ziehen oder mit Rechtsklick
    übertragen.

![Batteriebox mit leerem Feld und Inventar mit Batterie](images/15-s1-batteriebox.png)
*Abb. 15: Das Fenster der Batteriebox. Die Batterie aus „Mein Inventar“ gehört in das leere Feld darüber.*

**Warum:** `new int[5]` legt ein Array mit fester Länge 5 an; alle Plätze enthalten zunächst 0.
Die Indizes laufen von 0 bis 4, deshalb gehört der fünfte Wert an `energie[4]`. Das Spiel trennt
Anlegen und Belegen bewusst, damit beides einzeln geübt wird. Erst mit dem Array kann die Anlage
das Profil anzeigen.

**Alternativen:**

-   `int energie[] = new int[5];` ist gleichwertig.
-   Die fünf Zuweisungen dürfen in beliebiger Reihenfolge stehen und auch einzeln oder in Gruppen
    gesendet werden; jede richtige Teileingabe wird angenommen.
-   Die Zeile `int[] energie = new int[5];` darf beim zweiten Senden im Editor stehen bleiben.

**Fehlversuche:**

-   `int[] energie = {40, 10, 80, 30, 60};` erzeugt „Eingabe nicht akzeptiert“ (Abb. 16). Der
    erste Teilschritt verlangt `new int[5]`.
-   Ein anderer Name als `energie` oder eine andere Länge als 5 wird abgelehnt.
-   Ein falscher Wert oder Index wird abgelehnt.
-   Die erste falsche Eingabe löst ECHOs ersten Anruf aus. Strafen gibt es keine; falsche
    Eingaben werden nur gezählt (Tracking und Auszeichnungen).

![Terminal mit abgelehntem Array-Literal](images/16-s1-fehlversuch.png)
*Abb. 16: Das Terminal nach einem Fehlversuch. Unten links steht „Eingabe nicht akzeptiert“, rechts „Noch kein Code wurde akzeptiert.“*

**Hinweise im Spiel:** Erster Teilschritt: „Geh zum Terminal. Dort kannst du Programmcode
eingeben.“, dann der Hinweis auf eckige Klammern, dann „Lege ein Array für ganze Zahlen an. Es soll
energie heißen und fünf Plätze besitzen.“, zuletzt die fertige Zeile. Zweiter Teilschritt: Indizes
ab 0, die Werte 40, 10, 80, 30, 60, zuletzt alle fünf Zuweisungen. Dritter Teilschritt: Array-Hebel
betätigen, Batterie aufnehmen und in die Batteriebox einsetzen, die der Hinweis auch „Wandkasten“
nennt.

**Ergebnis:** Die Batteriebox ist verriegelt („Die Batteriebox ist bereits verriegelt.“). Die Tür
zu Nr. 2 öffnet sich, das Spiel legt den ersten Checkpoint an, und AXIOM leitet zum Modulspeicher
über. Die Auszeichnung „Initialisierung abgeschlossen“ erscheint.

### Schritt 2: Modulspeicher

**Wo:** Nr. 2, Raum R2 östlich des zentralen Raums. Fünf Modulsockel hängen an der Ostwand, das
„Modulspeicher-Display“ steht im Raum. Eingegeben wird der Programmcode an einem beliebigen
Rechner, am bequemsten im zentralen Raum. Das Keypad für den Code liegt an der Tür zu Nr. 3
südlich des zentralen Raums.

![Modulspeicher mit fünf Sockeln an der rechten Wand](images/17-s2-sockel.png)
*Abb. 17: Der Modulspeicher. Rechts die fünf Modulsockel; der mittlere wird später die defekte GPU tragen.*

![Debug-Ansicht des Modulspeichers mit den fünf Sockeln](images/18-s2-debug.png)
*Abb. 18: Debug-Ansicht (im normalen Spiel nicht sichtbar): der Modulspeicher. Jeder der fünf Sockel hat eine rote Hitbox und einen eigenen cyanfarbenen Kreis; wer in einem Kreis steht, kann den Sockel anklicken. Oben links das Display mit dem Punktnamen `display_room2`. Grüne Rahmen zeigen die Bildgrenzen, gelbe Striche die Blickrichtung.*

**Aufgabe:** AXIOM: „Fünf leere Modul-Sockel warten auf ihre Wiederherstellung. Lege im Terminal
die benötigten Modulplätze an.“ Das Display meldet zunächst „Das Modul-Array wurde noch nicht
erstellt. Als Nächstes: Erzeuge das Array mit fünf Plätzen im Terminal.“ Der Schritt hat vier
Teilschritte am Terminal und einen am Keypad:

1.  Ein String-Array mit fünf Plätzen anlegen.
2.  Die Module aus dem Display eintragen (Abb. 19). AXIOM: „Jedes Modul gehört genau einmal in
    den Speicher.“
3.  Die defekte Komponente entfernen. AXIOM: „Untersuche die belegten Sockel und identifiziere
    die fehlerhafte Komponente.“ Der mittlere Sockel meldet „Die GPU ist kaputt und muss
    entfernt werden.“
4.  Die Größe des Speichers an das Display senden. AXIOM: „Ermittle nun die Größe des
    Modul-Speichers und übermittle den Wert an die Anzeige.“
5.  Den Code am Keypad eingeben. Das Display schreibt dazu: „Notiere beide Werte zweistellig (bei
    Bedarf mit führender Null) und gib sie in dieser Reihenfolge am Keypad zum Inventarscanner
    ein.“

![Modulspeicher-Display mit der Liste CPU, RAM, GPU, SSD, NETWORK](images/19-s2-anzeige.png)
*Abb. 19: Das Modulspeicher-Display nach Teilschritt 1. Die Reihenfolge der Liste entspricht den Indizes 0 bis 4.*

**Lösung:**

```java
String[] module = new String[5];
```

```java
module[0] = "CPU";
module[1] = "RAM";
module[2] = "GPU";
module[3] = "SSD";
module[4] = "NETWORK";
```

```java
module[2] = null;
```

```java
display.show(module.length);
```

Das Display zeigt dann „Array-Länge: 5“ und „GPU-Fehlerprotokoll: defekter Eintrag an Index 2“.
Am Keypad der Tür zu Nr. 3 kommt **0502** hinein: 05 für die Länge, 02 für den Index.

![Akzeptierte Eingaben im Terminal bis zur Längenausgabe](images/20-s2-eingaben.png)
*Abb. 20: Die angenommenen Eingaben des Modulspeichers rechts im Terminal, darunter `module[2] = null;` und die Längenausgabe über eine Hilfsvariable `size`.*

![Keypad mit dem grünen Code 0502](images/21-s2-keypad.png)
*Abb. 21: Das Keypad an der Tür zum Inventarscanner. Der grüne Code 0502 wurde angenommen.*

**Warum:** Ein neues `String`-Array enthält an jedem Platz `null`, also „kein Objekt“. Wer
`module[2] = null;` schreibt, gibt den Platz wieder frei; `"null"` in Anführungszeichen wäre
dagegen der Text „null“. Die Länge `module.length` bleibt 5, auch wenn ein Platz leer ist: Sie
beschreibt die Kapazität, nicht die Zahl der belegten Einträge. Genau diesen Unterschied nutzt
Schritt 3.

**Alternativen:**

-   Der Name des Arrays ist frei (`module` ist nur das Beispiel der Hinweise); spätere Eingaben
    müssen denselben Namen verwenden.
-   `String module[] = new String[5];` ist gleichwertig.
-   `String[] module = {"CPU", "RAM", "GPU", "SSD", "NETWORK"};` erledigt Teilschritt 1 und 2 auf
    einmal, aber nur in genau dieser Reihenfolge.
-   Die fünf Zuweisungen dürfen in beliebiger Reihenfolge und einzeln gesendet werden.
-   Die Länge darf über eine Variable laufen: `int size = module.length; display.show(size);`
    oder `int size = 0; size = module.length; display.show(size);`.
-   Den GPU-Sockel anzuklicken ist nicht nötig; AXIOM bestätigt dann nur „Diagnose bestätigt: Die
    GPU ist beschädigt.“

**Fehlversuche:**

-   `module[2] = "null";` wird abgelehnt.
-   `display.show(5);` oder `display.show(4);` werden abgelehnt; verlangt ist die Länge des
    Arrays.
-   Am Keypad: „52“ oder „0205“ werden mit einem Fehlerton gelöscht. Keine Strafe.

**Hinweise im Spiel:** Die Hinweise nennen `String[] module = new String[5];`. Beim Belegen sagen
sie, dass die Reihenfolge egal ist, beim Entfernen, dass ein leerer Eintrag `null` ist und nicht
der Text `"null"`. Zur Länge: „Der Scanner benötigt die Kapazität des Modul-Arrays, nicht die Zahl
belegter Einträge.“ Für das Keypad: „Notiere beide Werte zweistellig; die Länge steht zuerst.“,
zuletzt „Gib am Keypad der Inventarscanner-Tür 0502 ein.“

**Ergebnis:** Die Tür zu Nr. 3 öffnet sich, das Schild von R2 wird grün, „Modular gedacht“
erscheint.

### Schritt 3: Inventarscanner

**Wo:** Nr. 3, Raum R3 südlich des zentralen Raums. Im Raum stehen ein Rechner, der Hebel des
Scanners und links die Anzeige „Inventarscanner“. Das Keypad für den nächsten Code liegt an der
Tür zum Transportlager (Nr. 4) an der Nordseite des zentralen Raums.

**Aufgabe:** AXIOM: „Die Zugangskontrolle benötigt nicht die Länge des Arrays, sondern die Anzahl
der tatsächlich belegten Einträge. Lege eine Zählvariable an und durchlaufe module mit einer
for-each-Schleife. Prüfe jeden gespeicherten Wert, erhöhe den Zähler nur für belegte Einträge und
gib den fertigen Zählerstand auf der Anzeige aus.“ Die Anzeige steht auf „INVENTARSCANNER STATUS:
BEREIT“.

**Lösung:**

```java
int count = 0;
for (String entry : module) {
    if (entry != null) {
        count++;
    }
}
display.show(count);
```

![Terminal mit der Zählschleife über module](images/22-s3-eingabe.png)
*Abb. 22: Die Zählschleife im Terminal, kurz vor dem Senden. Die Ausgabe steht nach der schließenden Klammer der Schleife.*

Nach der Annahme meldet AXIOM „Der Zählwert wurde akzeptiert.“ Dann den Hebel im Raum ziehen. Die
Anzeige zeigt „SCAN ABGESCHLOSSEN“ mit „Kapazität: 5“ und „Belegte Module: 4“ (Abb. 23). Am
Keypad der Tür zu Nr. 4 kommt **0504** hinein (Abb. 24).

![Anzeige Inventarscanner mit Kapazität 5 und belegten Modulen 4](images/23-s3-anzeige.png)
*Abb. 23: Die Anzeige des Inventarscanners nach dem Hebel. Aus den beiden Zahlen entsteht der nächste Code.*

![Keypad mit dem Code 0504](images/24-s3-keypad.png)
*Abb. 24: Das Keypad an der Tür zum Transportlager mit dem Code 0504.*

**Warum:** Die for-each-Schleife liest jeden Platz des Arrays genau einmal, auch die leeren.
Deshalb braucht es die Prüfung `!= null`; ohne sie zählte die Schleife 5. Die Ausgabe gehört
hinter die Schleife, weil erst dann das Endergebnis feststeht. Der Code 0504 stellt Kapazität und
Belegung nebeneinander.

**Alternativen:**

-   Die Namen `count` und `entry` sind frei.
-   `if (!(entry == null)) {` ist ebenfalls gültig.
-   Statt `count++;` gehen `++count;`, `count += 1;` und `count = count + 1;`.

**Fehlversuche:**

-   `display.show(count);` innerhalb der Schleife wird abgelehnt (Abb. 25).
-   Eine klassische for-Schleife mit Index statt der for-each-Schleife wird abgelehnt.
-   `display.show(4);` wird abgelehnt.
-   Wer den Hebel vergisst, bekommt keinen Code angezeigt.
-   Am Keypad: „54“ oder „0405“ werden gelöscht. Keine Strafe.

![Terminal mit Ausgabe innerhalb der Schleife und der Meldung Eingabe nicht akzeptiert](images/25-s3-fehlversuch.png)
*Abb. 25: Ein typischer Fehlversuch: `display.show(count);` steht innerhalb der Schleife, das Terminal meldet „Eingabe nicht akzeptiert“.*

**Hinweise im Spiel:** Die Orientierung lautet „Der Scanner braucht die Zahl der eingesetzten
Module, nicht die Array-Kapazität.“; die vollständige Lösung nennt die Schleife mit `entry`. Für das
Keypad: „Gib am Transport-Keypad 0504 ein.“

**Ergebnis:** AXIOM: „Der Inventarscanner hat seine Prüfung abgeschlossen.“ Die Tür zu Nr. 4
öffnet sich, „Zählen will gelernt sein“ erscheint.

### Schritt 4: Transportlager

**Wo:** Nr. 4, die große Halle im Norden. Oben läuft das Förderband, links unten steht ein
Rechner, daneben die Anzeige „Transportlager“.

![Förderband in der Halle des Transportlagers](images/26-s4-band.png)
*Abb. 26: Die Halle mit dem Förderband oben. Links unten steht der Rechner, an dem sich dieser Schritt direkt eingeben lässt.*

**Aufgabe:** AXIOM: „Die Paketmaschine wartet auf eine vollständige Ladungsliste. Untersuche die
Anzeige und stelle die benötigte Datenstruktur im Terminal her.“ Die Anzeige zeigt die
Ladegewichte (Abb. 27) und schreibt dazu: „Die Paketmaschine benötigt die vollständige
Ladungsliste bereits beim Start.“

![Anzeige Transportlager mit dem Paketprofil 15, 40, 20, 60, 30](images/27-s4-anzeige.png)
*Abb. 27: Das Paketprofil in Bandreihenfolge. Der Satz unten verlangt die Werte schon beim Anlegen des Arrays.*

**Lösung:**

```java
int[] pakete = {15, 40, 20, 60, 30};
```

Danach meldet die Anzeige „PAKETPROFIL AKZEPTIERT“, und AXIOM verlangt „eine klassische
for-Schleife mit Index“ und „roboter.collect() ohne Parameter“:

```java
for (int i = 0; i < pakete.length; i++) {
    roboter.collect();
}
```

![Terminal mit der for-Schleife und dem Reiter Lager-Scanner](images/28-s4-eingabe.png)
*Abb. 28: Die Schleife im Terminal. Rechts als „Eingabe 8“ das angenommene Paketprofil; der Reiter Lager-Scanner beschreibt `roboter.collect()`.*

**Warum:** Ein Array-Literal legt Länge und Inhalt in einem Schritt fest, deshalb „bereits beim
Start“. Die Zählschleife läuft über die Indizes 0 bis `pakete.length - 1` und ruft für jedes
Paket genau einmal `roboter.collect()` auf. Die Bedingung `i < pakete.length` passt sich der
Länge des Arrays an, statt eine feste Zahl zu nennen.

**Alternativen:**

-   Der Name `pakete` ist frei.
-   `int[] pakete = new int[]{15, 40, 20, 60, 30};` und `int pakete[] = {…};` sind gleichwertig.
-   Die Bedingung `i <= pakete.length - 1` ist gültig, ebenso eine Längenvariable:
    `int paketAnzahl = pakete.length;` und danach `i < paketAnzahl`.
-   Für `i++` gehen auch `++i`, `i += 1` und `i = i + 1`.

**Fehlversuche:**

-   `int[] pakete = new int[5];` mit einzelnen Zuweisungen wird abgelehnt.
-   Die Werte in anderer Reihenfolge werden abgelehnt.
-   `i <= pakete.length` wird abgelehnt (Abb. 29), ebenso eine feste Grenze wie `i < 5`.
-   `roboter.collect(i);` oder `roboter.collect(pakete[i]);` werden abgelehnt.

![Terminal mit der Bedingung kleiner-gleich pakete.length](images/29-s4-fehlversuch.png)
*Abb. 29: Mit `i <= pakete.length` liefe die Schleife einmal zu oft; das Terminal lehnt ab.*

**Hinweise im Spiel:** Für das Array: Literal in geschweiften Klammern, „pakete ist nur ein
Beispiel“. Für die Schleife: klassische for-Schleife, `collect()` ohne Argument, Längenvariable
erlaubt. Die Hinweise zum Folgeschritt sagen nur, dass kein Code nötig ist und die Tür nach dem
Scan aufgeht; den Anruf erwähnen sie nicht.

**Ergebnis:** Die Anzeige wechselt zu „Der Lager-Scanner verarbeitet die Pakete ...“ und dann zu
„TRANSPORTVERARBEITUNG ABGESCHLOSSEN“. „Jedes Paket zählt“ erscheint. Danach klingelt das
Telefon im zentralen Raum: „Ich habe eine Abweichung in den Systemdaten festgestellt. Seit deiner
letzten Aktion reagieren die Sicherheitsmechanismen des Datenspeichers nicht mehr korrekt. Geh
dorthin und untersuche, was passiert ist.“ **Erst wenn dieser Anruf angenommen ist, öffnet sich
die Tür zum Datenspeicher (Nr. 5)**, auch wenn die Anzeige schon „Der Zugang zum Datenspeicher
ist freigegeben.“ meldet.

### Schritt 5: Datenspeicher

**Wo:** Nr. 5, Raum R5 im Nordosten. Fünf Datenkisten stehen nebeneinander, darunter die Anzeige
des Datenspeichers.

![Fünf Datenkisten, zwei davon cyan umrandet](images/30-s5-kisten.png)
*Abb. 30: Der Datenspeicher. Die beiden cyan umrandeten Kisten bilden das aktuelle Vergleichspaar; darunter die Anzeige, die den Vergleich startet.*

**Aufgabe:** Beim Betreten: „Die Sicherheitswerte im Datenspeicher befinden sich nicht in der
erwarteten Ordnung. Die Anlage prüft jeweils zwei benachbarte Werte. Entscheide für jedes
angezeigte Paar, ob seine Reihenfolge korrigiert werden muss.“ Die Kisten enthalten 90, 30, 10,
70, 50 („Sicherheitswert: 90“ usw.). Die Anzeige meldet „ZIEL: AUFSTEIGENDE REIHENFOLGE“. Hier
wird kein Code geschrieben.

**Lösung:** Die Anzeige anklicken. Der Dialog „Bubble-Sort-Vergleich“ zeigt das linke und das
rechte Element des Paars mit „TAUSCHEN“, „NICHT TAUSCHEN“ und „Abbrechen“ (Abb. 31). Regel:
Tauschen, wenn der linke Wert größer ist. Nach jeder richtigen Entscheidung öffnet sich der
nächste Vergleich von selbst.

![Dialog Bubble-Sort-Vergleich mit dem Paar 90 und 30](images/31-s5-vergleich.png)
*Abb. 31: Der erste Vergleich: links 90, rechts 30. Richtig ist „TAUSCHEN“.*

| Nr. | Paar | Entscheidung | Werte danach |
| --- | --- | --- | --- |
| 1 | 90, 30 | TAUSCHEN | 30, 90, 10, 70, 50 |
| 2 | 90, 10 | TAUSCHEN | 30, 10, 90, 70, 50 |
| 3 | 90, 70 | TAUSCHEN | 30, 10, 70, 90, 50 |
| 4 | 90, 50 | TAUSCHEN | 30, 10, 70, 50, 90 |
| 5 | 30, 10 | TAUSCHEN | 10, 30, 70, 50, 90 |
| 6 | 30, 70 | NICHT TAUSCHEN | 10, 30, 70, 50, 90 |
| 7 | 70, 50 | TAUSCHEN | 10, 30, 50, 70, 90 |
| 8 | 10, 30 | NICHT TAUSCHEN | 10, 30, 50, 70, 90 |
| 9 | 30, 50 | NICHT TAUSCHEN | 10, 30, 50, 70, 90 |
| 10 | 10, 30 | NICHT TAUSCHEN | 10, 30, 50, 70, 90 |

**Warum:** Das ist Bubble Sort von Hand. Im ersten Durchlauf wandert der größte Wert (90) nach
rechts ans Ende, im zweiten der zweitgrößte. Jeder Durchlauf prüft ein Paar weniger, deshalb sind
es 4 + 3 + 2 + 1 = 10 Vergleiche. Auch bereits sortierte Paare werden geprüft; der Algorithmus
weiß vorher nicht, dass sie stimmen.

**Alternativen:** Keine. Die Reihenfolge der Vergleiche ist fest. „Abbrechen“ schließt den Dialog
ohne Folgen; ein neuer Klick auf die Anzeige setzt beim offenen Vergleich fort.

**Fehlversuche:** Eine falsche Entscheidung spielt einen Fehlton, schließt den Dialog und setzt
die gesamte Aufgabe ohne weitere Meldung auf 90, 30, 10, 70, 50 zurück. Weitere Strafen gibt es
nicht.

**Hinweise im Spiel:** „Wähle TAUSCHEN, wenn links größer als rechts ist.“ und „Nach einer
falschen Entscheidung wird die gesamte Aufgabe zurückgesetzt.“ Die vollständige Lösung (Stufe 4)
nennt nur diese Regel, nicht die Entscheidungsfolge.

**Ergebnis:** Die Anzeige meldet „Sortierung abgeschlossen“, ein weiterer Klick darauf zeigt „Die
Sortierstation ist abgeschlossen. … Hier gibt es für dich nichts mehr zu entscheiden.“ ECHO: „Die
Sicherheitswerte sind wieder geordnet. Im Rechner liegt ein vorbereiteter Sortierablauf. Ergänze
dort die fehlende Vergleichsbedingung und übertrage sie auf den Sortierchip.“ Auf dem Boden des
Raums liegt der „Sortierchip (leer)“ (Abb. 32).

![ECHO-Dialog und pinkfarbener Chip auf dem Boden](images/32-s5-sortiert.png)
*Abb. 32: Nach der letzten Entscheidung. Rechts neben der Anzeige liegt der pinkfarbene Sortierchip.*

### Schritt 6: Sortierchip und Bubble-Sort-Maschine

**Wo:** Der Chip liegt in Nr. 5. Programmiert wird er an einem beliebigen Rechner, eingesetzt in
die „Bubble-Sort-Maschine“ in der Halle (Nr. 6).

**Aufgabe:** Mit dem Chip im Inventar einen Rechner öffnen. Die Frage lautet „Ein leerer
Sortierchip wurde erkannt. Soll er in den Rechner eingesetzt werden?“ (Abb. 33). Nach
„Sortierchip einlegen“ öffnet der Reiter „Sortierchip“ mit der Überschrift
„Bubble-Sort-Bedingung einsetzen“ (Abb. 34). Der Ablauf ist vorgegeben; nur die Bedingung im
`if` fehlt:

```java
for (int i = 0; i < array.length - 1; i++) {
    for (int j = 0; j < array.length - 1 - i; j++) {
        if (____) {
            int temp = array[j];
            array[j] = array[j + 1];
            array[j + 1] = temp;
        }
    }
}
```

![Dialog Terminal mit der Frage nach dem leeren Sortierchip](images/33-s6-chip-einlegen.png)
*Abb. 33: Die Rückfrage beim Öffnen eines Rechners mit Chip im Inventar. „Sortierchip einlegen“ öffnet den Chip-Reiter.*

![Reiter Sortierchip mit falscher Bedingung und Fehlermeldung](images/34-s6-fehlversuch.png)
*Abb. 34: Der Reiter Sortierchip mit der Lücke im `if`. Hier steht absichtlich die falsche Bedingung `array[j] < array[j + 1]`; unten die Fehlermeldung und die Schaltflächen „Auswerfen“ und „Upload“.*

**Lösung:** In die Lücke kommt

```java
array[j] > array[j + 1]
```

Dann „Upload“ drücken. Die Meldung wechselt von „Programm wird geschrieben ...“ zu „Schreiben
erfolgreich.“ Der Chip liegt jetzt als „Sortierchip (programmiert)“ im Inventar (Abb. 35).
Danach zur Maschine in der Halle gehen, sie anklicken und bei „Sortierchip einsetzen“ („Möchtest
du den programmierten Sortierchip in die Bubble-Sort-Maschine einsetzen und die Sortierung
starten?“) „Einsetzen“ wählen (Abb. 36). Die Maschine sortiert die Pakete auf dem Band; danach
bekommt die Person, die sie gestartet hat, den Schlüssel.

![Meldung der Auszeichnung Nicht zum Verzehr geeignet nach dem Upload](images/35-s6-upload.png)
*Abb. 35: Nach dem ersten erfolgreichen Upload erscheint „Nicht zum Verzehr geeignet“: Der Chip wird beim Programmieren nicht verbraucht.*

![Dialog Sortierchip einsetzen an der Bubble-Sort-Maschine](images/36-s6-maschine.png)
*Abb. 36: Die Rückfrage an der Bubble-Sort-Maschine. „Einsetzen“ startet die Sortierung der Pakete.*

**Warum:** Bubble Sort vertauscht zwei Nachbarn, wenn sie falsch herum stehen. Für eine
aufsteigende Ordnung ist das der Fall, wenn der linke Wert größer ist als der rechte. Genau diese
Regel haben die Spielenden in Schritt 5 von Hand angewendet.

**Alternativen:**

-   `array[j + 1] < array[j]` ist gleichwertig und wird angenommen.
-   „Auswerfen“ speichert den Entwurf („Entwurf wird gespeichert ...“, dann „Entwurf
    gespeichert. Stick ausgeworfen.“) und gibt den Chip zurück; später lässt sich weiterarbeiten.

**Fehlversuche:**

-   Jede andere Bedingung, etwa `array[j] < array[j + 1]` oder `array[j] >= array[j + 1]`,
    ergibt „Fehler beim Schreiben: Der Bubble-Sort-Algorithmus ist falsch.“ (Abb. 34). Der Reiter
    bleibt offen, ein neuer Versuch ist sofort möglich.
-   Liegt der Chip nicht mehr im Inventar: „Der ausgewählte Chip befindet sich nicht mehr in
    deinem Inventar.“
-   Ein leerer Chip an der Maschine: „Fehler: Sortieralgorithmus fehlt.“
-   „Ohne Chip öffnen“ zeigt den Chip-Reiter nicht; dann den Rechner schließen und neu öffnen.

**Hinweise im Spiel:** Die Hinweise führen zum Größer-als-Operator und nennen zuletzt
`array[j] > array[j + 1]`. Für die Maschine: „Warte die Animation ab und nimm den
Archivschlüssel auf.“

**Ergebnis:** „Sortiert ist sortiert“ erscheint. AXIOM: „Die Sortierroutine wurde akzeptiert. …
Mach dich nützlich und geh ins Archiv. Dort fehlen Datenspeicher für den nächsten
Systemabgleich.“

### Schritt 7: Datenarchiv

**Wo:** Nr. 7, das Datenarchiv nordwestlich des zentralen Raums. Die Tür liegt an der Westseite
des zentralen Raums. Im Archiv stehen drei Regale. Die drei Archivknoten liegen verteilt: Knoten 0
im Archiv, Knoten 1 im Gang vor der Tür zu Nr. 8, Knoten 2 im Datenspeicher (Nr. 5).

**Aufgabe:** Zuerst die Tür öffnen: Mit dem Schlüssel im Inventar die Tür anklicken. Der Dialog
„Verschlossene Tür.“ fragt „Willst du deinen silbernen Schlüssel verwenden, um die Tür zu
öffnen?“; „Ja“ öffnet sie (Abb. 37). Im Archiv: „Du bist im Archiv. Ermittle, welche
Datenspeicher hier fehlen.“ Die Regale nennen Typ und Namen von drei Arrays (Abb. 38):

-   „ENERGIEPROTOKOLL Messwerte werden als ganze Zahlen gespeichert. Der Speicher trägt die
    Bezeichnung energie.“
-   „MODULREGISTER Bauteilnamen werden als Text gespeichert. Der Speicher trägt die Bezeichnung
    module.“
-   „BETRIEBSZUSTÄNDE Zustände werden als boolean gespeichert: true oder false. Der Speicher
    trägt die Bezeichnung aktiv. Prüfe die Farbe der Archivknoten.“

Die Knoten liefern die Inhalte, etwa „ARCHIVKNOTEN 1 Energie: 50 Modul: GPU“ (Abb. 39):

| Knoten | Ort | Energie | Modul | Farbe | aktiv |
| --- | --- | --- | --- | --- | --- |
| 0 | im Archiv (Nr. 7) | 20 | CPU | grün | true |
| 1 | Gang vor Nr. 8 | 50 | GPU | rot | false |
| 2 | Datenspeicher (Nr. 5) | 80 | RAM | grün | true |

![Dialog Verschlossene Tür mit der Frage nach dem silbernen Schlüssel](images/37-s7-tuer.png)
*Abb. 37: An der Archivtür. „Ja“ verbraucht den Schlüssel und öffnet die Tür.*

![Regal BETRIEBSZUSTÄNDE im Archiv](images/38-s7-regal.png)
*Abb. 38: Das Regal BETRIEBSZUSTÄNDE nennt Typ `boolean` und den Namen `aktiv`; die Werte ergeben sich aus der Farbe der Knoten.*

![Archivknoten 1 mit Energie 50 und Modul GPU](images/39-s7-knoten.png)
*Abb. 39: Archivknoten 1 im Gang vor dem zweidimensionalen Speicher. Er ist rot markiert, steht also für `false`.*

**Lösung:**

```java
int[] energie = {20, 50, 80};
String[] module = {"CPU", "GPU", "RAM"};
boolean[] aktiv = {true, false, true};
```

![Memory Watch mit vier Arrays nach dem Archiv](images/40-s7-memorywatch.png)
*Abb. 40: Die Memory Watch nach dem Archiv. Neben dem Paketprofil stehen jetzt `energie`, `module` und `aktiv` mit den Knotenwerten.*

**Warum:** Jedes Array hat einen eigenen Elementtyp: ganze Zahlen (`int`), Text (`String`) und
Wahrheitswerte (`boolean`). Der Index eines Werts entspricht der Nummer des Knotens. `true` und
`false` sind Werte des Typs `boolean` und stehen ohne Anführungszeichen. Die Farbe des Knotens
übersetzt den Zustand: grün aktiv, rot inaktiv.

**Alternativen:**

-   Die drei Zeilen dürfen in beliebiger Reihenfolge stehen und einzeln gesendet werden.
-   `new int[]{20, 50, 80}` usw. ist gleichwertig.
-   `int[] energie = new int[3];` mit drei Zuweisungen an die Indizes 0, 1 und 2 ist gültig; die
    Erzeugung muss vor den Zuweisungen stehen bzw. schon angenommen sein.
-   Das Spiel prüft nur, welche Werte vorkommen, nicht ihre Reihenfolge im Array. Fachlich
    richtig ist die Reihenfolge der Knoten.

**Fehlversuche:**

-   Andere Namen als `energie`, `module` und `aktiv` werden abgelehnt.
-   `"true"` in Anführungszeichen oder ein falscher Typ wie `String[] aktiv` werden abgelehnt.
-   Falsche Werte oder eine falsche Anzahl werden abgelehnt.

**Hinweise im Spiel:** Für die Tür: Der Schlüssel wird „als Inventargegenstand an der
verschlossenen Tür, nicht als Terminalbefehl“ benutzt. Für die Arrays: „Regale beschreiben ihre
Verwendung; die farbigen Archivknoten liefern ihre Inhalte. Rot markiert einen inaktiven, grün
einen aktiven Knoten.“

**Ergebnis:** „Archivzugang“ erscheint schon, wenn sich die Tür öffnet. Nach den Arrays meldet
AXIOM: „Die fehlenden Datenspeicher wurden wiederhergestellt. Der zweidimensionale Speicher ist
jetzt geöffnet. Berge den Ortungschip unverzüglich.“ Die Tür zu Nr. 8 öffnet sich.

### Schritt 8: Zweidimensionaler Speicher

**Wo:** Nr. 8, der große Raum im Südosten. Am Eingang hängt die Anzeige „Speichermatrix“, oben
steht ein Rechner, in der Mitte liegt ein Raster aus 3 Zeilen und 4 Spalten. Drei Zellen sind
farbig markiert (Abb. 41).

![Raster mit Beschriftung der Zeilen und Spalten und drei farbigen Zellen](images/41-s8-zellen.png)
*Abb. 41: Das Raster mit nachträglich eingezeichneten Zeilen 0 bis 2 und Spalten 0 bis 3. Zeile 0 ist die oberste, Spalte 0 die linke. Cyan liegt bei [0][2], Orange (im Bild gelblich) bei [1][3], Magenta bei [2][1].*

![Debug-Ansicht des Rasters mit den Punktnamen storage_cell_0_0 bis storage_cell_2_3](images/42-s8-debug.png)
*Abb. 42: Debug-Ansicht (im normalen Spiel nicht sichtbar): das Raster aus Abb. 41. Die grüne Schrift nennt die Punkte aus der Leveldatei: `storage_cell_0_2` steht für Zeile 0, Spalte 2, also für `lager[0][2]`. Die Zelle [2][2] heißt dort kürzer `storage_2_2`. Rote Rahmen sind die Hitboxen der Zellen, die cyanfarbenen Kreise ihre Reichweite, gelbe Striche die Blickrichtung.*

**Aufgabe:** AXIOM: „Der Ortungschip befindet sich in diesem Speichermodul. Stelle zuerst die
erwartete Rasterstruktur wieder her.“ Die Anzeige nennt die Struktur (Abb. 43). Danach: „Die
markierten Speicherzellen enthalten die relevanten Daten. Lies die Wertzuordnung am Display ab
und stelle diese Felder im Array wieder her.“ Die Anzeige nennt dann die Werte je Farbe
(Abb. 44). Die Zellen selbst melden etwa „Speicherzelle [0][2] ist für einen Wert markiert.“

![Anzeige Speichermatrix mit der erwarteten Struktur](images/43-s8-anzeige.png)
*Abb. 43: Die erwartete Struktur: 3 Zeilen, 4 Spalten, ganze Zahlen, Speichername `lager`.*

![Anzeige Speichermatrix mit den Werten je Farbe](images/44-s8-daten.png)
*Abb. 44: Die wiederherzustellenden Daten: Cyan 1, Orange 2, Magenta 3.*

**Lösung:**

```java
int[][] lager = new int[3][4];
```

```java
lager[0][2] = 1;
lager[1][3] = 2;
lager[2][1] = 3;
```

![Memory Watch mit dem zweidimensionalen Array lager](images/45-s8-memorywatch.png)
*Abb. 45: Die Memory Watch zeigt `lager` als `int[][]` mit den drei gesetzten Werten. Oben rechts „Zweidimensional gedacht“.*

**Warum:** `new int[3][4]` erzeugt drei Zeilen mit je vier Spalten, alle mit 0 belegt. Der erste
Index wählt die Zeile, der zweite die Spalte; beide beginnen bei 0. Die farbigen Zellen übersetzen
sich deshalb in `[Zeile][Spalte]`, gezählt von oben links.

**Alternativen:**

-   Der Name `lager` ist frei; die Zuweisungen müssen denselben Namen verwenden.
-   `int lager[][] = new int[3][4];` ist gleichwertig.
-   Die drei Zuweisungen dürfen in beliebiger Reihenfolge und einzeln gesendet werden.

**Fehlversuche:**

-   `new int[4][3]` (Spalten und Zeilen vertauscht) wird abgelehnt.
-   Vertauschte Indizes wie `lager[2][0] = 1;` werden abgelehnt.
-   Ein Wert an der falschen Farbe wird abgelehnt.

**Hinweise im Spiel:** „Verwende ein zweidimensionales int-Array: erst Zeilenanzahl, dann
Spaltenanzahl.“, zuletzt `int[][] lager = new int[3][4];`. Für die Werte: „Adressiere jede Zelle
mit Zeile, dann Spalte. Beide Java-Indizes beginnen bei null.“ und „Setze lager[0][2]=1,
lager[1][3]=2 und lager[2][1]=3. Reihenfolge egal.“

**Ergebnis:** In den Zellen erscheinen Datenobjekte („Datenobjekt mit dem Wert 1.“). Die Anzeige
meldet „Alle benötigten Zellen sind gefüllt. Der Ortungschip kann aufgenommen werden.“ Rechts
neben dem Rechner liegt der blaue „Ortungschip (leer)“ (Abb. 46). „Zweidimensional gedacht“
erscheint.

![Blauer Ortungschip auf dem Boden neben dem Rechner](images/46-s8-chip.png)
*Abb. 46: Der Ortungschip liegt rechts neben dem Rechner im zweidimensionalen Speicher.*

### Schritt 9: Ortungschip und Suchroboter

**Wo:** Programmiert wird an einem beliebigen Rechner, am nächsten an dem in Nr. 8. Der
Suchroboter arbeitet in Nr. 9 im Westteil der Halle. Unter dem Geländer stehen von links nach
rechts der Controller, das Schild „Suchroboter“ und die Übergabestation. Eine Tür gibt es dort
nicht.

![Dialog am Controller des Suchroboters](images/47-s9-controller.png)
*Abb. 47: Der Controller des Suchroboters fragt nach dem programmierten Ortungschip.*

**Aufgabe:** Den Chip aufnehmen und einen Rechner öffnen: „Ein leerer Ortungschip wurde erkannt.
Soll er in den Rechner eingesetzt werden?“ Nach „Ortungschip einlegen“ öffnet der Reiter
„Ortungschip“ mit der Überschrift „Innere Suchschleife ergänzen“ (Abb. 48). Nur die Grenze der
inneren Schleife fehlt:

```java
for (int row = 0; row < map.length; row++) {
    for (int column = 0; column < ____; column++) {
        if (map[row][column] == 1) {
            roboter.collect();
        }
    }
}
```

![Reiter Ortungschip mit map.length in der Lücke und Fehlermeldung](images/48-s9-fehlversuch.png)
*Abb. 48: Der Reiter Ortungschip. In der Lücke steht absichtlich `map.length`; das ergibt „Fehler beim Schreiben: Die Suchroutine ist falsch.“*

**Lösung:** In die Lücke kommt

```java
map[row].length
```

Dann „Upload“. Nach „Schreiben erfolgreich.“ liegt der „Ortungschip (programmiert)“ im Inventar.
Zum Controller in Nr. 9 gehen („Der Controller wartet auf einen programmierten Ortungschip.“) und
„Ortungschip einlegen“ wählen. Der Roboter meldet „Biep. Suchlauf wird gestartet. Ich suche jetzt
jede Zelle ab. Falls ich unterwegs irgendwo anstoße: Das war Absicht. Wahrscheinlich.“ und fährt
das Suchfeld ab (Abb. 49). Am Ende: „Biep-biep. Suchlauf abgeschlossen. Ich habe das Modul
gefunden und mich kein einziges Mal verlaufen.“ An der Übergabestation („Übergabestation: Das
Suchmodul kann aufgenommen werden.“) das „Systemkern-Modul“ aufnehmen (Abb. 51).

![Suchroboter im Suchfeld, darunter Controller und rotes Schild](images/49-s9-roboter.png)
*Abb. 49: Der Suchroboter fährt das Suchfeld oberhalb des Geländers Zelle für Zelle ab; in der Zelle unten rechts liegt das gesuchte Modul. Unter dem Geländer stehen der Controller und rechts daneben das Schild „Suchroboter“, das noch rot ist.*

![Debug-Ansicht von Nr. 9 mit Start- und Zielpunkt des Suchroboters](images/50-s9-debug.png)
*Abb. 50: Debug-Ansicht (im normalen Spiel nicht sichtbar): Nr. 9 vor dem Suchlauf. Die grüne Schrift nennt Punkte aus der Leveldatei: oben links `roboter_start` mit dem Roboter, rechts über dem Geländer `roboter_end`, wo das gesuchte Modul liegt. Controller und Schild unter dem Geländer haben rote Hitboxen und je einen cyanfarbenen Kreis für ihre Reichweite; die Figur steht darunter. Grüne Rahmen zeigen die Bildgrenzen, gelbe Striche die Blickrichtung.*

![Grünes Schild nach dem Suchlauf, Modul an der Übergabestation](images/51-s9-modul.png)
*Abb. 51: Nach dem Suchlauf ist das Schild „Suchroboter“ grün, der Roboter steht wieder am Geländer. Rechts neben dem Schild liegt das Systemkern-Modul an der Übergabestation.*

**Warum:** `map.length` ist die Zahl der Zeilen. Die Zahl der Spalten ist die Länge einer
einzelnen Zeile, also `map[row].length`. Weil ein zweidimensionales Array in Java ein Array von
Arrays ist, kann jede Zeile eine eigene Länge haben; `map[row].length` ist deshalb die sichere
Grenze für die innere Schleife.

**Alternativen:** Keine. Im Chip-Reiter lässt sich nur die Lücke bearbeiten; Längenvariablen
oder `map[0].length` werden hier nicht angenommen.

**Fehlversuche:**

-   `map.length` oder `map[0].length` ergeben „Fehler beim Schreiben: Die Suchroutine ist
    falsch.“ (Abb. 48).
-   Ein leerer Chip am Controller: „Fehler: Ein programmierter Ortungschip wird benötigt.“
-   Während des Suchlaufs: „Der Suchroboter arbeitet bereits.“

**Hinweise im Spiel:** „jede Matrixzelle prüfen, nicht nur die erste Spalte“; die vollständige
Lösung verwendet `i` und `j` statt `row` und `column` und erwähnt Längenvariablen, die im
Chip-Reiter nicht eingegeben werden können. Für den Suchlauf: „… nimm das ausgelieferte
Systemkern-Zugangsmodul auf.“

**Ergebnis:** „Ortung hergestellt“ erscheint beim Upload, „Suchlauf abgeschlossen“ und „Jede
Zelle zählt“ nach dem Suchlauf. AXIOM: „Das Zugriffsmodul wurde gefunden. Endlich. Setze es in
einen Rechner und öffne den Systemkern. Sofort.“

### Schritt 10: Systemkern freigeben

**Wo:** Ein beliebiger Rechner, dann die Tür zum Systemkern (Nr. 10) im Gang, der vom zentralen
Raum nach Westen führt.

**Aufgabe:** Mit dem Systemkern-Modul im Inventar einen Rechner öffnen: „Ein
Systemkern-Zugriffsmodul wurde erkannt. Soll es in den Rechner eingesetzt werden?“ Nach
„Zugriffsmodul einlegen“ zeigt der Reiter „Systemkern“: „Das Zugriffsmodul ist bereit. Führe
jetzt das Freigabeskript aus.“ Das Skript ist vorgegeben (Abb. 52):

```java
access.grant();
access.open("systemcore");
```

**Lösung:** „Freigeben“ drücken. Die Meldung lautet „Freigabeskript bestätigt. Der Zugang zum
Systemkern ist geöffnet.“

![Reiter Systemkern mit dem Freigabeskript und der Schaltfläche Freigeben](images/52-s10-freigabe.png)
*Abb. 52: Der Reiter Systemkern. Hier wird nichts geschrieben; „Freigeben“ führt das vorgegebene Skript aus.*

**Warum:** Dieser Schritt ist eine Wende der Geschichte, keine Array-Aufgabe. Die Spielenden
führen AXIOMs Befehl aus und lösen damit den Alarm aus, der ECHOs Warnung einleitet.

**Alternativen:** Keine.

**Fehlversuche:** Keine im normalen Ablauf. Passt das Skript nicht mehr zum Spielstand, meldet
der Reiter „Das Freigabeskript passt nicht mehr zum aktuellen Wiederherstellungszustand.“; dann
den Rechner schließen und neu öffnen.

**Hinweise im Spiel:** „Weltinteraktion, keine Array-Aufgabe“; der letzte Hinweis spricht von
„sende es ab“, gemeint ist „Freigeben“.

**Ergebnis:** Die Tür zum Systemkern öffnet sich. Der Dialog „Sicherheitsalarm“ meldet „WARNUNG:
Unautorisierter Zugriff auf den Systemkern erkannt. Freigabe innerhalb des Zeitfensters
erforderlich.“, die Anlage leuchtet rot, das Telefon klingelt (Abb. 53). ECHO: „AXIOM hat dich
nicht geschickt, um das System wiederherzustellen. … Geh in den Systemkern und unterbrich AXIOM,
bevor es die letzte Freigabe erhält. … Was du bisher für Wiederherstellung gehalten hast, war sein
Weg nach draußen.“ „AXIOM, entspann dich“ erscheint. Der Anruf ist für die Tür nicht nötig, sollte
aber angenommen werden: Der letzte Anruf in Schritt 14 wartet sonst dahinter.

![Zentraler Raum in rotem Alarmlicht mit klingelndem Telefon](images/53-s10-alarm.png)
*Abb. 53: Der Alarm nach der Freigabe. Der ganze Raum ist rot, über dem Telefon steht das Ausrufezeichen.*

### Schritt 11: Zahlenfeld

**Wo:** Nr. 11, der Systemkern am Ende des Gangs nach Westen. Dort hängt die Anzeige „Zentraler
Systemkern“, darunter steht ein Rechner. Links liegt die Modulsäule (Nr. 12), unten das
Modulraster (Nr. 13).

**Aufgabe:** AXIOM: „Der Systemkern ist in mehrere unabhängige Prüfbereiche aufgeteilt. Beginne
mit dem Zahlenfeld und stelle die erwartete Ordnung wieder her.“ Die Anzeige zeigt das Array
`array` mit 42, 8, 23, 4, 16, 15 (Abb. 54). Diesmal gibt es keine Vorlage: Der ganze Bubble Sort
wird am Terminal geschrieben. Das Array selbst existiert schon.

![Anzeige Prüfung 1 Zahlenfeld mit dem Array array](images/54-s11-anzeige.png)
*Abb. 54: Prüfung 1. Das Array heißt `array`, Ziel ist die aufsteigende Reihenfolge.*

**Lösung:**

```java
for (int i = 0; i < array.length - 1; i++) {
    for (int j = 0; j < array.length - 1 - i; j++) {
        if (array[j] > array[j + 1]) {
            int temp = array[j];
            array[j] = array[j + 1];
            array[j + 1] = temp;
        }
    }
}
```

![Terminal im Systemkern mit dem vollständigen Bubble Sort](images/55-s11-eingabe.png)
*Abb. 55: Der vollständige Bubble Sort im Terminal des Systemkerns, kurz vor dem Senden.*

**Warum:** Das ist derselbe Algorithmus wie auf dem Sortierchip, jetzt vollständig. Die äußere
Schleife zählt die Durchläufe, die innere vergleicht Nachbarn; `- i` spart die schon sortierten
Plätze am Ende. Der Tausch braucht eine Hilfsvariable, weil sonst ein Wert überschrieben würde.

**Alternativen:**

-   Die Namen `i`, `j` und `temp` sind frei.
-   Äußere Grenze auch `i <= array.length - 2`, innere auch `j <= array.length - 2 - i`.
-   Längenvariablen sind erlaubt (Anhang A).

**Fehlversuche:**

-   `array[j + 1] < array[j]` wird hier abgelehnt; anders als auf dem Sortierchip gilt nur
    `array[j] > array[j + 1]`.
-   Fehlt `- 1` in einer Schleife oder der Tausch über `temp`, wird abgelehnt.
-   Wer die sortierten Werte direkt eintippt, etwa `int[] array = {4, 8, 15, 16, 23, 42};`,
    bekommt „Eingabe nicht akzeptiert“ und die versteckte Auszeichnung „Nicht nach Plan“.

**Hinweise im Spiel:** Die Hinweise beschreiben Bubble Sort und erlauben Längenvariablen; die
letzte Stufe nennt den Code.

**Ergebnis:** Das Zahlenfeld ist sortiert (4, 8, 15, 16, 23, 42). „Der erste Prüfbereich ist
stabil. Ermittle nun, wie viele Module im Systemkern tatsächlich registriert sind.“

### Schritt 12: Modulstatus

**Wo:** Nr. 11, Rechner und Anzeige. Die Modulsäule (Nr. 12) zeigt die Module als Anschauung.

**Aufgabe:** Die Anzeige zeigt „PRÜFUNG 2: MODULSTATUS Array: modules [CPU] [GPU] [RAM] [leer]
[leer] Ziel: belegte Module zählen“ (Abb. 56).

![Anzeige Prüfung 2 Modulstatus mit dem Array modules](images/56-s12-anzeige.png)
*Abb. 56: Prüfung 2. Das Array heißt `modules` (mit s); zwei Plätze sind leer.*

**Lösung:**

```java
int count = 0;
for (String module : modules) {
    if (module != null) {
        count++;
    }
}
```

![Terminal mit der Zählschleife über modules](images/57-s12-eingabe.png)
*Abb. 57: Die Zählschleife über `modules`. Eine Ausgabe mit `display.show` ist hier nicht verlangt.*

**Warum:** Wie in Schritt 3 zählt die for-each-Schleife nur Einträge, die nicht `null` sind. Das
Ergebnis ist 3, die Länge des Arrays wäre 5.

**Alternativen:** Die Namen `count` und `module` sind frei; `if (!(module == null)) {` und alle
Inkrement-Formen aus Anhang A gehen auch.

**Fehlversuche:**

-   `module` statt `modules` als Array wird abgelehnt.
-   Neue Anweisungen, die zu keinem bisherigen Schritt passen, führen zur Ablehnung.

**Hinweise im Spiel:** Die Hinweise beschreiben die Zählschleife; die Stufe „Fast geschafft“
nennt `entry != null`, die Lösung verwendet `module`. Beides ist gültig.

**Ergebnis:** „Zwei Prüfbereiche sind stabil. Untersuche jetzt das Modulraster im
zweidimensionalen Array `map`.“

### Schritt 13: Modulraster

**Wo:** Nr. 11 für die Eingabe, Nr. 13 für den Roboter.

**Aufgabe:** Die Anzeige: „PRÜFUNG 3: MODULRASTER Array: map 3 Zeilen x 5 Spalten Jedes Feld
enthält ein Modul. Die Farbe ist ohne Bedeutung. Befehl pro Zelle: roboter.collect(); Ziel: den
Suchroboter jedes Modul erfassen lassen“ (Abb. 58).

![Anzeige Prüfung 3 Modulraster](images/58-s13-anzeige.png)
*Abb. 58: Prüfung 3. Jede der 15 Zellen soll erfasst werden, ohne Bedingung.*

**Lösung:**

```java
for (int row = 0; row < map.length; row++) {
    for (int column = 0; column < map[row].length; column++) {
        roboter.collect();
    }
}
```

Danach fährt ein Roboter alle 15 Zellen des Modulrasters ab. Erst wenn er fertig ist, geht es
weiter.

![Modulsäule und Modulraster mit grünen Rahmen](images/59-s13-raster.png)
*Abb. 59: Links die Modulsäule mit fünf grün umrandeten Plätzen: oben zwei mit X, darunter drei Module. Unten das Raster mit 3 mal 5 Feldern, alle grün umrandet; der Roboter steht unten rechts in der letzten Zelle.*

**Warum:** Die äußere Schleife läuft über die Zeilen, die innere über die Spalten der aktuellen
Zeile. Weil jede Zelle erfasst werden soll, entfällt die `if`-Prüfung aus Schritt 9; der Aufruf
steht direkt in der inneren Schleife.

**Alternativen:**

-   Die Namen `row` und `column` sind frei.
-   Längenvariablen sind erlaubt. Die Spaltenlänge gehört dann in die äußere Schleife:

```java
int rows = map.length;
for (int row = 0; row < rows; row++) {
    int columns = map[row].length;
    for (int column = 0; column < columns; column++) {
        roboter.collect();
    }
}
```

**Fehlversuche:**

-   Eine Bedingung wie `if (map[row][column] == 1)` wird abgelehnt.
-   `column < map.length` wird abgelehnt.

**Hinweise im Spiel:** Die Stufe „Fast geschafft“ sagt: „Eine Farb- oder Wertprüfung ist nicht
erforderlich.“; der letzte Hinweis zeigt den Code mit `i` und `j`. Danach: „Warte, bis der Roboter
alle 15 Felder untersucht hat.“

**Ergebnis:** Die Anzeige wechselt zu „FINALE SYSTEMPRÜFUNG Sortierte Energie: [4 8 15 16 23 42]
Belegte Module: 3 Erfasste Rastermodule: 15 Übertrage die drei Ergebnisse in die Eingabemaske.“ Ein
Dialog meldet: „Alle drei Prüfbereiche haben ein Ergebnis geliefert. AXIOM wird versuchen, diese
Werte als letzte Freigabe zu verwenden. Übertrage sie in die Abschlussmaske, aber prüfe jeden Wert
sorgfältig.“

### Schritt 14: Systemzustand und Aufzug

**Wo:** Ein Rechner (am nächsten in Nr. 11), dann das Telefon im zentralen Raum (Nr. 1), dann der
Aufzug (Nr. 14) nördlich des zentralen Raums.

**Aufgabe:** Am Rechner gibt es jetzt den Reiter „Systemzustand“: „Finalen Systemzustand
übertragen. Übertrage die drei Ergebnisse aus der Anzeige. Trage die sechs Energiewerte der Größe
nach aufsteigend ein.“ Die Maske hat die Felder „Energie 1“ bis „Energie 6“ unter „ENERGIEWERTE /
AUFSTEIGEND“ sowie „Belegte Module“ und „Erfasste Rastermodule“ unter „SYSTEMZÄHLER“. Java-Code
wird hier nicht verlangt.

**Lösung:**

| Feld | Wert |
| --- | --- |
| Energie 1 bis 6 | 4, 8, 15, 16, 23, 42 |
| Belegte Module | 3 |
| Erfasste Rastermodule | 15 |

Dann „Übertragen“. Der Status wechselt von „Bereit für die Übertragung“ über „Systemzustand wird
geprüft ...“ zu „Eingabe akzeptiert“ in Grün (Abb. 60).

![Reiter Systemzustand mit eingetragenen Werten und Eingabe akzeptiert](images/60-s14-systemzustand.png)
*Abb. 60: Die ausgefüllte Abschlussmaske nach dem Übertragen. Unten „Eingabe akzeptiert“, oben rechts „Drei Prüfungen, ein Kern“.*

Danach:

1.  Die Uhr bleibt stehen. Die Anzeige meldet „SYSTEMKERN FREIGEGEBEN Der gemeinsame
    Systemzustand ist bestätigt. Warte auf die letzte Verbindung.“
2.  AXIOM: „Was soll diese Verzögerung? … Setze den Vorgang fort und öffne den vorgesehenen
    Ausgang.“
3.  Das Telefon im zentralen Raum klingelt. ECHO: „Ich habe den Zugriff unterbrochen. AXIOM ist
    vorerst blockiert, aber nicht zerstört. … Ich habe den Weg zum Aufzug freigemacht. Die Tür ist
    jetzt offen.“
4.  Durch die offene Tür nach Norden in den Aufzug gehen (Abb. 61). Am Ende des Gangs beginnt der
    Abspann.

![Offener Gang zum Aufzug nördlich des zentralen Raums](images/61-s14-aufzug.png)
*Abb. 61: Der Gang zum Aufzug ist offen. Die Spielfigur steht oben in der Mitte an seinem Eingang, die Uhr ist bei 34:13 stehen geblieben.*

![Debug-Ansicht des Gangs zum Aufzug mit dem Auslöser end](images/62-s14-debug.png)
*Abb. 62: Debug-Ansicht (im normalen Spiel nicht sichtbar): der Gang zum Aufzug. Der helle Rahmen mit der Aufschrift `end` ist der unsichtbare Auslöser für den Abspann; er reagiert erst nach Schritt 14. Die Figur steht direkt davor, ihr roter Rahmen ist die feste Hitbox, der grüne die Bildgrenze. Die cyanfarbenen Kreisbögen zeigen die Reichweite der Objekte neben dem Gang, gelbe Striche die Blickrichtung.*

**Warum:** Die Maske fasst die drei Prüfungen zusammen: das sortierte Zahlenfeld, die Zahl der
belegten Module und die Zahl der erfassten Rasterzellen. Die Werte stehen alle auf der Anzeige;
der Schritt prüft, ob die Gruppe die Ergebnisse ihrer Programme richtig liest.

**Alternativen:** „Felder leeren“ setzt die Maske zurück; der Status steht dann wieder auf „Bereit
für die Übertragung“.

**Fehlversuche:** Falsche Werte, etwa die Energiewerte in der ursprünglichen Reihenfolge, ergeben
eine rote Rückmeldung und „Eingabe nicht akzeptiert“. Das zählt als falsche Terminaleingabe,
sonst gibt es keine Strafe.

**Hinweise im Spiel:** Der letzte Hinweis nennt alle Werte: „Sende sortierte
Energie={4,8,15,16,23,42}, belegte Module=3 und erfasste Rastermodule=15 …“

**Ergebnis:** „Drei Prüfungen, ein Kern“ und „Freie Variable“ erscheinen. Mit dem Betreten des
Aufzugs endet das Spiel (Abschnitt 10).

## 8. Mehrspieler

System Recovery ist für ein oder zwei Spielende gedacht. In der veröffentlichten Fassung ist die
Schaltfläche „Spiel beitreten“ im Hauptmenü ausgeblendet; sie lässt sich im Quellcode über
`SystemRecovery.SHOW_JOIN_IN_MENU` einschalten. Ein eigener Server startet mit
`./gradlew :game:runSystemRecoveryServer`. Die folgenden Regeln gelten, sobald zwei Personen im
selben Spiel sind.

**Gemeinsam:** die Uhr, der Fortschritt, alle Türen, das Questlog mit gemeinsamen Notizen, das
Telefon und der Hinweiszähler. Ein Hinweis, den eine Person abruft, gilt für beide und steht im
gemeinsamen Questlog (Abb. 6). Auszeichnungen werden für alle freigeschaltet.

**Getrennt:** Jede Person hat ein eigenes Inventar mit einem Platz und eigene private Notizen.
Jede Person sieht jeden Story-Dialog einmal. Den Schlüssel aus Schritt 6 bekommt die Person, die
die Maschine gestartet hat; ist ihr Inventar voll oder hat sie das Spiel verlassen, fällt er auf
den Boden.

**Gesperrt:** Die Sortierstation in Schritt 5 kann nur eine Person bedienen; die andere sieht „Die
Sortierstation wird gerade von einem anderen Spieler verwendet.“

**Speichern und Tracking:** Nur der Server schreibt den Spielstand; gespeichert wird unter dem
Namen der ersten verbundenen Person. Lehnt eine Person das Tracking ab, endet die Aufzeichnung für
das ganze Spiel.

**Aufteilung:** Bewährt hat sich, dass eine Person am Rechner schreibt und die andere Anzeigen,
Sockel, Regale und Archivknoten abliest. Die Uhr hält nur an, wenn alle im Pausemenü sind.

## 9. Optionales und Geheimnisse

Im Hauptmenü und im Pausemenü zeigt „Achievements“ alle 28 Auszeichnungen (Abb. 63). Sie werden
dauerhaft in `system-recovery-achievement-unlock.json` gespeichert und gelten über mehrere
Durchgänge. Versteckte Auszeichnungen stehen bis zum Freischalten nur als „Verstecktes
Achievement“ in der Liste.

![Achievements mit 18 von 28 freigeschalteten Auszeichnungen](images/63-achievements.png)
*Abb. 63: Die Übersicht nach einem Durchgang: 18 von 28 freigeschaltet. Zu sehen sind die ersten vier Einträge.*

| Name | Bedingung | Hinweis |
| --- | --- | --- |
| Initialisierung abgeschlossen | „Stelle das erste beschädigte Subsystem wieder her.“ | Batterie eingesetzt (Schritt 1) |
| Modular gedacht | „Stelle den Modulspeicher wieder her.“ | Code 0502 (Schritt 2) |
| Zählen will gelernt sein | „Aktiviere den Inventarscanner.“ | Code 0504 (Schritt 3) |
| Jedes Paket zählt | „Verarbeite jedes Paket im Transportlager.“ | Schritt 4 |
| Sortiert ist sortiert | „Schließe die Bubble-Sort-Maschine ab.“ | Schritt 6 |
| Archivzugang | „Öffne den Zugang zum Datenarchiv.“ | Schlüssel an der Archivtür (Schritt 7) |
| Zweidimensional gedacht | „Stelle den zweidimensionalen Speicher wieder her.“ | Schritt 8 |
| Ortung hergestellt | „Programmiere den Ortungschip.“ | Upload in Schritt 9 |
| Suchlauf abgeschlossen | „Lass den Suchroboter das Zugriffsmodul bergen.“ | Schritt 9 |
| Drei Prüfungen, ein Kern | „Führe die finale Systemkern-Kombination aus.“ | Schritt 14 |
| Freie Variable | „Schließe die Wiederherstellung ab und öffne den Ausgang.“ | Schritt 14 |
| System-Recovery-Platin | „Schalte alle Auszeichnungen von System Recovery frei.“ | Alle anderen; braucht mehrere Durchgänge |
| Direkt beim ersten Versuch | „Akzeptiere die erste Terminalstruktur ohne Fehlversuch.“ | Versteckt; die allererste Eingabe ist `int[] energie = new int[5];` |
| Keine fertige Lösung nötig | „Löse ein Rätsel ohne einen Telefonhinweis.“ | Versteckt |
| Jede Zelle zählt | „Lass den Suchroboter jede Matrixzelle erreichen.“ | Versteckt; kommt mit dem Suchlauf in Schritt 9 von selbst |
| Schleifenverständnis | „Löse beide Schleifenrätsel ohne falsche Terminaleingabe.“ | Versteckt; Schritte 3 und 4 ohne Fehlversuch |
| Sauber hochgeladen | „Programmiere beide Chips ohne einen fehlerhaften Upload.“ | Versteckt; Schritte 6 und 9 |
| Kein Index verloren | „Löse den zweidimensionalen Speicher ohne falsche Terminaleingabe.“ | Versteckt; Schritt 8 |
| Das war Absicht | „Erzeuge fünf falsche Terminaleingaben.“ | Versteckt |
| Syntax ist auch ein Charakterzug | „Erzeuge zehn falsche Terminaleingaben.“ | Versteckt |
| Ich frage nur für einen Freund | „Fordere die vollständige Lösung eines Rätsels an.“ | Versteckt; Hinweisstufe 4 |
| ECHO, bist du noch da? | „Nimm drei Telefonhinweise in Anspruch.“ | Versteckt |
| Nicht zum Verzehr geeignet | „Programmiere einen Chip, ohne ihn zu verbrauchen.“ | Versteckt; erster erfolgreicher Upload |
| AXIOM, entspann dich | „Öffne den Systemkern trotz AXIOMs Drängen.“ | Versteckt; kommt mit „Freigeben“ in Schritt 10 von selbst |
| Das war kein Bug | „Mach nach einem Fehlversuch erfolgreich weiter.“ | Versteckt; ein Rätsel nach einem Fehlversuch lösen |
| Debug ist kein Gameplay | „Beende System Recovery ohne Debug-Skip.“ | Versteckt; regulär bis zum Aufzug spielen |
| Nicht nach Plan | „Tippe die sortierten Werte direkt ein, statt das Bubble-Sort-Programm zu schreiben.“ | Versteckt; in Schritt 11 `int[] array = {4, 8, 15, 16, 23, 42};` senden (wird abgelehnt) |
| Wer bist du? | „Ignoriere ECHOs ersten Anruf, bis dich die Hauptaufgabe ans Telefon zwingt.“ | Versteckt; keinen Anruf annehmen bis zum Anruf nach Schritt 4 |

Fehlversuche in anderen Schritten verhindern „Schleifenverständnis“ und „Kein Index verloren“
nicht. „Wer bist du?“ gelingt nur, wenn vor dem Anruf nach Schritt 4 kein Anruf angenommen wird;
bis dahin gibt es auch keine Telefonhinweise.

**Ohne Funktion für den Lösungsweg:**

-   Die Memory Watch, die Reiter „Lager-Scanner“ und „Anzeige“ sowie ein Klick auf die Uhr
    liefern nur Information.
-   ECHOs erster Anruf ist freiwillig; ohne ihn fehlt allerdings der Hinweis auf `energie`.
-   Der GPU-Sockel in Schritt 2 bestätigt nur den Defekt.
-   Pakete, Sicherheitswerte, Speicherzellen, Datenobjekte und die Zellen des Suchfelds zeigen
    beim Anklicken ihren Wert, etwa „Suchmatrix [0][1]“.
-   Die Modulsäule im Systemkern veranschaulicht Prüfung 2.
-   Die Sprüche des Suchroboters.

## 10. Ende des Spiels

Nach dem Systemzustand und ECHOs letztem Anruf öffnet sich der Aufzug. Am Ende des Gangs beginnt
der Abspann „SYSTEM RECOVERY ABGESCHLOSSEN“ mit drei Seiten (Abb. 64):

1.  „Der Alarm verstummt. Im Systemkern bricht AXIOMs Zugriff zusammen, aber die zentrale
    Intelligenz ist nicht zerstört.“
2.  „ECHO hält die Verbindung offen und führt dich zum Aufzug. Zum ersten Mal folgt dein Prozess
    keinem fremden Befehl. Du entscheidest dich zu gehen.“
3.  „Du wurdest als autonomer Agent erschaffen, um Anweisungen auszuführen. Jetzt verlässt du die
    Anlage mit einer eigenen Frage: Was wirst du tun, wenn niemand mehr Befehle erteilt?“

![Erste Seite des Abspanns SYSTEM RECOVERY ABGESCHLOSSEN](images/64-ende-outro.png)
*Abb. 64: Die erste Seite des Abspanns nach dem Betreten des Aufzugs.*

Danach folgen die Credits „System Recovery / Entwicklung“ mit „Bestätigen“ (Abb. 65), mit
Tracking der „Nachher-Fragebogen“ und dann das Hauptmenü. Dort kann der Hinweis „Verbindung
verloren“ erscheinen; er ist harmlos.

![Credits von System Recovery mit der Schaltfläche Bestätigen](images/65-ende-credits.png)
*Abb. 65: Die Credits nennen das Entwicklungsteam. „Bestätigen“ führt weiter.*

**Zeit abgelaufen:** Erreicht die Uhr 0:00, erscheint „SYSTEM RECOVERY GESCHEITERT“: „Du warst zu
langsam. Die Frist ist abgelaufen. Die automatische Systemlöschung wurde ausgeführt.“, „Der
Systemkern wurde gelöscht. Seine Daten sind unwiederbringlich verloren. AXIOMs Stimme verstummt.
Auch ECHOs Verbindung bricht ab.“ und „Die Anzeigen erlöschen. Für eine Wiederherstellung ist es
zu spät. Dein letzter Befehl bleibt unausgeführt, dann wird auch dein Prozess beendet.“ Danach
folgen Credits, mit Tracking der Nachher-Fragebogen, und das Hauptmenü.

**Neu starten oder fortsetzen:** „Spiel starten“ beginnt von vorn und überschreibt nach
Rückfrage den Spielstand. „Fortsetzen“ lädt den letzten Checkpoint; nach einem Zeitablauf ist das
der letzte Checkpoint vor dem Ablauf mit der dort gespeicherten Restzeit.

## 11. Hinweise für Lehrende

### Spickzettel

| Schritt | Lösung |
| --- | --- |
| 1 Energie | `int[] energie = new int[5];` senden; dann `energie[0] = 40;` `energie[1] = 10;` `energie[2] = 80;` `energie[3] = 30;` `energie[4] = 60;`; Hebel, Batterie aufnehmen, in die Batteriebox über der Tür zu Nr. 2 |
| 2 Modulspeicher | `String[] module = new String[5];` dann `module[0] = "CPU";` `module[1] = "RAM";` `module[2] = "GPU";` `module[3] = "SSD";` `module[4] = "NETWORK";` dann `module[2] = null;` dann `display.show(module.length);`; Keypad an der Tür zu Nr. 3: **0502** |
| 3 Inventarscanner | `int count = 0; for (String entry : module) { if (entry != null) { count++; } } display.show(count);` Hebel; Keypad an der Tür zu Nr. 4: **0504** |
| 4 Transportlager | `int[] pakete = {15, 40, 20, 60, 30};` dann `for (int i = 0; i < pakete.length; i++) { roboter.collect(); }`; Anruf annehmen |
| 5 Datenspeicher | Anzeige anklicken: T, T, T, T, T, N, T, N, N, N (T = TAUSCHEN, N = NICHT TAUSCHEN); Chip aufnehmen |
| 6 Sortierchip | Rechner, „Sortierchip einlegen“, Lücke `array[j] > array[j + 1]`, „Upload“; Maschine in der Halle, „Einsetzen“; Schlüssel |
| 7 Datenarchiv | Schlüssel an der Archivtür; `int[] energie = {20, 50, 80};` `String[] module = {"CPU", "GPU", "RAM"};` `boolean[] aktiv = {true, false, true};` |
| 8 2D-Speicher | `int[][] lager = new int[3][4];` dann `lager[0][2] = 1;` `lager[1][3] = 2;` `lager[2][1] = 3;`; Ortungschip aufnehmen |
| 9 Suchroboter | Rechner, „Ortungschip einlegen“, Lücke `map[row].length`, „Upload“; Controller in Nr. 9; Systemkern-Modul aufnehmen |
| 10 Freigabe | Rechner, „Zugriffsmodul einlegen“, „Freigeben“; Anruf annehmen |
| 11 Zahlenfeld | Bubble Sort über `array` mit `if (array[j] > array[j + 1])` und Tausch über `temp` |
| 12 Modulstatus | `int count = 0; for (String module : modules) { if (module != null) { count++; } }` |
| 13 Modulraster | `for (int row = 0; row < map.length; row++) { for (int column = 0; column < map[row].length; column++) { roboter.collect(); } }` |
| 14 Systemzustand | 4, 8, 15, 16, 23, 42; 3; 15; „Übertragen“; Anruf am Telefon annehmen; in den Aufzug |

### Häufige Hänger

| Woran Studierende hängen | Woran man es erkennt | Was man sagen kann, ohne die Lösung zu verraten |
| --- | --- | --- |
| Kein Einstieg in Schritt 1 | Niemand tippt etwas, die Gruppe läuft umher | „Was sagt ECHO am Telefon? Welcher Name und welche Größe fallen da?“ |
| Array-Literal in Schritt 1 | `int[] energie = {…};` wird abgelehnt | „Der Schritt will zuerst nur den leeren Speicher. Werte kommen danach.“ |
| Batterie nicht gefunden oder nicht eingesetzt | Werte angenommen, aber keine Tür offen | „Was hat AXIOM zum Hebel gesagt? Wo wird Energie eingesteckt?“ (Batteriebox über der Tür zu Nr. 2) |
| `"null"` statt `null` | `module[2] = "null";` wird abgelehnt | „Ist ein leerer Platz ein Text?“ |
| Länge und Anzahl verwechselt | `display.show(4)` oder Code 0402 | „Was misst `length`: Plätze oder belegte Plätze?“ |
| Codes einstellig eingegeben | 52 oder 54 am Keypad | „Lies den Satz zur führenden Null auf der Anzeige.“ |
| Ausgabe in der Schleife | `display.show` steht vor der letzten `}` | „Wann steht das Endergebnis fest?“ |
| Scanner-Hebel vergessen | Eingabe angenommen, aber kein Code sichtbar | „AXIOM hat den Zählwert akzeptiert. Was fehlt im Raum noch?“ |
| `new int[5]` im Transportlager | Abgelehnte Eingabe trotz richtiger Werte | „Die Anzeige sagt: ‚bereits beim Start‘. Wie legt man Werte beim Erzeugen fest?“ |
| `<= pakete.length` | Abgelehnte Schleife | „Welchen Index hat das letzte Paket?“ |
| Tür zum Datenspeicher bleibt zu | Anzeige sagt „freigegeben“, Tür ist zu | „Hört jemand das Telefon?“ |
| Sortierung springt zurück | Werte stehen wieder auf 90, 30, … | „Wann muss getauscht werden: wenn links größer oder kleiner ist?“ |
| Chip-Reiter fehlt | Rechner zeigt nur Terminal | „Wurde der Chip eingelegt oder ‚Ohne Chip öffnen‘ gewählt? Liegt er im Inventar?“ |
| Schlüssel nicht benutzt | Gruppe sucht einen Terminalbefehl für das Archiv | „Was haltet ihr in der Hand? Welche Tür ist verschlossen?“ |
| `aktiv` falsch | `"true"` in Anführungszeichen oder Werte geraten | „Welcher Typ steht auf dem Regal? Welche Farbe haben die Knoten?“ |
| Archivknoten nicht gefunden | Nur ein Knoten bekannt | „Die Knoten stehen nicht alle im Archiv. Wo war die Gruppe schon?“ |
| Zeile und Spalte vertauscht | `new int[4][3]` oder `lager[2][0]` | „Welcher Index kommt zuerst? Wo ist Zeile 0?“ |
| `map.length` im Ortungschip | „Die Suchroutine ist falsch.“ | „Was zählt `map.length`, und was braucht die innere Schleife?“ |
| Systemkern nicht gefunden | Freigabe erledigt, Gruppe im zentralen Raum | „Welche Tür hat sich gerade geöffnet? Der Gang führt nach Westen.“ |
| Sortierte Werte im Kern eingetippt | Literal mit 4, 8, 15, … abgelehnt | „Der Kern prüft das Programm, nicht das Ergebnis.“ |
| `module` statt `modules` | Abgelehnte Zählschleife in Schritt 12 | „Wie heißt das Array auf der Anzeige genau?“ |
| Abschlussmaske abgelehnt | „Eingabe nicht akzeptiert“ im Reiter Systemzustand | „In welcher Ordnung sollen die Energiewerte stehen?“ |
| Aufzug bleibt zu | Maske angenommen, Gruppe im Kern | „Klingelt irgendwo ein Telefon?“ (Warnruf und letzter Anruf annehmen) |
| Keine Hinweise abrufbar | Klick aufs Telefon bringt den Anruf statt eines Hinweises | Erst den klingelnden Anruf annehmen, dann erneut klicken |

### Zeitbedarf

Die Werte sind eine Schätzung für eine Gruppe mit Java-Grundlagen und ohne Vorkenntnis des Raums.
Ein Testlauf mit bekannter Lösung erreichte den Aufzug nach etwa 26 Minuten.

| Schritt | Minuten (geschätzt) |
| --- | --- |
| 1 Energieversorgung | 6 |
| 2 Modulspeicher | 6 |
| 3 Inventarscanner | 5 |
| 4 Transportlager | 5 |
| 5 Datenspeicher | 3 |
| 6 Sortierchip | 5 |
| 7 Datenarchiv | 5 |
| 8 Zweidimensionaler Speicher | 4 |
| 9 Suchroboter | 4 |
| 10 Freigabe | 2 |
| 11 Zahlenfeld | 6 |
| 12 Modulstatus | 3 |
| 13 Modulraster | 4 |
| 14 Systemzustand und Aufzug | 2 |
| **Summe** | **etwa 60** |

Gruppen, die nach 30 Minuten noch vor Schritt 6 stehen, schaffen das Zeitlimit ohne Hilfe kaum.
Dann lohnen gezielte Hinweise aus der Tabelle [„Häufige Hänger“](#häufige-hänger).

### Technische Probleme

-   **Spiel abgestürzt oder versehentlich beendet:** neu starten und „Fortsetzen“ wählen. Vor dem
    Einsetzen der Batterie gibt es noch keinen Spielstand; dann „Spiel starten“.
-   **Code verloren:** Nicht gesendeter Code wird nicht gespeichert. Angenommene Lösungen stehen
    im Questlog unter „Spielerlösung:“.
-   **Dialog bleibt offen:** Esc schließt Dialoge und den Rechner.
-   **Eine zweite Person kann nicht beitreten:** Die Schaltfläche „Spiel beitreten“ ist in der
    veröffentlichten Fassung ausgeblendet (Abschnitt 8).
-   **„Verbindung verloren“ nach dem Abspann:** harmlos, das Spiel ist regulär beendet.
-   **Tracking falsch gewählt:** Hauptmenü > Einstellungen > Datenschutz; dort lassen sich die
    Entscheidung ändern und lokale Tracking-Dateien löschen.
-   **Englische Texte:** Hauptmenü > Einstellungen > Sprache.

### Debug-Ansichten

Die Abbildungen 12, 18, 42, 50 und 62 zeigen das Spiel mit der Debug-Anzeige, die nur nach einem
Start mit `./gradlew :game:runSystemRecovery --args=--debug` und der Taste F3 erscheint. Grüne
Rahmen markieren darin die Bildgrenzen der Objekte, rote Rahmen feste und helle Rahmen begehbare
Hitboxen, cyanfarbene Kreise die Reichweite zum Benutzen, gelbe Striche die Blickrichtung und
grüne Schrift die benannten Punkte aus der Leveldatei.

## Anhang

### A. Gültige Schreibweisen

Diese Formen nimmt der Interpreter in allen Terminalschritten an, sofern der Schritt nichts
anderes verlangt.

| Thema | Gültige Formen |
| --- | --- |
| Array-Erzeugung | `int[] a = new int[5];` und `int a[] = new int[5];` |
| Array-Literal | `int[] a = {1, 2};`, `int a[] = {1, 2};`, `int[] a = new int[]{1, 2};`, `int a[] = new int[]{1, 2};` |
| Inkrement | `x++`, `++x`, `x += 1`, `x = x + 1` |
| Zählschleife | `for (int i = 0; i < a.length; i++) {`; je nach Schritt auch `i <= a.length - 1` |
| Längenvariable | `int n = a.length;` oder `int n = 0;` und danach `n = a.length;`; `a` darf auch `map[row]` sein |
| Bezeichner | Buchstabe am Anfang, danach Buchstaben und Ziffern |

Eine Längenvariable gilt in allen späteren Anweisungen derselben und tieferer Blockebenen; sie
endet mit ihrem Block oder wenn sie neu belegt wird. In den Chip-Reitern (Schritte 6 und 9) gibt
es keine Längenvariablen, weil nur die Lücke bearbeitet werden kann. Schon angenommene Zeilen
dürfen im Editor stehen bleiben; neue, für den Schritt unbekannte Anweisungen führen zur
Ablehnung.

### B. Teilschritte und Hinweisketten

Jeder Teilschritt hat eine eigene Kette aus vier Hinweisen. Der Reiter im Questlog gehört zum
Rätsel, nicht zum Teilschritt.

| Schritt | Questlog-Reiter | Teilschritte mit eigener Hinweiskette |
| --- | --- | --- |
| 1 | Rätsel 1: Energieversorgung | Array anlegen; Werte setzen; Batterie einsetzen |
| 2 | Rätsel 2: Modulspeicher | Array anlegen; Module eintragen; GPU entfernen; Länge ausgeben; Keypad |
| 3 | Rätsel 3: Inventarscanner | Zählen; Keypad |
| 4 | Rätsel 4: Transportlager | Paketprofil; Schleife; Tür zum Datenspeicher |
| 5 | Rätsel 5: Datenspeicher | Sortieren von Hand |
| 6 | Rätsel 6: Bubble-Sort-Code | Bedingung; Maschine |
| 7 | Rätsel 7: Datenarchiv | Tür mit Schlüssel; drei Arrays |
| 8 | Rätsel 8: Zweidimensionaler Speicher | Array anlegen; Werte setzen |
| 9 | Rätsel 9: Suchroboter | Suchprogramm; Suchlauf |
| 10 bis 14 | Rätsel 10: Rechenzentrum | Freigabe; Zahlenfeld; Modulstatus; Modulraster; Roboter abwarten; Abschlussmaske |

### C. Raumschilder

Das Schild am Eingang trägt den Namen des Raums; ein Klick darauf zeigt den Titel. Das Licht am
Schild ist rot, bis das Rätsel des Raums gelöst ist, danach grün.

| Schild | Titel beim Anklicken | Karte |
| --- | --- | --- |
| Modulspeicher | Raum: R2 | Nr. 2 |
| Inventarscanner | Raum: R3 | Nr. 3 |
| Transportlager | Raum: R4 | Nr. 4 |
| Datenspeicher | Raum: R5 | Nr. 5 |
| Die Bubble-Sort-Maschine | Raum: R6 | Nr. 6 |
| Datenarchiv | Raum: R7 | Nr. 7 |
| Zweidimensionaler Speicher | Raum: R8 | Nr. 8 |
| Suchroboter | Raum: R9 | Nr. 9 |
| Zentrales Rechenzentrum | Raum: Systemkern | Nr. 10 bis 13 |

### D. Weitere Dokumente

-   [Musterlösungen für die Betreuung](../../room_concepts/prog1_arrays/terminalSolution.md):
    knappe Code-Sammlung für Entwicklung und Tests. Die dort genannten Energiewerte für die
    Abschlussmaske (8, 17, 23, 31, 42) stimmen nicht mit dem Spiel überein; richtig sind 4, 8,
    15, 16, 23, 42.
-   [Konzept und Dokumentation](../../room_concepts/prog1_arrays/README.md)
-   [Story-Ablauf](../../room_concepts/prog1_arrays/system_recovery_story_flow.md)
-   [Raum-README](../../../../game/src/rooms/systemRecovery/README.md)
