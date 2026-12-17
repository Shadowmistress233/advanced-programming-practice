#!/usr/bin/env python3
"""导出 Campus Loop（校园闲置互助流转平台）20 页 UI 设计稿 PDF。

基于 frontend/ 目录启动本地 Vite 服务，使用无头 Chrome (1440x900) 逐页截取
《需求设计交付任务书》规定的 20 个页面与 4 种异常态，并套用封面设计说明、
逐页编号（01 / 20 ~ 20 / 20）及对齐《需求开发概要设计_V1.1》的页下交互说明，
导出横向 A4 PDF 文件。
"""

from __future__ import annotations

import argparse
import os
import shutil
import socket
import subprocess
import sys
import tempfile
import time
import urllib.request
from pathlib import Path
from playwright.sync_api import sync_playwright

SCRIPT_DIR = Path(__file__).resolve().parent
if str(SCRIPT_DIR) not in sys.path:
    sys.path.insert(0, str(SCRIPT_DIR))

from ui_pdf_template import PAGES_META, build_html  # noqa: E402

CHROME_PATH = "/Applications/Google Chrome.app/Contents/MacOS/Google Chrome"


def _launch_chromium(p):
    if os.path.exists(CHROME_PATH):
        return p.chromium.launch(executable_path=CHROME_PATH, headless=True)
    return p.chromium.launch(headless=True)

def find_free_port(preferred: int = 4176) -> int:
    with socket.socket(socket.AF_INET, socket.SOCK_STREAM) as s:
        if s.connect_ex(("127.0.0.1", preferred)) != 0:
            return preferred
    with socket.socket(socket.AF_INET, socket.SOCK_STREAM) as s:
        s.bind(("127.0.0.1", 0))
        return s.getsockname()[1]


def wait_server(url: str, timeout: float = 15.0) -> None:
    deadline = time.time() + timeout
    while time.time() < deadline:
        try:
            with urllib.request.urlopen(url, timeout=1) as resp:
                if resp.status == 200:
                    return
        except Exception:
            time.sleep(0.25)
    raise RuntimeError(f"前端服务在 {timeout}s 内未就绪: {url}")



def capture_screens(base_url: str, tmp_dir: Path, include_appendix: bool) -> dict[str, Path]:
    shots: dict[str, Path] = {}
    with sync_playwright() as p:
        browser = _launch_chromium(p)
        context = browser.new_context(
            viewport={"width": 1440, "height": 900},
            device_scale_factor=2,
        )
        page = context.new_page()

        def login_as(role: str, username: str) -> None:
            page.goto(f"{base_url}/#/login", wait_until="networkidle")
            page.wait_for_selector(f"button[data-role='{role}']")
            page.click(f"button[data-role='{role}']")
            page.fill("input[autocomplete='username']", username)
            page.fill("input[type='password']", "123456")
            page.click("button.primary")
            page.wait_for_function("() => !location.hash.startsWith('#/login')")
            page.wait_for_timeout(450)

        def snap(
            key: str,
            hash_route: str | None = None,
            wait_ms: int = 450,
            extra_fn=None,
            wait_toast_clear: bool = True,
        ) -> None:
            if hash_route:
                page.goto(f"{base_url}{hash_route}", wait_until="networkidle")
            if extra_fn:
                extra_fn()
            if wait_toast_clear:
                try:
                    page.wait_for_selector(".toast", state="detached", timeout=4500)
                except Exception:
                    pass
            page.evaluate(
                """async () => {
                    if (document.fonts && document.fonts.ready) await document.fonts.ready;
                    await Promise.all(
                        Array.from(document.querySelectorAll('img')).map(img =>
                            img.complete ? Promise.resolve() : new Promise(res => {
                                img.addEventListener('load', res, { once: true });
                                img.addEventListener('error', res, { once: true });
                            })
                        )
                    );
                }"""
            )
            page.wait_for_timeout(wait_ms)
            out = tmp_dir / f"{key}.png"
            page.screenshot(path=str(out), full_page=False)
            shots[key] = out

        # 01 登录页
        snap("01", "/#/login")

        # 切换为学生角色
        login_as("student", "student")
        snap("02", "/#/home")
        snap("03", "/#/search")
        snap("04", "/#/item/1")
        snap("05", "/#/publish")
        snap("06", "/#/mine")
        snap("07", "/#/exchange/4")

        # 08 流转单详情（点击出示核销二维码）
        def show_qr():
            btn = page.locator("button", has_text="出示核销二维码")
            btn.wait_for(state="visible")
            btn.click()
            page.wait_for_selector("img[alt='核销二维码']", timeout=5000)

        snap("08", "/#/order/4", extra_fn=show_qr)

        # 09 预约面交（先确认 order/2 使状态进入待预约，再进 appointment/2）
        page.goto(f"{base_url}/#/order/2", wait_until="networkidle")
        confirm_btn = page.locator("button", has_text="确认接单")
        if confirm_btn.count() > 0:
            confirm_btn.click()
            dlg_btn = page.locator("dialog[open] button.primary")
            try:
                dlg_btn.wait_for(state="visible", timeout=2000)
                dlg_btn.click()
            except Exception:
                pass
            page.wait_for_selector("a:has-text('预约面交')", timeout=5000)
        snap("09", "/#/appointment/2")

        snap("10", "/#/skills")
        snap("11", "/#/skill/3")
        snap("12", "/#/donate/8")
        snap("14", "/#/credit")
        snap("15", "/#/messages")
        snap("18", "/#/market")
        snap("19", "/#/profile")
        snap("20", "/#/certificate/2?certificateNo=CLD2026119K4M7X2P", wait_ms=650)

        # 先截社团与管理员正常页面，避免异常态提示气泡串入正常页面
        login_as("club", "club")
        snap("13", "/#/club")

        login_as("admin", "admin")
        snap("16", "/#/admin", wait_ms=800)
        snap("17", "/#/admin/review")

        if include_appendix:
            # 异常态 1-3（重新登录学生态执行，互不干扰）
            login_as("student", "student")
            # 异常态 1：空列表
            snap("err_empty", "/#/search?keyword=不存在的冷门物品XYZ", wait_ms=450)
            # 异常态 2：失败重试
            snap("err_retry", "/#/item/99999", wait_ms=450)
            # 异常态 3：无权限（学生尝试访问管理员页，显式保留 toast 提示气泡）
            page.goto(f"{base_url}/#/admin", wait_until="networkidle")
            page.wait_for_selector(".toast", state="visible", timeout=3000)
            snap("err_forbidden", None, wait_ms=150, wait_toast_clear=False)

        if include_appendix:
            # 异常态 4：加载中（仅在独立页面拦截 mock.js 注入内存延迟，不改任何文件）
            load_page = context.new_page()

            def delay_mock(route):
                resp = route.fetch()
                text = resp.text()
                injected = text.replace(
                    "export async function mockData(path, method, params = {}) {",
                    "export async function mockData(path, method, params = {}) {\n"
                    "  if (sessionStorage.getItem('__slow_load') === '1') await new Promise(r => setTimeout(r, 4000));",
                    1,
                )
                route.fulfill(
                    status=resp.status,
                    headers=resp.headers,
                    body=injected,
                )

            load_page.route("**/src/mock.js*", delay_mock)
            load_page.add_init_script("sessionStorage.setItem('__slow_load', '1');")
            load_page.goto(f"{base_url}/#/item/1", wait_until="domcontentloaded")
            load_page.wait_for_selector("text=正在加载", timeout=5000)
            load_page.wait_for_timeout(150)
            out_loading = tmp_dir / "err_loading.png"
            load_page.screenshot(path=str(out_loading), full_page=False)
            shots["err_loading"] = out_loading
            load_page.close()

        browser.close()
    return shots



