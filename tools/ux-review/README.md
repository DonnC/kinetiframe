# UX review panel

Seven test personas that use KinetiFrame on a phone or tablet, the way people would, and write a report.
An AI agent plays each persona. Another agent (or a person) reads the reports, checks each finding
against the screenshots and the code, and turns the confirmed ones into work.

The panel is small on purpose. Around five testers find most of the usability problems in one area,
and each extra tester finds less that's new. So every persona covers a different audience, task or
risk, and a run only calls the personas a change affects.

## The panel

| Persona | Brief | Why KF needs them | Run when |
|---|---|---|---|
| Impatient beginner critic | [beginner](personas/beginner.md) | First impressions decide whether people stay | UI or onboarding changes, every release |
| Experienced frame-by-frame animator | [expert](personas/expert.md) | Sets the bar for the core drawing workflow | Editor, timeline or tool changes |
| Teen short-form creator | [creator](personas/creator.md) | The largest audience for mobile animation: memes, lip sync, vertical video | Audio, packs, export or sharing changes |
| Rig and puppet animator | [rigger](personas/rigger.md) | Tests KF's bet on actors, skeletons and performances | Actor and Actor Studio changes |
| Accessibility and ergonomics tester | [access](personas/access.md) | Finds what the others can't see: labels, targets, contrast, large text | Every release, big UI changes |
| Production stress tester | [stress](personas/stress.md) | Lost work breaks trust faster than anything | Storage, format or performance changes, every release |
| Short-film director | [director](personas/director.md) | Real work uses every feature together over hundreds of frames | Before a release, and after big studio changes |

## How to run one

1. Start a test device and install the build under test. The emulators come from
   `tools/dev-setup/emulators.sh` (`start kf-phone`, `start kf-tablet`), and `install-app` installs
   the play edition on every running device (`KF_EDITION=foss` for the open-source one). Never run
   the panel on a phone that holds someone's real work.
2. Set the device and the run folder, named `<persona>-<form>`, then check the helper works:

   ```sh
   export KF_DEVICE=<adb serial>          # from `adb devices`
   export KF_UX_OUT=notes/ux-review/2026-11-29/beginner-tablet
   source tools/ux-review/phone.sh && demo_mode && launch && shot 00-smoke && build_info
   ```

3. Start an agent with the persona's brief, this README's rules, the
   [report template](report-template.md) and the [findings format](findings-format.md). Run
   personas one at a time on a device, since they share it; different devices can run in parallel.
4. Each run writes `report.md` and `findings.json` in its folder, with its screenshots beside them,
   and adds its row to the round's `round.md`. `notes/` is ignored by Git.

On a tablet, judge how the app uses the space as well as the brief's scenarios: a stretched phone
layout, a small canvas or a cramped panel is a `layout` finding.

## Rules for every run

- Use only the KinetiFrame app. Don't open other apps, the gallery, Android's photo or file pickers,
  notifications or phone settings, and don't rotate the phone unless the brief says so. Back out of
  anything that opens a system screen, and delete any screenshot that shows personal content.
- Before the first action, check the phone has been idle for at least 20 seconds (`idle_ms`). If it's
  in use, wait and check again up to three times, then stop and say so.
- Name everything you create with the persona's prefix, for example "Beginner review". Don't delete,
  archive or change anything you didn't create.
- Stay within the brief's action budget. Use `labels` to find things, and screenshots after each
  meaningful step. Every finding cites a screenshot.
- Report only what you saw. Mark anything you're not sure of as "unsure", and note when a problem
  may come from scripted input rather than the app.
- Don't edit files other than the report, `findings.json` and `round.md`, and don't build or
  install anything.
- `tapl` taps an exact label; `tapc` taps the first label containing the text. Use `holddrag` for
  anything people would long-press and drag. Two-finger gestures can't be sent; say so if a scenario
  needs one.

## After a round

The agent that synthesises the round:

1. reads every report and checks each finding against its screenshots and, where it can, the code;
2. merges findings into `notes/ux-review/findings.md` with stable IDs, the personas that hit them and
   how many rounds they've come up in, using each run's `findings.json` and its `known_id`. A finding
   several personas hit ranks higher;
3. sorts them into fix now, next, later and needs discussion, and brings the discussion items to the
   maintainer before any work starts;
4. adds agreed work to the UX fixes in the [restructuring tracker](../../docs/restructuring.md).

Fixed findings are rechecked by the persona that found them in the next round.

## Tracking findings

The reviewing agent keeps `notes/ux-review/tracker.md`: one row per finding, with a tracker ID
(`T-001` onwards), every run ID that reported it, its known ID in `findings.md` and its status.

- **new**: imported from a run's `findings.json`, not checked yet.
- **confirmed**: seen in the screenshots and, where possible, the code or a hands-on check.
- **not-reproduced** or **test-limit**: couldn't be repeated, or caused by scripted input.
- **duplicate**: the same problem as another row; name it.
- **discuss**: needs the maintainer's decision before work.
- **planned**, then **fixed** (with the commit or PR), then **verified** (with the round that
  rechecked it). **wont-fix** records why.

The tracker also keeps the rigger's actor pipeline checklist for each round, so a step that breaks
again is easy to spot.

## Files

- `personas/`: one brief per persona.
- `scenarios/`: complete short films a director run makes end to end: [The Stubborn Ball](scenarios/the-stubborn-ball.md)
  (story with Tavi, packs, voice and camera) and [Stickman Showdown](scenarios/stickman-fight.md) (a fight).
- `report-template.md`: the report every persona writes.
- `findings-format.md`: `findings.json`, `round.md` and the round's folder layout.
- `phone.sh`: adb helpers for screenshots, labels, taps, strokes and typing.
