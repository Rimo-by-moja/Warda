(This was revised by me, all this was made by **AI**)

# Warda

**An unofficial, FOSS, privacy-focused TikTok client built with Kotlin and Jetpack Compose.**

Warda aims to provide an alternative way of browsing TikTok content, with an emphasis on user privacy, local data processing and independent recommendations.

Unlike TikTok's official application, Warda aims to use its own recommendation algorithm, allowing users to have more control over the content they consume and being able to still enjoy content without being submissive to big techs.

Warda is designed to work without requiring a TikTok account. Connecting a TikTok account, where supported, will be optional.

> Warda is an independent project and is not affiliated with, endorsed by or officially associated with TikTok or ByteDance.
> (pretty much f them tbh)

## Architecture and Functioning

Warda is organized into four major components:

### 1. The Interface

The user interface is built with **Kotlin and Jetpack Compose**.

Its responsibilities include:
- Displaying the video feed.
- Handling navigation and user interactions.
- Managing user preferences and settings.
- Communicating with the recommendation algorithm.
- See what info has the algorithm from you.

The interface is designed to remain independent from the underlying recommendation algorithm and content providers.

### 2. The Algorithm

One of Warda's main objectives is to implement an independent recommendation algorithm that doesn't depend on TikTok's bullshit.

Warda aims to analyze available content and user interactions locally to generate personalized recommendations.

Depending on the available information, the algorithm may analyze:
- Video descriptions and keywords.
- Hashtags and topics.
- Video transcripts and subtitles.
- Comments and their content.
- Creator information.
- Audio and visual characteristics.
- Viewing duration, likes, saves and skips.
- User interests and previous interactions.

The algorithm will use this information to build a local interest profile and rank content according to the user's preferences.

The goal is to have more control over recommendations, encourage content discovery and being able to enjoy videos without giving your info to Israel and China.

### 3. Content Providers & Integrations

This component handles communication with external services and content sources.

It is responsible for retrieving available content, processing metadata and making it accessible to the rest of the application.

Potential integrations include:
- TikTok's official APIs.
- TikTok's official Embed Player.
- TikTok data exports and portability tools.
- Other compatible content sources in the future.

All APIs used are:
- i am not really sure tbhww

Warda aims to support users without a TikTok account, although some integrations and features may require TikTok authorization.

**Important:** Available functionality depends on the APIs and services that TikTok officially exposes and permits third-party applications to use. Warda does not assume unrestricted access to TikTok's internal recommendation system or private endpoints. Age-restricted videos aren't possible to see because of TikTok's API restrictions.

### 4. Version Checker

The version checker is responsible for checking whether a newer version of Warda is available.

It will allow users to stay informed about new releases, improvements, security fixes and other updates even when the app was builded from source.

The implementation and update distribution method will depend on the target platform and release infrastructure.

## Privacy

Privacy is one of Warda's main design principles.

The project aims to follow these principles:

- **Local-first:** The recommendation algorithm and interest profile should operate locally whenever possible.
- **No mandatory TikTok account:** Basic functionality should not require users to register with TikTok.
- **No mandatory Warda account:** Basic local functionality should not require a separate account.
- **User control:** Users should be able to inspect and manage their interests and recommendation preferences while knowing what info is being compiled from them.

Optional online services and synchronization features may be introduced in the future without making them mandatory for basic use.

## Roadmap

Warda's development is divided into milestones. Each milestone focuses on a specific part of the application and builds upon the previous ones.

The roadmap may change as development progresses and as the availability and limitations of external APIs become clearer.

### Milestone 0 – Research and feasibility

**Goal:** Validate the technical feasibility of Warda before committing to the full implementation.

- [ ] Investigate TikTok's official APIs and developer requirements.
- [ ] Review the terms and restrictions applicable to Warda's intended functionality.
- [ ] Investigate TikTok Data Portability API eligibility and approval requirements.
- [ ] Test TikTok oEmbed with publicly accessible video URLs.
- [ ] Test the official TikTok Embed Player.
- [ ] Verify whether video playback works without a TikTok account.
- [ ] Investigate available metadata and playback event information.
- [ ] Document API limitations, quotas and authorization requirements.
- [ ] Identify which features can work without TikTok authorization.
- [ ] Define the initial technical architecture and dependencies.

**Completion criteria:** A working proof of concept demonstrating which TikTok-related features can realistically be implemented and under what conditions.

### Milestone 1 – Application foundation

**Goal:** Establish a stable and modular application architecture.

- [ ] Set up the Kotlin and Jetpack Compose project.
- [ ] Establish the application architecture and module structure.
- [ ] Implement the main application interface.
- [ ] Implement basic navigation.
- [ ] Set up dependency injection and application configuration.
- [ ] Create the local database using Room and SQLite.
- [ ] Define the main data models and database relationships.
- [ ] Establish the content provider interface.
- [ ] Separate the user interface, content providers and recommendation engine.
- [ ] Set up basic logging and error handling.
- [ ] Configure the GitHub repository and basic CI workflows.

**Completion criteria:** The application launches, navigation works, local data can be stored and retrieved, and the main components can communicate through defined interfaces.

### Milestone 2 – Guest mode and basic content playback

**Goal:** Make Warda usable without requiring a TikTok account or a Warda account.

