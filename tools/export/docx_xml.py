"""OOXML namespaces, helpers, bookmark extraction, and Word TOC builder."""

import re
import xml.etree.ElementTree as ET

NS = {
    "w": "http://schemas.openxmlformats.org/wordprocessingml/2006/main",
    "r": "http://schemas.openxmlformats.org/officeDocument/2006/relationships",
    "mc": "http://schemas.openxmlformats.org/markup-compatibility/2006",
    "o": "urn:schemas-microsoft-com:office:office",
    "v": "urn:schemas-microsoft-com:vml",
    "w10": "urn:schemas-microsoft-com:office:word",
    "w14": "http://schemas.microsoft.com/office/word/2010/wordml",
    "w15": "http://schemas.microsoft.com/office/word/2012/wordml",
    "wp": "http://schemas.openxmlformats.org/drawingml/2006/wordprocessingDrawing",
    "wp14": "http://schemas.microsoft.com/office/word/2010/wordprocessingDrawing",
    "wp15": "http://schemas.microsoft.com/office/word/2012/wordprocessingDrawing",
    "m": "http://schemas.openxmlformats.org/officeDocument/2006/math",
    "sl": "http://schemas.openxmlformats.org/schemaLibrary/2006/main",
    "wne": "http://schemas.microsoft.com/office/word/2006/wordml",
    "a": "http://schemas.openxmlformats.org/drawingml/2006/main",
    "pic": "http://schemas.openxmlformats.org/drawingml/2006/picture",
    "c": "http://schemas.openxmlformats.org/drawingml/2006/chart",
    "wpc": "http://schemas.microsoft.com/office/word/2010/wordprocessingCanvas",
    "wpg": "http://schemas.microsoft.com/office/word/2010/wordprocessingGroup",
    "wpi": "http://schemas.microsoft.com/office/word/2010/wordprocessingInk",
    "wps": "http://schemas.microsoft.com/office/word/2010/wordprocessingShape",
    "cp": "http://schemas.openxmlformats.org/package/2006/metadata/core-properties",
    "dc": "http://purl.org/dc/elements/1.1/",
    "dcterms": "http://purl.org/dc/terms/",
    "dcmitype": "http://purl.org/dc/dcmitype/",
    "xsi": "http://www.w3.org/2001/XMLSchema-instance",
    "vt": "http://schemas.openxmlformats.org/officeDocument/2006/docPropsVTypes",
}
for pfx, uri in NS.items():
    ET.register_namespace(pfx, uri)

W = NS["w"]
R = NS["r"]
XML_SPACE = "{http://www.w3.org/XML/1998/namespace}space"
CONTENT_WIDTH_DXA = 9072  # 11906 - 2 * 1417


def q(tag: str, ns: str = W) -> str:
    return f"{{{ns}}}{tag}"


def get_or_add(parent: ET.Element, tag: str) -> ET.Element:
    el = parent.find(q(tag))
    if el is None:
        el = ET.SubElement(parent, q(tag))
    return el


def set_zero_indent(ppr: ET.Element) -> ET.Element:
    ind = get_or_add(ppr, "ind")
    for k in list(ind.attrib.keys()):
        if k.endswith("left") or k.endswith("right") or k.endswith("hanging"):
            del ind.attrib[k]
    ind.attrib[q("firstLine")] = "0"
    ind.attrib[q("firstLineChars")] = "0"
    return ind


def visual_width(text: str) -> int:
    return sum(2 if ord(ch) > 127 else 1 for ch in text)


def extract_headings_and_ensure_bookmarks(body: ET.Element):
    """Collect (level, bookmark_name, title) for Heading1..3 in document order."""
    max_id = 100
    existing_names = set()
    for bm in body.findall(f".//{q('bookmarkStart')}"):
        name = bm.attrib.get(q("name"))
        if name:
            existing_names.add(name)
        try:
            max_id = max(max_id, int(bm.attrib.get(q("id"), "0")))
        except ValueError:
            pass

    headings = []
    next_id = max_id + 1
    for p in body.findall(q("p")):
        ppr = p.find(q("pPr"))
        if ppr is None:
            continue
        ps = ppr.find(q("pStyle"))
        if ps is None:
            continue
        val = ps.attrib.get(q("val"), "")
        if val not in ("Heading1", "Heading2", "Heading3"):
            continue
        level = int(val[-1])
        title = "".join(t.text or "" for t in p.findall(f".//{q('t')}")).strip()
        bm_el = p.find(q("bookmarkStart"))
        bm_name = bm_el.attrib.get(q("name")) if bm_el is not None else None
        if not bm_name:
            bm_name = f"_toc_{next_id}"
            while bm_name in existing_names:
                next_id += 1
                bm_name = f"_toc_{next_id}"
            existing_names.add(bm_name)
            bs = ET.Element(q("bookmarkStart"), {q("id"): str(next_id), q("name"): bm_name})
            be = ET.Element(q("bookmarkEnd"), {q("id"): str(next_id)})
            p.insert(1, bs)
            p.append(be)
            next_id += 1
        headings.append((level, bm_name, title))
    return headings


