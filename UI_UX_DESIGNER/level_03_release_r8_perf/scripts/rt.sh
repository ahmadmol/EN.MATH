# background memory (10 s / 30 s) and time from coming back to the first visible motion. $1 label, $2 reps
rt(){
  local d=R/$1; mkdir -p $d/rt
  onboard g9 2; to_profile; sleep 12           # Yazan: his welcome gesture done, the idle replays running
  for r in $(seq ${2:-3}); do
    adb shell input keyevent HOME; sleep 10; adb shell dumpsys meminfo $P > $d/rt/bg10_$r.mem
    sleep 20; adb shell dumpsys meminfo $P > $d/rt/bg30_$r.mem
    adb shell screenrecord --size 540x1200 --bit-rate 12000000 --time-limit 5 /sdcard/rt.mp4 & sleep 0.8
    adb shell am start -n $A >/dev/null; wait
    adb pull /sdcard/rt.mp4 $d/rt/back_$r.mp4 >/dev/null; adb shell rm /sdcard/rt.mp4
    focus_ok || echo "WARN focus lost in rt $r" | tee -a $d/warn.txt
    sleep 6
  done
}
