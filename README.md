# AntColony
AntColony ist ein Simulationsspiel, welches das Verhalten von zwei individuell entwickelten Ameisenkolonien nachbildet. Dabei bieten wir eine Schnittstelle für Entwickler, welche es ermöglicht das Verhalten der einzelnen Ameisen sowie der Ameisenkönigin zu steuern.

## Architektur
Die Architektur des Projekts ist darauf ausgelegt, eine klare Trennung zwischen der Benutzeroberfläche und der Spiellogik zu schaffen.
Die Kernidee ist, Entwicklern eine Schnittstelle (Hivemind) zur Verfügung zu stellen, über die sie ihre eigene Simulationslogik für ihre Ameisenkolonien einbinden können. Um dies zu ermöglichen, wurde das Strategy Pattern verwendet: Der GameController führt die Simulation aus und verarbeitet das implementierte Verhalten der Kolonien welches durch konkrete Hivemind-Implementierungen der Entwickler bereitgestellt wurde.
Durch die Entkopplung mithilfe des Hiveminds können die Software-Agenten einfach ausgetauscht werden.

##### Technologien:
- Java als Grundlage
- libGDX für die Visuelle Darstellung
- JUnit für Tests
- Gradle als Build-Automatisierungs-Tool
- MVC als Projektarchitektur

## Use Cases

##### Use Case (1):
Eigene Kolonie programmieren und ins Spiel integrieren
Akteur: Benutzer
Ziel: Eine eigene Kolonie durch einen Software-Agenten in das Spiel einfügen
Voraussetzungen: Zugang zurSchnittstelle / Dokumentation, funktionierende Entwicklungsumgebung
Ablauf:
- Benutzer lädt die Software herunter
- Benutzer implementiert die Methoden der Hivemind Klasse (z.B. Bewegung, Entscheidungsverhalten)
- Benutzer bindet die Implementierung in die Software ein
- Das System überprüft den Code auf Fehler/Kompatibilität
- Kolonie des Benutzers wird simuliert
  Fehlerfälle: Syntaxfehler, nicht erlaubte Operationen

##### Use Case (2):
Performance der Kolonie auswerten
Akteur: Benutzer
Ziel: Spielablauf analysieren, um die Strategie anzupassen und zu verbessern
Voraussetzungen: Eine Simulation wurde erfolgreich abgeschlossen
Ablauf:
- Benutzer schließt ein Spiel erfolgreich ab
- Die Statistiken werden angezeigt
- Der Benutzer analysiert die Daten und passt seine Strategie gegebenenfalls an
- Der Benutzer schließt eine weitere Simulation ab, um zu überprüfen, ob sich seine Strategie verbessert hat
  Fehlerfälle: Die Simulation bricht unerwartet ab

