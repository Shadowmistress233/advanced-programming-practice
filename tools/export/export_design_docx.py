#!/usr/bin/env python3
"""Export Design Phase (or any single) Markdown files to standard-compliant Word (.docx) files.

Matches 《01 需求设计交付任务书.pdf》 formatting requirements:
- A4 portrait (21x29.7 cm), 2.5 cm margins on all four sides
- Standalone cover + explicit page break + automatic Word TOC + page break
- Strictly <= 3 heading levels (SimHei 16/14/12pt bold, zero auto-numbering)
- Body text SimSun + Times New Roman 12pt, 1.5x line spacing, 2-char first-line indent
- Tables SimSun 10.5pt, bold header with shading, explicit full gridlines, cantSplit + tblHeader
- Code / SQL blocks Consolas + SimSun 8.5pt, single-spaced, xml:space="preserve"
"""

import argparse
import os
import shutil
import subprocess
import sys
import tempfile
from pathlib import Path

SCRIPT_DIR = Path(__file__).resolve().parent
if str(SCRIPT_DIR) not in sys.path:
    sys.path.insert(0, str(SCRIPT_DIR))

from docx_postprocess import postprocess_docx  # noqa: E402


def export_one(
    md_path: str,
    out_docx: str,
    ref_docx: str,
    header_subtitle: str,
    doc_code_override: str = None,
):
    os.makedirs(os.path.dirname(os.path.abspath(out_docx)), exist_ok=True)
    with tempfile.NamedTemporaryFile(suffix=".docx", delete=False) as tf:
        raw_docx = tf.name
    try:
        cmd = [
            "pandoc",
            f"--defaults={SCRIPT_DIR / 'pandoc.yaml'}",
            f"--reference-doc={ref_docx}",
            f"--lua-filter={SCRIPT_DIR / 'linebreaks.lua'}",
            "--syntax-highlighting=none",
            md_path,
            "-o",
            raw_docx,
        ]
        subprocess.run(cmd, check=True)
        postprocess_docx(raw_docx, header_subtitle, doc_code_override=doc_code_override)
        shutil.move(raw_docx, out_docx)
    finally:
        if os.path.exists(raw_docx):
            os.remove(raw_docx)
    print(f"Exported: {out_docx} ({os.path.getsize(out_docx)} bytes)")


def main():
    parser = argparse.ArgumentParser(description="Export design markdown documents to Word.")
    parser.add_argument(
        "--ref",
        default=str(SCRIPT_DIR / "style-design.docx"),
        help="Reference style docx",
    )
    parser.add_argument("--out-dir", default="docs/03-设计", help="Output directory (batch mode)")
    parser.add_argument("--input", help="Single Markdown file to export")
    parser.add_argument("--output", help="Output .docx path (required when --input is set)")
    parser.add_argument("--subtitle", default="校园闲置互助流转平台文档", help="Header right subtitle (single mode)")
    parser.add_argument("--doc-code", default=None, help="Optional document code override (single mode)")
    args = parser.parse_args()

    if args.input:
        out_path = args.output or str(Path(args.out_dir) / (Path(args.input).stem + ".docx"))
        export_one(args.input, out_path, args.ref, args.subtitle, doc_code_override=args.doc_code)
        return

    export_one(
        "docs-md/03-设计/03-01 需求开发概要设计_V1.1.md",
        os.path.join(args.out_dir, "03-01概要设计.docx"),
        args.ref,
        "需求开发概要设计说明书",
    )
    export_one(
        "docs-md/03-设计/03-05 需求详细设计_V1.0.md",
        os.path.join(args.out_dir, "03-02详细设计.docx"),
        args.ref,
        "需求详细设计文档（DDD）",
        doc_code_override="03-02",
    )


if __name__ == "__main__":
    main()
