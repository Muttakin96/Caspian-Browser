#!/usr/bin/env python3
"""Generate a provisional SPDX inventory from resolved Gradle and Cargo metadata.

The source notice report includes only non-empty embedded notice candidates and heuristic text markers for manual review. Its marker classifications are discovery aids only and must not be treated as license conclusions.
"""
from __future__ import annotations
import argparse, datetime as dt, hashlib, json, re, tomllib
from pathlib import Path

DEPENDENCY = re.compile(r"^\s*(?:\|\s*)*(?:\+---|\\---)\s+([A-Za-z0-9_.-]+):([A-Za-z0-9_.-]+):(.+?)\s*(?:->\s+([^\s(]+))?(?:\s+\([^)]*\))?$")
COORDINATE = re.compile(r"^[A-Za-z0-9_.-]+:[A-Za-z0-9_.-]+:[A-Za-z0-9_.+_-]+$")
MANUAL = {
 ("com.google.auto.service","auto-service-annotations","1.1.1"):"Apache-2.0",
 ("com.google.guava","failureaccess","1.0.3"):"Apache-2.0",
 ("com.google.guava","guava","33.7.2-jre"):"Apache-2.0",
 ("com.google.guava","listenablefuture","9999.0-empty-to-avoid-conflict-with-guava"):"Apache-2.0",
 ("com.google.protobuf","protobuf-javalite","4.37.0-RC1"):"BSD-3-Clause",
}
SPDX_IDS={"Apache-2.0","ISC","BSL-1.0","MIT","BSD-3-Clause","CDLA-Permissive-2.0","Zlib","Unicode-3.0","Unlicense","LGPL-3.0-or-later","CC0-1.0"}

def valid_expr(value):
    tokens=re.findall(r"\(|\)|AND|OR|WITH|[A-Za-z0-9.+-]+",value)
    if "".join(tokens)!=re.sub(r"\s+","",value): return False
    pos=0
    def primary():
        nonlocal pos
        if pos>=len(tokens): return False
        if tokens[pos]=="(":
            pos+=1
            if not expr() or pos>=len(tokens) or tokens[pos]!=")": return False
            pos+=1
            return True
        ident=tokens[pos]
        if ident in {"AND","OR","WITH",")"} or ident not in SPDX_IDS: return False
        pos+=1
        if pos<len(tokens) and tokens[pos]=="WITH":
            pos+=1
            if pos>=len(tokens) or tokens[pos] in {"AND","OR","WITH","(",")"}: return False
            pos+=1
        return True
    def conjunction():
        nonlocal pos
        if not primary(): return False
        while pos<len(tokens) and tokens[pos]=="AND":
            pos+=1
            if not primary(): return False
        return True
    def expr():
        nonlocal pos
        if not conjunction(): return False
        while pos<len(tokens) and tokens[pos]=="OR":
            pos+=1
            if not conjunction(): return False
        return True
    return bool(tokens) and expr() and pos==len(tokens)

def gradle_license(raw):
    s=raw.lower()
    if "apache" in s: return "Apache-2.0"
    if "lgpl-3.0-or-later" in s: return "LGPL-3.0-or-later"
    if "mit" in s: return "MIT"
    if "bsd-3-clause" in s: return "BSD-3-Clause"
    if "cc0" in s: return "CC0-1.0"
    return "NOASSERTION"

def gradle_coords(paths):
    found=set()
    for path in paths:
        for line in path.read_text(encoding="utf-8").splitlines():
            if "(c)" in line: continue
            m=DEPENDENCY.match(line)
            if m:
                g,a,requested,selected=m.groups()
                v=selected or requested
                if v and not v.startswith("{"): found.add((g,a,v))
    return found

def pom_inventory(path):
    out={}
    for line in path.read_text(encoding="utf-8").splitlines():
        if not line.startswith("| "): continue
        cells=[x.strip() for x in line.strip().strip("|").split("|")]
        if len(cells)<3 or not COORDINATE.fullmatch(cells[0]): continue
        out[tuple(cells[0].split(":"))]=(cells[1],cells[2])
    return out

