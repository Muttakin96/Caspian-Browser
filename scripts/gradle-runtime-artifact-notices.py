#!/usr/bin/env python3
"""Collect license/notice files embedded in resolved Android runtime JAR/AAR artifacts.

Metadata-only: downloads published artifacts, extracts text notice files, and never
executes or builds third-party code. Cefrium artifacts are covered by their separately
retained, signed release NOTICE/SBOM and are excluded from this generic archive.
"""

from __future__ import annotations

import argparse
import concurrent.futures
import hashlib
import io
import re
import tarfile
import time
import urllib.error
import urllib.request
import xml.etree.ElementTree as ET
import zipfile
from pathlib import Path, PurePosixPath

DEPENDENCY = re.compile(
    r"^\s*(?:\|\s*)*(?:\+---|\\---)\s+([A-Za-z0-9_.-]+):([A-Za-z0-9_.-]+):(.+?)"
    r"\s*(?:->\s+([^\s(]+))?(?:\s+\([^)]*\))?$"
)
CENTRAL = "https://repo.maven.apache.org/maven2"
GOOGLE = "https://dl.google.com/dl/android/maven2"
CEFrium = "https://maven.cefrium.com"
GOOGLE_GROUP_PREFIXES = (
    "androidx.", "com.android.", "com.google.android.gms",
    "com.google.android.firebase", "com.google.firebase",
    "com.google.mlkit", "com.google.android.datatransport",
)
NOTICE_NAME = re.compile(r"(?:^|[/_.-])(license|licence|notice|copying|copyright|third[-_ ]party|patent|eula|terms|dependencies)(?:[/_.-]|$)", re.I)
TEXT_SUFFIXES = {".txt", ".md", ".html", ".htm", ".xml", ".properties", ".rst", ".adoc", "", "."}
MAX_ARTIFACT_BYTES = 80 * 1024 * 1024

LICENSE_MARKERS = [
    ("Apache-2.0", re.compile(r"Apache License[\s\S]{0,60}Version 2\.0", re.I)),
    ("MIT", re.compile(r"Permission is hereby granted, free of charge, to any person obtaining a copy", re.I)),
    ("BSD-3-Clause", re.compile(r"BSD[- ]3[- ]Clause|Neither the name of the copyright holder nor the names of its contributors", re.I)),
    ("BSD-2-Clause", re.compile(r"BSD[- ]2[- ]Clause", re.I)),
    ("MPL-2.0", re.compile(r"Mozilla Public License[^\\n]{0,20}2\\.0", re.I)),
    ("LGPL-3.0", re.compile(r"GNU LESSER GENERAL PUBLIC LICENSE[^\\n]{0,30}Version 3", re.I)),
    ("GPL-2.0", re.compile(r"GNU GENERAL PUBLIC LICENSE[^\\n]{0,30}Version 2", re.I)),
    ("ISC", re.compile(r"Permission to use, copy, modify, and/or distribute this software", re.I)),
    ("BSL-1.0", re.compile(r"Boost Software License[^\\n]{0,30}Version 1\\.0", re.I)),
    ("Zlib", re.compile(r"This software is provided [’']as-is[’'].*without any express or implied warranty", re.I | re.S)),
    ("CC0-1.0", re.compile(r"CC0 1\\.0 Universal", re.I)),
    ("Unlicense", re.compile(r"free and unencumbered software released into the public domain", re.I)),
    ("Unicode-3.0", re.compile(r"Unicode License.*Version 3", re.I | re.S)),
    ("CDLA-Permissive-2.0", re.compile(r"Community Data License Agreement.*Permissive 2\\.0", re.I | re.S)),
]


def detect_license_markers(body: bytes) -> str:
    text = body.decode("utf-8", errors="replace")
    found = [name for name, pattern in LICENSE_MARKERS if pattern.search(text)]
    return "; ".join(found) if found else "Unclassified — manual review"


