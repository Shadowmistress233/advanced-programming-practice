"""OOXML post-processing: table width/grid hardening, paragraph spacing, and header/footer cleanup."""

import math
import os
import re
import shutil
import tempfile
import xml.etree.ElementTree as ET
import zipfile

from docx_xml import (
    CONTENT_WIDTH_DXA,
    NS,
    W,
    XML_SPACE,
    extract_headings_and_ensure_bookmarks,
    get_or_add,
    make_toc_sdt,
    q,
    set_zero_indent,
    visual_width,
)

def compute_col_widths(tbl: ET.Element) -> list:
    rows = tbl.findall(q("tr"))
    ncols = max((len(r.findall(q("tc"))) for r in rows), default=1)
    if ncols <= 0:
        return [CONTENT_WIDTH_DXA]

    # Measure visual width per column across rows, capping outliers gently
    col_scores = [4.0] * ncols
    for ri, tr in enumerate(rows):
        cells = tr.findall(q("tc"))
        for ci, tc in enumerate(cells):
            if ci >= ncols:
                continue
            txt = "".join(t.text or "" for t in tc.findall(f".//{q('t')}"))
            lines = txt.splitlines() if txt else [""]
            max_line_w = max((visual_width(ln.strip()) for ln in lines), default=2)
            # Treat multi-line text / very long text smoothly with sqrt weighting
            effective = max(max_line_w, len(txt) * 0.45)
            score = min(48.0, max(4.0, effective))
            if ri == 0:
                score = max(score, visual_width(txt.strip()) * 1.15)
            col_scores[ci] = max(col_scores[ci], score)

    # First-column cover metadata table special readability boost (project | content)
    if ncols == 2 and rows:
        first_txt = "".join(t.text or "" for t in rows[0].findall(q("tc"))[0].findall(f".//{q('t')}")).strip()
        if first_txt == "项目":
            return [2100, CONTENT_WIDTH_DXA - 2100]

    min_col = 720 if ncols <= 6 else 620
    if min_col * ncols > CONTENT_WIDTH_DXA:
        min_col = CONTENT_WIDTH_DXA // ncols - 40

    weights = [math.pow(s, 0.72) for s in col_scores]
    total_w = sum(weights) or 1.0
    widths = [max(min_col, int(round(CONTENT_WIDTH_DXA * w / total_w))) for w in weights]

    # Scale surplus down/up to hit CONTENT_WIDTH_DXA exactly
    diff = sum(widths) - CONTENT_WIDTH_DXA
    while diff != 0:
        if diff > 0:
            # Trim from widest columns above min_col
            idx = max(range(ncols), key=lambda i: widths[i])
            step = min(diff, max(1, widths[idx] - min_col))
            if widths[idx] - step < min_col:
                # Fallback uniform trim
                for i in range(ncols):
                    if diff <= 0:
                        break
                    widths[i] -= 1
                    diff -= 1
                break
            widths[idx] -= step
            diff -= step
        else:
            idx = max(range(ncols), key=lambda i: widths[i])
            widths[idx] += -diff
            diff = 0
    return widths


