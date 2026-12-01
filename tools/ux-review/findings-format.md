# Findings format

Every persona run writes two files beside its screenshots:

- `report.md`, for people to read, from the [report template](report-template.md);
- `findings.json`, the same findings in a fixed shape, so a round can be merged, counted and
  compared with earlier rounds without re-reading every report.

The two must agree: every issue row in `report.md` has a finding in `findings.json` with the same
ID, and the other way round.

## Where a round lives

```text
notes/ux-review/<YYYY-MM-DD>/
  round.md                    the round's index (below)
  <persona>-<form>/           one folder per run, e.g. beginner-tablet, expert-phone
    report.md
    findings.json
    01-home.png, 02-...       screenshots, numbered in the order taken
```

`<form>` is `phone`, `tablet` or `foldable`. Running a persona twice on the same day adds `-2` to
its folder name, and its findings to its own IDs.

## findings.json

```json
{
  "schema": 1,
  "run": {
    "persona": "beginner",
    "round": "2026-11-29",
    "form": "tablet",
    "orientation": "landscape",
    "theme": "light",
    "device": { "serial": "emulator-5554", "model": "sdk_gphone64_arm64", "screen": "2560x1600", "density": 320 },
    "build": { "package": "com.donnclab.kinetiframe.dev", "edition": "play", "version": "0.1.1-dev", "commit": "21ff15f" },
    "actions": 64,
    "crashes": 0,
    "data_loss": false,
    "limits": ["Strokes are scripted, so they have no pressure", "Two-finger gestures can't be sent with adb"]
  },
  "scores": [
    { "area": "overall", "score": 6.5, "out_of": 10, "reason": "Exported a bounce in 10 minutes; canvas small while drawing" }
  ],
  "findings": [
    {
      "id": "beginner-tablet-20261129-01",
      "title": "Export preview plays on a black background",
      "severity": "major",
      "area": "export",
      "screen": "Export",
      "steps": ["Open Beginner review project", "Export, Export video", "Tap Play on the preview"],
      "expected": "The animation plays on white, as drawn",
      "actual": "The background is black where the canvas is white",
      "why": "A first video that looks broken ends a beginner's session",
      "evidence": ["22-done.png", "26-watchbtn.png"],
      "confidence": "seen",
      "reproduced": "yes",
      "suggestion": "Paint white paper behind exported frames",
      "known_id": null
    }
  ],
  "checklist": [
    { "step": "5 Place it in a scene", "result": "partial", "evidence": ["31-placed.png"], "note": "Clip lands two frames late" }
  ],
  "worked": ["Playback hides the panels and enlarges the canvas"],
  "top5": ["beginner-tablet-20261129-01"]
}
```

### Fields

- **id**: `<persona>-<form>-<YYYYMMDD>-<nn>`, numbered from 01 in the order found. IDs never change
  once written.
- **severity**: `blocker` (lost work, crash, can't finish a required scenario), `major` (a core task
  is wrong, confusing or much slower than it should be), `minor` (a real annoyance with a workaround)
  or `polish` (looks unfinished, wording, spacing).
- **area**: one of `home`, `top-bar`, `bottom-bar`, `tabs`, `settings`, `editor`, `timeline`,
  `colours`, `layers`, `actors`, `library`, `packs`, `audio`, `export`, `backup`, `layout`,
  `accessibility`, `performance`, `data`, `other`. `layout` is how a screen uses its space, such as a
  stretched phone layout on a tablet.
- **screen**: the screen's name as the app shows it, such as "New Project" or "Actor Studio".
- **steps**: the shortest steps that show the problem, from a screen anyone can reach.
- **evidence**: screenshot file names in the run folder. At least one for every finding.
- **confidence**: `seen` (shown in a screenshot) or `unsure` (may be a test limit, timing or
  scripted input; say why in `actual`).
- **reproduced**: `yes` (seen twice), `no` (tried again, didn't happen) or `not-tried`.
- **known_id**: the ID in `notes/ux-review/findings.md` when it's already listed there, such as
  `R1-07`. Check that file before writing a finding.
- **checklist**: for briefs with a checklist (the rigger's actor pipeline, the director's
  features), one entry per step or feature: `result` is `pass`, `partial`, `fail` or `blocked`.
  Leave it out otherwise.
- **top5**: finding IDs, most important first.

Use plain JSON: double quotes, no comments, no trailing commas. Check it with
`python3 -m json.tool findings.json`.

## round.md

The run that starts a round creates it; each run adds its own row when it finishes.

```markdown
# UX review round, 2026-11-29

Build: play edition 0.1.1-dev at 21ff15f. Devices: kf-tablet (2560x1600, landscape), kf-phone.

| Run | Score | Blocker | Major | Minor | Polish | Crashes | Report |
|---|---|---|---|---|---|---|---|
| beginner-tablet | 6.5 | 0 | 3 | 11 | 5 | 0 | [report](beginner-tablet/report.md) |
```

## A quick summary of a round

```sh
python3 - <<'EOF'
import glob, json, collections
runs = [json.load(open(f)) for f in sorted(glob.glob("notes/ux-review/2026-11-29/*/findings.json"))]
by = collections.Counter((f["severity"], f["area"]) for r in runs for f in r["findings"])
for (severity, area), n in sorted(by.items()): print(f"{severity:8} {area:14} {n}")
EOF
```
