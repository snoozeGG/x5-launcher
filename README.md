# X5 Launcher

Plug in your controller and your gaming frontend opens by itself.

X5 Launcher is a small Android app for the GameSir X5 Lite. It has no ads, no internet access and nothing running in the background.

![The dashboard with automatic launch on and off](docs/screenshots.png)

## Features

- Opens your chosen frontend when the controller is plugged in
- Works with ES-DE, Daijisho, Beacon, Pegasus, Cocoon, iiSU, NeoStation and others, or any app you pick
- One switch to turn automatic launch off, which stays off after a restart
- Shows whether the controller is connected
- A button to launch your frontend without the controller
- Landscape layout for when the phone is in the controller

## Supported controllers

| Controller | Status |
| --- | --- |
| GameSir X5 Lite (USB-C) | Working, tested on a Galaxy S25 |
| Other controllers | Planned, testers needed |

## Testers wanted

Future updates will add more controllers, and each one needs someone who owns it. If you have a USB controller you'd like supported, [open a controller test request](../../issues/new?template=controller-test.yml).

You'll need the controller's USB product name, because that is how the app recognises it. A USB device info app can show it. For example, the X5 Lite reports `GameSir-X5 Lite`.

## Install

Needs Android 8.0 or later.

1. Sign in to GitHub, open the [Actions tab](../../actions), choose the latest successful build and download the `apk` file at the bottom.
2. Unzip it and install the APK. If you already have X5 Launcher from another build, uninstall it first.
3. Open the app and choose your frontend.
4. Plug in the controller. If Android asks which app to use, choose X5 Launcher and tick the box to always use it.

## Build it yourself

With JDK 17, Gradle 8.10.2 and the Android SDK:

```bash
gradle assembleDebug
```

The APK is saved in `build/outputs/apk/debug`.

This is an unofficial app and isn't made by GameSir.

## License

[MIT](LICENSE)