## Anforderungen
| Anforderung                                                                                                       | Erfüllung (ja, nein, teilweise) | Erläuterung                                                                                                                                                                                                                                                                                                                                                                                                        |
|-------------------------------------------------------------------------------------------------------------------|---------------------------------|--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| *MUST Have Anforderungen*                                                                                         |                                 |                                                                                                                                                                                                                                                                                                                                                                                                                    |
| Ameisen können sich frei bewegen                                                                                  | Ja                              | Durch Methoden wie ant.moveInDirection(Direction) & moveTowards(Location)                                                                                                                                                                                                                                                                                                                                          |
| Ameisen können Nahrung aufsammeln, essen und zum Nest bringen                                                     | teilweise                       | Ameisen können Nahrung mittels ant.pickUpFood(Food) aufnehmen, dazu müssen sie direkt neben dem Food objekt stehen. Sie können Nahrung mittels ant.depositFood() in ihren Ameisenhügel legen, dazu müssen sie direkt neben dem Hügel stehen. Wir haben uns dazu entschieden, dass Ameisen nichts essen müssen, damit sich die Entwickler auf das reine Sammeln und zurückbringen der Nahrung konzentrieren können. |
| Ameisen sterben an "altersschwäche"                                                                               | Ja                              | Beim erstellen des Ameisenobjektes wird ein zufälliges Todesalter anhand einer definierten Unter- und Obergrenze berechnet. In jeder Runde wird überprüft, ob dieses Alter erreicht wurde.                                                                                                                                                                                                                         |
| Ameisen können Pheromone verteilen                                                                                | Ja                              | Sie können mittels ant.createNewPheromoneTrace() eine neue Pheromonenstrecke anlegen und dieser folglich mittels ant.addPheromone(int traceId) Pheromone hinzufügen.                                                                                                                                                                                                                                               |
| Ameisennest kann Nahrung speichern                                                                                | Ja                              | Die von der Ameise mittels ant.depositFood() hinzugefügte Nahrung wird in einer Instanzvariable im AntHill gespeichert.                                                                                                                                                                                                                                                                                            |
| Ameisennest beinhaltet die Ameisenkönigin                                                                         | Ja                              | Im Konstruktor des AntHills wird eine Ameisenkönigin (AntQueen) erstellt.                                                                                                                                                                                                                                                                                                                                          |
| Pheromone sollen Ameisen ermöglichen der Kolonie gefundene Nahrung mitzuteilen                                    | Ja                              | Durch die TraceID der Pheromone kann der Entwickler definieren welche IDs zu Nahrung führen. Die umliegenden Pheromone kann eine Ameise mithilfe von ant.getSurroundingPheromones() erhalten.                                                                                                                                                                                                                      |
| Pheromone sollen verdunsten können                                                                                | Ja                              | Die Pheromone haben eine Standardintensität von 200. Mit jeder Runde wird ihnen in der Methode updatePheromones() in der Map "1" abgezogen. Erreichen sie den Wert 0, so werden sie entfernt.                                                                                                                                                                                                                      |
| Die Ameisenkönigin soll gegen Nahrung Ameisen erzeugen können                                                     | Ja                              | Die Ameisenkönigin kann mittels der im Anthill gespeicherten Nahrung Ameisen erzeugen. Wann sie welche erzeugt oder wie viele sie erzeugt kann der Entwickler selber entscheiden. Dafür kann er die Methode produceEggs(amount) aus der AntQueen verwenden.                                                                                                                                                        |
| Hindernisse sollen nicht bewegt werden können                                                                     | Ja                              | Die Hindernisse werden zu beginn an zufälligen Positionen geladen. Danach werden diese nicht mehr auf der Map                                                                                                                                                                                                                                                                                                      |
| Nahrung soll einen zufälligen "Nahrungswert" enthalten                                                            | Ja                              | Jedes Nahrungsfeld kann eine zufällige menge zwischen 1 und 100 beinhalten.                                                                                                                                                                                                                                                                                                                                        |
| Das Spielfeld soll zufällig Ameisenneste, Hindernisse und Nahrung generieren                                      | Ja                              | Bei der generierung der Spielfläche wird Nahrung in "Foodclustern" generiert (spawnFood()). Dabei steht die Anzahl der Cluster in Abhängigkeit zur Mapgröße. Die Hindernisse werden ebenfalls zufällig auf der Karte generiert (spawnObstacle()). Die Ameisenneste werden in unterschiedlichen Quadranten der Karte zufällig generiert (spawnAntHills()).                                                          |
| Spielregeln sollen Rahmenbedingungen festlegen wie zum Beispiel maximale Anzahl von Hindernissen und Nahrung usw. | Ja                              | Die Anzahl der Hindernisse und Nahrung werden anhand der Mapgröße definiert. Des Weiteren haben wir weitere weitere Rahmenbedingungen, mithilfe von verschiedenen Schwierigkeiten implementiert. Darunter zählen Faktoren wie die Spielgeschwindigkeit, aber auch Faktoren wie die initiale Anzahl an Ameisen die gespawnt werden.                                                                                 |
| *SHOULD Have Anforderungen*                                                                                       |                                 |                                                                                                                                                                                                                                                                                                                                                                                                                    |
| Das Spielfeld soll vom Benutzer gezielt erstellt werden können                                                    | Nein                            | -                                                                                                                                                                                                                                                                                                                                                                                                                  |
| Es soll verschiedene Arten von Pheromonen geben                                                                   | Ja                              | Ameisen können mit der createTrace Methode Pheromonspuren erstellen, denen eine eindeutige ID zugewiesen werden kann. Pheromone müssen einer Spur und somit auch einer ID zugeordnet werden. Mithilfe dieser IDs kann der Nutzer selbst eigene Pheromonarten erstellen. IDs von 1000 bis 2000 können zum Beispiel Pheromonspuren sein, die zu Nahrungsvorkommen führen.                                            |
| Pheromone sollen verschieden stark konzentriert sein                                                              | Ja                              | Ameisen können zwar nicht selbst die Intensität der Pheromone bestimmen, aber Pheromone starten mit einer initialen Intensität. Durch die dilute Methode nimmt die Intensität in jeder Runde um einen festen Wert ab. Erreicht die Intensität 0, wird das Pheromon aus dem Spiel entfernt.                                                                                                                         |
| *COULD Have Anforderungen*                                                                                        |                                 |                                                                                                                                                                                                                                                                                                                                                                                                                    |
| Pheromone sollen visuell dargestellt werden können                                                                | Ja                              | Pheromone werden, wie alle anderen Elemente aus dem Map Array, visuell auf dem Bildschirm dargestellt. In den Einstellungen gibt es zusätzlich die Möglichkeit die Darstellung der Pheromone auszuschalten.                                                                                                                                                                                                        |
| Erstellen eines Bot-Gegners mit Hilfe von Machine Learning                                                        | Nein                            | -                                                                                                                                                                                                                                                                                                                                                                                                                  |
| Skalierbare Anzahl von Software Agenten                                                                           | Nein                            | -                                                                                                                                                                                                                                                                                                                                                                                                                  |
| *Zusätzliche Anforderungen*                                                                                       |                                 |                                                                                                                                                                                                                                                                                                                                                                                                                    |
| Die Ameisenkönigin soll verhungern können                                                                         | Ja                              | Pro Runde verliert die Ameisenkönign eine feste Anzahl an Lebenspunkten. Mit der eat Methode kann sie ihre Lebenspunkte im Tausch gegen Food aus dem Ameisenhügel wieder auffüllen.                                                                                                                                                                                                                                |

