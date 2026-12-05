package com.csu.campusloop.config;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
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
                String overridePoints = props.getProperty("campus-loop.pickup-points");
                if (overridePoints != null && !overridePoints.isBlank()) {
                    points = parseCsv(overridePoints);
                }
                overrideInt(props, "campus-loop.credit.publish", "publish", rules);
                overrideInt(props, "campus-loop.credit.finish", "finish", rules);
                overrideInt(props, "campus-loop.credit.good-review", "good_review", rules);
                overrideInt(props, "campus-loop.credit.donation", "donation", rules);
                overrideInt(props, "campus-loop.credit.no-show", "no_show", rules);
                overrideInt(props, "campus-loop.credit.no-show", "timeout", rules);
                overrideInt(props, "campus-loop.credit.report-valid", "report_valid", rules);
            } catch (IOException ex) {
                log.warn("Failed to load dict override file {}, using defaults: {}", overridePath, ex.getMessage());
            }
        }

        this.pickupPoints = Collections.unmodifiableList(points);
        this.creditRules = Collections.unmodifiableMap(rules);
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
