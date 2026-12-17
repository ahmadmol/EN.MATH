# usage: source drive.sh; source measure.sh; measure_all <label>   (the installed release is measured; raw output in R/<label>/)
snap(){ adb shell "for t in /proc/$1/task/*; do cat \$t/stat 2>/dev/null; echo; done" > $2; }   # per-thread cpu ticks
scen(){ # $1 label dir, $2 scenario name, $3 command to run during measurement
  local d=$1 n=$2; local p=$(pid)
  gfx_reset; snap $p $d/$n.t0; local t0=$(date +%s.%N)
  eval "$3"
  local t1=$(date +%s.%N); snap $p $d/$n.t1; echo "$t0 $t1" > $d/$n.wall
  adb shell dumpsys gfxinfo $P > $d/$n.gfx; adb shell dumpsys meminfo $P > $d/$n.mem
  focus_ok || echo "WARN focus lost in $n" | tee -a $d/warn.txt
}
taps(){ for i in $(seq $1); do adb shell input tap 540 650; sleep ${2:-1.0}; done; }
navloop(){ for i in $(seq $1); do tap 143 2330 0.7; tap 800 550 0.9; adb shell input keyevent BACK; sleep 0.7; tap 937 2360 0.7; done; }
startup(){ # $1 dir
  local d=$1; : > $d/startup.txt
  for i in $(seq 10); do adb shell am start -S -W -n $A | grep -E "LaunchState|TotalTime" | tr '\n' ' ' | sed 's/^/cold /' >> $d/startup.txt; echo >> $d/startup.txt; sleep 2; done
  for i in $(seq 10); do adb shell am start -W --activity-clear-task -f 0x10008000 -n $A | grep -E "LaunchState|TotalTime" | tr '\n' ' ' | sed 's/^/warm /' >> $d/startup.txt; echo >> $d/startup.txt; sleep 2; done
  for i in $(seq 10); do adb shell input keyevent HOME; sleep 1.5; adb shell am start -W -n $A | grep -E "LaunchState|TotalTime" | tr '\n' ' ' | sed 's/^/hot /' >> $d/startup.txt; echo >> $d/startup.txt; sleep 1.5; done
}
measure_all(){
  local d=R/$1; rm -rf $d; mkdir -p $d
  echo "[$1] startup"; startup $d
  echo "[$1] S1 single character (Leen, profile, 20 s)"; onboard g9 1; to_profile; sleep 3; scen $d s1_single "sleep 20"
  echo "[$1] S3 state changes (26 taps, 1 s)"; scen $d s3_states "taps 26 1.0"
  echo "[$1] S4 fast navigation (15 loops)"; tap 937 2360 1.5; adb shell input keyevent BACK; sleep 1; to_home; scen $d s4_nav "navloop 15"
  echo "[$1] leak trend"; for k in 1 2 3; do navloop 10; sleep 2; adb shell dumpsys meminfo $P > $d/leak_$k.mem; done
  adb shell input keyevent HOME; sleep 10; adb shell dumpsys meminfo $P > $d/leak_bg.mem; adb shell am start -n $A >/dev/null; sleep 2
  echo "[$1] S2 two characters (onboarding character choice, 20 s)"
  adb shell am start -S -W -n $A >/dev/null; sleep 3; tap 240 2290 1.8; tap 240 2290 1.8; tap 240 2290 2; tap 877 1100 0.8; tap 540 2290 3
  scen $d s2_two "sleep 20"
  echo "[$1] BAC: S1 + S3 (Salma)"; onboard bac 2; to_profile; sleep 3; scen $d s1b_single "sleep 20"; scen $d s3b_states "taps 26 1.0"
  echo "[$1] trace: main thread during state changes"; onboard g9 2; to_profile; sleep 2
  (adb shell atrace -t 14 -b 16384 view gfx -a $P > $d/trace.txt) & sleep 1.5; taps 12 1.0; wait
  echo "[$1] done"
}
energy(){ # $1 label: 180 s on Salma's profile, a state change every 3 s (clips), screen on
  local d=R/$1; onboard bac 2; to_profile; sleep 2
  adb shell dumpsys battery unplug; adb shell dumpsys batterystats --reset >/dev/null
  local p=$(pid); snap $p $d/energy.t0; date +%s.%N > $d/energy.wall
  taps 60 3.0
  snap $p $d/energy.t1; date +%s.%N >> $d/energy.wall
  adb shell dumpsys batterystats > $d/energy.bs; adb shell dumpsys battery reset
  focus_ok || echo "WARN focus lost in energy" | tee -a $d/warn.txt
}
