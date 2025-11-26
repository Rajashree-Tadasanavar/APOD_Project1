
package com.example.nasa.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.util.*;

@Service
public class ApodService {

    private final RestTemplate restTemplate;

    @Value("${nasa.api.key}")
    private String apiKey;

    private final String BASE_URL = "https://api.nasa.gov/planetary/apod";

    // ------------ SIMPLE CACHE --------------
    private final Map<String, Map<String, Object>> cache = new HashMap<>();
    private final Map<String, Long> cacheTime = new HashMap<>();
    private final long CACHE_TTL = 60 * 60 * 1000;   // 1 hour
    private final int MAX_CACHE_SIZE = 50;

    public ApodService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    // Fetch today's APOD
    public Map<String, Object> getTodayApod() {
        return getApodByDate(LocalDate.now().toString());
    }

    // Fetch APOD by date
    public Map<String, Object> getApodByDate(String date) {

        // ---------- CACHE CHECK ----------
        if (cache.containsKey(date)) {
            long age = System.currentTimeMillis() - cacheTime.get(date);

            if (age < CACHE_TTL) {
                return cache.get(date);
            } else {
                cache.remove(date);
                cacheTime.remove(date);
            }
        }

        String url = BASE_URL + "?api_key=" + apiKey + "&date=" + date;

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.set("User-Agent", "Mozilla/5.0"); // NASA requires User-Agent
            HttpEntity<String> entity = new HttpEntity<>(headers);

            ResponseEntity<Map> response = restTemplate.exchange(
                    url, HttpMethod.GET, entity, Map.class
            );

            Map<String, Object> body = response.getBody();

            addToCache(date, body);
            return body;

        } catch (HttpClientErrorException.TooManyRequests e) {
            return Map.of("error", "Rate limit exceeded. Try again later.");
        } catch (HttpClientErrorException e) {
            return Map.of("error", "HTTP Error: " + e.getStatusCode());
        } catch (Exception e) {
            return Map.of("error", "Internal Error: " + e.getMessage());
        }
    }

    // -------- FETCH RECENT APODS ----------
    public List<Map<String, Object>> getRecentApods(int count) {
        List<Map<String, Object>> recent = new ArrayList<>();

        for (int i = 0; i < count; i++) {
            String date = LocalDate.now().minusDays(i).toString();
            recent.add(getApodByDate(date));
        }

        return recent;
    }

    // ------------ ADD TO CACHE --------------
    private void addToCache(String date, Map<String, Object> data) {

        if (cache.size() >= MAX_CACHE_SIZE) {
            String oldestKey = Collections.min(
                    cacheTime.entrySet(),
                    Comparator.comparingLong(Map.Entry::getValue)
            ).getKey();

            cache.remove(oldestKey);
            cacheTime.remove(oldestKey);
        }

        cache.put(date, data);
        cacheTime.put(date, System.currentTimeMillis());
    }
}
