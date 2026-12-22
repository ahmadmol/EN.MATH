# Backup (PROF-3)

## Goal
The student saves one file with everything, and gets all of it back on this phone or another.

## Rules
- One JSON file, `enmath-backup-YYYY-MM-DD.json`: the choices (`Saved`) and the whole log. Every number is computed from the log, so it comes back the same.
- Not in the file: a test left open (`run:*`) and whether this phone was asked for notifications.
- Saved and opened with the system's file picker, so no storage permission is needed.
- The file is checked before anything changes: another app's file, a damaged one, or one from a newer version is refused. Values out of range are corrected; days that have not come yet are left out.
- *Merge*: activities missing here are added once each, with their gems; owned items are joined; the settings here stay. On a phone with no activity yet the copy is taken as it is.
- *Replace*: the copy takes the place of everything. The screen says so and suggests an export first.
- The database is written in one transaction: all of it or nothing.
- The file is not encrypted. It holds the name and the birthday, if given.

## Where
`:core` `Backup.kt`, `EM.backup()`, `EM.importBackup()`; `Store.replaceAll` in `:data`; the screens `privacy` and `legacy-import` → `migrating`.

## Checks
- [x] Tests: `BackupTest`, `SqlStoreTest`/`ProgressStoreTest`.
- [x] On the phone (2026-12-22): export, merge and replace. Replacing gave back the same 13 activities, choices and gems; merging the same file adds nothing.
- [ ] On the phone: import after «Delete all data», and on another phone.
