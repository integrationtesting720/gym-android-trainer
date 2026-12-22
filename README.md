# Gym MIS Trainer

Native Kotlin and Jetpack Compose trainer onboarding app. The app uses the existing coach endpoints and native outline icons. The dark FORGE theme is generated from the shared CSS at build time.

## Run locally

1. Open `android/` in Android Studio using JDK 17 and install Android SDK Platform 35.
2. Start the backend following `backend/README.md`. Its sample port is 6045.
3. Run the **app** configuration on an emulator. Debug builds use `http://10.0.2.2:6000/` by default. Set `gymDebugApiUrl` to match your backend port, for example 6045.

For a physical device or a different port, pass a reachable base URL with a trailing slash.

```sh
./gradlew :app:assembleDebug -PgymDebugApiUrl=http://YOUR_HOST:6045/
./gradlew :app:assembleRelease -PgymApiUrl=https://YOUR_HOST/
```

Release builds require `gymApiUrl` to connect to a real server. Debug builds permit local HTTP. The app appends `v1/gym/coach/` to the base URL.

## Flow

Register with a name, email and password, verify the OTP, choose specialties and availability, then enter the gym name. The backend currently accepts the development code `123456` and does not send email. The app displays that code in debug builds. Registration expires after five minutes on the server.

The app restores verified sessions and saved onboarding data on launch. The backend currently has no sign-in endpoint for a new device and no resend endpoint. An expired session requires backend support for returning trainer sign-in. Unsaved onboarding selections survive screen rotation within the running process; the server saves them when setup is submitted.

## Checks

```sh
./gradlew :app:testDebugUnitTest :app:assembleDebug
```

The unit tests cover form limits and the four API request and response shapes using a local mock server. Testing against a real backend requires a configured PostgreSQL database and a test registration.

## FORGE theme

The source of truth is [forge-theme/forge-theme.css](../forge-theme/forge-theme.css), with design guidance in [THEME.md](../forge-theme/THEME.md). The `generateForgeTokens` Gradle task reads the CSS `:root` block and generates Kotlin constants and Android launch colors under `app/build/generated/forge/`. It runs before Android compilation and resource processing whenever the CSS changes.

- Edit existing color, spacing, font-size, radius, gradient or motion tokens in the CSS. Rebuild the app to apply the changes.
- The generator supports hex colors and token aliases, pixel sizes, degree skew, a 90-degree two-stop primary gradient, the RGBA glow shadow and durations in seconds or milliseconds with `ease`. Missing tokens, cycles and unsupported values fail generation with an explanation.
- Add new semantic tokens to `app/forge-tokens.gradle.kts` and expose them through `ForgeTheme.kt`. Update `ForgeComponents.kt` when changing component behavior or geometry.
- Native outline icons live in `res/drawable/forge_*.xml` and are registered in `ForgeIcons.kt`. Update these when the SVG sprite changes.
- Barlow font files are bundled in `res/font`; their open font licenses are in `font-licenses/`. Font family changes require updating the bundled fonts and typography mapping.

The app uses the dark theme exclusively. No photo assets or image downloads are needed at runtime.
