#!/usr/bin/env python3
"""Run experiments and collect platform screenshots in a common format."""

import argparse
import json
import os
from pathlib import Path
import platform
import re
import shutil
import struct
import subprocess
import sys
from tempfile import TemporaryDirectory
from datetime import datetime, timezone

ROOT = Path(__file__).resolve().parents[1]
PLATFORMS = ("ios", "android", "macos", "windows")
HOSTS = {"ios": "Darwin", "macos": "Darwin", "windows": "Windows"}
TOOLS = {"ios": "xcrun", "android": "adb", "macos": "screencapture", "windows": "powershell.exe"}


def slug(value):
    if not re.fullmatch(r"[a-z0-9]+(?:-[a-z0-9]+)*", value):
        raise argparse.ArgumentTypeError("use letras minúsculas, números e hífens")
    return value


def status(target):
    host = HOSTS.get(target)
    if host and platform.system() != host:
        return f"requer um host {host}"
    tool = TOOLS[target]
    if not shutil.which(tool):
        return f"{tool} não encontrado no PATH"
    return None


def require_host(target):
    issue = status(target)
    if issue:
        raise ValueError(f"{target}: {issue}")


def output(command, timeout=30):
    return subprocess.check_output(command, text=True, timeout=timeout).strip()


def ios_devices():
    # A cold CoreSimulator service can spend minutes mounting bundled runtimes.
    data = json.loads(output(["xcrun", "simctl", "list", "devices", "available", "-j"], timeout=240))
    for runtime, devices in data["devices"].items():
        version = re.search(r"\.iOS-(\d+(?:-\d+)*)", runtime)
        if version:
            for device in devices:
                yield version[1].replace("-", "."), device


def boot_ios(args):
    require_host("ios")
    candidates = [
        (version, device) for version, device in ios_devices()
        if (args.target == device["udid"] if args.target else device["name"].startswith("iPhone"))
    ]
    if not candidates:
        raise ValueError("nenhum iPhone Simulator disponível ou UDID inválido")
    version, device = max(candidates, key=lambda item: tuple(map(int, item[0].split("."))))
    udid = device["udid"]
    print(f"Iniciando {device['name']} com iOS {version}", file=sys.stderr)
    if device["state"] == "Shutdown":
        subprocess.run(["xcrun", "simctl", "boot", udid], check=True, timeout=90, stdout=sys.stderr)
    subprocess.run(["xcrun", "simctl", "bootstatus", udid, "-b"], check=True, timeout=240, stdout=sys.stderr)
    print(udid)


def one_target(matches, name):
    if len(matches) != 1:
        raise ValueError(f"{name}: encontrados {len(matches)} alvos ativos. Indique um com --target.")
    return matches[0]


def capture_with(target, requested, destination):
    if target == "ios":
        requested = requested or os.environ.get("LAB_IOS_UDID")
        devices = [(version, device) for version, device in ios_devices() if device["state"] == "Booted"]
        selected = [(version, device) for version, device in devices if not requested or requested == device["udid"]]
        version, device = one_target(selected, "iOS")
        udid = device["udid"]
        subprocess.run(["xcrun", "simctl", "io", udid, "screenshot", str(destination)], check=True, timeout=30)
        return {"device": device["name"], "os": f"iOS {version}", "target": udid}

    if target == "android":
        requested = requested or os.environ.get("LAB_ANDROID_SERIAL")
        rows = output(["adb", "devices"]).splitlines()[1:]
        devices = [fields[0] for row in rows if len(fields := row.split()) == 2 and fields[1] == "device"]
        serial = one_target([device for device in devices if not requested or requested == device], "Android")
        adb = ["adb", "-s", serial]
        with destination.open("wb") as image:
            subprocess.run([*adb, "exec-out", "screencap", "-p"], stdout=image, check=True, timeout=30)
        model = output([*adb, "shell", "getprop", "ro.product.model"])
        version = output([*adb, "shell", "getprop", "ro.build.version.release"])
        return {"device": model, "os": f"Android {version}", "target": serial}

    if not requested or not re.fullmatch(r"[1-9][0-9]*", requested):
        hint = "ID da janela" if target == "macos" else "PID do aplicativo"
        raise ValueError(f"informe --target com o {hint} para capturar")

    if target == "macos":
        command = ["screencapture", "-x", "-o", "-t", "png", "-l", requested, str(destination)]
    else:
        command = ["powershell.exe", "-NoProfile", "-File", str(ROOT / "scripts/capture-windows.ps1"),
                   "-AppPid", requested, "-OutputPath", str(destination)]
    subprocess.run(command, check=True, timeout=30)
    return {"device": platform.machine(), "os": platform.platform(), "target": requested}


def png_dimensions(path):
    with path.open("rb") as image:
        header = image.read(24)
        if len(header) != 24 or header[:16] != b"\x89PNG\r\n\x1a\n\x00\x00\x00\x0dIHDR":
            raise ValueError(f"PNG inválido: {path}")
        image.seek(-12, os.SEEK_END)
        if image.read() != b"\x00\x00\x00\x00IEND\xaeB\x60\x82":
            raise ValueError(f"PNG incompleto: {path}")
    width, height = struct.unpack(">II", header[16:])
    if min(width, height) < 2:
        raise ValueError(f"PNG sem área útil: {path}")
    return width, height


