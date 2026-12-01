# Scenario: The Stubborn Ball

A 12-second comedy short built only from what KinetiFrame ships, so any tester can make it on a
fresh install. It exercises at least 80% of the app in one real project.

**Logline.** Tavi waits at a bus stop and tries to rehearse his big pitch, but a ball that won't
stop bouncing keeps interrupting him, until he catches it and the day is his.

**Canvas.** YouTube 16:9, 1920 x 1080, 12 fps, 144 frames. Project name: "<Prefix> Stubborn Ball".

## What it uses and where it comes from

| Feature | Where in the story | Source in the app |
|---|---|---|
| Background image | Bus stop, then park for the ending | Library, Backgrounds: Scene · Bus stop bench, Scene · Open park |
| Actor performance | Tavi rehearses, waves, reaches | Tavi · Drawn with presets Front · idle, Front · open palms, Front · wave, saved as performances |
| Frame-by-frame drawing | The ball bounces, squashes and stretches | Pen on its own layer, a few drawings held over frames |
| Shape tool | The ball's body and a speech bubble | Shapes: Ellipse and Rectangle |
| Fill | The ball's colour, the bubble's white | Fill tool |
| Smudge or blur | Motion trail behind the fastest bounce | Brush type Smudge or Blur on the trail layer |
| Layers and holds | Ball, trail, bubble and dialogue on separate layers; held drawings | Layers panel, Held drawing |
| Packs | Tavi's surprised eyes and talking mouths | Eyes, Expressions and Mouths packs, keyed by hand to the line |
| Voice-over | Tavi's line | Library audio "Run Through the Plan · synthetic dialogue" (or a recording) |
| Sound effects | Ball bounces, the final win | "Stubborn Ball · original SFX", "Small Victory · original SFX" |
| Camera | Push in on the interruption, shake on the bonk, whip pan to the ending, fade out | Camera effects: Push in, Impact shake, Whip pan, Fade out |
| Embedded image or video | A poster on the bus shelter, or a phone clip on the shelter screen | Frame image from Library; or a video staged on the device (below) |
| Text | Title card and "THE END" | Text tool with a display font |
| Export | The finished short | Export video, 16:9 |

## Shot list

| # | Frames | Seconds | Action | Camera |
|---|---|---|---|---|
| 1 | 0-17 | 0.0-1.5 | Title card on the bus stop plate: "The Stubborn Ball". | Fade in |
| 2 | 18-47 | 1.5-4.0 | Tavi idles at the stop and starts his line (voice-over begins); mouths keyed to the line. | Hold |
| 3 | 48-71 | 4.0-6.0 | A ball bounces in from the left: three bounces, squash on each landing, a smudged trail on the fastest one. Tavi's eyes switch to surprised. | Push in on Tavi |
| 4 | 72-83 | 6.0-7.0 | The ball bonks Tavi's head. A speech bubble: "Hey!" | Impact shake, 4 frames |
| 5 | 84-107 | 7.0-9.0 | Tavi reaches and catches it (open palms performance). | Whip pan to the park plate at frame 96 |
| 6 | 108-131 | 9.0-11.0 | In the park, Tavi waves, ball in hand. Victory sound. | Hold |
| 7 | 132-143 | 11.0-12.0 | "THE END". | Fade out |

## How to make it efficiently

- Draw the ball once per pose and hold it; only the three landings need their own squash drawing.
  Copy and paste a bounce to repeat it rather than redrawing.
- Key mouths only on the stressed syllables of the line (about six changes); hold the rest.
- Place Tavi's performances on the actor lane end to end; trim each to its shot.
- Check every 24 frames that the ball, Tavi and the camera still line up.

## Staging the embedded video (testers only)

Android's file picker is the only way to bring in a video, and personas normally never open it.
For this scenario only, before starting, push a test clip and allow the picker once to choose it:

```sh
$A push notes/social/tavi-presents.mp4 /sdcard/Movies/KF-test-clip.mp4
$A shell am broadcast -a android.intent.action.MEDIA_SCANNER_SCAN_FILE -d file:///sdcard/Movies/KF-test-clip.mp4
```

Pick only `KF-test-clip.mp4`, and Back out of the picker if anything else is asked. If the clip is
missing, use a Library image as the frame image instead and say so.

## Done when

The export plays for 12 s at 1920 x 1080 with the title, Tavi's line and mouths in step, the ball's
bounces and trail, the shake on the bonk, the whip to the park, the victory sound and the end card,
and the project reopens with all of it.
