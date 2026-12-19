# Spiel der Spiele: Weihnachten in der Kita (Game of Games: Christmas at the Daycare)

<p align="center"><img src="../../../../doc/img/readme/christmas-kita.png" alt="Spiel der Spiele: Weihnachten in der Kita: the trainee in the daycare's central hall with a Christmas tree, a circle of cushions and children at the craft tables"></p>

<p align="center"><a href="https://github.com/Dungeon-CampusMinden/Dungeon/releases?q=Spiel+der+Spiele"><img src="https://img.shields.io/badge/Download-Spiel_der_Spiele-2ea44f?style=for-the-badge&logo=github" alt="Download Spiel der Spiele"></a></p>

An escape room about the role of play in early childhood education, for 1 or 2 players. From the
repository: `./gradlew :game:runChristmasKita`

## For players

It is 23 December, 3 pm, at the Sternschnuppe daycare, and the Christmas party starts at four.
You are a trainee in your last week of placement. Today the funding body comes to the party for the
first time, and the daycare wants to show what it needs the money for. But when you arrive, every
door is locked, the Christmas tree is dark and there is glitter everywhere. Fridolin, the daycare's
elf, has all the keys: since the funding application, he says, the daycare only puts on shows and
nobody plays any more. His rule: whoever shows what a room is for gets it back. Follow his tracks,
win the rooms back one by one and get the children playing again before the parents arrive. Play
alone or with a partner.

## For educators

| | |
| --- | --- |
| Subject | Early childhood education (Kindheitspädagogik), the role of play; for trainee early childhood educators and students |
| Contents | functions of play, forms of play (rule games, role play, functional play, construction play, playing outside), characteristics of play, the educator's role in children's play, four play scenes |
| Players | 1 or 2, each on their own computer in the same network |
| Duration | about 60 minutes; a 60-minute countdown runs in the game, and when it runs out, players still play to the end |

Helen, head of the daycare and the trainee's mentor, hands over her list in the quest log and goes
to the gym with the children; from then on, players win back eight rooms. Three rooms open once
players show one function of play each: they put the right photo into a frame, piece together a torn
photo for the garden door and hang the matching wooden words of the guiding principle. Five games
get going again: four once their material is back in place (dice, hats and cardboard boxes from
wrapped gifts, each with a tag that describes its form of play, and marbles from a memory game), the
fifth outside once the garden is open. In four play scenes, players watch children at play, collect
three observations and then choose how they, as the educator, respond; every answer first tells its
consequence, then the feedback. Each running game gives a key: to the theatre, the archive, the
building corner, the light cupboard for the Christmas tree and Fridolin's door. Along the way,
players collect the lines of Fridolin's rhyme book about how adults join in play and paste them in
pairs. In the finale, Fridolin asks four rhymes about the characteristics of play, which the pages
of his hidden diary prepare. Optional extras: a bookshelf with picture and craft books and a hidden
arcade machine in the office.

**Controls and help:** move with W, A, S, D and interact by clicking or pressing E; B opens the
quest log, Esc the pause menu. All minigames also work with the keyboard: the arrow keys move a
golden frame, Enter or Space uncovers, presses or picks up what is inside it. Wrong answers cost
nothing but time: players get feedback and a jab from Fridolin and can try again right away; after
the first wrong answer in a play scene, a short game of *Whack Fridolin* comes first. In the finale,
a wrong rhyme answer brings a hint, a second one two options to choose from. The house phone at the
entrance calls Helen in the gym. The phone first asks whether players really want a hint, then helps
with the current step in three stages: the goal or where to look, a more concrete tip and finally
the solution. Hints cost no time. The quest log lists the open and solved tasks.

**Evaluation:** with the players' consent, the room records puzzle starts, solutions, attempts
(answers in the play scenes and the finale, codes at the keypad) and the hints used. A survey
before and after the game includes a knowledge test with two equivalent question sets, one before
and one after. Without consent, there is neither tracking nor a survey.

-   [Concept] with story, room plan, flow and the study (German, full spoilers)
-   [Release guide][Release guide] for installing and playing (German and English)

## Technical notes

-   **Play a release:** download a package from the [releases]. On Windows, extract
    `ChristmasKita-win-x86_64.zip` and start `ChristmasKita/ChristmasKita.exe`; on Linux, extract
    `ChristmasKita-linux-x86_64.tar.gz` and start `ChristmasKita/bin/ChristmasKita`. Both
    packages include Java. On other systems such as macOS, use `ChristmasKita.jar`: it needs the
    [Java SE Development Kit 25 LTS] and starts with `java -jar ChristmasKita.jar`.
-   **Play from source:** `./gradlew :game:runChristmasKita`
-   **Multiplayer:** one player chooses *Spiel hosten* (host game), the other *Spiel beitreten*
    (join game) and enters the host's address; both computers must be in the same network.
-   **Saves:** the game saves after every solved step in `christmaskita-save.json` on the host's
    computer; *Fortsetzen* (continue) in the main menu loads it.
-   **[DEER-Editor] (level editor):** `./gradlew :game:runChristmasKitaLevelEditor`
-   **Tests:** `./gradlew :game:test --tests 'rooms.christmaskita.*'`
-   Texts: `game/assets/language/christmasKita/` (German and English)

  [Concept]: KONZEPT.md
  [Release guide]: ../../../../doc/release/ChristmasKita.md
  [releases]: https://github.com/Dungeon-CampusMinden/Dungeon/releases?q=Spiel+der+Spiele
  [Java SE Development Kit 25 LTS]: https://jdk.java.net/25/
  [DEER-Editor]: ../../../../game/doc/deer_editor.md