## Designentscheidungen
##### Java als Programmiersprache:
Wir haben uns dazu entschieden das Projekt in Java zu programmieren, da Java die Programmiersprache ist in der alle Teammitglieder am erfahrensten sind.
##### MVC Projektstruktur:
- Naheliegender Ansatz für unser Projekt, da sich die einzelnen Bestandteile sinnvoll in Modelle (Ameisenhaufen, Ameisen, etc.), Darstellung sowie Logikverwaltung aufteilen lassen.
- Sinnvolle Abgrenzung der Gamelogik zur Benutzeroberfläche, was zu besserer Wartbarkeit und niedrigerer Kopplung führt.
- Die Trennung nach MVC ermöglicht es, parallel an den unterschiedlichen Teilen der Anwendung zu arbeiten und somit ein Walking Skeleton zu entwickeln.

##### Grafikentscheidung:
Wir haben uns dazu entschieden die einzelnen Spielelemente als einfache Pixel anstatt als detaillierte Abbildungen darzustellen.
Gründe dafür waren:
- Die Pixelgrafik macht das gesamte Spiel durch die kontrastreichen Farben und klaren Formen übersichtlicher. Detaillierte      Abbildungen wären bei einer großen Skalierung der Karte deutlich schwerer zu erkennen und zu unterscheiden.
- Die einzelnen Kolonien können durch die stilisierte Darstellung deutlich klarer voneinander unterschieden werden.

##### LibGDX als UI Framework
Wir haben uns für LibGDX als UI Framework entschieden, da LibGDX im Gegensatz zu klassichen Alternativen wie JavaFX und Swing im modernen Game Development verwendet wird. LibGDX hat als das größte Java Framework für Spieleentwicklung unser Interesse geweckt, weshalb wir uns dazu entschieden haben dieses Framework bei der Umsetzung unseres Projekts zu verwenden.
##### JUnit als Test Framework
Zum testen der einzelnen Klassen unseres Projekts haben wir JUnit verwendet, da es simple und automatisierte Tests bietet. Zusätzlich kannten wir uns bereits mit dem Framework aus.

## Statisches Modell
##### Klassendiagramme
![Alternativtext](./assets/media/UML-Diagramm.svg)

## Dynamisches Modell
##### Aktivitätsdiagramm
![Alternativtext](./assets/media/Flowchart.png)