def harden_table(tbl: ET.Element):
    tbl_pr = tbl.find(q("tblPr"))
    if tbl_pr is None:
        tbl_pr = ET.Element(q("tblPr"))
        tbl.insert(0, tbl_pr)

    # Set tblStyle, tblW, tblBorders (direct 6-side gridlines), tblLayout, tblCellMar, tblLook
    for tag in ("tblStyle", "tblW", "tblBorders", "tblLayout", "tblCellMar", "tblLook"):
        old = tbl_pr.find(q(tag))
        if old is not None:
            tbl_pr.remove(old)

    ET.SubElement(tbl_pr, q("tblStyle"), {q("val"): "Table"})
    ET.SubElement(tbl_pr, q("tblW"), {q("w"): str(CONTENT_WIDTH_DXA), q("type"): "dxa"})

    borders = ET.SubElement(tbl_pr, q("tblBorders"))
    for edge in ("top", "left", "bottom", "right", "insideH", "insideV"):
        ET.SubElement(borders, q(edge), {
            q("val"): "single",
            q("sz"): "4",
            q("space"): "0",
            q("color"): "A6A6A6",
        })

    ET.SubElement(tbl_pr, q("tblLayout"), {q("type"): "fixed"})

    mar = ET.SubElement(tbl_pr, q("tblCellMar"))
    ET.SubElement(mar, q("top"), {q("w"): "80", q("type"): "dxa"})
    ET.SubElement(mar, q("left"), {q("w"): "108", q("type"): "dxa"})
    ET.SubElement(mar, q("bottom"), {q("w"): "80", q("type"): "dxa"})
    ET.SubElement(mar, q("right"), {q("w"): "108", q("type"): "dxa"})

    ET.SubElement(tbl_pr, q("tblLook"), {
        q("firstRow"): "1",
        q("lastRow"): "0",
        q("firstColumn"): "0",
        q("lastColumn"): "0",
        q("noHBand"): "0",
        q("noVBand"): "0",
        q("val"): "0020",
    })

    col_widths = compute_col_widths(tbl)
    grid = tbl.find(q("tblGrid"))
    if grid is not None:
        for ch in list(grid):
            grid.remove(ch)
    else:
        grid = ET.Element(q("tblGrid"))
        tbl.insert(1, grid)
    for w in col_widths:
        ET.SubElement(grid, q("gridCol"), {q("w"): str(w)})

    for ri, tr in enumerate(tbl.findall(q("tr"))):
        tr_pr = tr.find(q("trPr"))
        if tr_pr is None:
            tr_pr = ET.Element(q("trPr"))
            tr.insert(0, tr_pr)
        if tr_pr.find(q("cantSplit")) is None:
            ET.SubElement(tr_pr, q("cantSplit"))
        if ri == 0:
            if tr_pr.find(q("tblHeader")) is None:
                ET.SubElement(tr_pr, q("tblHeader"))
        else:
            th = tr_pr.find(q("tblHeader"))
            if th is not None:
                tr_pr.remove(th)

        for ci, tc in enumerate(tr.findall(q("tc"))):
            tc_pr = tc.find(q("tcPr"))
            if tc_pr is None:
                tc_pr = ET.Element(q("tcPr"))
                tc.insert(0, tc_pr)
            for tag in ("tcW", "shd"):
                old = tc_pr.find(q(tag))
                if old is not None:
                    tc_pr.remove(old)
            cw = col_widths[ci] if ci < len(col_widths) else col_widths[-1]
            ET.SubElement(tc_pr, q("tcW"), {q("w"): str(cw), q("type"): "dxa"})
            if ri == 0:
                ET.SubElement(tc_pr, q("shd"), {q("val"): "clear", q("color"): "auto", q("fill"): "EDF0F5"})

            for cp in tc.findall(q("p")):
                cp_pr = get_or_add(cp, "pPr")
                ps = cp_pr.find(q("pStyle"))
                if ps is not None:
                    ps.attrib[q("val")] = "Compact"
                set_zero_indent(cp_pr)
                jc = get_or_add(cp_pr, "jc")
                jc.attrib[q("val")] = "left"
                sp = get_or_add(cp_pr, "spacing")
                sp.attrib[q("before")] = "0"
                sp.attrib[q("after")] = "0"
                sp.attrib[q("line")] = "276"
                sp.attrib[q("lineRule")] = "auto"

                for r in cp.findall(q("r")):
                    rpr = get_or_add(r, "rPr")
                    for tag in ("rFonts", "b", "bCs", "sz", "szCs", "color"):
                        old = rpr.find(q(tag))
                        if old is not None:
                            rpr.remove(old)
                    ET.SubElement(rpr, q("rFonts"), {
                        q("ascii"): "Times New Roman",
                        q("hAnsi"): "Times New Roman",
                        q("cs"): "Times New Roman",
                        q("eastAsia"): "宋体",
                    })
                    if ri == 0:
                        ET.SubElement(rpr, q("b"))
                        ET.SubElement(rpr, q("bCs"))
                    else:
                        ET.SubElement(rpr, q("b"), {q("val"): "0"})
                        ET.SubElement(rpr, q("bCs"), {q("val"): "0"})
                    ET.SubElement(rpr, q("color"), {q("val"): "111827"})
                    ET.SubElement(rpr, q("sz"), {q("val"): "21"})
                    ET.SubElement(rpr, q("szCs"), {q("val"): "21"})


