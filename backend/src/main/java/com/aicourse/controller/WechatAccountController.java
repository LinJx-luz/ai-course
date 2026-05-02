package com.aicourse.controller;

import com.aicourse.common.Result;
import com.aicourse.entity.User;
import com.aicourse.entity.WechatAccount;
import com.aicourse.service.WechatAccountService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/wechat")
public class WechatAccountController {

    @Autowired
    private WechatAccountService wechatAccountService;

    @GetMapping("/list")
    public Result getList(@RequestParam(required = false) String category) {
        List<WechatAccount> accounts;
        if (category != null && !category.isEmpty()) {
            accounts = wechatAccountService.getByCategory(category);
        } else {
            accounts = wechatAccountService.getPublishedAccounts();
        }
        return Result.success(accounts);
    }

    @GetMapping("/categories")
    public Result getCategories() {
        List<String> categories = wechatAccountService.getAllCategories();
        return Result.success(categories);
    }

    @GetMapping("/{id}")
    public Result getDetail(@PathVariable Long id) {
        WechatAccount account = wechatAccountService.getAccountDetail(id);
        if (account == null) {
            return Result.error("公众号不存在");
        }
        return Result.success(account);
    }

    @PostMapping("/{id}/like")
    public Result like(@PathVariable Long id) {
        WechatAccount account = wechatAccountService.getById(id);
        if (account == null) {
            return Result.error("公众号不存在");
        }
        wechatAccountService.incrementLikeCount(id);
        return Result.success("点赞成功");
    }

    @PostMapping("/share")
    public Result share(@RequestBody WechatAccount account, HttpServletRequest request) {
        User user = (User) request.getAttribute("user");
        if (user == null) {
            return Result.error("请先登录");
        }

        if (account.getName() == null || account.getName().trim().isEmpty()) {
            return Result.error("公众号名称不能为空");
        }

        WechatAccount saved = wechatAccountService.shareAccount(user.getId(), account);
        
        Map<String, Object> result = new HashMap<>();
        result.put("id", saved.getId());
        result.put("status", saved.getStatus());
        
        return Result.success("分享成功，等待审核", result);
    }

    @GetMapping("/my-shares")
    public Result getMyShares(HttpServletRequest request) {
        User user = (User) request.getAttribute("user");
        if (user == null) {
            return Result.error("请先登录");
        }
        List<WechatAccount> accounts = wechatAccountService.getUserAccounts(user.getId());
        return Result.success(accounts);
    }

    @GetMapping("/admin/pending")
    public Result getPending(HttpServletRequest request) {
        User user = (User) request.getAttribute("user");
        if (user == null || user.getRole() == null || !user.getRole().equals("admin")) {
            return Result.error("无权限");
        }
        List<WechatAccount> accounts = wechatAccountService.getPendingAccounts();
        return Result.success(accounts);
    }

    @PostMapping("/admin/review/{id}")
    public Result review(@PathVariable Long id, @RequestParam Integer status, HttpServletRequest request) {
        User user = (User) request.getAttribute("user");
        if (user == null || user.getRole() == null || !user.getRole().equals("admin")) {
            return Result.error("无权限");
        }
        
        if (status != 1 && status != 2) {
            return Result.error("状态参数错误");
        }
        
        wechatAccountService.reviewAccount(id, status);
        return Result.success(status == 1 ? "审核通过" : "已拒绝");
    }
}
