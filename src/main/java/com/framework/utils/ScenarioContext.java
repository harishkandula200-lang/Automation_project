package com.framework.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * ScenarioContext — Thread-Safe Key-Value Store for Inter-Step Data Sharing
 *
 * Problem it solves:
 *   Cucumber step definitions are split across multiple classes (LoginSteps,
 *   CartSteps etc.), but sometimes a value captured in one step is needed in
 *   another step of the same scenario (e.g., product price captured on
 *   dashboard, verified on checkout summary).
 *
 * How it works:
 *   - Each thread gets its OWN context map (ThreadLocal)
 *   - Context is cleared at the start of every scenario (in Hooks @Before)
 *   - Steps store/retrieve values using enum keys (type-safe, no magic strings)
 *
 * Usage:
 *   // In step A:
 *   ScenarioContext.set(ContextKey.PRODUCT_NAME, "Sauce Labs Backpack");
 *
 *   // In step B (same scenario, different step class):
 *   String name = ScenarioContext.get(ContextKey.PRODUCT_NAME);
 */
public final class ScenarioContext {

    private static final Logger log = LogManager.getLogger(ScenarioContext.class);

    /**
     * Enum keys — avoids magic strings scattered across step classes.
     * Add new keys here as your scenarios grow.
     */
    public enum ContextKey {
        USERNAME,
        PASSWORD,
        PRODUCT_NAME,
        PRODUCT_PRICE,
        CART_ITEM_COUNT,
        ORDER_TOTAL,
        EXPECTED_RESULT,
        ERROR_MESSAGE,
        CURRENT_URL,
        PAGE_TITLE
    }

    // ThreadLocal ensures each parallel test thread has its own isolated map
    private static final ThreadLocal<Map<ContextKey, Object>> contextMap =
        ThreadLocal.withInitial(HashMap::new);

    private ScenarioContext() {}

    /**
     * Store a value in the current thread's context.
     */
    public static void set(ContextKey key, Object value) {
        contextMap.get().put(key, value);
        log.debug("ScenarioContext SET: {} = {}", key, value);
    }

    /**
     * Retrieve a value — throws if key is not found.
     * Use getOptional() for nullable scenarios.
     */
    @SuppressWarnings("unchecked")
    public static <T> T get(ContextKey key) {
        Object value = contextMap.get().get(key);
        if (value == null) {
            throw new RuntimeException(
                "ScenarioContext key not found: " + key +
                ". Ensure a preceding step has stored this value."
            );
        }
        log.debug("ScenarioContext GET: {} = {}", key, value);
        return (T) value;
    }

    /**
     * Retrieve as Optional — caller handles absent case.
     */
    @SuppressWarnings("unchecked")
    public static <T> Optional<T> getOptional(ContextKey key) {
        return Optional.ofNullable((T) contextMap.get().get(key));
    }

    /** Convenience: get as String */
    public static String getString(ContextKey key) {
        return get(key).toString();
    }

    /** Convenience: get as int */
    public static int getInt(ContextKey key) {
        return Integer.parseInt(getString(key));
    }

    /** Check if a key exists */
    public static boolean contains(ContextKey key) {
        return contextMap.get().containsKey(key);
    }

    /**
     * Clear all entries for the current thread.
     * MUST be called in @Before hook to prevent data leaking between scenarios.
     */
    public static void clear() {
        contextMap.get().clear();
        log.debug("ScenarioContext cleared for thread: {}", Thread.currentThread().getName());
    }

    /**
     * Remove ThreadLocal from memory (call in @After or @AfterAll).
     * Prevents memory leaks in long-running test suites.
     */
    public static void remove() {
        contextMap.remove();
    }
}
