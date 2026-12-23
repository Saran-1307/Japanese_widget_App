<div align="center">

# Japanese Vocabulary Widget

**A lightweight Android vocabulary companion for Japanese learners.**

Review Japanese vocabulary at a glance with a focused Android widget experience.

[![Platform](https://img.shields.io/badge/Platform-Android-3DDC84?logo=android&logoColor=white)](https://developer.android.com/)
[![Language](https://img.shields.io/badge/Language-Kotlin-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![UI](https://img.shields.io/badge/UI-XML%20Views-4285F4?logo=android&logoColor=white)](https://developer.android.com/develop/ui/views)
[![Database](https://img.shields.io/badge/Storage-SQLite-003B57?logo=sqlite&logoColor=white)](https://www.sqlite.org/)
[![JLPT](https://img.shields.io/badge/Learning-JLPT%20N5--N2-2563EB)](https://www.jlpt.jp/)

[Repository](https://github.com/Saran-1307/Japanese_widget_App) · [Report a Bug](https://github.com/Saran-1307/Japanese_widget_App/issues) · [Request a Feature](https://github.com/Saran-1307/Japanese_widget_App/issues)

</div>

---

## Table of Contents

- [Overview](#overview)
- [Project Goals](#project-goals)
- [Features](#features)
- [Interface Design](#interface-design)
- [Vocabulary Data Format](#vocabulary-data-format)
- [Technology Stack](#technology-stack)
- [Architecture and Workflow](#architecture-and-workflow)
- [Getting Started](#getting-started)
- [Project Structure](#project-structure)
- [Configuration](#configuration)
- [Roadmap](#roadmap)
- [Testing](#testing)
- [Contributing](#contributing)
- [Security and Privacy](#security-and-privacy)
- [License](#license)
- [Author](#author)

## Overview

**Japanese Vocabulary Widget** is an Android application project built to make Japanese vocabulary revision easier to access throughout the day. It is designed around a compact widget experience that presents a Japanese word, its pronunciation and its English meaning in a consistent, glanceable layout.

The project uses **Kotlin**, **Android XML Views** and **SQLite**. Its visual direction is called **Midnight Aurora**, using a dark navy appearance with subtle cyan and violet accents.

The vocabulary content is intended to support JLPT learning levels from **N5 to N2**.

> **Implementation note:** This README distinguishes the confirmed project stack and design direction from features that still need implementation verification. Update the feature status and technical placeholders as the codebase evolves.

## Project Goals

- Make Japanese vocabulary revision convenient during everyday phone use.
- Present kanji, kana reading, romaji and English meaning in a clear hierarchy.
- Organise vocabulary by JLPT level and category.
- Provide a focused review experience without requiring learners to navigate a large study interface.
- Keep the Android implementation maintainable and straightforward to extend.

## Features

The following describes the intended product scope. Confirm each item against the current build before marking it as implemented.

| Feature | Description | Status |
|---|---|---|
| Vocabulary widget | Compact Android widget for displaying a vocabulary item | Verify |
| Japanese word display | Shows the vocabulary written form, including kanji where applicable | Verify |
| Reading and romaji | Shows pronunciation support | Verify |
| English meaning | Displays the word's English meaning | Verify |
| JLPT vocabulary sets | Organises words by N5, N4, N3 and N2 | In progress / verify |
| Vocabulary categories | Groups words into useful categories | Verify |
| Known / Again review | Intended actions for recalling or revisiting a word | Planned / verify |
| Review statistics | Intended due/review counts | Planned / verify |
| Countdown display | Intended time-based widget element | Planned / verify |

Change the status labels to match the actual release. Remove any feature that is not part of the project.

## Interface Design

This README intentionally uses documentation and diagrams rather than embedded screenshots. The interface is documented through its layout and design principles below.


The approved visual direction is a wide, rounded **4 × 1** widget with a dark **Midnight Aurora** theme.

### Layout

1. **Left section:** Japanese kanji or vocabulary form, with a JLPT level indicator.
2. **Centre section:** Hiragana/Katakana reading and romaji.
3. **Right section:** English meaning.
4. **Review information:** Space for review counts, a countdown and Known/Again actions where implemented.

### Design principles

- **Glanceable:** Important vocabulary information should be readable quickly.
- **Consistent:** The Japanese word, reading and meaning retain their intended positions.
- **Minimal:** Avoid unnecessary controls and visual clutter.
- **Distinctive:** Dark navy surfaces with subtle cyan/violet glass-inspired accents.
- **Practical:** Keep frequently used review actions accessible.

## Vocabulary Data Format

A vocabulary entry is designed around the following fields:

| Field | Description | Example |
|---|---|---|
| Japanese | Kanji or vocabulary form | 図書館 |
| Reading | Hiragana/Katakana pronunciation | としょかん |
| Romaji | Latin transliteration | toshokan |
| Meaning | English meaning | Library |
| JLPT level | JLPT level | N4 |
| Category | Vocabulary category | Places |
| Emoji | Optional visual cue | 📚 |

### CSV example

```csv
Japanese,Reading,Romaji,Meaning,JLPT Level,Category,Emoji
図書館,としょかん,toshokan,Library,N4,Places,📚
```

Confirm the exact column names and import format against the app's vocabulary loader before using this as a production data file.

## Technology Stack

| Component | Technology |
|---|---|
| Platform | Android |
| Programming language | Kotlin |
| UI toolkit | Android XML Views |
| Local database | SQLite |
| Build system | Gradle |
| Build configuration | Kotlin DSL (`.gradle.kts`) |

### Android configuration

The exact SDK configuration should be read from `app/build.gradle.kts` in the repository.

| Setting | Value |
|---|---|
| `minSdk` | TODO: confirm from Gradle configuration |
| `targetSdk` | TODO: confirm from Gradle configuration |
| `compileSdk` | TODO: confirm from Gradle configuration |
| JDK version | TODO: confirm required project version |
| Package / namespace | TODO: confirm from Gradle configuration |

### Dependencies

Add the actual dependencies from the app-level Gradle file here. Do not list libraries that are not used by the project.

| Dependency | Purpose |
|---|---|
| TODO | TODO |

## Architecture and Workflow

The high-level learning workflow is shown below. It represents the intended user experience; adjust it if the implemented app follows a different flow.

```mermaid
flowchart TD
    A[Launch application] --> B[Load vocabulary]
    B --> C[Read Japanese word]
    C --> D[Review kana and romaji]
    D --> E[Recall English meaning]
    E --> F{Know the word?}
    F -->|Yes| G[Mark Known]
    F -->|Not yet| H[Mark Again]
    G --> I[Update review state]
    H --> I
    I --> J[Continue learning]
```

### Data flow

```mermaid
flowchart LR
    A[Vocabulary data] --> B[Application logic]
    B <--> C[(SQLite database)]
    B --> D[Widget display]
    D --> E[User review action]
    E --> B
```

This is a conceptual overview, not a claim that every component or data flow has already been implemented. Update it to reflect the actual source-code architecture.

## Getting Started

### Prerequisites

- Git
- Android Studio or another compatible Android development environment
- Android SDK versions required by the project
- JDK version compatible with the project's Gradle configuration
- Android device or emulator

### 1. Clone the repository

```bash
git clone https://github.com/Saran-1307/Japanese_widget_App.git
```

### 2. Open the project

```bash
cd Japanese_widget_App
```

Open the project root in Android Studio, then allow Gradle to sync and download the required dependencies.

### 3. Run the application

1. Connect an Android device with USB debugging enabled, or start an emulator.
2. Select the application run configuration.
3. Build and run the project.

### 4. Build a debug APK

On Windows:

```bash
gradlew.bat assembleDebug
```

On macOS/Linux:

```bash
./gradlew assembleDebug
```

The debug APK is normally generated at:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## Project Structure

The exact source tree has not yet been documented. The following is a guide; replace it with the actual folders and package names from the repository.

```text
Japanese_widget_App/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/                 # Kotlin source files
│   │   │   ├── res/
│   │   │   │   ├── layout/           # XML layouts
│   │   │   │   ├── drawable/         # Drawable resources
│   │   │   │   ├── values/           # Themes, colours and strings
│   │   │   │   └── ...
│   │   │   └── AndroidManifest.xml
│   │   └── test/                     # Unit tests, if configured
│   └── build.gradle.kts
├── gradle/
├── build.gradle.kts
├── settings.gradle.kts
├── gradlew
├── gradlew.bat
└── README.md
```

## Configuration

The project-specific configuration below needs confirmation from the repository:

- Application ID / namespace: `TODO`
- Minimum supported Android version: `TODO`
- Target Android version: `TODO`
- Required JDK version: `TODO`
- Vocabulary source/import location: `TODO`
- SQLite database schema and version: `TODO`

Do not add secrets, signing credentials or private configuration values to the repository.

## Roadmap

The roadmap below is a planning checklist. Update it as work is completed.

- [ ] Verify and document the current widget implementation.
- [ ] Finalise the JLPT vocabulary data format.
- [ ] Prepare and validate vocabulary datasets for N5, N4, N3 and N2.
- [ ] Verify SQLite schema, database creation and data persistence.
- [ ] Implement or verify Known/Again review behaviour.
- [ ] Implement or verify review progress tracking.
- [ ] Implement or verify the countdown and refresh behaviour.
- [ ] Add unit tests for vocabulary and review logic.
- [ ] Test widget behaviour across supported Android versions.
- [ ] Publish a versioned GitHub release.

## Repository Insights and Graphs

The following badges and graphs use this repository's GitHub identity.

### Repository badges

<p>
  <img src="https://img.shields.io/github/last-commit/Saran-1307/Japanese_widget_App?label=last%20commit" alt="Last commit">
  <img src="https://img.shields.io/github/issues/Saran-1307/Japanese_widget_App" alt="Open issues">
  <img src="https://img.shields.io/github/stars/Saran-1307/Japanese_widget_App" alt="GitHub stars">
  <img src="https://img.shields.io/github/forks/Saran-1307/Japanese_widget_App" alt="GitHub forks">
</p>

### Commit activity

[![Activity graph](https://github-readme-activity-graph.vercel.app/graph?username=Saran-1307&repo=Japanese_widget_App)](https://github.com/Saran-1307/Japanese_widget_App)

### GitHub language statistics

[![Top languages](https://github-readme-stats.vercel.app/api/top-langs/?username=Saran-1307&layout=compact&theme=transparent)](https://github.com/Saran-1307)

> Graphs and badges are generated by external services and may take time to update. Language statistics reflect GitHub's repository analysis, not a manual technology declaration.

## Testing

Document only test commands and test coverage that are configured in the project.

Potential Gradle commands:

```bash
# Run local unit tests
gradlew.bat test

# Run connected Android instrumentation tests, if configured
gradlew.bat connectedAndroidTest
```

Test coverage and supported Android versions: `TODO: document after verification`.

## Contributing

Suggestions, bug reports and improvements are welcome.

1. Fork the repository.
2. Create a branch:

   ```bash
   git checkout -b feature/your-feature
   ```

3. Make and test your changes.
4. Commit with a descriptive message:

   ```bash
   git commit -m "Add: describe your change"
   ```

5. Push your branch:

   ```bash
   git push origin feature/your-feature
   ```

6. Open a pull request with a clear explanation and screenshots where relevant.

For larger changes, open an issue first to discuss the proposed implementation.

## Security and Privacy

- Never commit API keys, passwords, signing keys or private credentials.
- Do not commit personal information or private user data.
- Keep local machine configuration out of version control.
- Report security concerns privately to the repository maintainer.

## License

**TODO: Choose and add a project license.**

Until a license is added, this repository does not grant blanket permission to copy, modify, redistribute or commercially use the source code. If you intend to publish the project as open source, add the full text of your chosen license in a `LICENSE` file.

## Author

**Saran V**

- GitHub: [@Saran-1307](https://github.com/Saran-1307)
- Repository: [Japanese_widget_App](https://github.com/Saran-1307/Japanese_widget_App)

---

<div align="center">

Made with Kotlin for Japanese vocabulary learning.

</div>
