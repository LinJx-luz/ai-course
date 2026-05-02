package com.aicourse.service;

import com.aicourse.entity.WechatAccount;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface WechatAccountService extends IService<WechatAccount> {

    List<WechatAccount> getPublishedAccounts();

    List<WechatAccount> getByCategory(String category);

    List<WechatAccount> getUserAccounts(Long userId);

    List<WechatAccount> getPendingAccounts();

    WechatAccount getAccountDetail(Long id);

    void incrementViewCount(Long id);

    void incrementLikeCount(Long id);

    WechatAccount shareAccount(Long userId, WechatAccount account);

    void reviewAccount(Long id, Integer status);

    List<String> getAllCategories();
}
