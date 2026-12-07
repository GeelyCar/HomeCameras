# Home Cameras – 4-camera viewer for Android TV / Google TV boxes

A small app for the Xiaomi TV Box S (3rd Gen) and other TV boxes that shows
4 Uniview NVR cameras in a 2×2 grid using RTSP and the VLC engine.

## Remote controls
| Screen | Button | Action |
|---|---|---|
| Grid | Arrows | Move between cameras |
| Grid | OK | Open camera full screen |
| Grid | Hold OK, or Menu | Settings |
| Full screen | Left / Right | Previous / next camera |
| Full screen | Back | Return to grid |

## Settings (entered on the box, not stored in GitHub)
- NVR address: e.g. `192.168.1.100`
- RTSP port: `554`
- Username / password: your NVR login (special characters are handled automatically)
- Stream path: default `/unicast/c{ch}/s{st}/live` (Uniview NVR)

The grid uses the light sub stream (s1); full screen uses the HD main stream (s0)
unless you untick the option in settings.

## Building
Every push to `main` builds the APK with GitHub Actions. The newest APK is always at:

    https://github.com/<your-user>/<repo>/releases/latest/download/HomeCameras.apk