def harden_body_paragraphs(body: ET.Element):
    for p in body.findall(q("p")):
        ppr = p.find(q("pPr"))
        if ppr is None:
            continue
        ps_el = ppr.find(q("pStyle"))
        ps = ps_el.attrib.get(q("val"), "Normal") if ps_el is not None else "Normal"

        # 1. SourceCode blocks: Consolas 8.5pt, single spacing, shading + border, preserve whitespace
        if ps == "SourceCode":
            set_zero_indent(ppr)
            get_or_add(ppr, "jc").attrib[q("val")] = "left"
            sp = get_or_add(ppr, "spacing")
            sp.attrib[q("before")] = "80"
            sp.attrib[q("after")] = "120"
            sp.attrib[q("line")] = "240"
            sp.attrib[q("lineRule")] = "auto"
            old_shd = ppr.find(q("shd"))
            if old_shd is not None:
                ppr.remove(old_shd)
            ET.SubElement(ppr, q("shd"), {q("val"): "clear", q("color"): "auto", q("fill"): "F6F7F9"})
            old_bdr = ppr.find(q("pBdr"))
            if old_bdr is not None:
                ppr.remove(old_bdr)
            bdr = ET.SubElement(ppr, q("pBdr"))
            for edge in ("top", "left", "bottom", "right"):
                ET.SubElement(bdr, q(edge), {
                    q("val"): "single",
                    q("sz"): "4",
                    q("space"): "4",
                    q("color"): "DCDFE6",
                })
            for r in p.findall(q("r")):
                rpr = get_or_add(r, "rPr")
                for tag in ("rFonts", "b", "bCs", "sz", "szCs", "color"):
                    old = rpr.find(q(tag))
                    if old is not None:
                        rpr.remove(old)
                ET.SubElement(rpr, q("rFonts"), {
                    q("ascii"): "Consolas",
                    q("hAnsi"): "Consolas",
                    q("cs"): "Consolas",
                    q("eastAsia"): "宋体",
                })
                ET.SubElement(rpr, q("b"), {q("val"): "0"})
                ET.SubElement(rpr, q("bCs"), {q("val"): "0"})
                ET.SubElement(rpr, q("color"), {q("val"): "1F2937"})
                ET.SubElement(rpr, q("sz"), {q("val"): "17"})
                ET.SubElement(rpr, q("szCs"), {q("val"): "17"})
                for t in r.findall(q("t")):
                    if t.text is not None:
                        t.attrib[XML_SPACE] = "preserve"

        # 2. Body list items (Compact/Normal with numPr): 12pt SimSun, 1.5x line spacing, justified
        elif ppr.find(q("numPr")) is not None:
            sp = get_or_add(ppr, "spacing")
            sp.attrib[q("before")] = "0"
            sp.attrib[q("after")] = "60"
            sp.attrib[q("line")] = "360"
            sp.attrib[q("lineRule")] = "auto"
            get_or_add(ppr, "jc").attrib[q("val")] = "both"
            for r in p.findall(q("r")):
                rpr = get_or_add(r, "rPr")
                for tag in ("rFonts", "b", "bCs", "sz", "szCs", "color"):
                    old = rpr.find(q(tag))
                    if old is not None:
                        rpr.remove(old)
                rs = rpr.find(q("rStyle"))
                is_code = rs is not None and rs.attrib.get(q("val")) == "VerbatimChar"
                ET.SubElement(rpr, q("rFonts"), {
                    q("ascii"): "Consolas" if is_code else "Times New Roman",
                    q("hAnsi"): "Consolas" if is_code else "Times New Roman",
                    q("cs"): "Consolas" if is_code else "Times New Roman",
                    q("eastAsia"): "宋体",
                })
                ET.SubElement(rpr, q("b"), {q("val"): "0"})
                ET.SubElement(rpr, q("bCs"), {q("val"): "0"})
                ET.SubElement(rpr, q("color"), {q("val"): "111827"})
                ET.SubElement(rpr, q("sz"), {q("val"): "24"})
                ET.SubElement(rpr, q("szCs"), {q("val"): "24"})

        # 3. Normal prose paragraphs (FirstParagraph / BodyText / Normal): strip any accidental bold & bold chars
        elif ps in ("Normal", "BodyText", "FirstParagraph"):
            for r in p.findall(q("r")):
                rpr = r.find(q("rPr"))
                if rpr is not None:
                    for tag in ("b", "bCs"):
                        el = rpr.find(q(tag))
                        if el is not None:
                            el.attrib[q("val")] = "0"
                    rs = rpr.find(q("rStyle"))
                    if rs is not None and rs.attrib.get(q("val")) == "Strong":
                        rpr.remove(rs)


def sanitize_ignorable(root: ET.Element):
    ig_key = q("Ignorable", NS["mc"])
    if ig_key in root.attrib:
        del root.attrib[ig_key]


