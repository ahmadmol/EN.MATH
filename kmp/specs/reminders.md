# Reminders and the birthday (NOTIF-1..4, PROF-1..2)

## Goal
One quiet local notification brings the student back. Nothing is sent anywhere: there is no server and no internet permission.

## Rules
| Case | Notification |
|---|---|
| A study day, nothing studied yet | the next station and its length (Grade 9: the streak from 2 days on; Baccalaureate: the days left to the exam) |
| Something was studied today, on either stage | none |
| Away | one note after 1, 3 and 7 full days without study, on the first study day that reaches it, then silence until the student returns (**provisional**) |
| The birthday | the greeting instead of the reminder, even after studying |
| Not a study day, no activity yet, reminder off | none |

- At most one a day. Times from 08:00 to 21:30; an alarm the phone holds back past 22:00 is dropped.
- The wording never blames.
- The phone is asked for permission once, after the first station is finished, if the student left the reminder on. After that only their own switch asks again.
- One source: `EM.st.remind` and `EM.st.reminder`. `EM.reminding` also needs the phone's permission, so the switch never shows «on» when nothing can arrive.
- Birthday: optional, day and month only (key `birth`, "M-D", in `pref`), asked in onboarding and in Settings, deleted with all data. 29 February is greeted on the 28th in ordinary years. In the app the greeting opens once a year over Home (`greeted`).

## Where
- `:core` `Notes.kt`: the rules (`noteFor`), pure and tested. `Device.kt`: what the app asks of the phone.
- `:androidApp` `Reminder.kt`: one inexact daily alarm (`setAndAllowWhileIdle`, no exact-alarm permission). `ReminderReceiver` reads the database when it rings, decides, and sets the next one; also after a restart, an app update and a clock change. `PhoneDevice.kt`: the permission prompt and the file pickers.

## Checks
- [x] Tests: `NotesTest`.
- [x] On the phone (Redmi Note 13, 2026-12-22): the permission prompt; the birthday note with the app swiped away from the recent apps (set for 16:00, came at 16:05, the alarm is inexact); a tap opens the app; the alarm is still set after an update.
- [ ] On the phone: the study reminder itself on a day without study, and after a restart.
