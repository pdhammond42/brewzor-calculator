# Brewzor Brewing Calculator

A brew-day calculator for Android: strike temperature, mash infusion, decoction, batch
sparge, gravity correction, boil-off, kettle volume and height, carbonation, hydrometer
correction, alcohol and attenuation, refractometer, and unit conversion.

## Credit

Brewzor was written by **James Whiddon** and released in 2010 at
[code.google.com/p/brewzor-calculator](https://code.google.com/archive/p/brewzor-calculator/).
The app, its calculators and its design are his work. This repository continues it, with his
full commit history, imported from
[romaia/brewzor-calculator](https://github.com/romaia/brewzor-calculator). James is not
involved in this version, so please report problems here and not to him.

## Status

Work in progress. The aim is an app that runs well on current Android and can be published
on F-Droid. There is no release yet, and **the app name and application ID may still change**
before the first one.

Changed from the original so far:

- Builds with Gradle for Android 6 and later, with no libraries.
- Results update as you type on an on-screen keyboard.
- Calculations use full precision. The original cut values to two decimals first, so a
  gravity of 1.048 was used as 1.04.
- A decimal comma is accepted.
- The unfinished recipe manager, the crash reporter and the start-up pop-ups are gone.

## Build

Needs JDK 17 or later and the Android SDK.

```
./gradlew testDebugUnitTest assembleDebug
```

## Licence

GNU General Public License, version 3 or later. See [LICENSE](LICENSE).

Copyright (C) 2010 James Whiddon
Copyright (C) 2026 Peter Hammond