- [ ] Implement guest mode.
- [ ] Create a local guest profile.
- [ ] Implement public TikTok URL handling.
- [ ] Add support for sharing TikTok URLs with Warda.
- [ ] Implement TikTok oEmbed integration where supported.
- [ ] Integrate the official TikTok Embed Player.
- [ ] Implement basic video playback controls.
- [ ] Capture available playback events.
- [ ] Handle unavailable, deleted, private and restricted videos.
- [ ] Test playback on different Android devices.
- [ ] Test all guest functionality without a TikTok login.

**Completion criteria:** A guest can launch Warda, submit or share a supported public TikTok URL and watch the video without registering for either service.

### Milestone 3 – Content ingestion and metadata processing

**Goal:** Establish a reliable system for collecting, processing and storing available content information.

- [ ] Implement the content provider system.
- [ ] Define a standardized video metadata model.
- [ ] Extract available video descriptions and captions.
- [ ] Extract hashtags and other available metadata.
- [ ] Store creator information where available and permitted.
- [ ] Store video identifiers and source information.
- [ ] Implement metadata normalization and validation.
- [ ] Implement local content indexing.
- [ ] Investigate and implement authorized TikTok Data Portability imports, subject to approval.
- [ ] Handle missing, duplicated and outdated metadata.
- [ ] Implement synchronization and update handling where supported.
- [ ] Establish appropriate API rate-limit and error handling.

**Completion criteria:** Warda can collect, normalize, index and retrieve video information from its supported content sources.

### Milestone 4 – Core recommendation algorithm

**Goal:** Implement the first functional version of Warda's independent recommendation system.

- [ ] Implement basic keyword extraction and analysis.
- [ ] Implement hashtag analysis.
- [ ] Create local user interest profiles.
- [ ] Implement viewing behavior tracking.
- [ ] Track viewing duration and completion rate.
- [ ] Track likes, saves, skips and other feedback.
- [ ] Implement positive and negative preference weighting.
- [ ] Build the first content relevance scoring system.
- [ ] Implement the initial recommendation ranking system.
- [ ] Add basic content discovery from available sources.
- [ ] Implement basic recommendation diversity.
- [ ] Test and evaluate recommendations using synthetic and collected datasets.

**Completion criteria:** Warda can build a local interest profile and generate a personalized, independently ranked feed using available content and user interactions.

### Milestone 5 – Advanced content analysis and personalization

**Goal:** Improve the recommendation system through more sophisticated content analysis.

- [ ] Investigate and implement local text embeddings.
- [ ] Implement semantic text analysis.
- [ ] Investigate local machine learning models.
- [ ] Implement topic extraction and classification.
- [ ] Implement semantic topic clustering.
- [ ] Implement niche detection and topic rarity estimation.
- [ ] Investigate audio transcription and sound analysis.
- [ ] Investigate OCR and visual content analysis.
- [ ] Implement comment analysis where data is legitimately available.
- [ ] Improve creator and content affinity analysis.
- [ ] Implement novelty and exploration mechanisms.
- [ ] Improve recommendation diversity and reduce repetitive recommendations.
- [ ] Optimize local processing and memory consumption.

**Completion criteria:** The recommendation system can understand more than simple keywords, identify related and niche interests, and provide more varied and relevant recommendations.

### Milestone 6 – Privacy, account system and user controls

**Goal:** Give users control over their data, interests and recommendation behavior.

- [ ] Implement interest profile visualization.
- [ ] Allow users to inspect their inferred interests.
- [ ] Allow users to modify and remove interests.
- [ ] Implement creator and topic filtering.
- [ ] Implement recommendation controls and personalization settings.
- [ ] Add options to reset or delete local user data.
- [ ] Review local data storage and security.
- [ ] Implement optional Warda accounts.
- [ ] Investigate and integrate Supabase Auth.
- [ ] Implement optional cloud synchronization.
- [ ] Synchronize preferences and saved content across devices.
- [ ] Ensure guest functionality remains available without registration.
- [ ] Ensure the recommendation algorithm continues working independently of cloud services.

**Completion criteria:** Users can manage their recommendation profile and choose whether to use Warda's optional online account and synchronization features.

### Milestone 7 – Optimization, release and platform expansion

**Goal:** Prepare Warda for public distribution and additional platforms.

- [ ] Improve application performance and memory efficiency.
- [ ] Optimize battery and network consumption.
- [ ] Improve compatibility across Android devices and screen sizes.
- [ ] Improve accessibility and user experience.
- [ ] Implement application version checking.
- [ ] Establish the release and update distribution process.
- [ ] Configure automated builds and tests through GitHub Actions.
- [ ] Prepare signed Android releases.
- [ ] Improve project documentation.
- [ ] Prepare contribution guidelines.
- [ ] Investigate a Linux desktop version using shared application logic.
- [ ] Implement and test the Linux desktop interface.
- [ ] Investigate Linux video playback compatibility.
- [ ] Prepare Linux distribution packages.

**Completion criteria:** Warda has a stable public Android release, documented installation and build instructions, and an established foundation for Linux development.

## Building Warda

### Requirements

- Android Studio.
- A compatible JDK.
- Android SDK and build tools required by the project.
- Git.

### Instructions

1. Clone the repository:

   ```bash
   git clone https://github.com/Rimo-by-moja/Warda.git
   ```

2. Enter the project directory:

   ```bash
   cd Warda
   ```

3. Open the project in Android Studio and allow Gradle to synchronize.

4. Build the debug version:

   ```bash
   ./gradlew assembleDebug
   ```

   The APK is written to `app/build/outputs/apk/debug/`. Unit tests run with `./gradlew test`.

## LICENSE

GNU AFFERO GENERAL PUBLIC LICENSE V3
