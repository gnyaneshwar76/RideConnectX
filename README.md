<div align="center">

<img src="brand/rcx_wordmark_transparent.png" alt="RideConnectX" width="420">

### Your ride, on your dashboard. The phone stays in your pocket.

Turn-by-turn directions, call and message alerts and live ride stats on a Bluetooth bike or scooter dashboard.

![Release](https://img.shields.io/github/v/release/gnyaneshwar76/RideConnectX?color=00C2E0)
![Platform](https://img.shields.io/badge/Android-9%2B-2B7FFF.svg)
![Language](https://img.shields.io/badge/Kotlin-Jetpack%20Compose-9B6BFF.svg)
![License](https://img.shields.io/badge/License-MIT-00D9A3.svg)

### [⬇ Download the latest APK](https://github.com/gnyaneshwar76/RideConnectX/releases/latest)

[Why](#why-it-exists) · [Features](#features) · [How it works](#how-it-works) · [Engineering](#engineering-highlights) · [Privacy](#privacy) · [Install](#install) · [Build](#build-it)

</div>

---

<p align="center">
<img src="docs/screenshots/home.png" alt="Home screen with odometer, fuel and trip readings" width="24%">
<img src="docs/screenshots/navigate.png" alt="Navigation screen showing the next turn" width="24%">
<img src="docs/screenshots/home-dark.png" alt="Home screen in dark theme" width="24%">
<img src="docs/screenshots/settings.png" alt="Settings screen" width="24%">
</p>

## Why it exists

Many riders clamp a phone to the handlebar just to follow a map. It takes their eyes off the road, drains the battery and leaves the phone out in sun and rain.

Many two-wheelers already have a small Bluetooth dashboard. **RideConnectX** puts that screen to work: the next turn, who is calling and who sent a message appear where the rider is already looking.

<p align="center"><img src="docs/diagrams/idea.png" alt="Phone notifications and GPS go into RideConnectX, which sends turns and alerts to the dashboard" width="760"></p>

## Features

| | What the rider gets |
|---|---|
| 🧭 **Navigation** | The next turn and distance from Google Maps, drawn on the dashboard: straight, left, right, slight turns, U-turns, forks, roundabouts and arrival. |
| 📞 **Calls** | The caller's name flashes on the dashboard while the phone rings. |
| 💬 **Messages** | The sender's name for SMS and chat apps, with missed-call and unread counts. |
| 🎚️ **Alert control** | Important apps are on by default. Every other app needs your permission first. |
| 📍 **Ride tracking** | Live distance, speed, average and top speed from phone GPS, with a route map. |
| ⛽ **Bike at a glance** | Odometer, fuel level and two trip meters, read from the dashboard. |
| 🔧 **Service reminders** | Based on the kilometres you really ride, with a reminder distance you choose. |
| 🆘 **Safety** | An SOS button, up to three emergency contacts, location sharing and a first-aid guide. |
| 🎨 **Personal look** | Light and dark themes, accent colours, glass surfaces and adjustable text size. |
| 🔁 **Hands-free link** | Reconnects when you come back in range of your dashboard. |

No account is needed. Sign in only if you want your profile and saved rides backed up.

## Proven on the road

| Dashboard | Status |
|---|---|
| 125 cc scooter | ✅ Ridden and confirmed |
| Touring motorcycle | ✅ Ridden and confirmed |
| Other compatible scooters and motorcycles, including colour screens | Support built in. Rider reports are welcome |

The app recognises the dashboard from its Bluetooth name and picks the matching format by itself.

## How it works

<p align="center"><img src="docs/diagrams/how-it-works.png" alt="Notification listener and GPS tracker feed the protocol engine, Bluetooth service and ride database" width="600"></p>

1. A **notification listener** reads the live turn and distance from Google Maps, plus call and message alerts.
2. A **protocol engine** turns each event into the compact packet the dashboard understands.
3. A **foreground service** keeps the Bluetooth link working with the screen off.
4. A **ride recorder** filters GPS noise, so a parked bike does not add distance.

### Your rides, your choice

<p align="center"><img src="docs/diagrams/ride-life.png" alt="A new ride waits for Keep or Delete and is removed after 30 days if neither is chosen" width="340"></p>

## Engineering highlights

- **No maps API and no extra hardware.** Directions come from the navigation notification already on the phone.
- **One engine, several dashboard families**, each with its own packet format.
- **Reliable Bluetooth:** commands are queued, the link is watched and reconnects are handled.
- **Local first:** data lives on the phone, with database migrations so updates keep it.
- **Secure cloud:** server rules let each account reach only its own data, and you can sign out your other phones.
- **Simulated dashboard** in debug builds, so the whole app runs on an emulator.

**Stack:** Kotlin · Jetpack Compose · Hilt · Room · DataStore · WorkManager · Bluetooth LE · Fused Location · Firebase Auth and Firestore

## Privacy

<p align="center"><img src="docs/diagrams/privacy.png" alt="Guests keep everything on the phone; signed-in users back up profile and kept rides" width="640"></p>

- Only a **name** goes to the dashboard, never the message.
- A short message preview (up to 60 characters) stays on the phone and is deleted every night. You can switch it off. It is never uploaded.
- **Guests upload nothing.** Cloud backup happens only after you sign in.
- Finding a nearby service centre sends your position rounded to about 1 km.
- Full details: [Privacy policy](docs/PRIVACY-POLICY.md).

## Install

You need Android 9 or newer, Google Maps and a compatible Bluetooth dashboard. You can explore most of the app without a bike.

1. On your phone, open [**Releases**](https://github.com/gnyaneshwar76/RideConnectX/releases/latest) and download the `.apk` file.
2. Open it and allow installs from your browser when Android asks. Android shows a caution for every app from outside a store.
3. Open RideConnectX, tap **Start** and allow the permissions it asks for.
4. To give **Notification access** on Android 13 or newer, first open *App info → ⋮ → Allow restricted settings*. Android asks this of every app installed outside a store.
5. Pair your dashboard and start a route in Google Maps.

Step-by-step help: [User guide](docs/USER-GUIDE.md).

## Build it

```bash
git clone https://github.com/gnyaneshwar76/RideConnectX.git
cd RideConnectX
./gradlew assembleDebug
```

The debug build needs no bike and no private files. Signing and cloud setup are in [Building](docs/BUILDING.md).

## What's next

- More dashboards confirmed on the road
- A store listing

## Feedback

Open an issue, or write to **rideconnectx.app@gmail.com**. Tell us your bike and phone model.

## License

[MIT](LICENSE). Third-party components: [THIRD-PARTY-NOTICES.md](THIRD-PARTY-NOTICES.md).

> [!IMPORTANT]
> RideConnectX is an independent project. It is not made, approved or supported by any vehicle maker or by Google, and all product names belong to their owners. It is not a safety device: follow road law and do not handle your phone while riding.

<div align="center">

Designed, built and road-tested by [@gnyaneshwar76](https://github.com/gnyaneshwar76)

</div>
