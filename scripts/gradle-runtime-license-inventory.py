#!/usr/bin/env python3
"""Extract declared licenses for resolved Android runtime dependencies."""

from __future__ import annotations

import argparse
import concurrent.futures
import re
import urllib.error
import urllib.request
import xml.etree.ElementTree as ET
from pathlib import Path


DEPENDENCY = re.compile(
    r"^\s*(?:\|\s*)*(?:\+---|\\---)\s+([A-Za-z0-9_.-]+):([A-Za-z0-9_.-]+):(.+?)"
    r"\s*(?:->\s+([^\s(]+))?(?:\s+\([^)]*\))?$"
)

CENTRAL = "https://repo.maven.apache.org/maven2"
GOOGLE = "https://dl.google.com/dl/android/maven2"
CEFRIUM = "https://maven.cefrium.com"
GOOGLE_GROUP_PREFIXES = (
    "androidx.",
    "com.android.",
    "com.google.android.gms",
    "com.google.android.firebase",
    "com.google.firebase",
    "com.google.mlkit",
    "com.google.android.datatransport",
)


def runtime_coordinates(reports: list[Path]) -> set[tuple[str, str, str]]:
    coordinates: set[tuple[str, str, str]] = set()
    for report in reports:
        for line in report.read_text(encoding="utf-8").splitlines():
            if "(c)" in line:
                continue
            match = DEPENDENCY.match(line)
            if not match:
                continue
            group, artifact, requested, selected = match.groups()
            version = selected or requested
            if version and not version.startswith("{"):
                coordinates.add((group, artifact, version))
    return coordinates


def parse_pom(data: bytes) -> list[tuple[str, str]]:
    try:
        root = ET.fromstring(data)
    except ET.ParseError:
        return []
    licenses = []
    for node in root.findall(".//{*}licenses/{*}license"):
        name = (node.findtext("{*}name") or "").strip()
        url = (node.findtext("{*}url") or "").strip()
        if name or url:
            licenses.append((name or "License URL", url))
    return sorted(set(licenses))


def cached_pom(cache: Path | None, group: str, artifact: str, version: str):
    if cache is None:
        return None
    directory = cache / group.replace(".", "/") / artifact / version
    if not directory.exists():
        return None
    matches = list(directory.rglob(f"{artifact}-{version}.pom"))
    return matches[0] if matches else None


def repositories(group: str) -> list[str]:
    if group == "com.cefrium":
        return [CEFRIUM, CENTRAL, GOOGLE]
    if group.startswith(GOOGLE_GROUP_PREFIXES):
        return [GOOGLE, CENTRAL]
    return [CENTRAL, GOOGLE]


def license_for_coordinate(coordinate, cache: Path | None):
    group, artifact, version = coordinate
    cached = cached_pom(cache, group, artifact, version)
    if cached:
        licenses = parse_pom(cached.read_bytes())
        if licenses:
            return coordinate, licenses, "Gradle artifact cache"

    relative = f"{group.replace('.', '/')}/{artifact}/{version}/{artifact}-{version}.pom"
    errors = []
    for base in repositories(group):
        url = f"{base}/{relative}"
        request = urllib.request.Request(
            url,
            headers={"User-Agent": "ArcaneBrowser-DependencyLicenseInventory/1.0"},
        )
        try:
            with urllib.request.urlopen(request, timeout=15) as response:
                licenses = parse_pom(response.read())
            if licenses:
                return coordinate, licenses, url
            errors.append(f"{url}: POM contains no license declaration")
        except (urllib.error.URLError, TimeoutError, OSError) as error:
            errors.append(f"{url}: {error}")
    return coordinate, [], "; ".join(errors)


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("--cache", type=Path)
    parser.add_argument("--output", type=Path, required=True)
    parser.add_argument("reports", nargs="+", type=Path)
    args = parser.parse_args()

    coordinates = sorted(runtime_coordinates(args.reports))
    with concurrent.futures.ThreadPoolExecutor(max_workers=8) as executor:
        results = list(executor.map(lambda item: license_for_coordinate(item, args.cache), coordinates))

    rows = []
    for coordinate, licenses, source in sorted(results):
        declaration = "; ".join(
            f"{name}" + (f" ({url})" if url else "")
            for name, url in licenses
        ) or "No declaration found"
        rows.append((":".join(coordinate), declaration, source or "No metadata source"))

    declared = sum(1 for _, license_text, _ in rows if license_text != "No declaration found")
    output = [
        "# Android runtime dependency license declarations",
        "",
        "Extracted from the resolved component POMs. POM declarations are vendor-supplied metadata, not a legal determination; verify package contents, source notices, license alternatives, and bundled third-party code separately.",
        "",
        f"- Resolved external coordinates: {len(rows)}",
        f"- Coordinates with a declared license: {declared}",
        f"- Coordinates with no declaration: {len(rows) - declared}",
        "",
        "| Resolved coordinate | Declared license metadata | POM source or retrieval result |",
        "|---|---|---|",
    ]
    for coordinate, license_text, source in rows:
        clean = lambda value: value.replace("|", "\\|").replace("\n", " ")
        output.append(f"| {clean(coordinate)} | {clean(license_text)} | {clean(source)} |")

    args.output.parent.mkdir(parents=True, exist_ok=True)
    args.output.write_text("\n".join(output) + "\n", encoding="utf-8")
    print(
        f"License metadata: {declared}/{len(rows)} coordinates declared; "
        f"{len(rows) - declared} without declarations."
    )


if __name__ == "__main__":
    main()
