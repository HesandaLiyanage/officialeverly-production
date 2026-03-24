package com.demo.web.util;

import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;
import redis.clients.jedis.JedisPoolConfig;
import java.io.InputStream;
import java.util.Properties;

public class RedisUtil {

    private static JedisPool jedisPool;
    private static Properties appProps = new Properties();

    static {
        loadProperties();
        initPool();
    }

    private static void loadProperties() {
        try (InputStream input = RedisUtil.class.getClassLoader().getResourceAsStream("config/application.properties")) {
            if (input != null) {
                appProps.load(input);
            }
        } catch (Exception e) {
            System.err.println("Failed to load Redis config properties.");
        }
    }

    private static void initPool() {
        // Allow Cloud Run ENV overrides
        String rawHost = System.getenv("REDIS_HOST");
        String rawPort = System.getenv("REDIS_PORT");
        String rawPass = System.getenv("REDIS_PASS");

        String host = rawHost != null && !rawHost.isEmpty() ? rawHost : appProps.getProperty("redis.host", "localhost");
        int port = rawPort != null && !rawPort.isEmpty() ? Integer.parseInt(rawPort) : Integer.parseInt(appProps.getProperty("redis.port", "6379"));
        String password = rawPass != null && !rawPass.isEmpty() ? rawPass : appProps.getProperty("redis.password", "none");

        JedisPoolConfig poolConfig = new JedisPoolConfig();
        poolConfig.setMaxTotal(100);
        poolConfig.setMaxIdle(20);
        poolConfig.setMinIdle(5);
        poolConfig.setTestOnBorrow(true);
        poolConfig.setTestOnReturn(true);
        poolConfig.setTestWhileIdle(true);

        if ("none".equals(password) || password == null || password.isEmpty()) {
            jedisPool = new JedisPool(poolConfig, host, port, 2000);
        } else {
            jedisPool = new JedisPool(poolConfig, host, port, 2000, password);
        }
    }

    public static Jedis getResource() {
        if (jedisPool != null) {
            return jedisPool.getResource();
        }
        throw new RuntimeException("JedisPool is not initialized");
    }

    public static void setString(String key, String value, int expirationSeconds) {
        try (Jedis jedis = getResource()) {
            jedis.setex(key, expirationSeconds, value);
        }
    }

    public static String getString(String key) {
        try (Jedis jedis = getResource()) {
            return jedis.get(key);
        }
    }
    
    public static void deleteKey(String key) {
        try (Jedis jedis = getResource()) {
            jedis.del(key);
        }
    }

    public static void shutdown() {
        if (jedisPool != null && !jedisPool.isClosed()) {
            jedisPool.close();
        }
    }
}
