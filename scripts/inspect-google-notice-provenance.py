#!/usr/bin/env python3
"""Trace high-attention license notice entries against exact published JAR/AAR contents."""
from __future__ import annotations
import hashlib, io, json, re, urllib.request, zipfile
from pathlib import Path

REPORT = Path("docs/reports/gradle-runtime-artifact-notices.md")
OUT = Path("docs/reports/google-notice-artifact-provenance.md")
LIMIT = 80 * 1024 * 1024
TERMS = (b"trove4j", b"gnu/trove", b"org/mozilla/javascript", b"rhino",
 b"com/google/gwt", b"org/objectweb/asm", b"org/jetbrains/kotlin",
 b"kotlin-compiler", b"org/eclipse", b"eclipse public license",
 b"gnu general public license", b"gnu lesser general public license",
 b"netscape public license", b"mozilla public license")
HIGH = re.compile(r"GPL-2\.0|LGPL-2\.1|EPL-1\.0|NPL-1\.1|MPL-1\.1", re.I)

def get(url):
 req=urllib.request.Request(url,headers={"User-Agent":"ArcaneBrowser-NoticeProvenance/1.0"})
 with urllib.request.urlopen(req,timeout=60) as response: data=response.read(LIMIT+1)
 if len(data)>LIMIT: raise ValueError("artifact exceeds inspection limit")
 return data

def cells(line):
 return [x.strip().replace(r"\\|","|") for x in line.strip().strip("|").split("|")]

def targets():
 lines=REPORT.read_text(encoding="utf-8").splitlines()
 artifacts={}; flagged=[]; manifest=False
 for line in lines:
  if line.startswith("## Extracted notice file manifest"): manifest=True; continue
  if line.startswith("## ") and manifest: manifest=False
  if not line.startswith("|"): continue
  c=cells(line)
  if manifest:
   if len(c)>=5 and HIGH.search(c[4]): flagged.append((c[0],c[2],c[4]))
  elif len(c)>=6 and c[0] not in {"Coordinate","---"}:
   if c[4].startswith("https://"): artifacts[c[0]]=(c[3],c[4])
 out={}
 for coord,notice_sha,marker in flagged:
  if coord in artifacts: out[coord]=(*artifacts[coord],notice_sha,marker)
 return out

def scan(data):
 matches=[]; nested=[]; notices=[]; json_meta=[]
 with zipfile.ZipFile(io.BytesIO(data)) as z:
  names=z.namelist()
  for name in names:
   low=name.lower()
   if any(t.decode() in low for t in TERMS): matches.append((name,"archive path"))
   if "third_party_license" in low or "license" in low or "notice" in low: notices.append(name)
   if low.endswith("third_party_licenses.json"):
    try:
     parsed=json.loads(z.read(name).decode("utf-8"))
     if isinstance(parsed,dict): json_meta.append((name,"object",list(parsed.items())[:20],len(parsed)))
     elif isinstance(parsed,list): json_meta.append((name,"array",parsed[:10],len(parsed)))
     else: json_meta.append((name,type(parsed).__name__,str(parsed)[:500],1))
    except Exception as exc: json_meta.append((name,"unparsed",str(exc),0))
   if low.endswith(".jar") and z.getinfo(name).file_size<=LIMIT:
    body=z.read(name)
    try:
     with zipfile.ZipFile(io.BytesIO(body)) as inner:
      members=inner.namelist(); nested.append((name,len(members)))
      for member in members:
       ml=member.lower()
       if any(t.decode() in ml for t in TERMS): matches.append((name+"!/"+member,"nested path"))
       if ml.endswith(".class"):
        raw=inner.read(member).lower()
        for term in TERMS:
         if term in raw: matches.append((name+"!/"+member,"class constant "+term.decode()))
    except (zipfile.BadZipFile,OSError): pass
 return sorted(set(matches)),nested,notices,json_meta,len(names)

def main():
 selected=targets()
 out=["# Google notice-catalog artifact provenance scan","","Date: 2026-12-27","",
 "Metadata-only scan of exact JAR/AAR artifacts in the resolved runtime inventory. It inspects archive member names, nested JAR member names and class-file constant bytes for names associated with ambiguous notice entries. String matches are leads, not proof of licensing scope; absence of a string is not proof that code is absent (relocation, obfuscation and native code are not resolved).",
 "",f"- High-attention notice-bearing coordinates selected: {len(selected)}",
 "- No build, compilation, tests, APK packaging or code execution performed.",""]
 for coord,(expected,url,notice_sha,marker) in sorted(selected.items()):
  try:
   data=get(url); digest=hashlib.sha256(data).hexdigest()
   if expected and digest!=expected: raise ValueError(f"SHA-256 mismatch: expected {expected}, got {digest}")
   matches,nested,notices,json_meta,count=scan(data)
   out += [f"## {coord}","",f"- Artifact SHA-256: {digest} (matches inventory)",
    f"- Notice payload SHA-256: {notice_sha}",f"- Notice markers: {marker}",
    f"- Top-level archive entries: {count}",f"- Nested JARs inspected: {len(nested)}",
    "- Notice/license paths: "+(", ".join(notices) if notices else "none detected by path"),
    f"- Candidate path/class-string matches: {len(matches)}"]
   if json_meta:
    out.append("- third_party_licenses.json structure:")
    for name,kind,sample,n in json_meta: out.append(f"  - {name}: {kind}, {n} entries; sample={sample}")
   if nested: out += ["- Nested JAR inventory:"]+[f"  - {name} ({n} entries)" for name,n in nested]
   if matches: out += ["- Candidate matches:"]+[f"  - {kind}: {name}" for name,kind in matches]
   else: out.append("- No candidate name/class-string matches found.")
   out.append("")
  except Exception as exc: out += [f"## {coord}","",f"- Scan failed: {exc}",""]
 out += ["## Interpretation boundary","",
 "A notice catalog can contain license texts and source paths that do not correspond to code present in the inspected runtime artifact. This scan reports exact archive evidence only. Positive matches require package/source provenance review; negative matches are limited to visible archive paths and scanned class constants. Final APK linkage and native object correlation remain deferred until Stage 8 authorization.",""]
 OUT.write_text("\n".join(out),encoding="utf-8")
 print(f"Wrote {OUT} for {len(selected)} notice-bearing coordinates.")

if __name__=="__main__": main()