def capture(args):
    require_host(args.platform)
    folder = Path(args.output or os.environ.get("LAB_OUTPUT") or ROOT / "artifacts" /
                  args.experiment / args.platform).resolve()
    folder.mkdir(parents=True, exist_ok=True)
    screenshot = folder / f"{args.state}.png"
    with TemporaryDirectory(dir=folder) as temporary:
        image = Path(temporary) / "capture.png"
        device = capture_with(args.platform, args.target, image)
        width, height = png_dimensions(image)
        metadata = {
            "experiment": args.experiment, "platform": args.platform, "state": args.state,
            **device, "width": width, "height": height, "screenshot": screenshot.name,
            "commit": os.environ.get("GITHUB_SHA") or output(["git", "-C", str(ROOT), "rev-parse", "HEAD"]),
            "captured_at": datetime.now(timezone.utc).isoformat(),
        }
        report = Path(temporary) / "capture.json"
        report.write_text(json.dumps(metadata, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
        image.replace(screenshot)
        report.replace(screenshot.with_suffix(".json"))
    print(screenshot)


def experiment_root(experiment):
    if experiment == "smoke":
        return ROOT / "fixtures" / "smoke"
    return ROOT / "experiments" / experiment


def adapter_path(experiment, target):
    extension = "ps1" if target == "windows" else "sh"
    return experiment_root(experiment) / "ci" / f"{target}.{extension}"


def plan(args):
    targets = PLATFORMS if args.platform == "all" else (args.platform,)
    experiment = args.experiment or "smoke"

    if args.branch:
        prefix, _, name = args.branch.partition("/")
        if prefix != "experiment" or name == "smoke":
            raise ValueError("use experiment/<slug> com um nome diferente de smoke")
        experiment = slug(name)
    elif args.base and set(args.base) != {"0"}:
        changed = subprocess.check_output(
            ["git", "-C", str(ROOT), "diff", "--no-renames", "--name-only", "-z", args.base, "HEAD", "--"],
            timeout=30,
        )
        paths = [os.fsdecode(path) for path in changed.split(b"\0") if path]
        if any(path.startswith("experiments/") and (ROOT / path).exists() for path in paths):
            raise ValueError("a main é a base do laboratório. Envie ideias para experiment/<slug>.")
        if not any(
            path == ".github/workflows/device-lab.yml" or path.startswith(("scripts/", "fixtures/smoke/"))
            for path in paths
        ):
            print("[]")
            return

    jobs = [
        {"experiment": experiment, "platform": target}
        for target in targets
        if adapter_path(experiment, target).is_file()
    ]
    if args.experiment and not jobs:
        raise ValueError(f"nenhum adaptador de {args.platform} encontrado para {experiment}")
    print(json.dumps(jobs, separators=(",", ":")))


def run(args):
    require_host(args.platform)
    experiment = experiment_root(args.experiment)
    windows = args.platform == "windows"
    adapter = adapter_path(args.experiment, args.platform)
    if not adapter.is_file():
        raise ValueError(f"adaptador ausente: {adapter.relative_to(ROOT)}")
    destination = ROOT / "artifacts" / args.experiment / args.platform
    destination.mkdir(parents=True, exist_ok=True)
    # Stage each run separately so stale captures cannot make a failed run pass.
    with TemporaryDirectory(dir=destination) as temporary:
        env = {**os.environ, "LAB_ROOT": str(ROOT), "LAB_OUTPUT": temporary,
               "LAB_EXPERIMENT": args.experiment}
        interpreter = ["powershell.exe", "-NoProfile", "-File"] if windows else ["bash"]
        subprocess.run([*interpreter, str(adapter)], cwd=experiment, env=env, check=True)
        staging = Path(temporary)
        captures = sorted(staging.glob("*.png"))
        if not captures:
            raise ValueError(f"{adapter.name} terminou sem capturas PNG")
        for image in captures:
            png_dimensions(image)
            report = image.with_suffix(".json")
            metadata = json.loads(report.read_text(encoding="utf-8"))
            expected = (args.experiment, args.platform, image.name)
            if (metadata["experiment"], metadata["platform"], metadata["screenshot"]) != expected:
                raise ValueError(f"metadados incompatíveis: {report.name}")
        for image in captures:
            image.replace(destination / image.name)
            report = image.with_suffix(".json")
            report.replace(destination / report.name)
    print(destination)


def doctor(_args):
    print(f"Host: {platform.platform()}")
    for target in PLATFORMS:
        issue = status(target)
        print(f"{target}: {issue or 'CLI disponível; confira o dispositivo ou a janela antes da captura'}")


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    commands = parser.add_subparsers(dest="command", required=True)
    commands.add_parser("doctor").set_defaults(action=doctor)
    planner = commands.add_parser("plan")
    selection = planner.add_mutually_exclusive_group()
    selection.add_argument("--base", help="commit base para verificar mudanças na infraestrutura")
    selection.add_argument("--branch", help="branch experiment/<slug> para testar uma ideia")
    selection.add_argument("--experiment", type=slug)
    planner.add_argument("--platform", choices=("all", *PLATFORMS), default="all")
    planner.set_defaults(action=plan)
    boot = commands.add_parser("boot-ios")
    boot.add_argument("--target", help="UDID do simulador")
    boot.set_defaults(action=boot_ios)
    for name, action in (("run", run), ("capture", capture)):
        command = commands.add_parser(name)
        command.add_argument("platform", choices=PLATFORMS)
        command.add_argument("experiment", type=slug)
        command.set_defaults(action=action)
        if name == "capture":
            command.add_argument("state", type=slug)
            command.add_argument("--target", help="UDID iOS, serial Android, ID da janela macOS ou PID Windows")
            command.add_argument("--output", help="pasta de destino das capturas")
    args = parser.parse_args()
    try:
        args.action(args)
    except (argparse.ArgumentTypeError, ValueError, OSError, KeyError, subprocess.SubprocessError) as error:
        parser.exit(1, f"lab: {error}\n")


if __name__ == "__main__":
    main()
