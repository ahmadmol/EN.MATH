# Student experience before / after

| Area | 1.0.5 behavior | Current implementation |
|---|---|---|
| Navigation | Separate subject/training tabs; shallow Home overlap | Curriculum, Tools, central circular Home, Progress, Profile; adaptive rail |
| Grade 9 Home | Required subject choice and separate subject journeys | One continuous 32-lesson journey; book/unit sheets jump within it |
| Home density | Tools mixed into the lower Home | Status, greeting, measured learning, selector, journey, weekly plan |
| Books / units | Source metadata and plan actions before lessons | Counts and lessons first; source/plan information secondary |
| Identity | Stage-specific generic student illustrations | UUID-owned companion identity; explicit temporary neutral artwork |
| Exercises | Six-question Nature draft plus original fractions pilot | 192 distinct QA records, six types, persisted answers/hints/wrong responses, teacher-deferred marking |
| Progress | Separate original practice evidence | Retained evidence plus internal-QA history/notebook; no whole-curriculum mastery inference |
| BAC | Its separate previous source path | Same shared modern journey/navigation/profile design; 63 source references retained |

This table describes code and host evidence. The visual directory contains 144 current Compose fixture renders and a local gallery; no historical screenshot or concept reference is presented as current output. See QA_RESULTS.md for coverage and device limits.
