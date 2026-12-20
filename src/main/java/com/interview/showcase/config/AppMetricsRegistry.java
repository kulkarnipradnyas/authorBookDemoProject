package com.interview.showcase.config;

import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

import static java.util.stream.Collectors.toMap;

/**
 * Interview talking point (#9 - Singleton pattern).
 *
 * <p>This class implements the classic <b>GoF Singleton</b> by hand (private constructor + static
 * {@link #getInstance()} + eager-holder idiom for thread-safe lazy init), independent of the Spring
 * container. It is a simple in-memory counter registry used to track how many times each endpoint has been
 * hit - a stand-in for a metrics client.
 *
 * <p>It is then exposed to the rest of the app as a <b>Spring-managed singleton bean</b> in
 * {@link AppConfig#appMetricsRegistry()} so it can be {@code @Autowired} like any other bean. This lets us
 * discuss both flavors of "singleton" in the same interview answer:
 * <ul>
 *   <li>GoF Singleton: enforced by the JVM/class itself - only one instance can ever exist, even with
 *       multiple Spring contexts or reflection-shy code.</li>
 *   <li>Spring singleton scope: the default bean scope - one instance <i>per Spring ApplicationContext</i>,
 *       managed by the container, participates in DI/AOP/lifecycle callbacks.</li>
 * </ul>
 */
public final class AppMetricsRegistry {

    private static final class Holder {
        private static final AppMetricsRegistry INSTANCE = new AppMetricsRegistry();
    }

    private final Map<String, AtomicLong> hitCounts = new ConcurrentHashMap<>();
    private final AtomicReference<String> lastEndpointHit = new AtomicReference<>("none");

    private AppMetricsRegistry() {
        // private constructor prevents external instantiation -> enforces a single instance
    }

    public static AppMetricsRegistry getInstance() {
        return Holder.INSTANCE;
    }

    public void recordHit(String endpoint) {
        hitCounts.computeIfAbsent(endpoint, key -> new AtomicLong()).incrementAndGet();
        lastEndpointHit.set(endpoint);
    }

    public long getHitCount(String endpoint) {
        return hitCounts.getOrDefault(endpoint, new AtomicLong()).get();
    }

    public String getLastEndpointHit() {
        return lastEndpointHit.get();
    }

    public Map<String, Long> snapshot() {
        return hitCounts.entrySet().stream()
                .collect(toMap(Map.Entry::getKey, entry -> entry.getValue().get()));
    }
}
