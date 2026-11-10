# Shared student design system

Existing Material 3, Indigo/Teal stage schemes, IBM Plex Arabic / Inter, native LTR mathematics and stable Compose BOM are retained. No build-tool or UI dependency version was upgraded.

StudentExperienceTokens centralizes 28dp panels, 18dp compact shapes, 64dp Home circle, 32dp overlap, 48dp touch minimum and 640dp reading width. StudentPanel, StudentAvatar, ModernStudentBottomBar and ModernStudentRail are shared by both stages. Navigation/tools use one Material Rounded family, with directional symbols mirrored explicitly.

Opaque readable surfaces with restrained tonal gradients provide the soft-glass effect without an expensive backdrop blur. Existing Material dialogs, sheets, snackbars and error components are reused. Failed storage is shown as unavailable instead of invented zero progress. Pose identity fallback is neutral and stable.

The journey motion preference suppresses animated jumps; system animation scaling remains respected by Compose transitions. It is not a promise that every legacy animation has a separate new preference. Shared legacy tools inherit the current theme; this campaign does not claim every historical teacher/demo screen was redesigned.

Text bounds and navigation geometry are exercised in 72 host configurations. Pixel contrast, shadow/focus artifacts, screen-reader traversal and actual frame timing still need visual/device review.

Technical references read: https://developer.android.com/develop/ui/compose/designsystems/material3 and https://developer.android.com/develop/ui/compose/components/navigation-bar .
