"""Require successful executions of logic and toolkit suites after clean verify."""
from pathlib import Path
from xml.etree import ElementTree

modules = [
    ("foundations/radial-gauge/javafx", "radialgauge", ("RadialScaleTest", "RadialToolkitTest")),
    ("showcase/javafx", "showcase", ("RangeDraftTest", "ShowcaseToolkitTest")),
]
for module, package, suites in modules:
    reports = Path(module) / "target/surefire-reports"
    for suite in suites:
        path = reports / f"TEST-dev.exoticaui.javafx.{package}.{suite}.xml"
        if not path.is_file():
            raise SystemExit(f"Missing {suite} report at {path}")
        result = ElementTree.parse(path).getroot()
        executed = int(result.attrib["tests"]) - int(result.get("skipped", 0))
        if executed <= 0 or int(result.attrib["errors"]) or int(result.attrib["failures"]):
            raise SystemExit(f"No successful suite run for {suite}. Check {path}")
        print(f"{suite} passed ({executed} executed)")
