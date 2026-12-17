# EN.MATH L3 phone perf driver (sourced). Same taps for the baseline and the new release.
export MSYS_NO_PATHCONV=1
P=com.ahmadmol.enmath.l3
A=$P/com.ahmadmol.enmath.android.MainActivity
tap(){ adb shell input tap $1 $2; sleep ${3:-1.4}; }
focus_ok(){ adb shell dumpsys window | grep -m1 mCurrentFocus | grep -q "$P"; }
pid(){ adb shell pidof $P | tr -d '\r'; }

# cold start + onboarding to home. $1 = g9|bac, $2 = 1 (first character) | 2 (second)
onboard(){
  adb shell am start -S -W -n $A >/dev/null; sleep 3
  tap 240 2290 1.8; tap 240 2290 1.8; tap 240 2290 2       # 3 intro pages
  if [ "$1" = bac ]; then tap 850 1905 0.8; else tap 877 1100 0.8; fi
  tap 540 2290 2                                         # stage -> name + character
  [ "${2:-1}" = 2 ] && tap 290 1300 0.8
  tap 540 2290 1.8
  for i in 1 2 3 4 5 6; do                               # the remaining steps differ per stage: read the screen
    adb shell uiautomator dump /sdcard/u.xml >/dev/null 2>&1; x=$(adb shell cat /sdcard/u.xml)
    if echo "$x" | grep -q 'text="الرئيسية"'; then return 0
    elif echo "$x" | grep -q 'تخطَّ وابدأ'; then tap 540 2296 1.8
    elif echo "$x" | grep -q 'text="إلى الرئيسية"'; then tap 578 2290 2.5
    else tap 540 2290 1.8; fi
  done; echo "onboard: home not reached"; return 1
}
to_me(){ tap 143 2330 2; }
to_profile(){ tap 143 2330 2; tap 800 550 2.5; }
to_home(){ tap 937 2360 2; }

# cpu ticks of the process and of its main thread (utime+stime, field 14+15)
ticks(){ adb shell "cat /proc/$1/stat; echo; cat /proc/$1/task/$1/stat" | awk 'NF>15{print $14+$15}' | tr '\n' ' '; }
gfx_reset(){ adb shell dumpsys gfxinfo $P reset >/dev/null; }
gfx(){ adb shell dumpsys gfxinfo $P | grep -E "Total frames rendered|Janky frames|percentile|Number (Missed|High input|Slow UI|Slow bitmap|Slow issue|Frame deadline)" | grep -v legacy | head -16; }
mem(){ adb shell dumpsys meminfo $P | grep -E "^ *(Native Heap|Dalvik Heap|Graphics|TOTAL PSS|Activities|Views):?" | head -8; }
