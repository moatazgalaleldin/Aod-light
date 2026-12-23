# AOD Light

A notification light on the always-on display, for personal use on a Pixel. No internet access.

Modified in December 2026 from [AODLed](https://github.com/7Ds7/AODLed) 0.6 by BinaryUnit, GPL-3.0-or-later.

## Changes from AODLed 0.6

- The light shows for a set time (5 seconds to 10 minutes), then goes dark, so the phone can sleep.
- A colour can be picked by hand for each app.
- Android withholds silent and ongoing notifications from the app.
- No record of which apps send notifications; the other profiles list is gone.
- Backup and device transfer are off.
- Library components that aren't needed are removed, and the internet permission is blocked at build time.
- The light goes off on unlock by default.
- Installs next to AODLed under its own package name.

## Build

GitHub Actions runs the tests, checks the permissions and publishes an unsigned APK on every push to `main`. The APK is signed elsewhere, so the key is never stored here.

## License

GPL-3.0-or-later, see [LICENSE](LICENSE).
