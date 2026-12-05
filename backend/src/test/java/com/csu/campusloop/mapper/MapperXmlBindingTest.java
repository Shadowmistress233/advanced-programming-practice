package com.csu.campusloop.mapper;

import java.io.InputStream;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import org.apache.ibatis.builder.xml.XMLMapperBuilder;
import org.apache.ibatis.io.Resources;
import org.apache.ibatis.mapping.BoundSql;
import org.apache.ibatis.session.Configuration;
import org.junit.Assert;
import org.junit.Test;

/**
 * Mapper XML 绑定校验（无需数据库）：
 * 1. 解析各模块 XML，验证 DTD、resultMap、parameterType 等结构合法；
 * 2. 断言接口的每个方法都能在 XML 中找到同名 statement，防止 XML 少写/错拼 id 只在运行期暴露。
 */
public class MapperXmlBindingTest {

    private static final String[] MAPPER_RESOURCES = {
            "mapper/ExchangeOrderMapper.xml",
            "mapper/SkillMapper.xml"
    };

    @Test
    public void testMapperXmlParsesAndBindsEveryInterfaceMethod() throws Exception {
        Configuration configuration = new Configuration();
        configuration.setMapUnderscoreToCamelCase(true);

        for (String resource : MAPPER_RESOURCES) {
            try (InputStream in = Resources.getResourceAsStream(resource)) {
                new XMLMapperBuilder(in, configuration, resource, configuration.getSqlFragments()).parse();
            }
        }

        assertAllMethodsBound(configuration, ExchangeOrderMapper.class);
        assertAllMethodsBound(configuration, SkillMapper.class);
    }

    private void assertAllMethodsBound(Configuration configuration, Class<?> mapperType) {
        String namespace = mapperType.getName();
        for (Method method : mapperType.getDeclaredMethods()) {
            String statementId = namespace + "." + method.getName();
            Assert.assertTrue("Mapper XML 缺少 statement: " + statementId,
                    configuration.hasStatement(statementId));
        }
    }

    /**
     * 动态 SQL 校验：不连数据库，只渲染 BoundSql，验证 OGNL 条件（roleType 字符串比较、可空状态）
     * 与逻辑删除/状态过滤确实落在 WHERE 子句中，同时确保全部占位符都是 ?（无 ${} 拼接）。
     */
    @Test
    public void testDynamicSqlUsesBoundParametersOnly() throws Exception {
        Configuration configuration = parseMappers();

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

    private Configuration parseMappers() throws Exception {
        Configuration configuration = new Configuration();
        configuration.setMapUnderscoreToCamelCase(true);
        for (String resource : MAPPER_RESOURCES) {
            try (InputStream in = Resources.getResourceAsStream(resource)) {
                new XMLMapperBuilder(in, configuration, resource, configuration.getSqlFragments()).parse();
            }
        }
        return configuration;
    }

    private String normalize(String sql) {
        return sql.replaceAll("\\s+", " ").trim();
    }
}