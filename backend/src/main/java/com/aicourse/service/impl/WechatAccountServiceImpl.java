package com.aicourse.service.impl;

import com.aicourse.entity.WechatAccount;
import com.aicourse.mapper.WechatAccountMapper;
import com.aicourse.service.WechatAccountService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class WechatAccountServiceImpl extends ServiceImpl<WechatAccountMapper, WechatAccount> implements WechatAccountService {

    @Autowired
    private WechatAccountMapper wechatAccountMapper;

    @Override
    public List<WechatAccount> getPublishedAccounts() {
        return wechatAccountMapper.getPublishedAccounts();
    }

    @Override
    public List<WechatAccount> getByCategory(String category) {
        return wechatAccountMapper.getByCategory(category);
    }

    @Override
    public List<WechatAccount> getUserAccounts(Long userId) {
        return wechatAccountMapper.getUserAccounts(userId);
    }

    @Override
    public List<WechatAccount> getPendingAccounts() {
        return wechatAccountMapper.getPendingAccounts();
    }

    @Override
    public WechatAccount getAccountDetail(Long id) {
        WechatAccount account = getById(id);
        if (account != null) {
            wechatAccountMapper.incrementViewCount(id);
        }
        return account;
    }

    @Override
    public void incrementViewCount(Long id) {
        wechatAccountMapper.incrementViewCount(id);
    }

    @Override
    public void incrementLikeCount(Long id) {
        wechatAccountMapper.incrementLikeCount(id);
    }

    @Override
    public WechatAccount shareAccount(Long userId, WechatAccount account) {
        account.setUserId(userId);
        account.setStatus(0);
        account.setIsOfficial(0);
        account.setViewCount(0);
        account.setLikeCount(0);
        account.setArticleCount(0);
        account.setFollowerCount(0);
        save(account);
        return account;
    }

    @Override
    public void reviewAccount(Long id, Integer status) {
        WechatAccount account = getById(id);
        if (account != null) {
            account.setStatus(status);
            updateById(account);
        }
    }

    @Override
    public List<String> getAllCategories() {
        return wechatAccountMapper.getAllCategories();
    }
}
