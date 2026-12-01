# Scenario: Stickman Showdown

A 6-second stick-figure fight on a stage, called by Tavi from ringside. It is built to use every
feature on the director checklist in one short, with about a dozen drawings, so a run fits its
budget without skipping any feature.

**Canvas.** YouTube 16:9, 1920 x 1080, 12 fps, 72 frames. Project name: "<Prefix> Stickman
Showdown".

**Cast.** Red (left) and Blue (right) are stick figures: a circle head and five lines. Draw them with
Shapes (Ellipse for the head, Line for the limbs) so the poses are quick and every outline is
closed. Tavi stands small at the right edge as the announcer.

## What it uses and where it comes from

| Feature | Where in the story | Source in the app |
|---|---|---|
| Background image | The stage, throughout | Background, Background from Library: Curtain stage |
| Frame-by-frame drawing | Red's dash and punch, Blue's fall | Shapes and pen, one layer per fighter |
| Pen and shapes | Fighters (Shapes), speed lines (pen) | Shapes: Ellipse, Line; Pen |
| Fill | The impact star and two dust puffs | Fill inside closed outlines only (see below) |
| Smudge or blur | A smear behind Red's dash | Smudge or Blur tool (own tiles in Tools) over the speed lines |
| Layers and holds | Red, Blue, Effects, Text on their own layers; guard poses held | Layers panel; Held drawing |
| Packs | Tavi's microphone, and his eyes turning surprised on the hit | Studio items pack (microphone); Eyes or Expressions pack |
| Actor performance | Tavi waves, then opens his palms at the knockout | Tavi with the Wave and Open palms presets, saved as performances |
| Voice-over and sound | Tavi's line; the hit's sound | Library audio: Run Through the Plan (voice), Latchline Spar (hit) |
| Camera | Push in, a shake on the hit, a fade out. No other effects | Camera presets: Push in, Impact shake, Fade out |
| Embedded image | A fight poster on the stage's back wall | Frame image, staged picture (below) |
| Text | "SHOWDOWN" title on 0-11, "K.O." end card on 60-71 | Text tool, display font; Starts here and Ends here time each |
| Export | The finished short | Export video, 16:9 |

## Beats

| # | Frames | Action | Drawings | Camera |
|---|---|---|---|---|
| 1 | 0-11 | Both fighters in guard; title "SHOWDOWN" (0-11 only); poster on the wall | Red guard, Blue guard (each held 0-23) | Push in, 0-11 |
| 2 | 12-23 | Tavi waves and starts his line, microphone in hand | none (actor and packs) | none |
| 3 | 24-35 | Red dashes in with speed lines and a smudge smear | Red dash (held 24-35) | none |
| 4 | 36-47 | Red's punch lands; Blue snaps back; filled star; hit sound at 36; Tavi's eyes go surprised | Red punch, Blue snap (held 36-47), star (36-39) | Impact shake, 36-39 only |
| 5 | 48-71 | Blue lies down; "K.O." (60-71); Tavi opens his palms | Blue down (held 48-71) | Fade out, 64-71 |

Seven drawings in all (two guards, dash, punch, snap, down, star); every other frame is a hold.
Each drawing is a few Shapes swipes, so the whole short fits the budget with every feature tried.

## Fill: closed outlines only

Fill floods the area around the tap on the current layer until it meets a line. It fills cleanly
only when the shape is fully enclosed. Draw the star and the puffs with Shapes, or close the pen
outline so its ends overlap, then fill inside. Report a flood only if it happens inside a closed
outline.

## Camera: only what the story needs

Use exactly the three effects in the table, at those frames. Don't add others to test them; extra
effects are not a pass.

## Staging the poster (testers only)

Frame image uses Android's photo picker. Before starting, push a picture and pick only it:

```sh
$A push app/src/main/assets/samples/room-background.png /sdcard/Pictures/KF-poster.png
$A shell am broadcast -a android.intent.action.MEDIA_SCANNER_SCAN_FILE -d file:///sdcard/Pictures/KF-poster.png
```

## Done when

The export plays for 6 s at 12 fps on the stage plate: both fighters readable, the punch lands on
the sound with the shake and the star, the smear reads as speed, Blue lands and holds, Tavi waves and
reacts, and "K.O." fades out. The project reopens intact.