def artifact_hashes(path):
    out={}
    for line in path.read_text(encoding="utf-8").splitlines():
        if not line.startswith("| "): continue
        cells=[x.strip() for x in line.strip().strip("|").split("|")]
        if len(cells)>=4 and COORDINATE.fullmatch(cells[0]) and re.fullmatch(r"[0-9a-f]{64}",cells[3]):
            out[tuple(cells[0].split(":"))]=cells[3]
    return out

def cargo_licenses(path):
    out={}; current=None
    for line in path.read_text(encoding="utf-8").splitlines():
        if line.startswith("### "): current=line[4:].strip()
        elif line.startswith("- ") and current:
            m=re.fullmatch(r"-\s+(\S+)\s+(\S+)",line)
            if m:
                key=m.groups()
                if key in out and out[key]!=current: raise ValueError(f"Conflicting Cargo license expressions for {key}")
                out[key]=current
    return out

def spdx_id(prefix,purl):
    return f"SPDXRef-{prefix}-{hashlib.sha256(purl.encode()).hexdigest()[:20]}"

def package(name,version,purl,prefix,license_expr,comment,download="NOASSERTION",checksum=None):
    item={
      "name":name,"SPDXID":spdx_id(prefix,purl),"versionInfo":version,
      "downloadLocation":download,"filesAnalyzed":False,
      "licenseConcluded":"NOASSERTION",
      "licenseDeclared":license_expr if valid_expr(license_expr) else "NOASSERTION",
      "copyrightText":"NOASSERTION","primaryPackagePurpose":"LIBRARY",
      "externalRefs":[{"referenceCategory":"PACKAGE-MANAGER","referenceType":"purl","referenceLocator":purl}],
      "packageComment":comment,
    }
    if checksum: item["checksums"]=[{"algorithm":"SHA256","checksumValue":checksum}]
    return item

