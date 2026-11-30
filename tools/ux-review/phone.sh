# adb helpers for the UX review panel. Usage, from a POSIX shell:
#   export KF_DEVICE=<adb serial> KF_UX_OUT=notes/ux-review/<date>/<persona>
#   source tools/ux-review/phone.sh
# KF_PACKAGE defaults to the debug build; use com.donnclab.kinetiframe for a release build.
# zsh doesn't split "$A shell ..." into words the way sh does; make it behave like sh.
[ -n "${ZSH_VERSION:-}" ] && setopt SH_WORD_SPLIT
: "${KF_DEVICE:?Set KF_DEVICE to the adb serial of the phone to test}"
KF_PACKAGE="${KF_PACKAGE:-com.donnclab.kinetiframe.dev}"
KF_UX_OUT="${KF_UX_OUT:-notes/ux-review/scratch}"
# adb from PATH, else from the Android SDK, so the helpers work in a fresh shell.
ADB="${ADB:-$(command -v adb || echo "${ANDROID_HOME:-$HOME/Library/Android/sdk}/platform-tools/adb")}"
A="$ADB -s $KF_DEVICE"

# Screenshot to $KF_UX_OUT/<name>.png, printing the path.
# Foldables have two displays, where a bare screencap prints a warning instead of an image, so it
# captures the first display.
shot() {
  mkdir -p "$KF_UX_OUT"
  local display; display=$($A shell dumpsys SurfaceFlinger --display-id 2>/dev/null | head -1 | awk '{print $2}')
  timeout 20 $A exec-out screencap -p ${display:+-d "$display"} > "$KF_UX_OUT/$1.png"
  echo "$KF_UX_OUT/$1.png"
}

# On-screen text and accessibility labels with bounds: label|x1|y1|x2|y2
labels() {
  MSYS_NO_PATHCONV=1 timeout 30 $A shell uiautomator dump /sdcard/u.xml >/dev/null 2>&1
  MSYS_NO_PATHCONV=1 timeout 20 $A shell cat /sdcard/u.xml \
    | grep -o '\(text\|content-desc\)="[^"]\+"[^>]*bounds="[^"]*"' \
    | sed -E 's/(text|content-desc)="([^"]*)".*bounds="\[([0-9]+),([0-9]+)\]\[([0-9]+),([0-9]+)\]"/\2|\3|\4|\5|\6/'
}

# Tap the centre of the first element labelled exactly with the given text. Exact: "Desk" does not
# match "Hide Desk". tapc taps the first label that contains the text, when an exact one is unknown.
tapl() {
  local line; line=$(labels | awk -F'|' -v t="$1" '$1 == t { print; exit }')
  [ -z "$line" ] && { echo "missing: $1"; return 1; }
  IFS='|' read -r t x1 y1 x2 y2 <<< "$line"
  timeout 10 $A shell input tap $(( (x1 + x2) / 2 )) $(( (y1 + y2) / 2 )); echo "tapped $t"
}

tapc() {
  local line; line=$(labels | grep -F "$1" | head -1)
  [ -z "$line" ] && { echo "missing: $1"; return 1; }
  IFS='|' read -r t x1 y1 x2 y2 <<< "$line"
  timeout 10 $A shell input tap $(( (x1 + x2) / 2 )) $(( (y1 + y2) / 2 )); echo "tapped $t"
}

tap() { timeout 10 $A shell input tap "$1" "$2"; }

# Long-press at x1 y1, then drag to x2 y2 and let go: holddrag x1 y1 x2 y2. Use it for anything
# people would drag after a long-press, such as frames, layers or a project onto another.
holddrag() {
  timeout 10 $A shell input motionevent DOWN "$1" "$2"; sleep 1.2
  local i
  for i in 1 2 3 4 5 6 7 8 9 10; do
    timeout 10 $A shell input motionevent MOVE $(( $1 + ($3 - $1) * i / 10 )) $(( $2 + ($4 - $2) * i / 10 ))
  done
  sleep 0.8; timeout 10 $A shell input motionevent UP "$3" "$4"
}
longpress() { timeout 10 $A shell input swipe "$1" "$2" "$1" "$2" 800; }
swipe() { timeout 10 $A shell input swipe "$1" "$2" "$3" "$4" "${5:-300}"; }
back() { timeout 10 $A shell input keyevent KEYCODE_BACK; }
type_text() { timeout 10 $A shell input text "$(echo "$1" | sed 's/ /%s/g')"; }

# One freehand stroke through the points, sent in a single adb call: draw x1 y1 x2 y2 ...
draw() {
  local cmd="input motionevent DOWN $1 $2" lx=$1 ly=$2; shift 2
  while [ $# -ge 2 ]; do cmd="$cmd; input motionevent MOVE $1 $2"; lx=$1; ly=$2; shift 2; done
  timeout 60 $A shell "$cmd; input motionevent UP $lx $ly" >/dev/null 2>&1
}

# A rough circle of radius r around cx cy.
circle() {
  local cx=$1 cy=$2 r=$3 pts=""
  for a in 0 30 60 90 120 150 180 210 240 270 300 330 360; do
    pts="$pts $(awk -v cx="$cx" -v cy="$cy" -v r="$r" -v a="$a" \
      'BEGIN { printf "%d %d", cx + r * cos(a * 3.14159 / 180), cy + r * sin(a * 3.14159 / 180) }')"
  done
  draw $pts
}

launch() { timeout 10 $A shell monkey -p "$KF_PACKAGE" -c android.intent.category.LAUNCHER 1 >/dev/null 2>&1; }
idle_ms() { $A shell dumpsys power | grep -o 'lastUserActivityTime=[0-9]* ([0-9]* ms ago)'; }

# Clean status bar for screenshots: fixed clock, full battery, no notification icons.
demo_mode() {
  $A shell settings put global sysui_demo_allowed 1
  local b="$A shell am broadcast -a com.android.systemui.demo -e command"
  $b enter >/dev/null; $b clock -e hhmm 0930 >/dev/null; $b battery -e level 100 -e plugged false >/dev/null
  $b notifications -e visible false >/dev/null
}

# The facts a report's "run" section needs, as key=value lines: device, screen, theme and build.
build_info() {
  echo "serial=$KF_DEVICE"
  echo "model=$($A shell getprop ro.product.model | tr -d '\r')"
  echo "screen=$($A shell wm size | awk '{print $3}' | tr -d '\r')"
  echo "density=$($A shell wm density | awk '{print $3}' | tr -d '\r')"
  echo "night_mode=$($A shell cmd uimode night | awk '{print $3}' | tr -d '\r')"
  echo "package=$KF_PACKAGE"
  echo "version=$($A shell dumpsys package "$KF_PACKAGE" | grep -m1 versionName | cut -d= -f2 | tr -d '\r')"
}
