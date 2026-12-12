# RideConnectX user guide

## 1. Install
Download the `.apk` from [Releases](https://github.com/gnyaneshwar76/RideConnectX/releases/latest) and open it. Allow installs from your browser when Android asks.

**"App blocked to protect your device"?** In some countries Google Play Protect stops downloaded apps that can read notifications, whoever made them. RideConnectX needs that access to show turns and callers. You can install the same file from a computer with [Android platform tools](https://developer.android.com/tools/releases/platform-tools) and USB debugging:

```
adb install RideConnectX-v1.1.0.apk
```

## 2. First start
Tap **Start** and allow the permissions:

| Permission | Why |
|---|---|
| Bluetooth | Talk to your dashboard |
| Location | Find the dashboard and record rides |
| Notifications | Connection, ride and service messages |
| Phone status | Show signal bars on the dashboard |
| Notification access | Read Google Maps turns and call and message alerts |

**Notification access is greyed out?** On Android 13 or newer open *Settings → Apps → RideConnectX → ⋮ → Allow restricted settings*, then try again.

## 3. Pair your dashboard
Switch the bike on, keep the phone close, start the scan and tap your dashboard.

## 4. Navigate
Start a route in Google Maps. The next turn and distance appear on the dashboard.

## 5. Calls and messages
Under **Settings → Alerts on your scooter**, choose which apps may show a name on the dashboard.

## 6. Rides
Rides are recorded while the dashboard is connected. Tap **Keep** or **Delete**. A ride you do not keep is removed after 30 days. Signed-in users back up to 10 kept rides.

## 7. Service and safety
Add your last service under **Settings → Service** and the app counts to the next one. Under **Safety**, add up to three emergency contacts. SOS opens your dialer; it does not call by itself.

## 8. Your account
Signing in is optional. Under **Profile** you can sign out your other phones or delete your account.

## Help
Use **About → Report a problem**, or write to rideconnectx.app@gmail.com with your phone and bike model.
