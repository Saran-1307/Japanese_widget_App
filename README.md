# Japanese Vocabulary Widget

<p align="center">
  <strong>A focused Japanese vocabulary companion for Android.</strong><br>
  Learn and review JLPT vocabulary at a glance, without opening a full study app.
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Platform-Android-3DDC84?logo=android&logoColor=white" alt="Android">
  <img src="https://img.shields.io/badge/Focus-Japanese%20Vocabulary-6C63FF" alt="Japanese vocabulary">
  <img src="https://img.shields.io/badge/Levels-JLPT%20N5--N2-2563EB" alt="JLPT N5 to N2">
  <img src="https://img.shields.io/badge/Status-In%20Development-orange" alt="In development">
</p>

---

## Overview

**Japanese Vocabulary Widget** is an Android project designed to make Japanese vocabulary revision part of your everyday phone experience. It presents a vocabulary item in a compact, glanceable interface so learners can review readings and meanings during short breaks.

The project focuses on a clean, distraction-free experience with a dark **Midnight Aurora** visual direction and a structured vocabulary display.

> Replace this overview with a short product demo or screenshot once you have captured the current build.

## Highlights

- **JLPT-oriented learning:** vocabulary organised around JLPT levels (N5–N2).
- **At-a-glance revision:** displays the Japanese word, reading, romaji and English meaning together.
- **Compact visual layout:** a wide, rounded widget with a three-part information hierarchy.
- **Midnight Aurora theme:** dark navy styling with subtle cyan/violet glass-inspired accents.
- **Review actions:** the approved design includes **Known** and **Again** actions.
- **Progress visibility:** the design reserves space for due/review counts and a countdown.

*Feature note: keep only the bullets above that are implemented in the version you publish. If a feature is still planned, move it to the Roadmap section.*

## Interface

The approved visual direction is a wide, rounded **4 × 1** layout:

1. **Left:** Kanji and JLPT level badge.
2. **Centre:** Hiragana/Katakana reading and romaji.
3. **Right:** English meaning.
4. **Review area:** due/review information and Known/Again actions, where supported by the current implementation.

### Screenshots

Add screenshots from the actual running app here. GitHub supports relative image paths:

```md
![Vocabulary widget screenshot](docs/images/widget-preview.png)
```

Suggested repository structure:

```text
.
├── docs/
│   └── images/
│       ├── widget-preview.png
│       └── app-preview.png
├── app/
├── README.md
└── ...
```

## Vocabulary format

A vocabulary record can be represented with these fields:

| Field | Description | Example |
|---|---|---|
| Japanese | Kanji or vocabulary form | 図書館 |
| Reading | Hiragana/Katakana reading | としょかん |
| Romaji | Latin transliteration | toshokan |
| Meaning | English definition | Library |
| JLPT level | Learning level | N4 |
| Category | Vocabulary category | Places |
| Emoji | Optional visual cue | 📚 |

Example record:

```csv
Japanese,Reading,Romaji,Meaning,JLPT,Category,Emoji
図書館,としょかん,toshokan,Library,N4,Places,📚
```

## User flow

```mermaid
flowchart TD
    A[Open the app] --> B[View vocabulary]
    B --> C[Read kanji and pronunciation]
    C --> D[Recall the meaning]
    D --> E{Do you know the word?}
    E -->|Yes| F[Mark Known]
    E -->|Not yet| G[Mark Again]
    F --> H[Continue reviewing]
    G --> H
    H --> B
```

This diagram describes the intended review experience. Adjust the steps to match the behaviour currently implemented in the app.

## Design principles

- **Readable at a glance:** clear separation between the written form, pronunciation and meaning.
- **Low visual noise:** a restrained dark palette and limited decorative effects.
- **Consistent hierarchy:** vocabulary information stays in the same position.
- **Fast interaction:** review actions should be easy to reach.
- **Study-first experience:** the interface should support frequent, short revision sessions.

## Technology

The project is an Android application. Add or remove technologies below to reflect the actual dependencies and implementation in this repository.

| Area | Technology |
|---|---|
| Platform | Android |
| Build system | Gradle |
| Build configuration | Kotlin DSL (`.gradle.kts`) |

### Confirm before publishing

Fill in the exact technologies used by your current codebase:

- Programming language: `Kotlin / Java / other`
- UI toolkit: `Jetpack Compose / Android Views / other`
- Local storage: `Room / SQLite / DataStore / none`
- Minimum Android version: `API level`
- Target Android version: `API level`

Do not list a library or service here unless it is actually used by the project.

## Getting started

### Prerequisites

