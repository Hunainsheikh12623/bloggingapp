package com.blog.bloggingapp.controller;

import com.blog.bloggingapp.entity.Setting;
import com.blog.bloggingapp.service.SettingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/settings")
@RequiredArgsConstructor
public class SettingController {

    private final SettingService settingService;

    @PostMapping
    public ResponseEntity<Setting> createSetting(@RequestBody Setting setting) {
        return ResponseEntity.status(HttpStatus.CREATED).body(settingService.createSetting(setting));
    }

    @GetMapping("/{settingId}")
    public ResponseEntity<Setting> getSettingById(@PathVariable Integer settingId) {
        return ResponseEntity.ok(settingService.getSettingById(settingId));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Setting>> getSettingsByUser(@PathVariable Integer userId) {
        return ResponseEntity.ok(settingService.getSettingsByUser(userId));
    }

    @GetMapping("/user/{userId}/key/{key}")
    public ResponseEntity<Setting> getSettingByUserAndKey(
            @PathVariable Integer userId,
            @PathVariable String key) {
        return ResponseEntity.ok(settingService.getSettingByUserAndKey(userId, key));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<Setting>> getSettingsByStatus(@PathVariable String status) {
        return ResponseEntity.ok(settingService.getSettingsByStatus(status));
    }

    @PutMapping("/{settingId}")
    public ResponseEntity<Setting> updateSetting(
            @PathVariable Integer settingId,
            @RequestBody Setting setting) {
        return ResponseEntity.ok(settingService.updateSetting(settingId, setting));
    }

    @DeleteMapping("/{settingId}")
    public ResponseEntity<Void> deleteSetting(@PathVariable Integer settingId) {
        settingService.deleteSetting(settingId);
        return ResponseEntity.noContent().build();
    }
}
