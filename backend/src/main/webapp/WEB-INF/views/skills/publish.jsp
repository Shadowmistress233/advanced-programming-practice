<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/common/header.jsp" %>

<%-- 发布 / 编辑技能：与学生技能上限（同类最多 3 条）配套的入口页 --%>
<div class="d-flex justify-content-between align-items-center mb-3">
    <h5 class="fw-bold mb-0" style="color: var(--cl-primary);">发布 / 管理技能</h5>
    <a href="${pageContext.request.contextPath}/skills" class="btn btn-sm btn-outline-secondary">返回技能大厅</a>
</div>

<div class="row g-3">
    <div class="col-lg-5">
        <div class="cl-card p-4">
            <h6 class="fw-bold mb-3" id="formTitle">发布新技能</h6>
            <form id="skillForm" onsubmit="return false;">
                <input type="hidden" id="skillId">
                <div class="mb-3">
                    <label class="form-label">技能类型 <span class="text-danger">*</span></label>
                    <select id="skillType" class="form-select">
                        <option value="1">我能提供</option>
                        <option value="2">我需要</option>
                    </select>
                    <div class="form-text">技能类型发布后不可修改，请确认后再提交。</div>
                </div>
                <div class="mb-3">
                    <label for="skillName" class="form-label">技能名称 <span class="text-danger">*</span></label>
                    <input type="text" id="skillName" class="form-control" maxlength="50" placeholder="如：Java 课程辅导">
                </div>
                <div class="mb-3">
                    <label class="form-label">熟练度</label>
                    <select id="level" class="form-select">
                        <option value="">未标注</option>
                        <option value="入门">入门</option>
                        <option value="熟练">熟练</option>
                        <option value="精通">精通</option>
                    </select>
                </div>
                <div class="mb-3">
                    <label for="expectSkill" class="form-label">期望交换内容</label>
                    <input type="text" id="expectSkill" class="form-control" maxlength="100" placeholder="如：吉他入门 / 摄影后期">
                </div>
                <div class="mb-3">
                    <label for="description" class="form-label">服务时间与说明</label>
                    <textarea id="description" class="form-control" rows="3" maxlength="500"
                              placeholder="可交流的时间、地点与形式"></textarea>
                </div>
                <button type="button" class="btn btn-cl-primary" id="saveBtn" onclick="saveSkill()">提交</button>
                <button type="button" class="btn btn-outline-secondary ms-2 d-none" id="cancelEditBtn"
                        onclick="resetForm()">取消编辑</button>
            </form>
        </div>
    </div>
    <div class="col-lg-7">
        <div class="cl-card p-4">
            <h6 class="fw-bold mb-3">我的有效技能（同类最多 3 条，关闭后释放名额）</h6>
            <div id="mySkillList" class="list-group list-group-flush">加载中...</div>
        </div>
    </div>
</div>

