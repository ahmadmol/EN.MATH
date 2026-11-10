# Navigation and journey

Logical tab order is Curriculum, Tools, Home, Progress, Profile; Compose mirrors it in RTL and Home stays central. Phones measure the complete circular hit target. Tablets use the shared rail, whose width grows with font scale. The five tabs retain their saved state in both stages.

Legacy g9/algebra, g9/geometry, g9/exercises, source, lesson, book, topic, solver, planner, wallet and result destinations remain registered. Existing lesson IDs and stable content routes were not rekeyed. Source/book/unit/result tags remain. New root tags are nav-study, nav-tools, nav-home, nav-progress and nav-profile. Former subject-picker/switch controls are intentionally superseded by journey-select-* and journey-jump-* controls; corresponding tests were updated rather than retaining fake hidden buttons.

Each research retains station-<id>, station-label-<id> and home-research-<id> tags. Tapping opens a lesson sheet with actual availability and a real lesson/practice action. All ten G9 units and all 32 stations are in the same lazy list. Unit positions derive from the same catalog and four header items; saved anchors store existing research IDs. No lock or source visit grants mastery.

Host tests traverse all G9 stations, both BAC books / all 14 units / all 63 references, select algebra/geometry units, check reverse-scroll geometry and per-owner restoration. Modal button visibility and semantics are verified; native modal touch dispatch in Robolectric is not accepted as device gesture evidence.