def main():
    ap=argparse.ArgumentParser(); ap.add_argument("--root",type=Path,default=Path(".")); root=ap.parse_args().root.resolve()
    paths={
      "release":root/"docs/reports/gradle-release-runtime-dependencies.txt",
      "debug":root/"docs/reports/gradle-debug-runtime-dependencies.txt",
      "pom":root/"docs/reports/gradle-runtime-license-inventory.md",
      "artifacts":root/"docs/reports/gradle-runtime-artifact-notices.md",
      "cargo":root/"docs/reports/cargo-dependency-licenses.md",
      "lock":root/"Cargo.lock",
      "cefrium_sbom":root/"docs/third-party/cefrium/0.24.0/cefrium-sdk-0.24.0.spdx.json",
      "cefrium_notice":root/"docs/third-party/cefrium/0.24.0/cefrium-sdk-0.24.0-NOTICE.txt",
    }
    for p in paths.values():
        if not p.is_file(): raise FileNotFoundError(p)
    gradle=gradle_coords([paths["release"],paths["debug"]])
    if len(gradle)!=145: raise ValueError(f"Expected 145 Gradle coordinates, found {len(gradle)}")
    pom=pom_inventory(paths["pom"]); hashes=artifact_hashes(paths["artifacts"])
    if set(pom)!=gradle: raise ValueError(f"Gradle/POM mismatch: missing={sorted(gradle-set(pom))[:5]}, extra={sorted(set(pom)-gradle)[:5]}")
    licmap=cargo_licenses(paths["cargo"])
    lock=tomllib.loads(paths["lock"].read_text(encoding="utf-8"))
    cargo={}
    for p in lock.get("package",[]):
        if p.get("source","").startswith("registry+"):
            key=(p["name"],p["version"])
            if key in licmap: cargo[key]=p
    stale_license_entries=sorted(set(licmap)-set(cargo))
    if stale_license_entries:
        raise ValueError(
            "Cargo license inventory contains package versions absent from Cargo.lock: "
            + ", ".join(f"{name} {version}" for name,version in stale_license_entries[:8])
        )
    if not cargo:
        raise ValueError("Cargo Android-target license inventory is empty")
    root_id="SPDXRef-CaspianBrowser"
    pkgs=[{
      "name":"Caspian Browser","SPDXID":root_id,"versionInfo":"0.1.0",
      "downloadLocation":"NOASSERTION","filesAnalyzed":False,
      "licenseConcluded":"NOASSERTION","licenseDeclared":"NOASSERTION",
      "copyrightText":"NOASSERTION","primaryPackagePurpose":"APPLICATION",
      "packageComment":(
       "PROVISIONAL DEPENDENCY-INVENTORY SBOM, NOT A FINAL BUILT-APK SBOM. Includes the "
       "selected Gradle release/debug runtime coordinate union, Android-target-filtered Cargo "
       "registry package union, and Chromium engine root named by Cefrium 0.24.0 signed SPDX. "
       "It does not inventory Gradle plugin/buildscript dependencies or Android SDK/NDK toolchain packages. "
       "The signed vendor SPDX is defective and omits its 310 internal third-party components; "
       "this document records the engine root only and does not fabricate the missing package "
       "records. Cargo entries can include build/procedural-macro dependencies and do not prove "
       "final native linkage. Static native component evidence is documented in "
       "docs/reports/libtorrent4j-2.1.0-39-abi-inspection.md and docs/THIRD_PARTY_NOTICES.md; "
       "exact object-level mapping and final APK contents remain unverified. This inventory is "
       "not legal clearance."
      )
    }]
    vendor_sbom=json.loads(paths["cefrium_sbom"].read_text(encoding="utf-8"))
    chromium=vendor_sbom["packages"][0]
    if chromium.get("name")!="Chromium" or chromium.get("versionInfo")!="158.0.8127.108":
        raise ValueError("Unexpected Chromium package identity/version in retained Cefrium 0.24.0 SBOM")
    chromium_purl="pkg:generic/chromium@158.0.8127.108"
    pkgs.append(package(
      "Chromium","158.0.8127.108",chromium_purl,"Vendor","NOASSERTION",
      "Engine package named by the retained signed Cefrium 0.24.0 SPDX document. That vendor "
      "document has one package record, zero file records and undefined Chromium package "
      "references; it explicitly omits the engine third-party component package records. "
      "The current Cefrium component inventory lists 310 internal components. This record "
      "captures only the engine root, not those omitted components. See "
      "docs/reports/cefrium-0.24.0-spdx-review.md."
    ))
    for g,a,v in sorted(gradle):
        raw,source=pom[(g,a,v)]
        expr=MANUAL.get((g,a,v),gradle_license(raw))
        purl=f"pkg:maven/{g}/{a}@{v}"
        comment=("Resolved in both Gradle release/debug runtime reports; may be transitive or "
          f"an aggregate POM. Retrieved POM license metadata: {raw}. POM evidence: {source}. "
          "POM metadata is not a legal determination.")
        pkgs.append(package(f"{g}:{a}",v,purl,"Maven",expr,comment,checksum=hashes.get((g,a,v))))
    for (name,version),p in sorted(cargo.items()):
        expr=licmap[(name,version)]; purl=f"pkg:cargo/{name}@{version}"
        comment=("In the union of arm64-v8a, armeabi-v7a and x86_64 Cargo metadata-filtered "
          "inventories. May be a build/procedural-macro dependency; inclusion does not prove "
          f"final native linkage. Cargo license expression: {expr}. Exact license/notice files "
          "are retained in docs/third-party/cargo-android-license-files.tar.gz.")
        pkgs.append(package(name,version,purl,"Cargo",expr,comment,
          download=f"https://crates.io/crates/{name}/{version}",checksum=p.get("checksum")))
    if len(pkgs)!=266: raise ValueError(f"Expected 266 packages including root and Chromium engine, found {len(pkgs)}")
    ids=[p["SPDXID"] for p in pkgs]
    if len(ids)!=len(set(ids)): raise ValueError("Duplicate SPDX IDs")
    relationships=[{"spdxElementId":root_id,"relationshipType":"DESCRIBES","relatedSpdxElement":p["SPDXID"]} for p in pkgs[1:]]
    defined={"SPDXRef-DOCUMENT",*ids}
    if any(x["spdxElementId"] not in defined or x["relatedSpdxElement"] not in defined for x in relationships):
        raise ValueError("Dangling SPDX relationship")
    digestor=hashlib.sha256()
    for p in paths.values():
        digestor.update(p.relative_to(root).as_posix().encode()); digestor.update(p.read_bytes())
    digest=digestor.hexdigest()
    created=dt.datetime.now(dt.timezone.utc).replace(microsecond=0).isoformat().replace("+00:00","Z")
    doc={
      "spdxVersion":"SPDX-2.3","dataLicense":"CC0-1.0","SPDXID":"SPDXRef-DOCUMENT",
      "name":"Caspian Browser provisional dependency inventory",
      "documentNamespace":f"https://spdx.org/spdxdocs/caspian-browser-provisional-{digest}",
      "creationInfo":{"creators":["Tool: caspian-provisional-sbom-generator-1.0"],"created":created},
      "documentDescribes":[root_id],"packages":pkgs,"relationships":relationships,
      "documentComment":("Provisional metadata inventory only. Does not assert that all listed "
       "dependencies are linked into the final APK/native library, and omits Gradle build plugins "
       "and Android SDK/NDK toolchain packages. See package comments and "
       "caspian-sbom-validation.md for evidence boundaries.")
    }
    out=root/"docs/reports/caspian-provisional-dependency-inventory.spdx.json"
    out.parent.mkdir(parents=True,exist_ok=True)
    out.write_text(json.dumps(doc,indent=2,sort_keys=True)+"\n",encoding="utf-8")
    check=json.loads(out.read_text(encoding="utf-8"))
    assert check["spdxVersion"]=="SPDX-2.3" and len(check["packages"])==266
    assert len({p["SPDXID"] for p in check["packages"]})==266
    gradle_names={p["name"] for p in check["packages"] if p["SPDXID"].startswith("SPDXRef-Maven-")}
    required={"com.google.android.gms:play-services-auth-api-phone","com.google.android.gms:play-services-cast-framework","com.google.firebase:firebase-messaging","com.google.android.gms:play-services-vision","com.google.android.gms:play-services-location"}
    if not required.issubset(gradle_names): raise ValueError(f"Missing selected GMS integrations: {required-gradle_names}")
    if any(x.startswith("com.google.android.play:") for x in gradle_names) or "com.google.android.gms:play-services-identity-credentials" in gradle_names:
        raise ValueError("Excluded Google component unexpectedly appears in SBOM")
    validation=[
      "# Caspian Browser provisional SPDX inventory validation","",
      f"- Generated: {created}","- SPDX version: 2.3",
      f"- Source inventory digest: {digest}",
      f"- Gradle release/debug runtime coordinates: {len(gradle)}",
      f"- Cargo Android-target registry package union: {len(cargo)}",
      f"- Total SPDX package records including Caspian root and Chromium engine: {len(check['packages'])}",
      f"- SPDX relationships: {len(relationships)}",
      "- Duplicate SPDX IDs: 0","- Dangling SPDX relationships: 0",
      "- Cefrium Chromium engine package present: 158.0.8127.108",
      "- Selected GMS integrations present: 5/5",
      "- Excluded Play Core and Digital Credentials packages present: no","",
      "## Evidence boundary","",
      "This is a provisional dependency-inventory SBOM, not a final SBOM for a built APK. It omits "
      "Gradle plugin/buildscript dependencies and Android SDK/NDK toolchain packages. Gradle "
      "entries come from release/debug runtime graphs. Cargo entries come from the "
      "Android-target-filtered registry package union and may include build/procedural-macro "
      "dependencies. licenseConcluded is NOASSERTION for every package; POM/manifest declarations "
      "are recorded as metadata only.","",
      "Cefrium 0.24.0 lists 310 internal third-party components, but the retained signed vendor SPDX "
      "omits those package records; this inventory records only the Chromium engine root.","",
      "Native static components evidenced by published libtorrent4j ABI ELF symbols, source-path "
      "strings and the pinned upstream build recipe are documented separately. They are not "
      "represented as independently confirmed linked packages because exact object-level "
      "correlation and final Caspian APK contents have not been verified.","",
      "No Android/Rust compilation, APK packaging or application tests were run.",""
    ]
    (root/"docs/reports/caspian-sbom-validation.md").write_text("\n".join(validation),encoding="utf-8")

if __name__=="__main__": main()