def main() -> None:
    parser = argparse.ArgumentParser(description="导出 20 页 UI 设计稿 PDF")
    parser.add_argument("--frontend-dir", default="frontend", help="前端工程目录路径")
    parser.add_argument(
        "--output",
        default="docs/03-设计/03-03UI设计稿.pdf",
        help="导出 PDF 目标路径",
    )
    parser.add_argument("--no-appendix", action="store_true", help="仅导出封面+20页，不附第22页异常态附录")
    args = parser.parse_args()

    frontend_dir = Path(args.frontend_dir).resolve()
    output_pdf = Path(args.output).resolve()
    output_pdf.parent.mkdir(parents=True, exist_ok=True)

    port = find_free_port(4176)
    base_url = f"http://127.0.0.1:{port}"
    proc = subprocess.Popen(
        ["npx", "vite", "--port", str(port), "--strictPort", "--host", "127.0.0.1"],
        cwd=str(frontend_dir),
        stdout=subprocess.PIPE,
        stderr=subprocess.STDOUT,
    )

    tmp_dir = Path(tempfile.mkdtemp(prefix="campus_ui_pdf_"))
    try:
        wait_server(f"{base_url}/")
        include_appendix = not args.no_appendix
        shots = capture_screens(base_url, tmp_dir, include_appendix=include_appendix)
        html_doc = build_html(shots, include_appendix=include_appendix, frontend_dir=frontend_dir)
        html_file = tmp_dir / "deck.html"
        html_file.write_text(html_doc, encoding="utf-8")

        with sync_playwright() as p:
            browser = _launch_chromium(p)
            page = browser.new_page()
            page.goto(html_file.as_uri(), wait_until="load")
            page.evaluate("() => document.fonts ? document.fonts.ready : Promise.resolve()")
            page.pdf(
                path=str(output_pdf),
                width="297mm",
                height="210mm",
                print_background=True,
                margin={"top": "0mm", "right": "0mm", "bottom": "0mm", "left": "0mm"},
            )
            browser.close()
        print(f"Exported PDF -> {output_pdf} ({output_pdf.stat().st_size / 1024 / 1024:.2f} MB)")
    finally:
        proc.terminate()
        try:
            proc.wait(timeout=5)
        except Exception:
            proc.kill()
        shutil.rmtree(tmp_dir, ignore_errors=True)


if __name__ == "__main__":
    main()
