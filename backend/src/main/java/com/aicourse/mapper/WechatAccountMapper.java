package com.aicourse.mapper;

import com.aicourse.entity.WechatAccount;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

public interface WechatAccountMapper extends BaseMapper<WechatAccount> {

    @Select("SELECT * FROM wechat_account WHERE status = 1 ORDER BY is_official DESC, view_count DESC, create_time DESC")
    List<WechatAccount> getPublishedAccounts();

    @Select("SELECT * FROM wechat_account WHERE status = 1 AND category = #{category} ORDER BY view_count DESC")
    List<WechatAccount> getByCategory(@Param("category") String category);

    @Select("SELECT * FROM wechat_account WHERE user_id = #{userId} ORDER BY create_time DESC")
    List<WechatAccount> getUserAccounts(@Param("userId") Long userId);

    @Select("SELECT * FROM wechat_account WHERE status = 0 ORDER BY create_time DESC")
    List<WechatAccount> getPendingAccounts();

    @Update("UPDATE wechat_account SET view_count = view_count + 1 WHERE id = #{id}")
    void incrementViewCount(@Param("id") Long id);

    @Update("UPDATE wechat_account SET like_count = like_count + 1 WHERE id = #{id}")
    void incrementLikeCount(@Param("id") Long id);

    @Select("SELECT DISTINCT category FROM wechat_account WHERE status = 1")
    List<String> getAllCategories();
}
