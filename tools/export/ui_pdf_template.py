"""Page metadata and HTML/CSS template builder for the 20-page UI design PDF."""

from __future__ import annotations

import base64
import html
from pathlib import Path

# 严格对齐《需求设计交付任务书》第 20 页清单与《03-01 需求开发概要设计_V1.1》第三章
PAGES_META = [
    (
        "01",
        "登录页",
        "模块 01 · 登录与权限",
        "全角色",
        "登录按角色跳转对应首页（学生→/home、社团→/club、管理员→/admin）；点击底部链接可免登录浏览公开页；账号密码校验失败提示错误并保留输入。",
    ),
    (
        "02",
        "首页",
        "模块 08/09 · 推荐 + 检索",
        "学生端",
        "点击「换一批」轮换推荐卡片；点击物品卡进入详情；点击「发布闲置」跳转发布页；搜索回车带关键词跳转检索页；推荐接口异常降级展示基础列表。",
    ),
    (
        "03",
        "搜索与筛选",
        "模块 08 · 物品检索",
        "公开/学生",
        "点击「筛选」按关键词/分类/校区/成色/模式/价格区间及排序查询并回显条件；「重置」清空筛选；空结果时自动展示同分类/热门兜底卡片。",
    ),
    (
        "04",
        "物品详情",
        "模块 02 · 物品管理",
        "公开/学生",
        "未登录可浏览，执行下单/收藏/举报前引导登录；点击「发起交换/寄售意向」进入流转页；非在售态隐藏交易入口；提交举报需二次提示并展示结果。",
    ),
    (
        "05",
        "发布物品",
        "模块 02 · 物品管理",
        "学生端",
        "切换「交换/寄售」动态联动「希望换到」或「期望价格」必填项；校验 1～5 张图片且单张 ≤ 2MB；提交成功后提示已进入审核并跳转「我的闲置」。",
    ),
    (
        "06",
        "我的闲置",
        "模块 02 · 物品管理",
        "学生端",
        "按物品状态筛选并分页；下架与删除触发二次确认弹窗；点击「编辑」跳转发布页回显原数据；锁定态物品自动屏蔽编辑与删除按钮防误操作。",
    ),
    (
        "07",
        "发起交换",
        "模块 03 · 双模式流转",
        "学生端",
        "交换模式必须先选一件本人「在售」物品，提交后同时锁定双方物品并跳转流转单详情；寄售模式直接锁目标物品；并发被抢先时弹出失败提示并可返回重选。",
    ),
    (
        "08",
        "流转单详情",
        "模块 03/05 · 流转与核销",
        "学生端",
        "按订单状态与当前身份渲染可执行动作：所有者待面交时可点击「出示核销二维码」，发起方渲染输码核销表单；取消须填原因并二次确认，完成后可提交评价。",
    ),
    (
        "09",
        "预约面交",
        "模块 05 · 面交核销",
        "学生端",
        "在 09:00–21:00 半小时时段与校内自提点中选择预约；前端拦截过去时段并提示重选；确认后流转单推进至「待面交」并跳转详情页展示核销入口。",
    ),
    (
        "10",
        "技能大厅",
        "模块 04 · 技能交换",
        "公开/学生",
        "支持关键词、技能方向（提供/需要）与熟练度筛选；匹配互补标签展示高亮标识；学生点击「发布技能」展开表单，同类超 3 条时服务端拦截并提示上限。",
    ),
    (
        "11",
        "技能详情",
        "模块 04 · 技能交换",
        "公开/学生",
        "展示技能详情、发布人信用与双向互补说明；发起方输入留言提交互换邀约后发站内通知并防本人自邀；本人技能仅渲染编辑与关闭控制项。",
    ),
    (
        "12",
        "捐赠申请",
        "模块 06 · 闲置快捐",
        "学生端",
        "仅本人「在售」物品可提交快捐，选择接收公益社团与填写捐赠备注；提交后锁定物品并跳转「我的捐赠」台账；状态变更时提示原因。",
    ),
    (
        "13",
        "捐赠审核台",
        "模块 06 · 闲置快捐",
        "公益社团",
        "社团端隔离加载本社团捐赠申请；通过后生成唯一凭证编号与电子凭证；驳回必须填写审核理由，未填由表单校验拦截并保持当前弹窗。",
    ),
    (
        "14",
        "信用档案",
        "模块 07 · 积分信用",
        "学生端",
        "支持切换「积分流水 / 收到的评价」分页；单条扣分记录仅允许发起一次申诉（已有申诉状态则隐藏申诉按钮）；提交申诉后实时刷新状态并顶部通知。",
    ),
    (
        "15",
        "消息中心",
        "模块 10 · 站内消息",
        "学生端",
        "支持按消息类型筛选与「全部标为已读」；点击未读消息自动标已读、递减顶部未读红点并跳转对应流转单/物品/信用/活动详情；失败提示可重试。",
    ),
    (
        "16",
        "数据看板",
        "模块 11 · 统计分析",
        "管理员",
        "按校区与起止日期筛选异步刷新 KPI、ECharts 折线趋势、分类饼图、双模式环形图与 4 步转化漏斗；点击「导出当前报表」下载 Excel。",
    ),
    (
        "17",
        "后台审核",
        "模块 12/14 · 后台审核",
        "管理员",
        "支持按校区/分类筛选待审队列、多选批量通过或填写原因驳回（需二次确认）；顶部工作台侧栏联动工单处置、业务字典维护与只读操作日志审计视图。",
    ),
    (
        "18",
        "换物集市",
        "模块 15 · 集市活动",
        "公开/全角色",
        "按举办校区与活动状态筛选活动；点击活动进入详情查看剩余名额并报名（满额/结束禁用按钮）；管理员与社团角色额外展示新建与编辑活动入口。",
    ),
    (
        "19",
        "个人中心",
        "模块 13 · 个人中心",
        "学生端",
        "学号、姓名与认证状态只读展示，支持修改校区与学院并保存；密码修改校验两次输入一致性；聚合直达「我的闲置 / 我的流转 / 我的捐赠 / 信用档案」。",
    ),
    (
        "20",
        "捐赠凭证",
        "模块 06 · 闲置快捐",
        "公开/捐赠人",
        "公开扫码/输编号验真仅展示脱敏捐赠人（如「林**」）与核验结论；已授权捐赠人及接收社团点击「下载完整 PDF」流式获取凭证文件；异常番号提示无效。",
    ),
]


