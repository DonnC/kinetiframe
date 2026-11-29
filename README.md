<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="docs/brand/kinetiframe-lockup-dark.svg">
    <img src="docs/brand/kinetiframe-lockup.svg" alt="KinetiFrame" width="320">
  </picture>
</p>

<p align="center">
  <strong>A free, open-source 2D animation studio for Android.</strong><br>
  Draw frame by frame, animate rigged characters, and mix both in one scene.
</p>

<p align="center">
  <a href="https://github.com/DonnC/kinetiframe/actions/workflows/ci.yml"><img alt="Android checks" src="https://github.com/DonnC/kinetiframe/actions/workflows/ci.yml/badge.svg"></a>
  <a href="LICENSE"><img alt="License: Apache-2.0" src="https://img.shields.io/badge/license-Apache--2.0-blue.svg"></a>
  <img alt="Android 9+" src="https://img.shields.io/badge/Android-9%2B-3DDC84.svg">
  <a href="CONTRIBUTING.md"><img alt="Contributions welcome" src="https://img.shields.io/badge/contributions-welcome-orange.svg"></a>
</p>

<p align="center">
  <img src="docs/images/screenshots/showcase.png" alt="KinetiFrame's drawing studio on a tablet beside Actor Studio rigging Tavi on a phone" width="900">
</p>

---

Most mobile animation apps make you choose: hand-draw every frame, or move a puppet around.
KinetiFrame does both. Sketch a scene frame by frame, drop in a rigged character, act out its
movement with your finger, and add a voice-over and a camera move. Then export a video or
share the editable project.

It works offline, needs no account and has no ads, in-app purchases or tracking.

<p align="center">
  <img src="docs/images/screenshots/tavi-presents.gif" alt="Tavi presenting at a news desk, animated in KinetiFrame" width="640"><br>
  <em>Tavi presents: one of the sample scenes, played straight from the app.</em>
</p>

## What you can make

**Frame-by-frame animation**
- Brushes, eraser, fill, lasso cut, smudge, blur and text
- Layers, onion skinning, grids and rulers
- A frame timeline with held drawings, so one drawing can stay on screen for several frames
- Stamp packs: reusable sets of drawings you can drag onto any frame

**Rigged characters (actors)**
- Build a skeleton and attach cutout artwork or a whole continuous drawing to it
- Pose with inverse kinematics: drag a hand and the arm follows
- Separately drawn front, back, profile and three-quarter views
- Record a *performance* by moving the character in real time, then reuse it in any project

**Scenes**
- Audio tracks, voice recording and imported video clips
- Camera moves: push in, pull out, pan, tilt, shake, whip pan, follow and fades
- MP4 video export, plus `.kframe` project files and `.kpack` stamp packs you can share

**Packs, palettes and your Library**
- Stamp packs are sets of drawings, such as eyes, mouths and props, that you drag onto any frame.
  KinetiFrame ships packs of expressions, mouths for talking, and studio furniture to start with
- Make packs from your own drawings, then reuse them in every project or share them as `.kpack`
  files
- Save colours to My colours, build palettes of your own, and pick from recent colours or a hex code
- The Library keeps everything in one place: projects, actors, packs, images, audio and colours,
  with favourites, collections and search. Drag one project onto another to start a collection

**Your work stays yours**
- Everything lives on your device. There's no account, no cloud and no tracking, and it all works
  offline
- Projects are open `.kframe` files you can back up, move to another device or share for others to
  edit
- Free and open source under Apache-2.0, so the app and your files never get locked away

New to the terms? The [glossary](docs/glossary.md) explains actors, rigs, performances and the rest.

## Screenshots

**On a tablet** the studio becomes a workspace: tools on the left, a labelled top bar, the frame
strip along the bottom, and layers that float in only when you want them.

<p align="center">
  <img src="docs/images/screenshots/tablet-layers.png" alt="Tablet studio with the layers panel open" width="49%">
  <img src="docs/images/screenshots/tablet-export.png" alt="Export screen with the finished video ready to play, save or share" width="49%">
</p>

**On a phone** everything folds into a floating tool dock, so the canvas gets the screen.