def coordinates(reports: list[Path]) -> list[tuple[str, str, str]]:
    found = set()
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
                found.add((group, artifact, version))
    return sorted(found)


def repos(group: str) -> list[str]:
    if group == "com.cefrium":
        return [CEFrium, CENTRAL, GOOGLE]
    if group.startswith(GOOGLE_GROUP_PREFIXES):
        return [GOOGLE, CENTRAL]
    return [CENTRAL, GOOGLE]


def get(url: str, limit: int = MAX_ARTIFACT_BYTES) -> bytes:
    req = urllib.request.Request(url, headers={"User-Agent": "ArcaneBrowser-NoticeInventory/1.0"})
    with urllib.request.urlopen(req, timeout=45) as response:
        data = response.read(limit + 1)
    if len(data) > limit:
        raise ValueError(f"artifact exceeds {limit} byte inspection limit")
    return data


def resolve_pom(group: str, artifact: str, version: str):
    rel = f"{group.replace('.', '/')}/{artifact}/{version}/{artifact}-{version}.pom"
    errors = []
    for base in repos(group):
        url = f"{base}/{rel}"
        try:
            return get(url, 4 * 1024 * 1024), base, ""
        except (urllib.error.URLError, TimeoutError, OSError, ValueError) as exc:
            errors.append(f"{base}: {exc}")
    raise RuntimeError("; ".join(errors))


def artifact_type(pom: bytes) -> str:
    root = ET.fromstring(pom)
    return (root.findtext("{*}packaging") or "jar").strip().lower()


