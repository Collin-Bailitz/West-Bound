# WestBound

**An XML-driven, interactive Western expedition adventure.**

## Overview

WestBound is a browser-based, branching narrative adventure inspired by classic Oregon Trail-style games. Players embark on an expedition westward, making decisions that influence their journey, determine which scenes they encounter, and ultimately lead them to different endings.

The application uses XML to store story content and location information, while Java handles gameplay logic, player progression, and account management. The application is built using Jakarta Servlets and JavaServer Pages (JSP), with Apache Tomcat serving as the web application container.

Players can create accounts, log in, save their progress, revisit previously discovered endings, and explore supplementary information about the journey.

## Features

- **Branching Storyline:** Make decisions that determine the direction and outcome of the expedition.
- **Multiple Endings:** Discover different endings based on the decisions made throughout the journey.
- **Player Accounts:** Register and log in to maintain individual player profiles.
- **Remember Me:** Return to the application using a persistent login cookie.
- **Progress Persistence:** Retain previously discovered endings between visits.
- **Session Management:** Maintain individual gameplay sessions for each player.
- **XML Validation:** Validate story data and references to prevent invalid scenes, choices, and locations.

## Technology Stack

| Technology | Purpose |
|---|---|
| Java 21 | Application logic and data models |
| Jakarta Servlets | Request processing and gameplay control |
| JSP | Dynamic webpage generation |
| XML | Story and location data storage |
| Java XML APIs | XML parsing and validation |
| HTML | Page structure and player interactions |
| CSS | Application styling |
| JavaScript | Client-side interface enhancements, where applicable |
| Apache Tomcat 10.1 | Web application hosting |
| Maven | Dependency management and project building |
| Jakarta EE 10 APIs | Servlet and JSP interfaces |

## Application Architecture

WestBound follows a Model–View–Controller (MVC)-style architecture.

### Model

The model classes represent the application's data and gameplay state.

- `Scene.java`: Represents individual story scenes, including narrative content, available choices, and ending information.
- `Choice.java`: Represents a player's available decisions and their destination scenes.
- `Location.java`: Represents locations within the expedition.
- `Player.java`: Sets up a player account.
- `GameState.java`: Tracks an individual player's current progress, decisions, and journey history.

### Service
The service classes are responsible for handling the application's business logic and data operations.
- `PlayerService.java`: Manipulates player data upon login/logout.
- `GameService.java`: Handles narrative traversal.
- `StoryService.java`: Loads and validates story.xml.

### View

JSP pages handle the presentation of information to the player.

- `index.jsp`: Application landing page and introduction.
- `game.jsp`: Displays the current scene and available choices.
- `ending.jsp`: Displays the outcome of a completed journey.
- `guide.jsp`: Displays information about the story's locations.
- `summary.jsp`: Displays the player's journey history.
- `error.jsp`: Displays application error messages.

### Controller

- `GameServlet.java`: Processes player requests, validates submitted choices, manages gameplay progression, and determines which JSP page should be displayed.
- `LoginServlet.java`: Processes player login and logout. Validates credentials and manages cookies.


## Project Structure

The application follows a Maven web application structure.

```text
WestBound/
├── src/
│   └── main/
│       ├── java/
│       │   └── com/westbound/westbound/
│       │       ├── controller/
│       │       ├── model/
│       │       └── service/
│       ├── resources/
│       │   ├── story.xml
            ├── story.dtd
            ├── locations.xsd
            ├── story.xsd
            ├── trail-guide.xsl
│       │   └── locations.xml
            
│       └── webapp/
│           ├── index.jsp
│           ├── login.jsp
│           ├── css/
│           │   └── style.css
│           └── WEB-INF/
│               ├── web.xml
│               └── views/
│                   └── error.jsp
                    ├── ending.jsp
                    ├── game.jsp
├── pom.xml
├── data
    ├── players.xml
└── README.md
```



## Prerequisites

Before running WestBound, ensure the following software is installed:

- Java Development Kit (JDK) 21.
- Apache Tomcat 10.1.
- Apache Maven (if building outside IntelliJ IDEA).
- IntelliJ IDEA Ultimate or another Java IDE with Jakarta EE and Maven support.

Verify the Java and Maven installations:

```bash
java -version
mvn -version
```

## Installation and Execution

### 1. Clone the Repository

Clone the project from GitHub:

```bash
git clone <REPOSITORY_URL>
```

Navigate into the project directory:

```bash
cd WestBound
```

### 2. Configure the Project

Open the project in IntelliJ IDEA.

Allow Maven to import the dependencies defined in `pom.xml`.

Verify the following configuration:

- Project SDK is set to JDK 21.
- The project uses Maven for dependency management.
- The application is configured as a WAR artifact.
- Apache Tomcat 10.1 is configured as the application server.

### 3. Configure Apache Tomcat

In IntelliJ IDEA:

1. Open **Run → Edit Configurations**.
2. Add a new **Tomcat Server → Local** configuration.
3. Select the installed Tomcat 10.1 server.
4. Open the Deployment tab.
5. Add the WestBound WAR exploded artifact.
6. Set the application context path to `/westbound`.
7. Apply the configuration.

### 4. Build and Run

Build the application using Maven:

```bash
mvn clean package
```

Alternatively, build the WAR artifact through IntelliJ IDEA.

Start the Tomcat server using the configured run configuration.

Once the server has started, access the application through:

```text
http://localhost:8080/westbound/
```
*Note: The URL assumes Tomcat is running on port 8080 and the application context path is `/westbound`. Adjust these values if your configuration differs.*

### 4.a Player Login

The login system within this application runs off of Westbound/data/players.xml. To log in, use one of the username/password attribute pairs or make your own in the file. 



## Player Accounts and Data Persistence

WestBound supports individual player accounts and persistent player information through cookies.

Player functionality includes:

- Account registration.
- Player login and logout.
- Remember Me functionality using persistent cookies.
- Tracking previously discovered endings.
- Returning-player recognition.

The application uses HTTP sessions to maintain temporary gameplay state during an active session.

Persistent player information is stored separately from the application's story XML files.

**Player Data Storage**

- Player data file: `Westbound/data/players.xml`

The player data file should be maintained separately from the application's shared story resources.

## XML Story Data

The narrative is stored in `story.xml`, while supplementary location information is maintained in `locations.xml`.

### Story XML

The story file contains individual scenes and their available choices.

Each scene includes:

- A unique scene identifier.
- A title.
- A narrative description.
- Available choices.
- A destination scene for each choice.
- A required location reference.
- Ending information, where applicable.

### Location XML

The location file stores information about places referenced throughout the narrative.

Each location includes:

- A unique location identifier.
- A location name.
- A description.

### XML Validation

The application validates story data when loading the XML resources.

Validation includes checking for:

- Duplicate identifiers.
- Missing destination scenes.
- Invalid location references.
- Invalid starting scenes.
- Malformed or incomplete XML.
- Incorrectly configured ending scenes.

This helps prevent invalid story data from interfering with gameplay.

## Testing

The application should be tested across the following areas.

### Gameplay Testing

- Verify that the opening scene displays correctly.
- Confirm that choices lead to their intended destinations.
- Verify that all intended endings are reachable.
- Confirm that restarting resets the current journey.

### Account Testing

- Verify account registration and login.
- Confirm that logout terminates the authenticated session.
- Test Remember Me cookie functionality.
- Verify that returning players retain their previously discovered endings.

### Data and Integration Testing

- Verify that XML resources load correctly.
- Test invalid scene and location references.
- Confirm that player data is saved and retrieved correctly.
- Verify that separate players maintain independent progress.
- Test the interaction between Java services, Servlets, JSP pages, and XML resources.

## Known Limitations

trail-guide.xml, which tracks players' progress in locations and endings, is functional, but is not viewable at runtime. Additionally, we did not have time to implement the party form and system.

Player data is currently stored in resources/players.xml. Use one pair of the username/password values (or write your own to "log in" to the application).

## Contributors

- Simone Roberts
- Collin Bailitz


