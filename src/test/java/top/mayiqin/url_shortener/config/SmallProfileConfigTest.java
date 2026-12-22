package top.mayiqin.url_shortener.config;

import org.junit.jupiter.api.Test;
import org.redisson.config.Config;
import org.springframework.boot.env.YamlPropertySourceLoader;
import org.springframework.core.io.ClassPathResource;
import org.springframework.util.PropertyPlaceholderHelper;

import java.util.Properties;

import static org.junit.jupiter.api.Assertions.*;

class SmallProfileConfigTest {
    private static final PropertyPlaceholderHelper PLACEHOLDERS =
            new PropertyPlaceholderHelper("${", "}", ":", null, false);

    private static String resolve(Object value) {
        return PLACEHOLDERS.replacePlaceholders(String.valueOf(value), new Properties());
    }

    @Test
    void smallProfileKeepsPoolsBoundedAndRedissonConfigurationParseable() throws Exception {
        var properties = new YamlPropertySourceLoader()
                .load("small", new ClassPathResource("application-small.yaml")).getFirst();
        assertEquals("127.0.0.1", resolve(properties.getProperty("server.address")));
        assertEquals(8081, Integer.parseInt(resolve(properties.getProperty("server.port"))));
        assertEquals(3, properties.getProperty("spring.datasource.hikari.maximum-pool-size"));
        assertEquals(512, Integer.parseInt(resolve(properties.getProperty("shortlink.stats.max-pending"))));
        assertEquals(2, Integer.parseInt(resolve(properties.getProperty("shortlink.fallback.db-max-concurrent"))));
        assertEquals("127.0.0.1", resolve(properties.getProperty("spring.data.redis.host")));
        assertEquals(6381, Integer.parseInt(resolve(properties.getProperty("spring.data.redis.port"))));

        var yaml = (String) properties.getProperty("spring.redis.redisson.config");
        assertNotNull(yaml);
        var resolved = resolve(yaml.replace("${SPRING_DATA_REDIS_PASSWORD}", "test-password"));
        var config = Config.fromYAML(resolved);
        assertTrue(config.isSingleConfig());
        assertEquals(2, config.getThreads());
        assertEquals(2, config.getNettyThreads());
        assertEquals("test-password", config.getPassword());
    }
}
