"""Package the reviewed design deliverables and verify entry integrity."""
import argparse
import hashlib
import json
from pathlib import Path
from zipfile import ZIP_DEFLATED, ZIP_STORED, ZipFile

from render import ROOT


PERMITTED = {".md",".html",".css",".js",".py",".tsv",".csv",".png",".ttf",".txt",".json",".log"}
DENIED = {"__pycache__", ".git", "node_modules", "local.properties", "gradle.properties"}


def package(output):
    if output.is_relative_to(ROOT.parent):
        raise ValueError("Delivery ZIP belongs outside the Git checkout")
    if output.exists():
        raise FileExistsError(output)
    required = {"README.md","STATUS.md","delivery/DESIGN_HANDOFF.md","qa/visual-verification.json","comparisons/index.html"}
    files = [path for path in sorted(ROOT.rglob("*")) if path.is_file() and not path.is_symlink() and
             path.suffix.lower() in PERMITTED and not DENIED.intersection(path.relative_to(ROOT).parts)]
    relative = {path.relative_to(ROOT).as_posix():path for path in files}
    if not required.issubset(relative):
        raise ValueError("Missing required files: " + str(required-relative.keys()))
    output.parent.mkdir(parents=True,exist_ok=True)
    staged=output.with_suffix(".zip.pending")
    with ZipFile(staged,"x",compression=ZIP_DEFLATED) as archive:
        for name,path in relative.items():
            compression=ZIP_STORED if path.suffix==".png" else ZIP_DEFLATED
            archive.write(path,"UI_UX_DESIGNER/"+name,compress_type=compression)
    with ZipFile(staged) as archive:
        if archive.testzip() is not None:
            raise ValueError("Archive CRC check failed")
        if set(archive.namelist()) != {"UI_UX_DESIGNER/"+name for name in relative}:
            raise ValueError("Archive does not match the staged list")
    staged.rename(output)
    with output.open("rb") as delivered:
        digest=hashlib.file_digest(delivered,"sha256").hexdigest()
    return {"path":str(output),"entries":len(relative),"images":sum(n.endswith(".png") for n in relative),
            "bytes":output.stat().st_size,"sha256":digest}


if __name__=="__main__":
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument("output",type=Path)
    args=parser.parse_args()
    print(json.dumps(package(args.output.resolve()),indent=2))
