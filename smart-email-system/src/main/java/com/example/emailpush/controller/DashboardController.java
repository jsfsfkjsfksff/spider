package com.example.emailpush.controller;

import com.example.emailpush.entity.Article;
import com.example.emailpush.entity.User;
import com.example.emailpush.mapper.ArticleMapper;
import com.example.emailpush.mapper.TagMapper;
import com.example.emailpush.mapper.UserInterestWeightMapper;
import com.example.emailpush.mapper.UserMapper;
import com.example.emailpush.service.RecommendationEngine;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@Controller
public class DashboardController {

    @Autowired
    private UserMapper userMapper;
    @Autowired
    private TagMapper tagMapper;
    @Autowired
    private ArticleMapper articleMapper;
    @Autowired
    private UserInterestWeightMapper weightMapper;
    @Autowired
    private RecommendationEngine recommendationEngine;

    @Value("${app.track-domain}")
    private String trackDomain;

    /**
     * 后台管理主页，展示数据库实时数据
     */
    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("users", userMapper.selectList(null));
        model.addAttribute("tags", tagMapper.selectList(null));
        model.addAttribute("articles", articleMapper.selectList(null));
        model.addAttribute("weights", weightMapper.selectList(null));
        
        // 渲染 resources/templates/index.html 页面
        return "index";
    }

    /**
     * 实时预览：针对特定用户最终渲染出来的“动态定制邮件”页面
     */
    @GetMapping("/preview/{userId}")
    public String previewEmail(@PathVariable Long userId, Model model) {
        //test!!!
        System.out.println("start");
        User user = userMapper.selectById(userId);
        //test!!!
        if (user == null) {
            return "redirect:/";
        }
        System.out.println("预览用户ID: " + user);

        // 1. 调用推荐引擎，实时找出针对该用户权重得分最高的文章集
        List<Article> recommendedArticles = recommendationEngine.getTopArticlesForUser(userId);

        // 2. 将计算好的数据绑定到 Model
        model.addAttribute("username", user.getUsername());
        model.addAttribute("articles", recommendedArticles);
        model.addAttribute("userId", user.getId());
        model.addAttribute("trackDomain", trackDomain);

        // 3. 渲染并返回原有的 email-template.html
        return "email-template";
    }
}
