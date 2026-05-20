# iOS Parity Tracker

Goal: make the Android app match `/Users/connerum/rork-river-rocks-resort-app` in behavior, data, navigation, and visual style.

## Source Audit

- [x] Compare Android tab structure against iOS `ContentView`.
- [x] Compare Android theme against iOS `Theme.swift`.
- [x] Compare Android models/view model against iOS models and `ResortViewModel`.
- [x] Compare Android Home, Dining, Bookings, Profile, SafetyLinq screens against SwiftUI views.
- [x] Run Android build before changes to capture baseline failures.

## Shared Data And Behavior

- [x] Replace Android enum/model shapes with iOS-equivalent values where needed.
- [x] Port iOS sample data for accommodations, vehicles, events, restaurant info/menu, meal prep, bracelets, safe zones, user, invoices.
- [x] Add view-model state for selected event/menu/meal categories, vehicle bookings, meal prep orders, and navigation helpers.
- [x] Add cart quantity updates, meal prep order placement, ticket purchase, logout cleanup, and gate auto-close behavior to match iOS.
- [x] Align weather service with iOS Open-Meteo request and field mapping.
- [x] Align PocketBase auth payloads/session behavior enough for login/register/delete account parity.

## App Shell And Styling

- [x] Match tab order/icons/labels: Home, Dining, Bookings, SafetyLinq, Profile.
- [x] Gate SafetyLinq tab behind loading/enabled/unavailable states.
- [x] Port iOS color palette, card backgrounds, grouped page backgrounds, gradients, typography scale, and status/navigation bar treatment.
- [x] Remove Android-only top bars where iOS uses inline navigation or hero headers.

## Screens

- [x] Home: gradient hero, guest/member header, slide-to-open gate, quick actions, horizontal events, iOS weather card.
- [x] Dining: underlined section picker, restaurant header/actions, structured menu sections/subsections, meal prep filters, cart badge.
- [x] Cart: item quantity controls, pickup date/time, tax/total, place-order confirmation.
- [x] Bookings: underlined Stays/Vehicles/Events picker, grouped cards, accommodation/vehicle detail views, live booking/call actions.
- [x] Events: sold-out state, ticket purchase sheet, digital ticket view.
- [x] Profile: iOS-style grouped profile, membership card, stay details, family, bracelets, payment methods, invoices, edit profile, delete account.
- [x] Authentication: full-screen login/register flow matching iOS styling and validation.
- [x] SafetyLinq: unavailable/loading states, segmented Map/Bracelets/Safe Zones, bracelet status bar, safe-zone creation.

## Verification

- [x] Compile Android debug build.
- [x] Fix any compiler/lint/runtime issues found by the build.
- [x] Re-run debug build after fixes.
- [x] Final manual sanity pass against iOS reference screens.

## Follow-up Adjustments

- [x] Increase contrast for home section labels, quick-action card text, event labels, booking cards, and shared card content.
- [x] Fix Slide to Open Gate slider bounds so the thumb reaches the visual end of the track.
- [x] Open stay and vehicle detail sheets fully on first tap instead of stopping at a partial sheet state.
- [x] Replace stay/vehicle placeholder detail art with the iOS property image URLs via Coil image loading.
- [x] Replace the static SafetyLinq drawing with a WebView-backed Leaflet/OpenStreetMap map that renders zones and bracelet markers.
- [x] Rebuild the debug APK after the follow-up fixes.

## Notes

- Baseline build failed before code compilation because `local.properties` pointed at `/opt/android-sdk`; this workspace has the SDK at `/Users/connerum/Library/Android/sdk`.
- `./gradlew :app:assembleDebug` completed successfully after the source updates.
- `./gradlew :app:lintDebug` completed successfully.
- `./gradlew :app:assembleDebug` and `./gradlew :app:lintDebug` completed successfully after the follow-up UI, image, sheet, slider, and SafetyLinq map fixes.
- Tracked Gradle/build cache files were restored after verification; untracked generated intermediates were removed to keep the diff focused on source.