- Android Studio or another compatible IDE.
- Android SDK and the SDK platforms required by the project.
- A compatible JDK.
- Git.

### Clone the repository

```bash
git clone https://github.com/<YOUR-USERNAME>/<YOUR-REPOSITORY>.git
cd <YOUR-REPOSITORY>
```

### Open and run

1. Open the cloned project in Android Studio or your compatible Android development environment.
2. Allow Gradle to sync and download the required dependencies.
3. Connect an Android device with USB debugging enabled, or start an Android emulator.
4. Select the app run configuration.
5. Build and run the project.

If you prefer the command line, use the Gradle wrapper included in the repository:

```bash
# Windows
gradlew.bat assembleDebug

# macOS / Linux
./gradlew assembleDebug
```

The generated debug APK is normally located under:

```text
app/build/outputs/apk/debug/
```

## Project structure

The exact structure depends on the implementation. A typical Android Gradle project may look like this:

```text
project-root/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/              # Application source code
│   │   │   ├── res/               # Android resources
│   │   │   └── AndroidManifest.xml
│   │   └── test/                  # Unit tests, if present
│   └── build.gradle.kts
├── gradle/
├── build.gradle.kts
├── settings.gradle.kts
├── gradlew
├── gradlew.bat
└── README.md
```

Update this tree to match the real package and source directories before publishing.

## Roadmap

The following are potential project milestones. Mark an item complete only after it has been implemented and tested.

- [ ] Finalise and document the vocabulary data format.
- [ ] Complete the JLPT vocabulary sets for N5, N4, N3 and N2.
- [ ] Implement and verify the Known/Again review workflow.
- [ ] Persist review progress between app sessions.
- [ ] Add configurable vocabulary refresh behaviour.
- [ ] Add tests for vocabulary loading and review-state handling.
- [ ] Capture screenshots and a short demonstration of the release build.
- [ ] Prepare a tagged GitHub release.

## Quality and project metrics

GitHub can display repository activity and language statistics automatically. These badges use your repository URL, so replace the placeholders with your own account and repository.

<p>
  <img src="https://img.shields.io/github/last-commit/YOUR-USERNAME/YOUR-REPOSITORY?label=last%20commit" alt="Last commit">
  <img src="https://img.shields.io/github/issues/YOUR-USERNAME/YOUR-REPOSITORY" alt="Open issues">
  <img src="https://img.shields.io/github/stars/YOUR-USERNAME/YOUR-REPOSITORY" alt="GitHub stars">
  <img src="https://img.shields.io/github/license/YOUR-USERNAME/YOUR-REPOSITORY" alt="License">
</p>

### Repository activity graph

Replace `YOUR-USERNAME` and `YOUR-REPOSITORY` in the URL:

```md
[![Activity graph](https://github-readme-activity-graph.vercel.app/graph?username=YOUR-USERNAME&repo=YOUR-REPOSITORY)](https://github.com/YOUR-USERNAME/YOUR-REPOSITORY)
```

### Languages graph

```md
[![Top languages](https://github-readme-stats.vercel.app/api/top-langs/?username=YOUR-USERNAME&layout=compact)](https://github.com/YOUR-USERNAME)
```

These are dynamically generated GitHub profile/repository visualisations supplied by third-party services. They may take time to load and are not project performance metrics.

## Testing

Document the tests that are actually available in the repository. For example:

```bash
# Run local unit tests
gradlew.bat test

# Run Android instrumentation tests (if configured)
gradlew.bat connectedAndroidTest
```

Record tested Android versions and devices here as you validate releases.

## Contributing

Contributions, bug reports and suggestions are welcome.

1. Fork the repository.
2. Create a feature branch: `git checkout -b feature/your-feature`.
3. Commit your changes: `git commit -m "Add your feature"`.
4. Push the branch: `git push origin feature/your-feature`.
5. Open a pull request with a clear description and relevant screenshots.

For substantial changes, open an issue first to discuss the proposed approach.

## Security and privacy

Do not commit passwords, API keys, signing keys, private configuration files or personal data. Report security concerns privately to the repository owner rather than posting sensitive exploit details in a public issue.

## License

No license has been specified yet. Until a license is added to the repository, do not assume that others have permission to reuse, modify or distribute the code.

To make the project open source, choose a license, add its text in a `LICENSE` file, and update this section. Only add a license badge after the license is selected.

## Author

SARAN V

- GitHub: [@Saran-1307](https://github.com/Saran-1307)
- Project: [Japanese Vocabulary Widget](https://github.com/Saran-1307/Japanese_widget_App)

---

<p align="center">
  Built to make consistent Japanese vocabulary revision easier, one word at a time.
</p>
