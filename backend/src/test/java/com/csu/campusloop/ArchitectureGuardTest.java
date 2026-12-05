package com.csu.campusloop;

import com.csu.campusloop.config.DictConfigHolder;
import com.csu.campusloop.config.ErrorCode;
import com.csu.campusloop.dto.PageQuery;
import com.csu.campusloop.entity.User;
import com.csu.campusloop.service.CreditService;
import com.csu.campusloop.util.PermissionUtil;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.Assert;
import org.junit.Test;

/**
 * 后端编码与安全红线静态守卫（将 backend/AGENTS.md 关键约定固化为自动化测试）。
 */
public class ArchitectureGuardTest {

    private static final Pattern SELECT_STAR = Pattern.compile("(?i)\\bselect\\s+\\*");
    private static final Pattern TRANSACTIONAL = Pattern.compile("@Transactional(\\s*\\(([^)]*)\\))?");
    private static final Pattern MODEL_FLOAT = Pattern.compile("\\b(double|float|Double|Float)\\b");
    private static final Pattern VO_SECRET_FIELD = Pattern.compile("(?i)private\\s+\\S+\\s+\\w*(password|pwd)\\w*\\s*;");

    @Test
    public void testMyBatisXmlForbidsDollarAndSelectStar() throws Exception {
        for (Path xml : listFiles(Paths.get("src/main/resources/mapper"), ".xml")) {
            String content = Files.readString(xml, StandardCharsets.UTF_8);
            Assert.assertFalse("禁止在 MyBatis XML 中使用 ${}: " + xml, content.contains("${"));
            Assert.assertFalse("禁止在 MyBatis XML 中使用 SELECT *: " + xml, SELECT_STAR.matcher(content).find());
        }
    }

    @Test
    public void testNoForbiddenDependenciesOrConsoleOutput() throws Exception {
        String pom = Files.readString(Paths.get("pom.xml"), StandardCharsets.UTF_8);
        Assert.assertFalse("禁止引入 spring-boot", pom.contains("spring-boot"));
        Assert.assertFalse("禁止引入 lombok", pom.contains("lombok"));
        Assert.assertFalse("禁止引入 javax.servlet", pom.contains("javax.servlet"));

        for (Path java : listFiles(Paths.get("src/main/java"), ".java")) {
            String content = Files.readString(java, StandardCharsets.UTF_8);
            Assert.assertFalse("禁止引入 javax.servlet: " + java, content.contains("javax.servlet"));
            Assert.assertFalse("禁止使用 System.out/System.err: " + java,
                    content.contains("System.out.") || content.contains("System.err."));
            Assert.assertFalse("禁止调用 printStackTrace(): " + java, content.contains(".printStackTrace("));
        }
    }

    @Test
    public void testTransactionalAlwaysSpecifiesRollbackForException() throws Exception {
        for (Path java : listFiles(Paths.get("src/main/java"), ".java")) {
            String content = Files.readString(java, StandardCharsets.UTF_8);
            Matcher matcher = TRANSACTIONAL.matcher(content);
            while (matcher.find()) {
                String args = matcher.group(2);
                Assert.assertTrue("@Transactional 必须显式指定 rollbackFor = Exception.class: " + java,
                        args != null && args.contains("rollbackFor") && args.contains("Exception.class"));
            }
        }
    }

    @Test
    public void testModelTypesAndVoPrivacy() throws Exception {
        for (String pkg : List.of("entity", "dto", "vo")) {
            Path dir = Paths.get("src/main/java/com/csu/campusloop", pkg);
            for (Path java : listFiles(dir, ".java")) {
                String content = Files.readString(java, StandardCharsets.UTF_8);
                Assert.assertFalse("模型层禁止使用 double/float（金额须用 BigDecimal）: " + java,
                        MODEL_FLOAT.matcher(content).find());
                if ("vo".equals(pkg)) {
                    Assert.assertFalse("VO 禁止包含密码字段: " + java,
                            VO_SECRET_FIELD.matcher(content).find());
                }
            }
        }
    }

    @Test
    public void testCertificateDirNotExposedAsStaticResource() throws Exception {
        String springMvc = Files.readString(Paths.get("src/main/resources/springmvc.xml"), StandardCharsets.UTF_8);
        String withoutComments = springMvc.replaceAll("(?s)<!--.*?-->", "");
        Assert.assertFalse("springmvc.xml 禁止静态映射 certificate 目录",
                withoutComments.contains("certificate"));
    }

    @Test
    public void testErrorCodesUniqueAndInDomainRange() {
        Set<Integer> seen = new HashSet<>();
        for (ErrorCode code : ErrorCode.values()) {
            Assert.assertTrue("错误码重复: " + code.getCode(), seen.add(code.getCode()));
            if (code != ErrorCode.SUCCESS) {
                Assert.assertTrue("失败错误码须在 1001-5002 区间内: " + code,
                        code.getCode() >= 1001 && code.getCode() <= 5002);
            }
        }
    }

    @Test
    public void testConsolidatedSharedRules() {
        Assert.assertEquals("信用极佳", CreditService.resolveLevel(95));
        Assert.assertEquals("信用良好", CreditService.resolveLevel(80));
        Assert.assertEquals("信用正常", CreditService.resolveLevel(60));
        Assert.assertEquals("信用受限", CreditService.resolveLevel(59));

        Assert.assertTrue(DictConfigHolder.isValidCondition("九成新"));
        Assert.assertFalse(DictConfigHolder.isValidCondition("全新未拆封"));

        User user = new User();
        user.setUsername("stu01");
        user.setRealName("  ");
        Assert.assertEquals("stu01", PermissionUtil.displayName(user));
        user.setRealName("张三");
        Assert.assertEquals("张三", PermissionUtil.displayName(user));

        Assert.assertEquals(1, PageQuery.normalizePage(0));
        Assert.assertEquals(12, PageQuery.normalizePageSize(null));
        Assert.assertEquals(50, PageQuery.normalizePageSize(999));
    }

    private List<Path> listFiles(Path dir, String suffix) throws Exception {
        if (!Files.exists(dir)) {
            return List.of();
        }
        try (Stream<Path> stream = Files.walk(dir)) {
            return stream.filter(Files::isRegularFile)
                    .filter(p -> p.getFileName().toString().endsWith(suffix))
                    .sorted()
                    .toList();
        }
    }
}
