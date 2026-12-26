#!/usr/bin/env python3
"""Extract declared licenses for the resolved Android runtime graph from Gradle's metadata cache."""

from __future__ import annotations

import argparse
import json
import re
import xml.etree.ElementTree as ET
from pathlib import Path


DEPENDENCY = re.compile(
    r"^\s*(?:\|\s*)*(?:\+---|\\---)\s+([A-Za-z0-9_.-]+):([A-Za-z0-9_.-]+):(.+?)"
    r"\s*(?:->\s+([^\s(]+))?(?:\s+\([^)]*\))?$"
)


def runtime_coordinates(reports: list[Path]) -> set[tuple[str, str, str]]:
    coordinates: set[tuple[str, str, str]] = set()
    for report in reports:
        for line in report.read_text(encoding="utf-8").splitlines():
            if "(c)" in line:
                continue
            match = DEPENDENCY.search(line)
            if not match:
                continue
            group, artifact, requested, selected = match.groups()
            version = selected or requested
            if version and not version.startswith("{"):
                coordinates.add((group, artifact, version))
    return coordinates


def pom_licenses(path: Path) -> list[tuple[str, str]]:
    try:
        root = ET.parse(path).getroot()
    except (ET.ParseError, OSError):
        return []
    result = []
    for license_node in root.findall(".//{*}licenses/{*}license"):
        name = (license_node.findtext("{*}name") or "").strip()
        url = (license_node.findtext("{*}url") or "").strip()
        if name or url:
            result.append((name or "License URL", url))
    return result


def module_licenses(path: Path) -> list[tuple[str, str]]:
    try:
        data = json.loads(path.read_text(encoding="utf-8"))
    except (json.JSONDecodeError, OSError):
        return []
    result = []
    for item in data.get("component", {}).get("licenses", []):
        result.append((
            (item.get("license") or "License URL").strip(),
            (item.get("licenseUrl") or "").strip(),
        ))
    return result


def locate_metadata(cache: Path, group: str, artifact: str, version: str):
    directory = cache / group.replace(".", "/") / artifact / version
    if not directory.exists():
        return [], []
    poms = [path for path in directory.rglob("*.pom")]
    modules = [path for path in directory.rglob("*.module")]
    return poms, modules


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("--cache", type=Path, required=True)
    parser.add_argument("--output", type=Path, required=True)
    parser.add_argument("reports", nargs="+", type=Path)
    args = parser.parse_args()

    rows = []
    for group, artifact, version in sorted(runtime_coordinates(args.reports)):
        poms, modules = locate_metadata(args.cache, group, artifact, version)
        licenses = []
        source = []
        for path in poms:
            licenses.extend(pom_licenses(path))
            source.append("POM")
        if not licenses:
            for path in modules:
                licenses.extend(module_licenses(path))
                source.append("Gradle module metadata")
        unique = sorted(set(licenses))
        declaration = "; ".join(
            f"{name}" + (f" ({url})" if url else "")
            for name, url in unique
        ) or "No declaration found"
        rows.append((f"{group}:{artifact}:{version}", declaration, ", ".join(sorted(set(source))) or "No cached metadata"))

    declared = sum(1 for _, license_text, _ in rows if license_text != "No declaration found")
    output = [
        "# Android runtime dependency license declarations",
        "",
        "Generated from the resolved release/debug runtime dependency reports and Gradle's local POM/module-metadata cache.",
        "",
        f"- Resolved coordinates: {len(rows)}",
        f"- Coordinates with a declared license: {declared}",
        f"- Coordinates with no declaration in cached metadata: {len(rows) - declared}",
        "",
        "This is a metadata extraction aid, not a legal determination. A declaration may be incomplete, inaccurate, multi-licensed, or require separate notices. Review package source archives and vendor notices for exceptions and bundled third-party components.",
        "",
        "| Resolved coordinate | Declared license metadata | Metadata source |",
        "|---|---|---|",
    ]
    for coordinate, license_text, source in rows:
        clean = lambda value: value.replace("|", "\\|").replace("\n", " ")
        output.append(f"| {clean(coordinate)} | {clean(license_text)} | {clean(source)} |")
    args.output.parent.mkdir(parents=True, exist_ok=True)
    args.output.write_text("\n".join(output) + "\n", encoding="utf-8")


if __name__ == "__main__":
    main()
