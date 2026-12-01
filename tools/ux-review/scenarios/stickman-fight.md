# Scenario: Stickman Showdown

An 8-second, high-energy stick-figure fight: the classic first serious project for young
animators online. It pushes timing, impact frames and camera work harder than any other test,
and it can be made hand-drawn, rigged, or both.

**Canvas.** YouTube 16:9, 1920 x 1080, 24 fps, 192 frames, animated mostly on twos (one drawing
held for two frames), with ones (a new drawing every frame) for the fastest moves. Project name:
"<Prefix> Stickman Showdown".

**Fighters.** Red (left) and Blue (right). A stick figure is a circle head and five lines (spine,
two arms, two legs), so each pose is quick to draw with Shapes (Ellipse, Line) or the pen.

## Two ways to make it

- **Hand-drawn (frame by frame):** each fighter on its own layer, so a fighter's held pose doesn't
  have to be redrawn when the other moves.
- **Rigged:** make an actor "<Prefix> Stick fighter" from the human template, drawing thin stick
  parts on each bone, then pose keys for each beat and save performances ("Jab", "Kick", "Fall").
  Place Red as the actor and draw Blue frame by frame, so both pipelines meet in one scene.

Do the rigged version if the run's budget allows; note which you used.

## Beats

| # | Frames | Action | Timing | Effects | Camera |
|---|---|---|---|---|---|
| 1 | 0-23 | Face-off: both in guard stance, slight bounce | twos, 3 drawings each | Title "SHOWDOWN" | Slow push in |
| 2 | 24-35 | Red anticipates (leans back), then dashes | twos, then ones on the dash | Speed lines; smudge on the dash | Pan with Red |
| 3 | 36-47 | Red's jab, Blue's head snaps back | ones on contact | Impact star (Shape, filled yellow), 2-frame white flash layer | Impact shake |
| 4 | 48-71 | Blue recovers, spinning kick | twos; smear frame (one stretched, blurred drawing) mid-spin | Blur on the smear | Whip pan |
| 5 | 72-95 | Red blocks, both slide back | twos, a held block pose | Dust puffs (circles, filled grey) | Handheld |
| 6 | 96-143 | Exchange: three quick hits | ones on each contact, twos between | A star per hit; "Latchline Spar" on each | Shake on each hit |
| 7 | 144-167 | Blue's final uppercut, Red flies up and falls | ones up, twos down; hold the landing 6 frames | Big impact frame, dust | Tilt up then down |
| 8 | 168-191 | Blue's victory pose; "K.O." | hold | Text "K.O.", victory sting | Fade out |

## What it must use

Background (Scene · Old village or Curtain stage), pen and shapes, fill, smudge or blur, layers,
holds, onion skin, copy and paste of frames, camera effects (push, pan, shake, whip, tilt, fade),
sound effects from the Library, text, export, and for the rigged version the actor, its presets or
keys, a saved performance and its placement.

## Timing rules the tester should check the app supports

- Holding a pose over 2 to 6 frames without redrawing (held drawing, or duplicate frame).
- A shake that lasts only the 2 to 4 frames of contact.
- A 1 to 2 frame flash on a layer above everything.
- Playback at 24 fps that keeps time with the hits' sound.

## Done when

The export plays for 8 s at 24 fps: both fighters readable, hits land on the sound with a shake and
a star, the smear reads as speed, the knockout lands and holds, and "K.O." ends it. The project
reopens intact.