<script>
    const MY_ID = Number("${sessionScope.SESSION_LOGIN_USER.userId}");
    const EDIT_SKILL_ID = "${empty skillId ? '' : skillId}";

    async function saveSkill() {
        const skillId = document.getElementById("skillId").value;
        const payload = {
            skillId: skillId ? Number(skillId) : null,
            skillName: document.getElementById("skillName").value.trim(),
            level: document.getElementById("level").value,
            expectSkill: document.getElementById("expectSkill").value.trim(),
            description: document.getElementById("description").value.trim(),
            status: 1
        };
        // 技能类型发布后不可改：新增才提交类型，编辑时不回传，避免依赖 disabled 控件的隐式取值
        if (!skillId) {
            payload.skillType = Number(document.getElementById("skillType").value);
        }
        if (!payload.skillName) {
            CLApi.showToast("请填写技能名称", "danger");
            return;
        }
        const btn = document.getElementById("saveBtn");
        btn.disabled = true;
        try {
            await CLApi.postJson("/api/skills", payload);
            CLApi.showToast(skillId ? "技能已更新" : "技能发布成功", "success");
            resetForm();
            loadMySkills();
        } catch (err) {
            btn.disabled = false;
        }
    }

    async function closeSkill(skillId) {
        if (!window.confirm("确认关闭该技能？关闭后将不再出现在大厅与邀约入口。")) return;
        try {
            await CLApi.postJson("/api/skills", { skillId: skillId, status: 0 });
            CLApi.showToast("已关闭", "success");
            loadMySkills();
        } catch (err) {
            loadMySkills();
        }
    }

    function resetForm() {
        document.getElementById("skillId").value = "";
        document.getElementById("skillName").value = "";
        document.getElementById("level").value = "";
        document.getElementById("expectSkill").value = "";
        document.getElementById("description").value = "";
        document.getElementById("skillType").value = "1";
        document.getElementById("skillType").disabled = false;
        document.getElementById("formTitle").textContent = "发布新技能";
        document.getElementById("saveBtn").disabled = false;
        document.getElementById("cancelEditBtn").classList.add("d-none");
    }

    function bindEdit(skill) {
        document.getElementById("skillId").value = skill.skillId;
        document.getElementById("skillName").value = skill.skillName || "";
        document.getElementById("skillType").value = String(skill.skillType);
        document.getElementById("skillType").disabled = true;
        document.getElementById("level").value = skill.level || "";
        document.getElementById("expectSkill").value = skill.expectSkill || "";
        document.getElementById("description").value = skill.description || "";
        document.getElementById("formTitle").textContent = "编辑技能：" + skill.skillName;
        document.getElementById("cancelEditBtn").classList.remove("d-none");
        window.scrollTo({ top: 0, behavior: "smooth" });
    }

    async function loadMySkills() {
        const box = document.getElementById("mySkillList");
        let data;
        try {
            data = await CLApi.get("/api/skills?page=1&pageSize=50");
        } catch (err) {
            box.innerHTML = '<div class="text-danger small py-3">技能列表加载失败，请刷新后重试。</div>';
            return;
        }
        const mine = (data.list || []).filter(function (s) { return s.userId === MY_ID; });
        if (mine.length === 0) {
            box.innerHTML = '<div class="text-muted small py-3">暂无有效技能，发布后即可被其他同学检索到。</div>';
            return;
        }
        box.innerHTML = "";
        mine.forEach(function (s) {
            const row = document.createElement("div");
            row.className = "list-group-item d-flex justify-content-between align-items-center px-0";
            row.innerHTML = '<div><div class="fw-semibold">' + CLApi.escapeHtml(s.skillName)
                + ' <span class="badge ' + (s.skillType === 1 ? "badge-exchange" : "badge-consign") + '">'
                + CLApi.escapeHtml(s.skillTypeText) + '</span></div>'
                + '<div class="small text-muted">' + CLApi.escapeHtml(s.level || "未标注")
                + ' ｜ 期望：' + CLApi.escapeHtml(s.expectSkill || "不限") + '</div></div>'
                + '<div class="d-flex gap-2">'
                + '<button class="btn btn-sm btn-outline-primary">编辑</button>'
                + '<button class="btn btn-sm btn-outline-danger">关闭</button></div>';
            const buttons = row.querySelectorAll("button");
            buttons[0].addEventListener("click", async function () {
                const detail = await CLApi.get("/api/skills/" + s.skillId);
                if (!detail.owner) {
                    CLApi.showToast("只能编辑本人发布的技能", "danger");
                    return;
                }
                bindEdit(detail);
            });
            buttons[1].addEventListener("click", function () { closeSkill(s.skillId); });
            box.appendChild(row);
        });
    }

    async function loadForEdit() {
        if (!EDIT_SKILL_ID) return;
        try {
            const d = await CLApi.get("/api/skills/" + EDIT_SKILL_ID);
            if (!d.owner) {
                CLApi.showToast("只能编辑本人发布的技能", "danger");
                return;
            }
            bindEdit(d);
        } catch (err) {
            CLApi.showToast("该技能已关闭或不存在", "danger");
        }
    }

    document.addEventListener("DOMContentLoaded", function () {
        loadMySkills();
        loadForEdit();
    });
</script>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>