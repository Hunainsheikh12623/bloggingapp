package com.blog.bloggingapp.service.impl;

import com.blog.bloggingapp.entity.Setting;
import com.blog.bloggingapp.entity.User;
import com.blog.bloggingapp.repository.SettingRepository;
import com.blog.bloggingapp.service.SettingService;
import com.blog.bloggingapp.service.UserService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SettingServiceImpl implements SettingService {

    private final SettingRepository settingRepository;
    private final UserService userService;

    @Override
    public Setting createSetting(Setting setting) {
        if (setting.getUser() != null && setting.getUser().getUserId() != null) {
            User user = userService.getUserById(setting.getUser().getUserId());
            setting.setUser(user);
        }
        return settingRepository.save(setting);
    }

    @Override
    public Setting getSettingById(Integer settingId) {
        return settingRepository.findById(settingId)
                .orElseThrow(() -> new EntityNotFoundException("Setting not found with id: " + settingId));
    }

    @Override
    public List<Setting> getSettingsByUser(Integer userId) {
        return settingRepository.findByUserUserId(userId);
    }

    @Override
    public Setting getSettingByUserAndKey(Integer userId, String key) {
        return settingRepository.findByUserUserIdAndSettingKey(userId, key)
                .orElseThrow(() -> new EntityNotFoundException("Setting not found for user: " + userId + " and key: " + key));
    }

    @Override
    public List<Setting> getSettingsByStatus(String status) {
        return settingRepository.findBySettingStatus(status);
    }

    @Override
    public Setting updateSetting(Integer settingId, Setting setting) {
        Setting existing = getSettingById(settingId);
        existing.setSettingKey(setting.getSettingKey());
        existing.setSettingValue(setting.getSettingValue());
        existing.setSettingStatus(setting.getSettingStatus());
        return settingRepository.save(existing);
    }

    @Override
    public void deleteSetting(Integer settingId) {
        getSettingById(settingId);
        settingRepository.deleteById(settingId);
    }
}
