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

Development will be divided into milestones. Features and their implementation status will be updated as the project progresses.

### Milestone 1 – Application foundation
- [ ] Establish the application architecture.
- [ ] Implement the main interface.
- [ ] Create the local database.
- [ ] Implement basic navigation.
- [ ] Establish the content provider interface.

### Milestone 2 – TikTok integration
- [ ] Investigate and test available official APIs.
- [ ] Implement public video URL handling.
- [ ] Test the official Embed Player.
- [ ] Investigate TikTok Data Portability.
- [ ] Implement available metadata extraction.
- [ ] Test functionality without a TikTok account.

### Milestone 3 – Recommendation algorithm
- [ ] Implement basic keyword analysis.
- [ ] Implement hashtag analysis.
- [ ] Implement local interest profiles.
- [ ] Implement viewing behavior tracking.
- [ ] Create the first recommendation and ranking system.
- [ ] Add basic content discovery.

### Milestone 4 – Advanced content analysis
- [ ] Implement semantic text analysis.
- [ ] Investigate local machine learning models.
- [ ] Implement topic and niche detection.
- [ ] Investigate audio and visual analysis.
- [ ] Improve recommendation diversity.

### Milestone 5 – Privacy and user experience
- [ ] Implement guest mode.
- [ ] Add recommendation controls.
- [ ] Add interest profile management.
- [ ] Implement optional account and synchronization infrastructure.
- [ ] Improve application performance.

### Milestone 6 – Expansion
- [ ] Improve compatibility across Android devices.
- [ ] Investigate a Linux desktop version.
- [ ] Improve documentation.
- [ ] Prepare public releases.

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
   ./gradlew

##LICENSE

GNU AFFERO GENERAL PUBLIC LICENSE V3
