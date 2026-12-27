# G1 Quiz modern UI preview

Open the root in Android Studio, sync Gradle, then run. Existing SDK, JDK, Gradle and dependencies are unchanged. Kotlin-created Material views are active; original XML layouts remain.

## Answer cards
- 16sp left-aligned multiline text, 64dp minimum height, 16dp corners and 12dp spacing.
- Select or change an answer before confirming. Confirmed cards show correct/incorrect feedback with symbols and color.
- Fixed bottom Check answer / Next question action, scrollable content.
- Answer order is randomized per session and stable across restore. Relative-position answers (e.g. all of the above) retain original order.
- 58 legacy question arrays normalized; all 133 records retained. IDs 36 and 46 are flagged and excluded from practice pending factual/structural review. 131 eligible records. Original answer keys otherwise preserved; not a factual audit.
- Old preview unfinished sessions are not migrated because answer texts changed. Bookmark IDs and aggregate statistics remain.

## Test checklist
Select 10 questions; verify multiline cards, change selection before confirmation, confirm and navigate; rotate and resume, verify stable option order; test bookmarks, mistakes, dark mode, large fonts and TalkBack; check early finish. No APK rebuilt. Mock exam and detailed history are not implemented.
