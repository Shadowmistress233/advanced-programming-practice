package com.csu.campusloop.config;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * 业务默认字典配置持有器（对齐 DDD 5.5：不新增第 16 张表，支持容器外覆盖文件热加载）。
 */
@Component
public class DictConfigHolder implements InitializingBean {

    private static final Logger log = LoggerFactory.getLogger(DictConfigHolder.class);
    public static final List<String> VALID_CONDITIONS = List.of("全新", "九成新", "七成新", "可用");
    private static final String KEY_PICKUP_POINTS = "campus-loop.pickup-points";
    private static final String KEY_CREDIT_PREFIX = "campus-loop.credit.";

    @Value("${file.dict.override:/data/campus-loop/config/dict-override.properties}")
    private String overrideFilePath;

    @Value("${campus-loop.pickup-points:本部图书馆南门（有监控）,三舍楼下服务点,二食堂门口,B栋教学楼大门口}")
    private String defaultPickupPoints;

    @Value("${campus-loop.credit.publish:2}")
    private int defaultPublishScore;

    @Value("${campus-loop.credit.finish:5}")
    private int defaultFinishScore;

    @Value("${campus-loop.credit.good-review:3}")
    private int defaultGoodReviewScore;

    @Value("${campus-loop.credit.donation:5}")
    private int defaultDonationScore;

    @Value("${campus-loop.credit.no-show:-10}")
    private int defaultNoShowScore;

    @Value("${campus-loop.credit.report-valid:-15}")
    private int defaultReportValidScore;

    private volatile List<String> pickupPoints = Collections.emptyList();
    private volatile Map<String, Integer> creditRules = Collections.emptyMap();

    @Override
    public void afterPropertiesSet() {
        reload();
    }

    public void reload() {
        List<String> points = parseCsv(defaultPickupPoints);
        Map<String, Integer> rules = new LinkedHashMap<>();
        rules.put("publish", defaultPublishScore);
        rules.put("finish", defaultFinishScore);
        rules.put("good_review", defaultGoodReviewScore);
        rules.put("donation", defaultDonationScore);
        rules.put("no_show", defaultNoShowScore);
        rules.put("timeout", defaultNoShowScore);
        rules.put("report_valid", defaultReportValidScore);

        Path overridePath = Paths.get(overrideFilePath);
        if (Files.isRegularFile(overridePath)) {
            Properties props = new Properties();
            try (InputStreamReader reader = new InputStreamReader(Files.newInputStream(overridePath), StandardCharsets.UTF_8)) {
                props.load(reader);
                String overridePoints = props.getProperty(KEY_PICKUP_POINTS);
                if (overridePoints != null && !overridePoints.isBlank()) {
                    points = parseCsv(overridePoints);
                }
                overrideInt(props, KEY_CREDIT_PREFIX + "publish", "publish", rules);
                overrideInt(props, KEY_CREDIT_PREFIX + "finish", "finish", rules);
                overrideInt(props, KEY_CREDIT_PREFIX + "good-review", "good_review", rules);
                overrideInt(props, KEY_CREDIT_PREFIX + "donation", "donation", rules);
                overrideInt(props, KEY_CREDIT_PREFIX + "no-show", "no_show", rules);
                overrideInt(props, KEY_CREDIT_PREFIX + "no-show", "timeout", rules);
                overrideInt(props, KEY_CREDIT_PREFIX + "report-valid", "report_valid", rules);
            } catch (IOException ex) {
                log.warn("Failed to load dict override file {}, using defaults: {}", overridePath, ex.getMessage());
            }
        }

        this.pickupPoints = Collections.unmodifiableList(points);
        this.creditRules = Collections.unmodifiableMap(rules);
    }

    public static boolean isValidCondition(String conditionLevel) {
        return conditionLevel != null && VALID_CONDITIONS.contains(conditionLevel);
    }

    public List<String> getPickupPoints() {
        return pickupPoints;
    }

    public Map<String, Integer> getCreditRules() {
        return creditRules;
    }

    public int getCreditDelta(String reasonType) {
        return creditRules.getOrDefault(reasonType, 0);
    }

    public synchronized void savePickupPoints(List<String> points) {
        saveOverride(KEY_PICKUP_POINTS, String.join(",", points));
    }

    public synchronized void saveCreditRule(String ruleKey, int delta) {
        saveOverride(KEY_CREDIT_PREFIX + ruleKey.replace('_', '-'), Integer.toString(delta));
    }

    private void saveOverride(String key, String value) {
        Path overridePath = Paths.get(overrideFilePath).toAbsolutePath();
        try {
            if (overridePath.getParent() != null) {
                Files.createDirectories(overridePath.getParent());
            }
            Properties props = new Properties();
            if (Files.exists(overridePath)) {
                try (var reader = Files.newBufferedReader(overridePath, StandardCharsets.UTF_8)) {
                    props.load(reader);
                }
            }
            props.setProperty(key, value);
            Path tmp = Files.createTempFile(overridePath.getParent(), "dict-", ".tmp");
            try {
                try (var writer = Files.newBufferedWriter(tmp, StandardCharsets.UTF_8)) {
                    props.store(writer, null);
                }
                Files.move(tmp, overridePath, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } finally {
                Files.deleteIfExists(tmp);
            }
            reload();
        } catch (IOException ex) {
            throw new BizException(ErrorCode.DEPENDENCY_UNAVAILABLE, "字典文件无法保存");
        }
    }

    private List<String> parseCsv(String csv) {
        return Arrays.stream(csv.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
    }

    private void overrideInt(Properties props, String propKey, String ruleKey, Map<String, Integer> rules) {
        String val = props.getProperty(propKey);
        if (val != null && !val.isBlank()) {
            try {
                rules.put(ruleKey, Integer.parseInt(val.trim()));
            } catch (NumberFormatException ignored) {
                log.warn("Invalid integer override for {}: {}", propKey, val);
            }
        }
    }
}
