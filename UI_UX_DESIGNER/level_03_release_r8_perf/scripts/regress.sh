set_theme_motion(){ # on Me: $1 dark|light, $2 reduced|full
  tap 120 190 2
  [ "$1" = dark ] && tap 175 812 1.2
  [ "$2" = reduced ] && tap 190 1240 1.2
  adb shell input keyevent BACK; sleep 1.5
}
states_rec(){ # $1 name $2 stage $3 which $4 theme $5 motion
  onboard $2 $3; to_me; set_theme_motion $4 $5; tap 800 550 2.5
  adb shell screenrecord --size 540x1200 --bit-rate 10000000 --time-limit 19 /sdcard/rg.mp4 & sleep 1.5
  for i in $(seq 13); do adb shell input tap 540 650; sleep 1.3; done; wait
  adb pull /sdcard/rg.mp4 RG/$1.mp4 >/dev/null; adb shell rm /sdcard/rg.mp4
  focus_ok || echo "WARN focus lost in $1"
}