def b64_img(path: Path) -> str:
    data = path.read_bytes()
    return "data:image/png;base64," + base64.b64encode(data).decode("ascii")



def build_html(shots: dict[str, Path], include_appendix: bool, frontend_dir: Path | None = None) -> str:
    misans_link = ""
    if frontend_dir:
        misans_css = (frontend_dir / "node_modules/misans-vf/lib/MiSans.min.css").resolve()
        if misans_css.exists():
            misans_link = f'<link rel="stylesheet" href="{misans_css.as_uri()}" />'
    colors = [
        ("#303E82", "主题靛蓝", "主按钮、品牌徽标、重点横幅"),
        ("#0F8A6A", "循环绿", "以物易物、在售、通过与已完成"),
        ("#3B82F6", "寄售蓝", "低价寄售标签与预约状态提示"),
        ("#7C3AED", "公益紫", "闲置快捐与待面交核心标识"),
        ("#F59E0B", "琥珀金", "待确认、待审核与工作台选中态"),
        ("#EF4444", "警示红", "错误提示、驳回、举报与违约"),
    ]
    swatches_html = "\n".join(
        f"""<div class="swatch">
          <span class="swatch-dot" style="background:{hex_c};"></span>
          <div><b>{hex_c} · {name}</b><small>{desc}</small></div>
        </div>"""
        for hex_c, name, desc in colors
    )

    checklist_left = "\n".join(
        f"<li><span class='idx'>{num}</span><span>{html.escape(title)}</span><small>{html.escape(mod)}</small></li>"
        for num, title, mod, _, _ in PAGES_META[:10]
    )
    checklist_right = "\n".join(
        f"<li><span class='idx'>{num}</span><span>{html.escape(title)}</span><small>{html.escape(mod)}</small></li>"
        for num, title, mod, _, _ in PAGES_META[10:]
    )

    pages_html = []
    for num, title, mod, role_tag, note in PAGES_META:
        img_uri = b64_img(shots[num])
        pages_html.append(
            f"""<section class="sheet">
  <header class="sheet-head">
    <div class="sheet-title">
      <span class="page-badge">{num} / 20</span>
      <h2>{html.escape(title)}</h2>
      <span class="mod-tag">{html.escape(mod)}</span>
    </div>
    <div class="sheet-meta">
      <span class="role-tag">{html.escape(role_tag)}</span>
      <span>1440 × 900</span>
    </div>
  </header>
  <div class="frame-stage">
    <div class="browser-frame">
      <img src="{img_uri}" alt="{num} {html.escape(title)}" />
    </div>
  </div>
  <footer class="sheet-foot">
    <b>交互与流转说明：</b>{html.escape(note)}
  </footer>
</section>"""
        )

    appendix_html = ""
    if include_appendix:
        err_items = [
            ("err_empty", "异常态 01 · 空列表兜底", "搜索无命中时展示空态引导与兜底推荐列表（[UI-03]）"),
            ("err_loading", "异常态 02 · 加载中状态", "数据拉取过程中由 LoadState 呈现统一加载态反馈"),
            ("err_retry", "异常态 03 · 失败与重试", "接口报错或资源不存在时展示错误说明及「重试」入口"),
            ("err_forbidden", "异常态 04 · 无权限拦截", "普通学生访问管理员路由时自动阻断回退并弹出越权提示"),
        ]
        err_cards = "\n".join(
            f"""<div class="err-card">
  <div class="err-img"><img src="{b64_img(shots[k])}" alt="{html.escape(t)}" /></div>
  <div class="err-cap"><b>{html.escape(t)}</b><small>{html.escape(d)}</small></div>
</div>"""
            for k, t, d in err_items
        )
        appendix_html = f"""<section class="sheet">
  <header class="sheet-head">
    <div class="sheet-title">
      <span class="page-badge">附录 / 异常态</span>
      <h2>全站四种核心异常态覆盖展示</h2>
      <span class="mod-tag">对齐任务书第 22 页第 02 条规范</span>
    </div>
    <div class="sheet-meta"><span class="role-tag">LoadState &amp; 路由守卫</span></div>
  </header>
  <div class="err-grid">{err_cards}</div>
</section>"""

    return f"""<!doctype html>
<html lang="zh-CN">
<head>
<meta charset="UTF-8" />
{misans_link}
<style>
  @page {{
    size: 297mm 210mm;
    margin: 0;
  }}
  * {{ box-sizing: border-box; margin: 0; padding: 0; }}
  body {{
    font-family: 'MiSans', 'PingFang SC', 'Microsoft YaHei', 'Noto Sans CJK SC', system-ui, sans-serif;
    color: #1F2433;
    background: #FFFFFF;
    -webkit-print-color-adjust: exact;
    print-color-adjust: exact;
  }}
  .sheet {{
    width: 297mm;
    height: 210mm;
    padding: 9mm 12mm 8mm;
    display: flex;
    flex-direction: column;
    justify-content: space-between;
    page-break-after: always;
    break-after: page;
    background: #FFFFFF;
    overflow: hidden;
  }}
  .sheet:last-child {{
    page-break-after: auto;
    break-after: auto;
  }}
  /* 封面 */
  .cover {{
    padding: 0;
    background: #F8F7F3;
  }}
  .cover-banner {{
    background: #303E82;
    color: #FFFFFF;
    padding: 10mm 14mm 8.5mm;
    display: flex;
    justify-content: space-between;
    align-items: flex-end;
  }}
  .cover-banner small {{
    display: block;
    font-size: 9pt;
    color: #D5DCF5;
    margin-bottom: 2.5mm;
    letter-spacing: 0.04em;
  }}
  .cover-banner h1 {{
    font-size: 23pt;
    font-weight: 700;
    letter-spacing: -0.02em;
    line-height: 1.2;
  }}
  .cover-banner p {{
    margin-top: 2mm;
    font-size: 10pt;
    color: #E3E7F7;
  }}
  .cover-ver {{
    text-align: right;
    font-size: 9pt;
    color: #F7CE7D;
    font-weight: 600;
  }}
  .cover-body {{
    flex: 1;
    padding: 7mm 14mm 8mm;
    display: grid;
    grid-template-columns: 1.02fr 1.1fr;
    gap: 7mm;
    align-items: stretch;
  }}
  .cover-left {{
    display: flex;
    flex-direction: column;
    justify-content: space-between;
    gap: 5mm;
  }}
  .cover-box {{
    background: #FFFFFF;
    border: 0.35mm solid #DFDDD4;
    border-radius: 2.2mm;
    padding: 4.5mm 5.5mm;
  }}
  .cover-right {{
    display: flex;
    flex-direction: column;
    justify-content: space-between;
  }}
  .cover-box h3 {{
    font-size: 10.5pt;
    color: #303E82;
    margin-bottom: 3mm;
    padding-bottom: 1.5mm;
    border-bottom: 0.3mm solid #ECEAE2;
  }}
  .spec-list {{
    list-style: none;
    font-size: 8.6pt;
    line-height: 1.55;
    color: #394052;
  }}
  .spec-list li {{
    margin-bottom: 1.4mm;
  }}
  .swatches {{
    display: grid;
    grid-template-columns: 1fr 1fr;
    gap: 2.8mm 4mm;
  }}
  .swatch-note {{
    margin-top: 3mm;
    padding-top: 2mm;
    border-top: 0.25mm dashed #ECEAE2;
    font-size: 7.4pt;
    color: #6B7280;
  }}
  .swatch {{
    display: flex;
    align-items: center;
    gap: 2.5mm;
  }}
  .swatch-dot {{
    width: 7mm;
    height: 7mm;
    border-radius: 1.5mm;
    border: 0.25mm solid rgba(0,0,0,0.12);
    flex: none;
  }}
  .swatch b {{
    display: block;
    font-size: 8.2pt;
    color: #1F2433;
  }}
  .swatch small {{
    display: block;
    font-size: 7.2pt;
    color: #6B7280;
  }}
  .index-cols {{
    flex: 1;
    display: grid;
    grid-template-columns: 1fr 1fr;
    gap: 0;
  }}
  .index-list {{
    list-style: none;
    font-size: 8.3pt;
    display: flex;
    flex-direction: column;
    justify-content: space-between;
  }}
  .index-list:first-child {{
    border-right: 0.3mm solid #ECEAE2;
    padding-right: 4.5mm;
  }}
  .index-list:last-child {{
    padding-left: 4.5mm;
  }}
  .index-list li {{
    display: flex;
    align-items: center;
    gap: 2mm;
    padding: 1.5mm 0;
    border-bottom: 0.2mm dashed #ECEAE2;
  }}
  .index-list li:last-child {{
    border-bottom: 0;
  }}
  .index-list .idx {{
    font-weight: 700;
    color: #303E82;
    background: #EDF2FF;
    border-radius: 1mm;
    padding: 0.4mm 1.5mm;
    font-size: 7.5pt;
    font-variant-numeric: tabular-nums;
    text-align: center;
    flex: none;
  }}
  .index-list li span:nth-child(2) {{
    font-weight: 600;
    color: #1F2433;
  }}
  .index-list small {{
    margin-left: auto;
    font-size: 7.1pt;
    color: #787B87;
    white-space: nowrap;
  }}
  .cover-summary {{
    margin-top: 3mm;
    padding: 2mm 3mm;
    background: #F8F7F3;
    border: 0.25mm solid #E5E3DA;
    border-radius: 1.4mm;
    font-size: 7.8pt;
    color: #464C5E;
    text-align: center;
  }}
  /* 内页 */
  .sheet-head {{
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding-bottom: 2.5mm;
    border-bottom: 0.35mm solid #E2E0D8;
  }}
  .sheet-title {{
    display: flex;
    align-items: center;
    gap: 3mm;
  }}
  .page-badge {{
    background: #303E82;
    color: #FFFFFF;
    font-size: 9pt;
    font-weight: 700;
    padding: 1mm 2.8mm;
    border-radius: 1.2mm;
    font-variant-numeric: tabular-nums;
  }}
  .sheet-title h2 {{
    font-size: 13pt;
    font-weight: 700;
    color: #1F2433;
  }}
  .mod-tag {{
    font-size: 8.5pt;
    color: #5C6270;
    background: #F3F2EC;
    padding: 0.7mm 2.4mm;
    border-radius: 1mm;
  }}
  .sheet-meta {{
    display: flex;
    align-items: center;
    gap: 2.5mm;
    font-size: 8.5pt;
    color: #6B7280;
    font-variant-numeric: tabular-nums;
  }}
  .role-tag {{
    background: #EDF2FF;
    color: #303E82;
    font-weight: 600;
    padding: 0.7mm 2.2mm;
    border-radius: 1mm;
  }}
  .frame-stage {{
    flex: 1;
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 2.5mm 0;
    min-height: 0;
  }}
  .browser-frame {{
    height: 100%;
    max-height: 158mm;
    aspect-ratio: 16 / 10;
    border: 0.35mm solid #D5D3C8;
    border-radius: 2mm;
    overflow: hidden;
    box-shadow: 0 1.5mm 5mm rgba(24, 28, 42, 0.08);
    background: #F8F7F3;
  }}
  .browser-frame img {{
    width: 100%;
    height: 100%;
    display: block;
    object-fit: contain;
  }}
  .sheet-foot {{
    background: #F8F7F3;
    border: 0.3mm solid #E5E3DA;
    border-left: 1mm solid #303E82;
    border-radius: 1.2mm;
    padding: 2.4mm 3.5mm;
    font-size: 8.6pt;
    line-height: 1.45;
    color: #33394A;
  }}
  .sheet-foot b {{
    color: #303E82;
  }}
  /* 异常态附录 */
  .err-grid {{
    flex: 1;
    display: grid;
    grid-template-columns: 1fr 1fr;
    grid-template-rows: 1fr 1fr;
    gap: 4.5mm;
    padding-top: 3mm;
    min-height: 0;
  }}
  .err-card {{
    display: flex;
    flex-direction: column;
    border: 0.35mm solid #D5D3C8;
    border-radius: 2mm;
    overflow: hidden;
    background: #FFFFFF;
    min-height: 0;
  }}
  .err-img {{
    flex: 1;
    min-height: 0;
    background: #F8F7F3;
    border-bottom: 0.3mm solid #E5E3DA;
    display: flex;
    align-items: center;
    justify-content: center;
    overflow: hidden;
  }}
  .err-img img {{
    width: 100%;
    height: 100%;
    object-fit: contain;
    display: block;
  }}
  .err-cap {{
    padding: 2mm 3mm;
    background: #FFFFFF;
  }}
  .err-cap b {{
    display: block;
    font-size: 8.8pt;
    color: #1F2433;
  }}
  .err-cap small {{
    display: block;
    font-size: 7.6pt;
    color: #6B7280;
    margin-top: 0.5mm;
  }}
</style>
</head>
<body>
<section class="sheet cover">
  <header class="cover-banner">
    <div>
      <small>中南大学 · 计算机科学与技术专业 · 设计模式与 Java 编码规范实训项目</small>
      <h1>校园闲置互助流转平台 · UI 前端页面设计稿</h1>
      <p>20 个核心业务页面（覆盖 15 个模块）· 1440×900 桌面端实机渲染基准 · 附四种异常态展示</p>
    </div>
    <div class="cover-ver">V1.0<br />2026 年 11 月</div>
  </header>
  <div class="cover-body">
    <div class="cover-left">
      <div class="cover-box" style="flex:1;">
        <h3>设计规范与交互基线</h3>
        <ul class="spec-list">
          <li>• <b>画布基准：</b>1440×900 桌面端浏览器实机渲染截图，正文区最大宽度 1240px，兼顾 1366 及以上常见校园 PC 分辨率。</li>
          <li>• <b>视觉风格：</b>以学院风深靛蓝（#303E82）为主色调配暖米纸感画布（#F8F7F3），保留商品实物图与中南大学校门实景识别度。</li>
          <li>• <b>交互闭环：</b>所有列表页默认分页（12 条/页）与筛选；写操作均含二次确认与结果提示；空列表、加载中、失败重试与无权限态见末页附录。</li>
          <li>• <b>文档对齐：</b>页面编号、角色隔离逻辑（所有者出码/发起方核销、社团隔离审核、公开脱敏验真）严格对齐《需求开发概要设计_V1.1》第三章。</li>
        </ul>
      </div>
      <div class="cover-box">
        <h3>色彩系统与语义规范</h3>
        <div class="swatches">{swatches_html}</div>
        <div class="swatch-note">画布基准底色：<b>#F8F7F3 暖米纸底</b> · 主标题与正文主色：<b>#1F2433 正文墨</b></div>
      </div>
    </div>
    <div class="cover-box cover-right">
      <div>
        <h3>20 页页面清单（逐页对应 15 个业务模块）</h3>
      </div>
      <div class="index-cols">
        <ul class="index-list">{checklist_left}</ul>
        <ul class="index-list">{checklist_right}</ul>
      </div>
      <div class="cover-summary">学生端 13 页 · 公益社团 1 页 · 管理员 2 页 · 全角色 / 公开 4 页 · 末页附 4 种异常态实机覆盖</div>
    </div>
  </div>
</section>
{"".join(pages_html)}
{appendix_html}
</body>
</html>"""

