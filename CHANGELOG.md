# Changelog

All notable changes to RideConnectX. Format: Keep a Changelog. Versions follow the release tag.

## 1.0.10-tester (versionCode 13)

- Fixed: link dying silently, calls from some dialers ignored, SOS sheet lost on rotation, Disconnect being undone.
- Bank and code texts keep only the sender name. Four unused permissions removed.
- Kept rides come back after signing in again. Safer Delete local data and sign-out.
- Home: four equal tiles. Settings: separate cards. Buttons side by side. "Extra alerts".
- Custom reminder distance. Consent before an alert app is switched on.
- Sign out all other phones (needs the new Firestore rules to be published).
- Large-font and landscape layout fixes.

## [1.0.9-tester] - 2026-11-27 (testers only)

### Changed
- Settings: new order (Profile, My scooter, Service, Alerts, Appearance, Permissions, Privacy, Help, Diagnostics), each group in its own card. New pages for Profile, My scooter, Service, Alerts on your scooter, Privacy and terms, and Help and about.
- Home: four tiles (Odo meter, Fuel, Trip A, Trip B). The Service page opens from Settings.
- Appearance: one live preview. Calm blue is the default palette for new installs.
- Bottom buttons sit side by side on Profile and My scooter.

### Fixed
- Before: the first tap on a button could be ignored while a page slid in. Now: taps always count.
- Before: Appearance jumped to the top and closed Advanced when you changed a switch. Now: it stays where you are.
- Before: Edit profile would not save without a nickname. Now: the nickname is optional.
- Before: a guest saw "Sign out" on Profile. Now: "Sign in".
- Before: Back from Welcome closed the app. Now: asks to press again.
- Before: stale odometer error on Add service record. Now: it clears.
- The sign-in page has a Back arrow.
- A fresh install starts faster (baseline profile).

### Known limits
- Not yet checked on a real phone: the page-change lag report, and the Sign out and Forget sheets.

## [1.0.7-tester] - 2026-11-25 (testers only)

### Changed
- First open is now Welcome, Start, Home (guest "Rider"); an optional "Sign in" link is on the Welcome page.
- Notifications: calls, missed calls, SMS, WhatsApp and Telegram are Important and on by default; Social and Calendar are Medium and off; everything else is ignored. Settings has an auto-filled "Alert apps" list. History clears every day.
- Code and bank texts show only the sender name on the cluster and in history; the text is never sent or stored.
- Samsung dialer and messages are recognised. Permissions use the normal Android pop-ups. Auto-connect is always on.
- Landscape screens are centred, including on phones with 3-button navigation. Privacy text updated.

## [1.0.6-tester] - 2026-11-06 (testers only, diagnostic build)

### Improved
- The ride log now records when the dialer posts and removes a call notification, and how long the Maps reader was down while the scooter link was up. This is to find why the call alert on the cluster stops after about 3 seconds on Android 17.

### Known limits
- No behaviour change yet. The call alert stopping after 3 seconds is not fixed in this build.

## [1.0.5-tester] - 2026-10-31 (testers only)

### Fixed
- Maps reader: the app now asks the system to reconnect the reader every minute while it is down and the Bluetooth service runs. This may not be enough on Xiaomi HyperOS, where the cleaner kills the app.
- A turn with no distance is sent at once with the metres blank, not held for 3 seconds.
- The same turn keeps its metres when Maps drops them while stopped at a signal (Android 16 and 17).

### Improved
- Slow phones: old Maps posts, GPS ticks and turns no longer queue behind each other; only the newest is worked on, so the cluster should not fall behind.

### Known limits
- Not yet proven on a real phone or the scooter. Maps gives no metres at the start of a route while standing still, so that first turn shows no metres until the rider moves.

## [1.0.4-tester] - 2026-10-30 (testers only)

### Fixed
- Maps turn reading: a road name that starts with "toward" or "onto" is no longer read as a turn; a turn with no distance no longer keeps the old turn; a frozen arrival time is fixed when Maps sends no clock.
- When the notification reader disconnects, the relay stops safely behind the queued frames.
- Bluetooth: the app no longer crashes if Bluetooth permission is taken away while it runs.

### Improved
- The ETA tile on the Navigation screen shows the arrival time ("8:48 pm") on Android 16 and 17, where Maps gives no minutes.
- Fewer slow lookups on the main thread for calls; the Maps-off card timer stops when the app is in the background; call and message log lines are written off the main thread.
- More unit tests, including real Android 17 Maps messages.

### Known limits
- Not yet proven on the scooter: the arrival clock on the cluster at a minute change, and the new Bluetooth guards.

## [1.0.3-tester] - 2026-10-29 (testers only)

### Fixed
- Google Maps turns on Android 11 and 12: an empty distance title is accepted (unknown distance, never a fake "0 m").
- Android 16 Maps: the hidden space between number and unit ("1.4 km") no longer breaks the distance reading.
- Road names such as "Left Bank Rd" can no longer be read as a turn.
- Maps icon work moved off the main thread; icon loaded once.
- Ride log is safe for several threads and loses nothing on a crash.

