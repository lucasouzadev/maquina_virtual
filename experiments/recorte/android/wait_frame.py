"""Wait for the emulator compositor to display the current QA scene."""

import os
import struct
import subprocess
import sys
import time

serial = os.environ.get("LAB_ANDROID_SERIAL")
adb = ["adb", "-s", serial] if serial else ["adb"]


def colors(frame):
    width, height, pixel_format = struct.unpack_from("<III", frame)
    offset = len(frame) - width * height * 4
    if pixel_format not in (1, 2) or offset not in (12, 16):
        raise ValueError(f"Formato inesperado de tela: {width} x {height}, {pixel_format}")

    halves = []
    for left in (0.07, 0.52):
        purple = amber = 0
        for row in range(24):
            y = int(height * (.24 + row * .017))
            for column in range(20):
                x = int(width * (left + column * .019))
                pos = offset + 4 * (y * width + x)
                r, g, b = frame[pos:pos + 3]
                purple += b > r + 15 and b > g + 24 and r > g + 6
                amber += r > 125 and r > g + 15 and g > b + 17
        halves.append((purple, amber))
    return halves


def matches(scene, counts):
    (left_purple, left_amber), (right_purple, right_amber) = counts
    return {
        "inicio": left_purple > 28 and right_purple > 22 and right_amber < 20,
        "grade": left_purple > 25 and right_amber > 26,
        "salvos": left_amber > 26 and right_amber < 20
    }[scene]


def main():
    state = sys.argv[1]
    deadline = time.monotonic() + 80
    last_counts = None
    while time.monotonic() < deadline:
        frame = subprocess.check_output([*adb, "exec-out", "screencap"], timeout=14)
        if len(frame) >= 16:
            last_counts = colors(frame)
            if matches(state, last_counts):
                print(f"Frame Android confirmado: {state} {last_counts}", flush=True)
                break
        time.sleep(1)
    else:
        raise SystemExit(f"A tela {state} foi preparada, mas o Android não a mostrou no compositor: {last_counts}")


if __name__ == "__main__":
    main()
