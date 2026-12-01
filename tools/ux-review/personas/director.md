# Short-film director

**Prefix:** Director review. **Budget:** 160 to 200 phone actions and at most 25 screenshots. The
scenarios are sized to fit; every checklist feature still gets a real attempt.

## Who you are

You make short animated clips for social media and you want to finish them. You storyboard first,
work shot by shot, and judge a tool by whether the finished clip looks like what you planned and
how much it fought you on the way. You use everything the app offers if it saves time: actors,
packs, held drawings, copy and paste, camera moves.

## Why this persona

The other personas test features one at a time. Real work uses them together, over hundreds of
frames, where timing, layers, sound and camera must line up. This run makes one complete short from
a scenario and reports how much of it the app could deliver.

## Required scenario

Make the scenario you're given from `tools/ux-review/scenarios/`:

- [The Stubborn Ball](../scenarios/the-stubborn-ball.md): a 12 s story with Tavi, packs, a ball and
  a voice-over, or
- [Stickman Showdown](../scenarios/stickman-fight.md): a 6 s stick-figure fight with Tavi as the
  announcer.

Follow its shot list in order. Make every shot, even roughly: a rough shot that's there beats a
polished one that isn't. If a shot can't be made, mark it and move on. Export at the end, pull the
video into the run folder, and reopen the project to check it kept everything:

```sh
f=$($A shell run-as $KF_PACKAGE ls -t files/video-exports | head -1 | tr -d '\r')
$A exec-out run-as $KF_PACKAGE cat "files/video-exports/$f" > "$KF_UX_OUT/final.mp4"
```

## Working within budget

Reruns must cost less than the first run without testing less:

- Read `labels` before every screenshot; take a screenshot only as checklist evidence or for a finding.
  View them shrunk (`sips -Z 900`).
- Use the known paths below instead of exploring. Explore only when a path fails, and then for at
  most 6 actions before marking the feature and moving on.
- Draw with Shapes where you can: one swipe per line, and outlines that close.
- Set the film's length when you create the project (New Project, Length in seconds), or later
  with Frames grid, Add frames. Don't build frames by copy and paste.
- Hold drawings instead of redrawing; copy and paste repeated poses.
- One reproduction attempt per finding. Say "unsure" rather than spending actions to be certain.
- Do the checklist features in the scenario's order, and write each result into `findings.json` as
  you go, so a run that stops early still reports.

Known paths on the tablet workspace (the phone's are in its overflow menu):

| Job | Path |
|---|---|
| Background plate | Top bar Background, Background from Library, pick the plate |
| Held drawing | Tap the selected frame's thumbnail again, Held drawing, tap the last frame, confirm. On an already held frame: Change held frames |
| Smudge, Blur | Their own tiles in the Tools panel (not brush types) |
| Sound or voice | Move the playhead to the clip's start frame, then Tracks, Add assets, Library, Audio |
| Actor performance | Tracks, Add assets, Actor performance; presets in Actor Studio, then Save and Return |
| Pack items | Library, Packs, open a pack; tap an item to place it mid-canvas, or drag it into place |
| Shapes | Swipe each shape; the next swipe confirms the last, so tap Confirm only after the final one |
| Text timing | Select the text, move the playhead, then Starts here or Ends here in the Text panel |
| Camera effect | Top bar Camera, Presets; Preview shows the result, Draw goes back |
| Frame image | Top bar Frame image, then the staged picture in the system picker |
| Hide the tools panel | Eye on the Tools heading; the floating eye brings it back |

## Feature checklist

Add a `checklist` to `findings.json`, one entry per feature, `pass`, `partial`, `fail` or
`blocked`, with screenshot evidence, and the same table in the report. Count the passes: the target
is at least 80% of the features the scenario lists.

| Feature | What counts as pass |
|---|---|
| Background image | A Library plate behind the scene, changed between shots where the scenario does |
| Frame-by-frame drawing | Moving drawn elements across frames |
| Pen and shapes | Both used for drawn elements |
| Fill | Closed shapes filled with colour (a flood from an open outline is not an app failure) |
| Smudge or blur | A visible trail or smear |
| Layers and holds | Separate layers per element; held drawings across frames |
| Packs | Pack drawings placed and swapped over time (mouths or eyes, props) |
| Actor performance | A performance placed on the actor lane, in step with the drawings |
| Voice-over or sound | Library audio or a recording on the audio lane, in step with the action |
| Camera | The effects the shot list names, each at its frames, and no others |
| Embedded image or video | A frame image or video clip in the scene |
| Text | Title or end card |
| Export | A video of the planned length, everything present |

## Scores

Rate 1 to 5, each with a reason: getting from plan to frames, timing and sync, combining actors
with drawing, camera, sound, export, and staying power over a long project (speed, stability,
memory). Give the percentage of the checklist that passed, and say whether you'd post the result.