<p align="center">
  <img src="docs/images/screenshots/phone-studio.png" alt="Phone studio with the floating tool dock" width="24%">
  <img src="docs/images/screenshots/phone-actor-studio.png" alt="Actor Studio fitting a skeleton to Tavi" width="24%">
  <img src="docs/images/screenshots/phone-new-project.png" alt="New Project with a live frame-rate preview" width="24%">
  <img src="docs/images/screenshots/phone-packs-dark.png" alt="Stamp packs in the Library, in dark mode" width="24%">
</p>

## Meet Tavi

KinetiFrame ships with Tavi, a hand-drawn character with a skeleton, ready to pose and animate,
plus packs of his expressions and mouth shapes. The bundled *Tavi presents* scene shows him at
work, so you can see character animation before drawing your own.

<p align="center">
  <img src="docs/images/tavi-model-sheet.png" alt="Tavi model sheet with expressions and hand poses" width="640">
</p>

## Try it

Development builds are published on [Releases](https://github.com/DonnC/kinetiframe/releases)
after every successful build of `develop`. They install next to any stable copy as
`com.donnclab.kinetiframe.dev`. KinetiFrame needs **Android 9 (API 28) or newer**. A phone or
tablet with a stylus is the best way to try it.

The [user guide](docs/user-guide.md) walks through your first scene.

## Build from source

You need **JDK 17** and **Android SDK platform 37**. Gradle is downloaded by the wrapper.

```sh
git clone https://github.com/DonnC/kinetiframe.git
cd kinetiframe
./gradlew :app:assembleFossDebug  # Windows: gradlew.bat :app:assembleFossDebug
```

The APK is written to `app/build/outputs/apk/foss/debug/`. To build and run every check that CI runs:

```sh
./gradlew verify
```

Working only on rigging or deformation math? `./gradlew :engine:testDebugUnitTest` runs just the
engine's tests.

[Development setup](docs/development.md) covers Android Studio, device tests and troubleshooting.

## Get involved

Everyone is welcome, whether you write code or not.

| You are... | You can help by... | Start here |
| --- | --- | --- |
| An animator | Testing builds, reporting what gets in your way, sharing sample scenes | [Report a bug](https://github.com/DonnC/kinetiframe/issues/new/choose) |
| An illustrator | Drawing actor kits, stamp packs, backgrounds and brushes | [Asset guide](docs/assets.md) |
| An Android developer | Fixing bugs, building features, improving performance | [Contributing](CONTRIBUTING.md) |
| A UI designer | Improving controls and screens with Compose previews, no project needed | [UI contributions](docs/ui-contributions.md) |
| Into math or graphics | IK, skinning, interpolation and rendering in the engine | [Engine](modules/engine/README.md) |
| A writer or translator | Improving guides, translating the app | [Roadmap](ROADMAP.md) |

Look for issues labeled
[`good first issue`](https://github.com/DonnC/kinetiframe/labels/good%20first%20issue) to find a
small, well-defined place to start.

## How it is built

KinetiFrame is a Kotlin and Jetpack Compose app split into a few Gradle modules:

| Module | What it holds |
| --- | --- |
| [`app`](app/README.md) | The Android app: screens, editor, media, persistence and wiring |
| [`core`](modules/core/README.md) | Plain Kotlin data models, file codecs and validation. No Android |
| [`engine`](modules/engine/README.md) | Rigging, IK, deformation, timing and motion presets |
| [`data`](modules/data/README.md) | Durable file storage |
| [`presentation`](modules/presentation/README.md) | Shared ViewModel (MVI) infrastructure |
| [`designsystem`](modules/designsystem/README.md) | Theme, design tokens and reusable Compose controls |

Read the [architecture overview](docs/architecture/README.md) for how a stroke becomes a frame
and how a performance becomes a pose. Project and pack files are described in
[file formats](docs/file-formats.md).

## Project status

KinetiFrame is in active development and has not had a stable release yet. Drawing, projects,
the library, actors, performances, audio and video export all work. Actor setup, artwork
deformation and performance editing still need refinement on real devices. See the
[roadmap](ROADMAP.md) for what is planned next.

## Community

- [Code of conduct](CODE_OF_CONDUCT.md)
- [Governance](GOVERNANCE.md): who decides what, and how to become a maintainer
- [Security policy](SECURITY.md): report vulnerabilities privately
- [Changelog](CHANGELOG.md)

## License

KinetiFrame's code, documentation, sample artwork and audio are released under the
[Apache License 2.0](LICENSE). Third-party libraries keep their own licenses; see
[NOTICE](NOTICE) and [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).