def inspect_coordinate(coord):
    group, artifact, version = coord
    if group == "com.cefrium":
        return coord, "vendor-notice-retained-separately", [], [], "Official Cefrium NOTICE/SBOM retained separately"
    try:
        pom, _, _ = resolve_pom(group, artifact, version)
        packaging = artifact_type(pom)
        if packaging not in {"jar", "aar"}:
            return coord, f"non-binary-packaging:{packaging}", [], [], ""
        rel = f"{group.replace('.', '/')}/{artifact}/{version}/{artifact}-{version}.{packaging}"
        errors = []
        data = None
        artifact_url = None
        for repo in repos(group):
            url = f"{repo}/{rel}"
            for attempt in range(3):
                try:
                    data = get(url)
                    artifact_url = url
                    break
                except (urllib.error.URLError, TimeoutError, OSError, ValueError) as exc:
                    errors.append(f"{repo} (attempt {attempt + 1}/3): {exc}")
                    if attempt < 2:
                        time.sleep(attempt + 1)
            if data is not None:
                break
        if data is None:
            return coord, "artifact-unavailable", [], [], "; ".join(errors)
        sha = hashlib.sha256(data).hexdigest()
        matches = []
        empty_notice_count = 0
        with zipfile.ZipFile(io.BytesIO(data)) as archive:
            for name in archive.namelist():
                path = PurePosixPath(name)
                if path.is_absolute() or ".." in path.parts or not NOTICE_NAME.search(name):
                    continue
                if path.suffix.lower() not in TEXT_SUFFIXES:
                    continue
                if archive.getinfo(name).file_size > 2 * 1024 * 1024:
                    continue
                body = archive.read(name)
                if not body.strip():
                    empty_notice_count += 1
                    continue
                try:
                    body.decode("utf-8")
                except UnicodeDecodeError:
                    continue
                matches.append((name, body))
        detail = f"{empty_notice_count} empty notice candidate(s) skipped" if empty_notice_count else ""
        return coord, f"inspected:{packaging}", matches, [sha, artifact_url], detail
    except (RuntimeError, ET.ParseError, zipfile.BadZipFile, urllib.error.URLError,
            TimeoutError, OSError, ValueError) as exc:
        return coord, "inspection-error", [], [], str(exc)


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--output-archive", type=Path, required=True)
    parser.add_argument("--output-report", type=Path, required=True)
    parser.add_argument("--output-unique-dir", type=Path, required=True)
    parser.add_argument("reports", nargs="+", type=Path)
    args = parser.parse_args()

    coords = coordinates(args.reports)
    with concurrent.futures.ThreadPoolExecutor(max_workers=6) as pool:
        results = list(pool.map(inspect_coordinate, coords))

    archive_path = args.output_archive
    archive_path.parent.mkdir(parents=True, exist_ok=True)
    report_rows = []
    notice_count = 0
    inspected = 0
    archive_items = []
    notice_details = []
    for coord, status, notices, metadata, detail in results:
        coordinate = ":".join(coord)
        if status.startswith("inspected:"):
            inspected += 1
        for internal_name, body in notices:
            safe_prefix = "__".join(coord)
            archive_name = str(PurePosixPath(safe_prefix) / internal_name)
            archive_items.append((archive_name, body))
            notice_details.append((coordinate, archive_name, hashlib.sha256(body).hexdigest(), len(body), detect_license_markers(body)))
            notice_count += 1
        sha = metadata[0] if metadata else ""
        url = metadata[1] if len(metadata) > 1 else ""
        report_rows.append((coordinate, status, str(len(notices)), sha, url, detail))

    with tarfile.open(archive_path, "w:gz") as tar:
        for name, body in archive_items:
            info = tarfile.TarInfo(name)
            info.size = len(body)
            info.mode = 0o644
            tar.addfile(info, io.BytesIO(body))

    out = [
        "# Android runtime artifact-embedded license and notice inventory",
        "",
        "Generated from the resolved release/debug runtime coordinates. This metadata-only pass downloads published JAR/AAR files, extracts only small text files whose paths identify license/notice/copyright/third-party terms, and records artifact hashes. It does not inspect classes/native binaries for embedded code, establish completeness of vendor notices, or make a legal determination. Cefrium artifacts are excluded because their exact signed release NOTICE/SBOM are retained separately.",
        "",
        f"- Resolved external coordinates: {len(coords)}",
        f"- Binary JAR/AAR artifacts inspected: {inspected}",
        f"- Extracted notice/license text files: {notice_count}",
        f"- Extracted archive: {archive_path.as_posix()}",
        "",
        "| Coordinate | Result | Notice files | Artifact SHA-256 | Source | Detail |",
        "|---|---|---:|---|---|---|",
    ]
    clean = lambda value: str(value).replace("|", "\\|").replace("\n", " ")
    for row in report_rows:
        out.append("| " + " | ".join(clean(v) for v in row) + " |")
    out.extend(["", "## Extracted notice file manifest", "", "The license markers below are heuristic text matches only. They are not license conclusions; every file still requires manual review against its package and source.", "", "| Coordinate | Archive path | Notice SHA-256 | Bytes | Heuristic license markers |", "|---|---|---|---:|---|"])
    for coordinate, archive_name, notice_sha, size, markers in sorted(notice_details):
        out.append("| " + " | ".join(clean(v) for v in (coordinate, archive_name, notice_sha, size, markers)) + " |")
    args.output_report.parent.mkdir(parents=True, exist_ok=True)
    args.output_report.write_text("\n".join(out) + "\n", encoding="utf-8")

    # Store one byte-identical copy per unique notice digest so each retained
    # text can be reviewed independently without unpacking the tar archive.
    unique_dir = args.output_unique_dir
    unique_dir.mkdir(parents=True, exist_ok=True)
    unique_notices = {}
    for _, _, body in archive_items:
        digest = hashlib.sha256(body).hexdigest()
        unique_notices.setdefault(digest, body)
    for stale in unique_dir.glob("*.txt"):
        if stale.stem not in unique_notices:
            stale.unlink()
    for digest, body in unique_notices.items():
        (unique_dir / f"{digest}.txt").write_bytes(body)
    print(f"Retained {len(unique_notices)} unique notice texts by SHA-256.")
    print(f"Inspected {inspected} binary artifacts; extracted {notice_count} notice/license files from {len(coords)} coordinates.")


if __name__ == "__main__":
    main()
