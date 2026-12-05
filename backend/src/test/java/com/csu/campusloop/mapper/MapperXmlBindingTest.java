package com.csu.campusloop.mapper;

import java.io.InputStream;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import org.apache.ibatis.builder.xml.XMLMapperBuilder;
import org.apache.ibatis.io.Resources;
import org.apache.ibatis.session.Configuration;
import org.junit.Assert;
import org.junit.Test;

/**
 * 全量 Mapper XML 绑定校验（无需数据库）：
 * 1. 自动扫描全部 mapper/*.xml，验证结构合法且每个接口方法都能绑定到同名 statement；
 * 2. 渲染代表性动态 SQL，确保全部参数走 ? 占位符且 LIKE 带显式 ESCAPE。
 */
public class MapperXmlBindingTest {

    @Test
    public void testAllMapperXmlParseAndBindEveryInterfaceMethod() throws Exception {
        List<String> resources = discoverMapperXmlResources();
        Assert.assertTrue("未发现 Mapper XML 文件", resources.size() >= 15);

        Configuration configuration = parseMappers(resources);
        for (String resource : resources) {
            String simpleName = resource.substring(resource.lastIndexOf('/') + 1, resource.length() - 4);
            Class<?> mapperType = Class.forName("com.csu.campusloop.mapper." + simpleName);
            assertAllMethodsBound(configuration, mapperType);
        }
    }

    @Test
    public void testDynamicSqlUsesBoundParametersOnly() throws Exception {
        Configuration configuration = parseMappers(discoverMapperXmlResources());

        Map<String, Object> fromQuery = new HashMap<>();
        fromQuery.put("userId", 7);
        fromQuery.put("roleType", "from");
        fromQuery.put("orderStatus", 0);
        String mineSql = normalize(configuration
                .getMappedStatement("com.csu.campusloop.mapper.ExchangeOrderMapper.selectMinePage")
                .getBoundSql(fromQuery).getSql());
        String mineWhere = mineSql.substring(mineSql.indexOf("WHERE"));
        Assert.assertTrue("roleType=from 应追加发起方过滤", mineWhere.contains("AND o.from_user_id = ?"));
        Assert.assertFalse("roleType=from 不应追加接收方过滤", mineWhere.contains("AND o.to_user_id = ?"));
        Assert.assertTrue("orderStatus 应作为绑定参数过滤", mineWhere.contains("AND o.order_status = ?"));

        Map<String, Object> allQuery = new HashMap<>();
        allQuery.put("userId", 7);
        allQuery.put("roleType", null);
        allQuery.put("orderStatus", null);
        String allWhere = normalize(configuration
                .getMappedStatement("com.csu.campusloop.mapper.ExchangeOrderMapper.selectMinePage")
                .getBoundSql(allQuery).getSql());
        allWhere = allWhere.substring(allWhere.indexOf("WHERE"));
        Assert.assertFalse("roleType 为空时不应追加角色过滤", allWhere.contains("AND o.from_user_id = ?"));
        Assert.assertFalse("orderStatus 为空时不应追加状态过滤", allWhere.contains("AND o.order_status = ?"));

        Map<String, Object> skillQuery = new HashMap<>();
        skillQuery.put("keyword", "java");
        skillQuery.put("skillType", 1);
        skillQuery.put("level", "熟练");
        String skillSql = normalize(configuration
                .getMappedStatement("com.csu.campusloop.mapper.SkillMapper.selectPage")
                .getBoundSql(skillQuery).getSql());
        Assert.assertTrue(skillSql.contains("s.skill_name LIKE CONCAT('%', ?, '%')"));
        Assert.assertTrue("LIKE 必须显式声明 ESCAPE，防止通配符转义被无声回退",
                skillSql.contains("ESCAPE '!'"));
        Assert.assertTrue(skillSql.contains("AND s.skill_type = ?"));
        Assert.assertTrue(skillSql.contains("AND s.level = ?"));
        Assert.assertFalse("禁止 ${} 拼接", skillSql.contains("${"));
    }

    private List<String> discoverMapperXmlResources() throws Exception {
        Path mapperDir = Paths.get("src/main/resources/mapper");
        List<String> resources = new ArrayList<>();
        try (Stream<Path> stream = Files.list(mapperDir)) {
            stream.filter(p -> p.getFileName().toString().endsWith(".xml"))
                    .sorted()
                    .forEach(p -> resources.add("mapper/" + p.getFileName()));
        }
        return resources;
    }

    private Configuration parseMappers(List<String> resources) throws Exception {
        Configuration configuration = new Configuration();
        configuration.setMapUnderscoreToCamelCase(true);
        for (String resource : resources) {
            try (InputStream in = Resources.getResourceAsStream(resource)) {
                Assert.assertNotNull("找不到 Mapper XML 资源: " + resource, in);
                new XMLMapperBuilder(in, configuration, resource, configuration.getSqlFragments()).parse();
            }
        }
        return configuration;
    }

    private void assertAllMethodsBound(Configuration configuration, Class<?> mapperType) {
        String namespace = mapperType.getName();
        for (Method method : mapperType.getDeclaredMethods()) {
            if (method.isSynthetic() || method.isBridge()) {
                continue;
            }
            String statementId = namespace + "." + method.getName();
            Assert.assertTrue("Mapper XML 缺少 statement: " + statementId,
                    configuration.hasStatement(statementId));
        }
    }

    private String normalize(String sql) {
        return sql.replaceAll("\\s+", " ").trim();
    }
}
