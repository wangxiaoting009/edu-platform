package com.eduplatform.system.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.eduplatform.system.dto.NotificationVO;
import com.eduplatform.system.entity.SysNotification;
import com.eduplatform.system.entity.SysUser;
import com.eduplatform.system.mapper.SysNotificationMapper;
import com.eduplatform.system.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 站内通知：课程审核结果、系统消息
 */
@Service
@RequiredArgsConstructor
public class NotificationService {

    private static final int UNREAD = 0;
    private static final int READ = 1;

    private final SysNotificationMapper notificationMapper;
    private final SysUserMapper userMapper;

    public void notify(Long userId, String type, String title, String content, String link) {
        if (userId == null) {
            return;
        }
        SysNotification notification = new SysNotification();
        notification.setUserId(userId);
        notification.setType(type);
        notification.setTitle(title);
        notification.setContent(content);
        notification.setLink(link);
        notification.setReadFlag(UNREAD);
        notificationMapper.insert(notification);
    }

    /**
     * 通知全部启用的管理员
     */
    public void notifyAdmins(String type, String title, String content, String link) {
        List<SysUser> admins = userMapper.selectList(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getRole, "ADMIN")
                .eq(SysUser::getStatus, 1));
        admins.forEach(admin -> notify(admin.getId(), type, title, content, link));
    }

    public Page<NotificationVO> list(Long userId, int page, int size) {
        int safePage = Math.max(page, 1);
        int safeSize = Math.min(Math.max(size, 1), 50);
        Page<SysNotification> result = notificationMapper.selectPage(
                new Page<>(safePage, safeSize),
                new LambdaQueryWrapper<SysNotification>()
                        .eq(SysNotification::getUserId, userId)
                        .orderByDesc(SysNotification::getCreateTime)
                        .orderByDesc(SysNotification::getId));
        Page<NotificationVO> voPage = new Page<>(result.getCurrent(), result.getSize(), result.getTotal());
        voPage.setRecords(result.getRecords().stream().map(this::toVO).toList());
        return voPage;
    }

    public long unreadCount(Long userId) {
        Long count = notificationMapper.selectCount(new LambdaQueryWrapper<SysNotification>()
                .eq(SysNotification::getUserId, userId)
                .eq(SysNotification::getReadFlag, UNREAD));
        return count != null ? count : 0L;
    }

    public void markRead(Long id, Long userId) {
        notificationMapper.update(null, new LambdaUpdateWrapper<SysNotification>()
                .eq(SysNotification::getId, id)
                .eq(SysNotification::getUserId, userId)
                .set(SysNotification::getReadFlag, READ));
    }

    public void markAllRead(Long userId) {
        notificationMapper.update(null, new LambdaUpdateWrapper<SysNotification>()
                .eq(SysNotification::getUserId, userId)
                .eq(SysNotification::getReadFlag, UNREAD)
                .set(SysNotification::getReadFlag, READ));
    }

    private NotificationVO toVO(SysNotification notification) {
        NotificationVO vo = new NotificationVO();
        vo.setId(notification.getId());
        vo.setType(notification.getType());
        vo.setTitle(notification.getTitle());
        vo.setContent(notification.getContent());
        vo.setLink(notification.getLink());
        vo.setRead(Integer.valueOf(READ).equals(notification.getReadFlag()));
        vo.setCreateTime(notification.getCreateTime());
        return vo;
    }
}