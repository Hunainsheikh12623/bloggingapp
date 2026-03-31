package com.blog.bloggingapp.service;

import com.blog.bloggingapp.entity.Setting;

import java.util.List;

public interface SettingService {
    Setting createSetting(Setting setting);
    Setting getSettingById(Integer settingId);
    List<Setting> getSettingsByUser(Integer userId);
    Setting getSettingByUserAndKey(Integer userId, String key);
    List<Setting> getSettingsByStatus(String status);
    Setting updateSetting(Integer settingId, Setting setting);
    void deleteSetting(Integer settingId);
}