### Improved
- Navigation relay: 500 ms GPS tick, skips unchanged ticks, ETA clock worked out once per turn.
- Smoother screens: idle animations stop when not shown, sign-in background drawn once, stable list keys, statistics redraws only the live card.
- Real Maps 26.42 notifications are now unit tests.

### Known limits
- Xiaomi "no turns" still needs a ride log from the phone.
- Small known risks for 1.0.4: a road name that starts with "toward", a late frame after the reader disconnects, a frozen ETA when Maps sends no clock.

## [1.0.2-tester] - 2026-10-27 (testers only)

### Added
- Navigation page: "Turn on Google Maps notifications" card with a button, shown after a failed navigation start.
- Notification-reader watchdog: if a phone stops the reader, the app asks Android to restart it.
- Ride log notes when Google changes the Maps notification layout.

### Fixed
- No fake "0 m" at the start of a route on phones without Samsung's extra distance field.
- Road alerts ("Accident-prone area ...") are no longer read as turns.
- Maps can be found on Android 11+ (package visibility).

### Known limits
- Not yet proven on a phone: the watchdog on Xiaomi, and the blank turn-distance field on a real dashboard.

## [1.0.1-tester] - 2026-10-22 (testers only)

### Added
- V-Strom / Gixxer family dashboards (BM01): connect, navigation, calls, messages, ride stats.
- Navigation page: "Allow background run" pop-up (once, after install) and a reminder while it is off.
- Connection details in About > Information.

### Fixed
- Remaining distance on Android 16 Google Maps: always the real km, counted down between Maps updates; no blank box.
- Next-turn metres keep counting with the screen off; no jumps back up.
- Calls on Samsung phones: a ringing call is no longer mistaken for an answered one.
- Arrival time read from "Arrive 5:17 pm".
- Faster reconnect when a motorcycle dashboard does not answer.

### Known limits
- Not yet proven on a ride with this build: screen-off metres, reconnect, the Samsung background page.

## [1.0.0-tester] - 2026-10 (testers only)

### Added
- Report a problem button, tester guide.

## [1.0.0] - 2026-10 (first public release)

### Added
- Live GPS rides: real-time distance, speed, average and max from the phone's GPS,
  route map, Keep / Delete for every ride, 30-day auto-delete, cloud copy of up to
  10 kept rides when signed in. GPS saver wakes at once when the phone moves.
- Email-link sign-in: get a one-tap sign-in link by email (link lives 10 minutes,
  60 s before you can ask again, 5 requests per 24 hours per phone).
- Recent sign-ins on the Profile page.

### Changed
- One app for everyone: the separate test build is gone.
- Pairing scan lists every supported dashboard, not only the first model.
- Service screen cleaned up; kilometres now follow the rides you really rode.
- Deleting a ride asks first.
- Release APK is signed with the project's own release key. Phones that had an
  earlier test build update in place and keep their data (APK Signature Scheme v3
  key rotation).

### Known limits
- UNPROVEN on a real ride with this build: GPS rides, email-link sign-in on a real
  phone, the new pairing scan.
- UNPROVEN: dashboards other than the tested 125 cc scooter; roundabout exit codes.
- Calls and messages on the dashboard: confirmed on a real bike.
- After installing 1.0.0, older test builds signed with the old debug key cannot be
  installed over it any more (Android blocks the key going back).
- Unofficial: not made by, or connected with, any vehicle manufacturer.

## [0.9.0-beta] - 2026-10 (draft, never published)

### What the app does
RideConnectX shows Google Maps turn-by-turn directions on the instrument cluster of a
125 cc scooter over Bluetooth Low Energy. It reads the Maps navigation notification
and sends the cluster the matching turn arrow and distance. It also shows phone battery
and signal, calls and messages, keeps a ride history, service reminders and safety
settings, and has an optional sign-in with a cloud profile.

### Added
- Calls and messages on the cluster.
- Notifications page, colour mixes, Glow background, Back as Home.
- Fork-in-road turn codes (ramp left, ramp right).
- Signal indicator rule for 5G.
- Motion and glass effects across the screens.
- Release build: version from the release tag, signed with the owner's own key,
  Play Integrity App Check.

### Changed
- Firebase is optional at build time; the app runs without it (no sign-in, no cloud profile).
- Release builds strip debug logging.

### Known limits
- UNPROVEN: models other than the tested 125 cc scooter.
- UNPROVEN: roundabout exit codes on real rides.
- UNPROVEN: automatic reconnect and live remaining distance (need a ride re-test).
- Calls and messages on the cluster: confirmed on a real bike.
- The signed release build has not been tested on a real phone yet.
- Unofficial: not made by, or connected with, any vehicle manufacturer.
