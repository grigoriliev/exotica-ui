"""Require successful executions of both radial suites after clean verify."""
from pathlib import Path
from xml.etree import ElementTree

reports = Path("foundations/radial-gauge/javafx/target/surefire-reports")
for suite in ("RadialScaleTest", "RadialToolkitTest"):
    path = reports / f"TEST-dev.exoticaui.javafx.radialgauge.{suite}.xml"
    if not path.is_file():
        raise SystemExit(f"Missing {suite} report at {path}")
    result = ElementTree.parse(path).getroot()
    executed = int(result.attrib["tests"]) - int(result.get("skipped", 0))
    if executed <= 0 or int(result.attrib["errors"]) or int(result.attrib["failures"]):
        raise SystemExit(f"No successful suite run for {suite}. Check {path}")
    print(f"{suite} passed ({executed} executed)")
