<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/common/header.jsp" %>

<div class="row justify-content-center">
    <div class="col-lg-8">
        <div class="cl-card p-4">
            <h5 class="fw-bold mb-3" style="color: var(--cl-primary);">发布闲置物品</h5>
            <form id="publishForm" enctype="multipart/form-data">
                <div class="mb-3">
                    <label class="form-label small fw-semibold">物品标题（4～40 字）</label>
                    <input type="text" name="title" class="form-control" required minlength="4" maxlength="40" placeholder="例如：算法导论（第三版）九成新">
                </div>
                <div class="row g-3 mb-3">
                    <div class="col-md-4">
                        <label class="form-label small fw-semibold">物品分类</label>
                        <select name="categoryId" id="pubCategory" class="form-select" required></select>
                    </div>
                    <div class="col-md-4">
                        <label class="form-label small fw-semibold">成色</label>
                        <select name="conditionLevel" class="form-select" required>
                            <option value="全新">全新</option>
                            <option value="九成新" selected>九成新</option>
                            <option value="七成新">七成新</option>
                            <option value="可用">可用</option>
                        </select>
                    </div>
                    <div class="col-md-4">
                        <label class="form-label small fw-semibold">所在校区</label>
                        <select name="campus" class="form-select" required>
                            <option value="新校区">新校区</option>
                            <option value="本部">本部</option>
                            <option value="南校区">南校区</option>
                            <option value="铁道校区">铁道校区</option>
                        </select>
                    </div>
                </div>
                <div class="row g-3 mb-3">
                    <div class="col-md-4">
                        <label class="form-label small fw-semibold">流转方式</label>
                        <select name="tradeMode" id="tradeMode" class="form-select" required>
                            <option value="exchange">以物易物</option>
                            <option value="consign">低价寄售</option>
                        </select>
                    </div>
                    <div class="col-md-8" id="expectItemBox">
                        <label class="form-label small fw-semibold">期望交换物品</label>
                        <input type="text" name="expectItem" class="form-control" maxlength="100" placeholder="例如：计算机网络教材或台灯">
                    </div>
                    <div class="col-md-8 d-none" id="priceBox">
                        <label class="form-label small fw-semibold">寄售价格（元，线下面交结清）</label>
                        <input type="number" step="0.01" min="0.01" name="price" class="form-control" placeholder="请输入合理校内低价">
                    </div>
                </div>
                <div class="mb-3">
                    <label class="form-label small fw-semibold">建议校内面交自提点</label>
                    <input type="text" name="tradePlace" class="form-control" maxlength="50" value="本部图书馆南门（有监控）">
                </div>
                <div class="mb-3">
                    <label class="form-label small fw-semibold">物品描述（≤ 500 字）</label>
                    <textarea name="description" class="form-control" rows="3" maxlength="500" placeholder="说明使用情况、是否有瑕疵及方便面交的时间段"></textarea>
                </div>
                <div class="mb-4">
                    <label class="form-label small fw-semibold">实物图片（1～5 张，单张 ≤ 2MB，JPG/PNG/WebP）</label>
                    <input type="file" name="images" id="imageInput" class="form-control" accept=".jpg,.jpeg,.png,.webp" multiple required>
                </div>
                <button type="submit" class="btn btn-cl-primary px-4">提交发布（进入审核）</button>
            </form>
        </div>
    </div>
</div>

<script>
document.getElementById("tradeMode").addEventListener("change", function () {
    const isConsign = this.value === "consign";
    document.getElementById("priceBox").classList.toggle("d-none", !isConsign);
    document.getElementById("expectItemBox").classList.toggle("d-none", isConsign);
});

document.addEventListener("DOMContentLoaded", async function () {
    const cats = await CLApi.get("/api/categories/tree");
    const sel = document.getElementById("pubCategory");
    cats.forEach(function (c) {
        const opt = document.createElement("option");
        opt.value = c.id;
        opt.textContent = c.categoryName;
        sel.appendChild(opt);
    });
});

document.getElementById("publishForm").addEventListener("submit", async function (e) {
    e.preventDefault();
    const files = document.getElementById("imageInput").files;
    if (!files || files.length < 1 || files.length > 5) {
        CLApi.showToast("请上传 1～5 张实物图片", "danger");
        return;
    }
    const formData = new FormData(this);
    try {
        await CLApi.postForm("/api/items", formData);
        CLApi.showToast("发布成功，已提交待审核！", "success");
        setTimeout(function () { window.location.href = CLApi.CTX + "/items/mine"; }, 600);
    } catch (err) {
        // 统一错误提示已处理
    }
});
</script>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