def make_toc_sdt(headings) -> ET.Element:
    sdt = ET.Element(q("sdt"))
    sdt_pr = ET.SubElement(sdt, q("sdtPr"))
    dpo = ET.SubElement(sdt_pr, q("docPartObj"))
    ET.SubElement(dpo, q("docPartGallery"), {q("val"): "Table of Contents"})
    ET.SubElement(dpo, q("docPartUnique"))

    content = ET.SubElement(sdt, q("sdtContent"))

    # TOC title paragraph (starts cleanly on page 2 after cover)
    hp = ET.SubElement(content, q("p"))
    hp_pr = ET.SubElement(hp, q("pPr"))
    ET.SubElement(hp_pr, q("pStyle"), {q("val"): "TOCHeading"})
    ET.SubElement(hp_pr, q("pageBreakBefore"))
    hr = ET.SubElement(hp, q("r"))
    hr_pr = ET.SubElement(hr, q("rPr"))
    ET.SubElement(hr_pr, q("rFonts"), {
        q("ascii"): "Times New Roman",
        q("hAnsi"): "Times New Roman",
        q("cs"): "Times New Roman",
        q("eastAsia"): "黑体",
    })
    ET.SubElement(hr_pr, q("b"))
    ET.SubElement(hr_pr, q("bCs"))
    ET.SubElement(hr_pr, q("color"), {q("val"): "111827"})
    ET.SubElement(hr_pr, q("sz"), {q("val"): "32"})
    ET.SubElement(hr_pr, q("szCs"), {q("val"): "32"})
    ET.SubElement(hr, q("t"), {XML_SPACE: "preserve"}).text = "目 录"

    if not headings:
        p = ET.SubElement(content, q("p"))
        r = ET.SubElement(p, q("r"))
        ET.SubElement(r, q("fldChar"), {q("fldCharType"): "begin", q("dirty"): "true"})
        r2 = ET.SubElement(p, q("r"))
        ET.SubElement(r2, q("instrText"), {XML_SPACE: "preserve"}).text = ' TOC \\o "1-3" \\h \\z \\u '
        r3 = ET.SubElement(p, q("r"))
        ET.SubElement(r3, q("fldChar"), {q("fldCharType"): "separate"})
        r4 = ET.SubElement(p, q("r"))
        ET.SubElement(r4, q("fldChar"), {q("fldCharType"): "end"})
        return sdt

    total = len(headings)
    for idx, (level, bm, title) in enumerate(headings):
        p = ET.SubElement(content, q("p"))
        ppr = ET.SubElement(p, q("pPr"))
        ET.SubElement(ppr, q("pStyle"), {q("val"): f"TOC{level}"})
        left_ind = {1: "0", 2: "420", 3: "840"}[level]
        ET.SubElement(ppr, q("ind"), {q("left"): left_ind, q("firstLine"): "0", q("firstLineChars"): "0"})
        tabs = ET.SubElement(ppr, q("tabs"))
        ET.SubElement(tabs, q("tab"), {q("val"): "right", q("leader"): "dot", q("pos"): str(CONTENT_WIDTH_DXA)})

        sz = "24" if level == 1 else "21"
        color = {1: "111827", 2: "1F2937", 3: "374151"}[level]

        if idx == 0:
            rb = ET.SubElement(p, q("r"))
            ET.SubElement(rb, q("fldChar"), {q("fldCharType"): "begin", q("dirty"): "true"})
            ri = ET.SubElement(p, q("r"))
            ET.SubElement(ri, q("instrText"), {XML_SPACE: "preserve"}).text = ' TOC \\o "1-3" \\h \\z \\u '
            rs = ET.SubElement(p, q("r"))
            ET.SubElement(rs, q("fldChar"), {q("fldCharType"): "separate"})

        link = ET.SubElement(p, q("hyperlink"), {q("anchor"): bm, q("history"): "1"})

        rt = ET.SubElement(link, q("r"))
        rt_pr = ET.SubElement(rt, q("rPr"))
        ET.SubElement(rt_pr, q("rFonts"), {
            q("ascii"): "Times New Roman",
            q("hAnsi"): "Times New Roman",
            q("cs"): "Times New Roman",
            q("eastAsia"): "宋体",
        })
        ET.SubElement(rt_pr, q("b"), {q("val"): "0"})
        ET.SubElement(rt_pr, q("bCs"), {q("val"): "0"})
        ET.SubElement(rt_pr, q("color"), {q("val"): color})
        ET.SubElement(rt_pr, q("sz"), {q("val"): sz})
        ET.SubElement(rt_pr, q("szCs"), {q("val"): sz})
        ET.SubElement(rt, q("t"), {XML_SPACE: "preserve"}).text = title

        rtab = ET.SubElement(link, q("r"))
        rtab_pr = ET.SubElement(rtab, q("rPr"))
        ET.SubElement(rtab_pr, q("rFonts"), {
            q("ascii"): "Times New Roman",
            q("hAnsi"): "Times New Roman",
            q("cs"): "Times New Roman",
            q("eastAsia"): "宋体",
        })
        ET.SubElement(rtab_pr, q("sz"), {q("val"): sz})
        ET.SubElement(rtab_pr, q("szCs"), {q("val"): sz})
        ET.SubElement(rtab, q("tab"))

        # Nested PAGEREF field for dynamic page number refresh in Word/WPS (empty cached text)
        pr_b = ET.SubElement(link, q("r"))
        ET.SubElement(pr_b, q("fldChar"), {q("fldCharType"): "begin"})
        pr_i = ET.SubElement(link, q("r"))
        ET.SubElement(pr_i, q("instrText"), {XML_SPACE: "preserve"}).text = f" PAGEREF {bm} \\h "
        pr_s = ET.SubElement(link, q("r"))
        ET.SubElement(pr_s, q("fldChar"), {q("fldCharType"): "separate"})
        pr_e = ET.SubElement(link, q("r"))
        ET.SubElement(pr_e, q("fldChar"), {q("fldCharType"): "end"})

        if idx == total - 1:
            re_end = ET.SubElement(p, q("r"))
            ET.SubElement(re_end, q("fldChar"), {q("fldCharType"): "end"})

    return sdt

