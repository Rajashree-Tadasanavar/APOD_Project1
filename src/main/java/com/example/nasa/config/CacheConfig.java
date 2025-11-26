
//package com.example.nasa.config;
//
//import com.github.benmanes.caffeine.cache.Caffeine;
//import org.springframework.cache.CacheManager;
//import org.springframework.cache.caffeine.CaffeineCacheManager;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//
//import java.time.Duration;
//
//@Configuration
//public class CacheConfig {
//
//    @Bean
//    public Caffeine<Object, Object> caffeineConfig() {
//        return Caffeine.newBuilder()
//                .expireAfterWrite(Duration.ofMinutes(30))
//                .maximumSize(200);
//    }
//
//    @Bean
//    public CacheManager cacheManager(Caffeine<Object, Object> caffeine) {
//        CaffeineCacheManager manager = new CaffeineCacheManager("apod-by-date", "apod-gallery");
//        manager.setCaffeine(caffeine);
//        return manager;
//    }
//}






package com.example.nasa.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.concurrent.ConcurrentMapCache;
import org.springframework.cache.support.SimpleCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Arrays;
import java.util.concurrent.TimeUnit;

@Configuration
@EnableCaching
public class CacheConfig {

    @Bean
    public Caffeine<Object, Object> caffeineConfig() {
        return Caffeine.newBuilder()
                .expireAfterWrite(30, TimeUnit.MINUTES)
                .maximumSize(200);
    }

    @Bean
    public CacheManager cacheManager(Caffeine<Object, Object> caffeine) {
        SimpleCacheManager cacheManager = new SimpleCacheManager();

        // Wrap Caffeine manually using ConcurrentMapCache
        cacheManager.setCaches(Arrays.asList(
                new ConcurrentMapCache("apod-by-date", caffeine.build().asMap(), false),
                new ConcurrentMapCache("apod-gallery", caffeine.build().asMap(), false)
        ));

        return cacheManager;
    }
}