## Getting Started
#### Vorraussetzungen
Stellen Sie sicher, dass die folgende Software auf Ihrem System installiert ist, bevor Sie beginnen:
- Java Development Kit (JDK), Version 11 oder höher.
- Gradle zur Verwaltung der Projektabhängigkeiten und zum Bauen des Projekts.
- Eine IDE wie IntelliJ IDEA oder Eclipse für die Entwicklung der Software-Agenten.

#### Installation und Deployment
##### 1. Projekt klonen
Gehen Sie in ein beliebiges Verzeichnis, in welchem Sie das Projekt speichern möchten.
Klonen Sie das Repository über die Kommandozeile auf Ihren lokalen Rechner:
```
git clone https://stl-gitlab.htwsaar.de/pib-pa-sose-2025/gruppe-07/antcolony.git
```
##### 2. Projekt in der IDE öffnen
Öffnen Sie das Projekt in Ihrer IDE. Gradle wird automatisch alle benötigten Abhängigkeiten (wie libGDX und LWJGL) herunterladen und einrichten.

##### 3. Simulation starten
Navigieren Sie zur Startklasse im lwjgl3-Modul:
`lwjgl3/src/main/java/io/github/antcolony/lwjgl3/AntColony.java`

Führen Sie die main-Methode in dieser Klasse aus, um die Simulation mit den beiden Beispiel-Agenten zu starten.

##### 4. Eigenen Agenten erstellen und einbinden
- Erstellen Sie eine neue Java-Klasse (z.B. `MeinSoftwareAgent.java`) im `core/src/main/java/io/github/antcolony/controller`-Paket.
- Lassen Sie diese Klasse von `core/src/main/java/io/github/antcolony/controller/Hivemind.java` erben und implementieren Sie die abstrakten Methoden antBehaviour() und queenBehaviour().
- Öffnen Sie die Datei `core/src/main/java/io/github/antcolony/controller/GameController.java`.
- Ersetzen Sie im Konstruktor eine der Beispiel-Implementierungen (SoftwareAgent1 oder SoftwareAgent2) durch eine Instanz Ihres eigenen Agenten.

```
// Ersetzen Sie dies:
colonyOne = new SoftwareAgent1(map.getAntColonyA(), map.getAntHill(0).getAntQueen()); // Farbe Rot

// durch Ihre Implementierung:
colonyOne = new MeinSoftwareAgent(map.getAntColonyA(), map.getAntHill(0).getAntQueen()); // Farbe Rot
```
- Starten Sie die Simulation erneut, um Ihren Agenten im Wettkampf zu sehen.

## Erlaubte Methoden in den Software-Agenten
##### Methoden welche auf `Ant` aufgerufen werden dürfen
```
ant.moveInDirection(Direction direction)
ant.getSurroundings()
ant.createNewPheromoneTrace(int taceID)
ant.addPheromone(int traceID)
ant.getSurroundingPheromones()
ant.pickUpFood()
ant.depositFood()
ant.moveToward(Location location)
ant.getAge()
ant.getCalculatedDeathAge()
ant.getColonyID()
ant.getLastMove()
ant.getCarriedFood()
ant.getAntHillLocation()
ant.getMemory()
```
##### Methoden welche auf `AntQueen` aufgerufen werden dürfen.
```
antQueen.eat(int amount)
antQueen.produceEggs(int eggAmount)
antQueen.getHealth()
antQueen.getFoodInAntHill()
```
##### Methoden welche auf `GameElement` aufgerufen werden dürfen.
```
element.isStackable()
element.getLocation()
```
##### Methoden welche auf `AntHill` aufgerufen werden dürfen.
```
antHill.getColonyID()
```
##### Methoden welche auf `Pheromone` aufgerufen werden dürfen.
```
pheromone.getColonyID()
```

- Des Weiteren dürfen die Enums `Surrounding` und `Direction` in der Implementierung der Software-Agenten verwendet werden

## Built With
Dieses Projekt wurde mit den folgenden Frameworks und Tools entwickelt:

- [Java](https://www.java.com/de/) - Die primäre Programmiersprache
- [libGDX](https://libgdx.com/) - Cross-Platform Game Development Framework
- [LWJGL 3](https://www.lwjgl.org/) - Low-Level Java Game Library, die als Desktop-Backend von libGDX verwendet wird
- [Gradle](https://gradle.org/) - Build-Automatisierungs- und Abhängigkeitsverwaltungstool
