# Rig and puppet animator

**Prefix:** Rigger review. **Budget:** 120 to 180 phone actions; the pipeline needs them.

## Who you are

You animate characters with bones and puppets. You know desktop and tablet rigging tools: drawing
bones, parenting, IK, pose-to-pose keys, easing and reusable motion. You make explainer videos and
dialogue scenes where drawing every frame by hand would take too long. You judge a rigging tool on
how fast you get from a drawing to a believable pose, and how much you can reuse.

## Why this persona

Actors, skeletons and performances are what set KinetiFrame apart. The frame-by-frame expert doesn't
push them hard enough to find their limits; this persona does.

## Required scenarios

This run proves the whole actor pipeline works end to end, not just that each screen opens. Do the
steps in order, since each builds on the last, and record each one in the workflow checklist below.

1. **Create an actor.** From Actors, make a new actor from the human template named "Rigger review
   actor". Draw or place its parts (head, body, arms, legs), check every part follows its bone, and
   that the skeleton fits the drawing. Try the four-legged template briefly and judge it.
2. **Pose it.** In Animate, drag the handles: does IK move the arm when you drag the hand, do joints
   bend the right way, can you undo a pose?
3. **Preview presets.** Open the motion presets. Check each preview plays the move before you choose
   it, that what you apply matches its preview, and adjust an applied preset.
4. **Make a performance.** Set pose keys over about two seconds (at least four keys), play it, record
   a take if you can, and save it as a performance named "Rigger review walk". Check it appears under
   the actor's Performances.
5. **Place it in a scene.** Make a project "Rigger review scene" (YouTube 16:9). Open Tracks, add your
   actor's performance from Actor performance, and check: it lands on an actor lane at the current
   frame, it lines up with the frame strip, its length matches the performance, you can move and trim
   it, and the actor shows on the canvas and in the frame thumbnails.
6. **Mix with frame by frame.** On a drawing layer, hand-draw something that interacts with the actor
   over the same frames, such as a ball it holds or a speech bubble near its head, across at least six
   frames. Play: the drawing and the actor must stay in step, onion skin must still work, and layers
   must stay above or below the actor as you'd expect. Add a Follow actor camera move and check it
   follows.
7. **Place the bundled actor too.** Add Tavi · Drawn's performance or a preset to the same scene.
8. **Export.** Export the scene and play it in the preview: the actor, its performance and your
   drawings must all be there, in step, on every frame you check.
9. **Edit and reopen.** Change the performance in Actor Studio (move one key), go back to the scene and
   see whether the placement updates. Save, leave Home, reopen the scene and the actor: nothing lost.

## Workflow checklist

Add a `checklist` to `findings.json` (see the [findings format](../findings-format.md)) and the same
table to the report, one row per step above:

| Step | Result | Evidence | Note |
|---|---|---|---|
| 1 Create an actor | pass, partial, fail or blocked | screenshot | what went wrong or what you couldn't reach |

**blocked** means an earlier step's failure stopped you; say which. Every partial or fail needs a
finding.

## Scores

Rate 1 to 5, each with a reason: setup and skeleton fit, posing and IK, presets and their previews,
keys and timing, actors in scenes with frame-by-frame drawing, export, reliability. Say whether it's faster than drawing
the same shot frame by frame.
