package com.example.emailpush.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.emailpush.entity.Article;
import com.example.emailpush.entity.UserInterestWeight;
import com.example.emailpush.mapper.ArticleMapper;
import com.example.emailpush.mapper.UserInterestWeightMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class TrackingController {

    @Autowired
    private UserInterestWeightMapper weightMapper;

    @Autowired
    private ArticleMapper articleMapper;

    /**
     * URL 示例: /track?userId=1&articleId=10&url=https://xxxxx
     */
    @GetMapping("/track")
    public String trackClickAndRedirect(
            @RequestParam Long userId,
            @RequestParam Long articleId,
            @RequestParam String url) {
            
        try {
            // 1. 获取文章及其所属标签
            Article article = articleMapper.selectById(articleId);
            if (article != null) {
                Long tagId = article.getTagId();
                
                // 2. 累加用户的兴趣权重
                QueryWrapper<UserInterestWeight> queryWrapper = new QueryWrapper<>();
                queryWrapper.eq("user_id", userId).eq("tag_id", tagId);
                UserInterestWeight weight = weightMapper.selectOne(queryWrapper);
                
                if (weight != null) {
                    weight.setWeight(weight.getWeight() + 1); // 用户点击一次，权重+1
                    weightMapper.updateById(weight);
                } else {
                    UserInterestWeight newWeight = new UserInterestWeight();
                    newWeight.setUserId(userId);
                    newWeight.setTagId(tagId);
                    newWeight.setWeight(1);
                    weightMapper.insert(newWeight);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        // 3. 将用户重定向到真实的网址
        return "redirect:" + url;
    }
}
