package com.blog.bloggingapp.repository;

import com.blog.bloggingapp.entity.Setting;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SettingRepository extends JpaRepository<Setting, Integer> {
    List<Setting> findByUserUserId(Integer userId);
    Optional<Setting> findByUserUserIdAndSettingKey(Integer userId, String settingKey);
    List<Setting> findBySettingStatus(String settingStatus);
}
