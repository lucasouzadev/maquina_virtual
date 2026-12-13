"""Verify the catalog with actual Android input and accessibility XML."""

import os
import re
import subprocess
import time
import xml.etree.ElementTree as ET

serial = os.environ.get("LAB_ANDROID_SERIAL", "")
adb = ["adb", "-s", serial] if serial else ["adb"]
ui_dump = "/data/local/tmp/recorte.xml"
package = "dev.lucasouza.recorte"


def device(*args):
    return subprocess.check_output([*adb, *args], text=True, timeout=25)


def find_node(*selectors):
    deadline = time.monotonic() + 23
    while time.monotonic() < deadline:
        device("shell", "uiautomator", "dump", ui_dump)
        tree = ET.fromstring(device("shell", "cat", ui_dump))
        for node in tree.iter("node"):
            if node.attrib.get("package") != package:
                continue
            resource = node.attrib.get("resource-id", "")
            labels = (resource, resource.rsplit("/", 1)[-1], node.get("text"), node.get("content-desc"))
            if any(selector in labels for selector in selectors):
                return node
        time.sleep(.5)
    shown = [
        (node.get("package"), node.get("text"), node.get("resource-id"), node.get("content-desc"))
        for node in tree.iter("node") if node.get("text") or node.get("content-desc")
    ]
    raise AssertionError(f"Elemento ausente: {selectors}. Hierarquia: {shown}")


def tap(*selectors):
    node = find_node(*selectors)
    x1, y1, x2, y2 = map(int, re.findall(r"\d+", node.attrib["bounds"]))
    device("shell", "input", "tap", str((x1 + x2) // 2), str((y1 + y2) // 2))


find_node("Sintonia fina")
tap("recorte-grid", "Grade")
tap("recorte-card-deriva", "Abrir O mapa se abre")
find_node("O mapa se abre")
tap("recorte-save", "Salvar clipe")
find_node("Remover dos salvos")
tap("recorte-nav-saved", "Salvos")
find_node("Abrir O mapa se abre")
print("PASS Android ADB: grade → clipe → salvar → salvos")
