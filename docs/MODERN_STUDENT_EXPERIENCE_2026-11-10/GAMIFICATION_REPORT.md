# Learning days, energy and Gems

Learning days are derived from persisted original-fractions/BAC practice attempts with actual submitted answers. The captured profile timezone determines local epoch days, including DST. Event IDs are deduplicated; multiple sessions on one date count once. A gap changes the current streak without deleting prior active-day history. Backward-clock anomalies and future events are rejected/deferred by a local high-water check. This is a local consistency guard, not trusted server time or tamper-proof anti-cheat.

Opening the app, browsing references/PDFs, saving bookmarks, plan edits, internal 192-bank QA sessions and unreviewed Nature sessions do not create new learning-day credit. Historical original practice evidence can restore days; no historical Gems reward is synthesized. The seven-day view opens real daily session counts.

EnergyMode is UNLIMITED. No decrement, lockout, purchase, advertisement or rewarded video is implemented. The UI shows infinity as this policy, not a fake numeric balance.

The existing SQLite Gems implementation, schema, policy, reward IDs and idempotency constraints are unchanged. Home/Profile read the actual current-owner wallet state and show unavailable/guest states honestly. New QA code has no wallet reward path. Existing SQLite and coordinator regression suites remain included.
