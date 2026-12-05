package com.csu.campusloop.service;

import com.csu.campusloop.aspect.OperLog;
import com.csu.campusloop.config.*;
import com.csu.campusloop.dto.AdminDictRequest;
import com.csu.campusloop.entity.Category;
import com.csu.campusloop.mapper.AdminAuditMapper;
import com.csu.campusloop.mapper.CategoryMapper;
import com.csu.campusloop.util.PermissionUtil;
import com.csu.campusloop.vo.LoginUser;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminDictService {
    private final DictConfigHolder config;
    private final AdminAuditMapper audit;
    private final CategoryMapper categories;
    private final Path override;
    private static final List<String> CONDITIONS = List.of("全新", "九成新", "七成新", "可用");
    private static final Map<String, String> RULE_LABELS = Map.of("publish", "发布物品", "finish", "完成流转",
            "good_review", "好评", "donation", "公益捐赠", "no_show", "爽约或超时", "report_valid", "举报核实");

    public AdminDictService(DictConfigHolder config, AdminAuditMapper audit, CategoryMapper categories,
            @Value("${file.dict.override:/data/campus-loop/config/dict-override.properties}") String path) {
        this.config = config;
        this.audit = audit;
        this.categories = categories;
        this.override = Path.of(path).toAbsolutePath();
    }

    @OperLog(type = "ADMIN_DICT", desc = "维护业务字典")
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> maintain(LoginUser admin, String type, AdminDictRequest request) {
        PermissionUtil.checkRole(admin, "admin");
        String op = request.getOp();
        ObjectNode payload = request.getPayload();
        if (!"list".equals(op) && payload == null) {
            throw invalid("缺少字典操作参数");
        }
        Object list = switch (type) {
            case "category" -> category(op, payload);
            case "condition" -> {
                if (!"list".equals(op)) throw invalid("成色仅支持查询");
                yield CONDITIONS;
            }
            case "pickup_point", "credit_rule" -> configured(type, op, payload);
            default -> throw invalid("未知字典类型");
        };
        return Map.of("dictType", type, "list", list);
    }

    private List<Map<String, Object>> category(String op, ObjectNode p) {
        if (!"list".equals(op)) {
            switch (op) {
                case "add" -> {
                    int parent = p.hasNonNull("parentId") ? integer(p, "parentId") : 0;
                    if (parent != 0) {
                        Category root = audit.lockCategory(parent);
                        if (root == null || root.getParentId() != 0) throw invalid("请选择一级分类");
                    }
                    Category c = new Category();
                    c.setParentId(parent);
                    c.setCategoryName(name(p, "categoryName"));
                    c.setSortNo(0);
                    c.setIsShow(1);
                    categories.insert(c);
                }
                case "update", "delete" -> {
                    int id = integer(p, "id");
                    Category c = audit.lockCategory(id);
                    if (c == null) throw new BizException(ErrorCode.INVALID_STATE);
                    if ("delete".equals(op)) {
                        if (audit.deleteCategory(id) != 1) throw new BizException(ErrorCode.INVALID_STATE, "分类仍被引用");
                    } else {
                        c.setCategoryName(name(p, "categoryName"));
                        categories.updateById(c);
                    }
                }
                default -> throw invalid("不支持的分类操作");
            }
        }
        List<Category> rows = audit.categories();
        Map<Integer, List<Category>> children = new HashMap<>();
        for (Category c : rows) {
            children.computeIfAbsent(c.getParentId(), k -> new ArrayList<>()).add(c);
        }
        List<Map<String, Object>> result = new ArrayList<>();
        for (Category root : children.getOrDefault(0, List.of())) {
            result.add(Map.of("id", root.getId(), "categoryName", root.getCategoryName(),
                    "children", children.getOrDefault(root.getId(), List.of())));
        }
        return result;
    }

    private synchronized Object configured(String type, String op, ObjectNode p) {
        if ("pickup_point".equals(type)) {
            List<String> points = new ArrayList<>(config.getPickupPoints());
            if ("list".equals(op)) return points;
            switch (op) {
                case "add" -> points.add(name(p, "name"));
                case "update", "delete" -> {
                    int index = integer(p, "index");
                    if (index < 0 || index >= points.size()) throw invalid("自提点不存在");
                    if ("delete".equals(op)) points.remove(index);
                    else points.set(index, name(p, "name"));
                }
                default -> throw invalid("不支持的自提点操作");
            }
            if (points.isEmpty() || new HashSet<>(points).size() != points.size()
                    || points.stream().anyMatch(point -> point.contains(","))) {
                throw invalid("自提点须非空、唯一且不含逗号");
            }
            persist("campus-loop.pickup-points", String.join(",", points));
            return config.getPickupPoints();
        }
        if (!"list".equals(op)) {
            if (!"update".equals(op)) throw invalid("积分规则仅支持查询或修改");
            String key = name(p, "key");
            int delta = integer(p, "delta");
            if (!RULE_LABELS.containsKey(key) || delta < -100 || delta > 100
                    || (Set.of("no_show", "report_valid").contains(key) ? delta > 0 : delta < 0)) {
                throw invalid("积分规则键、分值方向或幅度无效（单次变动不得超过 100 分）");
            }
            persist("campus-loop.credit." + key.replace('_', '-'), Integer.toString(delta));
        }
        return config.getCreditRules().entrySet().stream()
                .filter(entry -> RULE_LABELS.containsKey(entry.getKey()))
                .map(entry -> Map.of("key", entry.getKey(), "label", RULE_LABELS.get(entry.getKey()), "delta", entry.getValue()))
                .toList();
    }

    private void persist(String key, String value) {
        try {
            Files.createDirectories(override.getParent());
            Properties props = new Properties();
            if (Files.exists(override)) {
                try (var reader = Files.newBufferedReader(override, StandardCharsets.UTF_8)) { props.load(reader); }
            }
            props.setProperty(key, value);
            Path tmp = Files.createTempFile(override.getParent(), "dict-", ".tmp");
            try {
                try (var writer = Files.newBufferedWriter(tmp, StandardCharsets.UTF_8)) { props.store(writer, null); }
                Files.move(tmp, override, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } finally {
                Files.deleteIfExists(tmp);
            }
            config.reload();
        } catch (IOException ex) {
            throw new BizException(ErrorCode.DEPENDENCY_UNAVAILABLE, "字典文件无法保存");
        }
    }

    private static int integer(ObjectNode p, String field) {
        try {
            return Integer.parseInt(p.path(field).asText());
        } catch (NumberFormatException ex) {
            throw invalid(field + " 须为整数");
        }
    }

    private static String name(ObjectNode p, String field) {
        JsonNode node = p.path(field);
        String value = node.asText().trim();
        if (!node.isTextual() || value.isEmpty() || value.length() > 50) throw invalid(field + " 格式错误");
        return value;
    }

    private static BizException invalid(String message) {
        return new BizException(ErrorCode.PARAM_ERROR, message);
    }
}
