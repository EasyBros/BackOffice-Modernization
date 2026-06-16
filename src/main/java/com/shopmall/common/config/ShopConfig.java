package com.shopmall.common.config;

import java.io.InputStream;
import java.util.Properties;

public class ShopConfig {
    private static final org.apache.log4j.Logger LOG = org.apache.log4j.Logger.getLogger(ShopConfig.class);
    private static final ShopConfig INSTANCE = new ShopConfig();
    private final Properties props = new Properties();

    private ShopConfig() {
        InputStream in = null;
        try {
            in = ShopConfig.class.getClassLoader().getResourceAsStream("shop-config.properties");
            if (in != null) props.load(in);
        } catch (Exception e) {
            LOG.error("failed to load shop-config.properties, using defaults", e);
        } finally {
            if (in != null) try { in.close(); } catch (Exception ignore) {}
        }
    }
    public static ShopConfig getInstance() { return INSTANCE; }
    public int getPointEarnRate() { return Integer.parseInt(props.getProperty("point.earn.rate", "1")); }
    public boolean getAuditXmlEnabled() { return Boolean.parseBoolean(props.getProperty("audit.xml.enabled", "true")); }
    public int getMaxUsePointRatio() { return Integer.parseInt(props.getProperty("max.use.point.ratio", "50")); }
}
