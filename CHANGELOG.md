# Changelog

All notable changes to RideConnectX. Format: Keep a Changelog. Versions follow the release tag.

## [1.1.0] - 2026-12-12

First public release.

### Added
- Sign out all other phones.
- Your own service reminder distance.
- Consent screen before an app can send alerts to the dashboard.
- Alert levels: Important apps by default, extra apps only when you switch them on.

### Improved
- Navigation works on Android 9 to 12 without stopping.
- Home with four equal tiles, a reordered Settings, and a simpler first start.
- Stronger Bluetooth link and reconnect, and better reading of turns from Google Maps.
- Layouts for large text and landscape. Calm blue theme by default.
- Fewer permissions. Bank and code messages show only the sender name.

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
