package com.example.emailpush.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.emailpush.entity.Article;
import com.example.emailpush.entity.UserInterestWeight;
import com.example.emailpush.mapper.ArticleMapper;
import com.example.emailpush.mapper.UserInterestWeightMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class RecommendationEngine {

    @Autowired
    private UserInterestWeightMapper weightMapper;

    @Autowired
    private ArticleMapper articleMapper;

    /**
     * 为用户召回当天的推荐内容（基础逻辑版：获取权重最高的2个标签的内容）
     */
    public List<Article> getTopArticlesForUser(Long userId) {
        // 1. 获取该用户的兴趣排序
        QueryWrapper<UserInterestWeight> weightQuery = new QueryWrapper<>();
        weightQuery.eq("user_id", userId).orderByDesc("weight");
        List<UserInterestWeight> weights = weightMapper.selectList(weightQuery);
        
        List<Article> recommendedArticles = new ArrayList<>();
        
        if (weights.isEmpty()) {
            return recommendedArticles;
        }

        // 2. 取权重最高的 2 个标签
        int labelsToFetch = Math.min(2, weights.size());
        for (int i = 0; i < labelsToFetch; i++) {
            UserInterestWeight weight = weights.get(i);
            // 每个兴趣标签召回最新的 3 篇文章
            QueryWrapper<Article> articleQuery = new QueryWrapper<>();
            articleQuery.eq("tag_id", weight.getTagId()).orderByDesc("created_at").last("limit 3");
            List<Article> tagArticles = articleMapper.selectList(articleQuery);
            recommendedArticles.addAll(tagArticles);
        }

        return recommendedArticles;
    }
}
