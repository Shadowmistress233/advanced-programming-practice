<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/common/header.jsp" %>

<%-- [UI-11] 技能详情：技能信息 + 高度互补标识 + 互换邀约弹窗 --%>
<div class="d-flex justify-content-between align-items-center mb-3">
    <h5 class="fw-bold mb-0" style="color: var(--cl-primary);">技能详情</h5>
    <a href="${pageContext.request.contextPath}/skills" class="btn btn-sm btn-outline-secondary">返回技能大厅</a>
</div>

<div id="detailBox" class="cl-card p-4">加载中...</div>

<div class="modal fade" id="inviteModal" tabindex="-1">
    <div class="modal-dialog">
        <div class="modal-content">
            <div class="modal-header">
                <h6 class="modal-title">发起技能互换邀约</h6>
                <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
            </div>
            <div class="modal-body">
                <label for="inviteMessage" class="form-label small">留言（选填，≤ 200 字）</label>
                <textarea id="inviteMessage" class="form-control" rows="3" maxlength="200"
                          placeholder="说明你能提供的技能与可交流的时间"></textarea>
            </div>
            <div class="modal-footer">
                <button type="button" class="btn btn-outline-secondary" data-bs-dismiss="modal">再想想</button>
                <button type="button" class="btn btn-cl-primary" onclick="sendInvite()">确认发送</button>
            </div>
        </div>
    </div>
</div>

<script>
    const SKILL_ID = "${skillId}";
    let inviteModal = null;

    async function loadDetail() {
        const box = document.getElementById("detailBox");
        try {
            const d = await CLApi.get("/api/skills/" + SKILL_ID);
            let badge = "";
            if (d.complementary) {
                badge = '<span class="badge badge-exchange me-2">高度互补</span>';
            } else if (d.highlyComplementary) {
                badge = '<span class="badge bg-info text-dark me-2">有互换空间</span>';
            }
            const tags = (d.matchTags && d.matchTags.length)
                ? '<div class="small text-success mt-2">匹配依据：' + d.matchTags.map(CLApi.escapeHtml).join("、") + '</div>'
                : "";
            let actions = "";
            if (d.owner) {
                actions = '<a class="btn btn-outline-primary me-2" href="' + CLApi.CTX + '/skills/publish?skillId='
                    + d.skillId + '">编辑该技能</a>'
                    + '<button class="btn btn-outline-danger" onclick="closeSkill()">关闭该技能</button>';
            } else {
                actions = '<button class="btn btn-cl-primary"' + (d.highlyComplementary ? '' : '')
                    + ' data-bs-toggle="modal" data-bs-target="#inviteModal">发起互换邀约</button>'
                    + (d.complementary ? '<span class="text-success small ms-2">你们的技能可双向互补，互换成功率较高</span>' : '');
            }
            box.innerHTML = '<div class="d-flex justify-content-between align-items-start mb-2">'
                + '<div><div class="mb-2">'
                + '<span class="badge ' + (d.skillType === 1 ? "badge-exchange" : "badge-consign") + ' me-2">'
                + CLApi.escapeHtml(d.skillTypeText) + '</span>' + badge
                + '<span class="badge bg-secondary">' + CLApi.escapeHtml(d.level || "未标注") + '</span></div>'
                + '<h4 class="fw-bold mb-1">' + CLApi.escapeHtml(d.skillName) + '</h4></div>'
                + '<div class="small text-end text-muted">' + CLApi.escapeHtml(d.publisherName || "")
                + '<br>' + CLApi.escapeHtml(d.publisherCollege || "校内认证用户")
                + '<br>信用 ' + CLApi.escapeHtml(d.publisherCreditScore)
                + '（' + CLApi.escapeHtml(d.publisherCreditLevel || "") + '）</div></div>'
                + '<div class="small text-muted mb-2">期望交换：' + CLApi.escapeHtml(d.expectSkill || "不限") + '</div>'
                + '<p class="mb-3">' + CLApi.escapeHtml(d.description || "暂无服务说明") + '</p>'
                + tags
                + '<div class="pt-3 mt-3 border-top">' + actions + '</div>';
            inviteModal = new bootstrap.Modal(document.getElementById("inviteModal"));
        } catch (err) {
            box.innerHTML = '<div class="text-danger">该技能已关闭或不存在。</div>';
        }
    }

    async function sendInvite() {
        try {
            await CLApi.postJson("/api/skills/" + SKILL_ID + "/invites", {
                message: document.getElementById("inviteMessage").value.trim()
            });
            if (inviteModal) inviteModal.hide();
            CLApi.showToast("邀约已发送，对方会收到站内通知", "success");
        } catch (err) {
            // 错误提示已由 CLApi 统一弹出
        }
    }

    async function closeSkill() {
        if (!window.confirm("确认关闭该技能？关闭后将不在大厅展示，也不再接受新的邀约。")) return;
        try {
            await CLApi.postJson("/api/skills", { skillId: Number(SKILL_ID), status: 0 });
            CLApi.showToast("技能已关闭", "success");
            setTimeout(function () { window.location.href = CLApi.CTX + "/skills"; }, 600);
        } catch (err) {
            loadDetail();
        }
    }

    document.addEventListener("DOMContentLoaded", loadDetail);
</script>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>