def postprocess_docx(docx_path: str, header_subtitle: str, doc_code_override: str = None):
    tmp_path = docx_path + ".tmp"
    with zipfile.ZipFile(docx_path, "r") as zin, zipfile.ZipFile(tmp_path, "w", compression=zipfile.ZIP_DEFLATED) as zout:
        for item in zin.infolist():
            data = zin.read(item.filename)

            if item.filename == "word/document.xml":
                doc = ET.fromstring(data)
                sanitize_ignorable(doc)
                body = doc.find(q("body"))

                # Ensure page size and 2.5cm margins in sectPr
                sect = body.find(q("sectPr"))
                if sect is not None:
                    pg_sz = get_or_add(sect, "pgSz")
                    pg_sz.attrib[q("w")] = "11906"
                    pg_sz.attrib[q("h")] = "16838"
                    pg_mar = get_or_add(sect, "pgMar")
                    for side in ("top", "right", "bottom", "left"):
                        pg_mar.attrib[q(side)] = "1417"
                    pg_mar.attrib[q("header")] = "708"
                    pg_mar.attrib[q("footer")] = "708"
                    pg_mar.attrib[q("gutter")] = "0"
                    if sect.find(q("titlePg")) is None:
                        ET.SubElement(sect, q("titlePg"))

                # Remove any stray empty PageBreak paragraphs created by Pandoc div if present
                for child in list(body):
                    if child.tag == q("p"):
                        ppr = child.find(q("pPr"))
                        ps = ppr.find(q("pStyle")) if ppr is not None else None
                        if ps is not None and ps.attrib.get(q("val")) == "PageBreak":
                            txt = "".join(t.text or "" for t in child.findall(f".//{q('t')}"))
                            if not txt.strip():
                                body.remove(child)

                # Optional CoverVersion document code override (e.g. 03-05 -> 03-02)
                if doc_code_override:
                    for p in body.findall(q("p")):
                        ppr = p.find(q("pPr"))
                        ps = ppr.find(q("pStyle")) if ppr is not None else None
                        if ps is not None and ps.attrib.get(q("val")) == "CoverVersion":
                            full = "".join(t.text or "" for t in p.findall(f".//{q('t')}"))
                            if "03-05" in full:
                                replaced = False
                                for t in p.findall(f".//{q('t')}"):
                                    if t.text and "03-05" in t.text:
                                        t.text = t.text.replace("03-05", doc_code_override)
                                        replaced = True
                                if not replaced:
                                    runs = p.findall(q("r"))
                                    new_full = full.replace("03-05", doc_code_override)
                                    if runs:
                                        for r in runs[1:]:
                                            p.remove(r)
                                        t0 = runs[0].find(q("t"))
                                        if t0 is not None:
                                            t0.text = new_full
                                            t0.attrib[XML_SPACE] = "preserve"

                # Collect headings and insert Cover -> TOC (<w:pageBreakBefore/>) -> Heading1 (<w:pageBreakBefore/>)
                headings = extract_headings_and_ensure_bookmarks(body)
                first_tbl_idx = next((i for i, el in enumerate(list(body)) if el.tag == q("tbl")), None)
                if first_tbl_idx is not None:
                    body.insert(first_tbl_idx + 1, make_toc_sdt(headings))

                for p in body.findall(q("p")):
                    ppr = p.find(q("pPr"))
                    ps = ppr.find(q("pStyle")) if ppr is not None else None
                    if ps is not None and ps.attrib.get(q("val")) == "Heading1":
                        pbb = get_or_add(ppr, "pageBreakBefore")
                        pbb.attrib.pop(q("val"), None)
                        break

                # Harden all tables & paragraphs
                for tbl in body.findall(f".//{q('tbl')}"):
                    harden_table(tbl)
                harden_body_paragraphs(body)

                data = ET.tostring(doc, encoding="utf-8", xml_declaration=True)

            elif item.filename == "word/settings.xml":
                settings = ET.fromstring(data)
                sanitize_ignorable(settings)
                uf = get_or_add(settings, "updateFields")
                uf.attrib[q("val")] = "true"
                tfl = get_or_add(settings, "themeFontLang")
                tfl.attrib[q("val")] = "en-US"
                tfl.attrib[q("eastAsia")] = "zh-CN"
                data = ET.tostring(settings, encoding="utf-8", xml_declaration=True)

            elif item.filename == "word/header1.xml":
                hdr = ET.fromstring(data)
                sanitize_ignorable(hdr)
                for p in hdr.findall(f".//{q('p')}"):
                    ppr = get_or_add(p, "pPr")
                    set_zero_indent(ppr)
                    tabs = get_or_add(ppr, "tabs")
                    for ch in list(tabs):
                        tabs.remove(ch)
                    ET.SubElement(tabs, q("tab"), {q("pos"): str(CONTENT_WIDTH_DXA), q("val"): "right"})
                    # Replace right-side text (after w:tab) with document subtitle
                    for r in p.findall(q("r")):
                        if r.find(q("tab")) is not None:
                            t = r.find(q("t"))
                            if t is not None:
                                t.text = header_subtitle
                data = ET.tostring(hdr, encoding="utf-8", xml_declaration=True)

            elif item.filename in ("word/footer1.xml", "word/footer2.xml"):
                ftr = ET.fromstring(data)
                sanitize_ignorable(ftr)
                for p in ftr.findall(f".//{q('p')}"):
                    ppr = get_or_add(p, "pPr")
                    set_zero_indent(ppr)
                data = ET.tostring(ftr, encoding="utf-8", xml_declaration=True)

            zout.writestr(item, data)

    shutil.move(tmp_path, docx_path)

