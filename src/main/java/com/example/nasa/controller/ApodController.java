package com.example.nasa.controller;

import com.example.nasa.service.ApodService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;


@RestController
@RequestMapping("/api/apod")
@CrossOrigin("*")
public class ApodController {

    @Autowired
    private ApodService apodService;

    @GetMapping("/today")
    public Map<String, Object> getTodayApod() {
        return apodService.getTodayApod();
    }

    @GetMapping("/by-date")
    public Map<String, Object> getApodByDate(@RequestParam("date") String date) {
        return apodService.getApodByDate(date);
    }


    @GetMapping("/recent")
    public List<Map<String, Object>> getRecentApods(@RequestParam(defaultValue = "5") int count) {
        return apodService.getRecentApods(count);
    }

}

