"""Exercise process death on an unlocked test device with MainActivity in front."""
import argparse
import re
import subprocess
import time


PACKAGE = "com.ktv.phone.vod"
MAIN = PACKAGE + "/.activity.MainActivity"


def check(adb, serial):
    def shell(*args):
        return subprocess.check_output([adb, "-s", serial, "shell", *args],
                                       text=True, timeout=45).strip()

    def current_task():
        for line in shell("dumpsys", "activity", "activities").splitlines():
            if ("mResumedActivity:" in line or "topResumedActivity=" in line) and MAIN in line:
                match = re.search(r"\bt(\d+)\b", line)
                if match:
                    return match.group(1)
        raise RuntimeError("Expected MainActivity in the foreground")

    task = current_task()
    previous = shell("pidof", PACKAGE)
    shell("input", "keyevent", "KEYCODE_HOME")
    time.sleep(2)
    # force-stop would discard the task and turn this into a cold-start test.
    shell("am", "kill", PACKAGE)
    time.sleep(1)
    if shell("pidof " + PACKAGE + " || true"):
        raise RuntimeError("Android did not evict the background process")
    shell("am", "start", "-W", "-a", "android.intent.action.MAIN",
          "-c", "android.intent.category.LAUNCHER", "-f", "0x10200000", "-n", MAIN)
    time.sleep(2)
    if current_task() != task:
        raise RuntimeError("Android created a different task")
    current = shell("pidof", PACKAGE)
    if not current or current == previous:
        raise RuntimeError("Expected a new process")
    print(f"Restored task {task} in a new process ({previous} -> {current})")


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("serial")
    parser.add_argument("--adb", default="adb")
    args = parser.parse_args()
    check(args.adb, args.serial)
