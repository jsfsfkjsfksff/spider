package com.example.emailpush.scheduler;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.emailpush.entity.Article;
import com.example.emailpush.entity.User;
import com.example.emailpush.mapper.UserMapper;
import com.example.emailpush.service.MailPushService;
import com.example.emailpush.service.RecommendationEngine;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DailyPushScheduler {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private RecommendationEngine recommendationEngine;

    @Autowired
    private MailPushService mailPushService;

    // 每天早上8:00触发（此处为了测试方便也可以改成 fixedRate = 60000 即每分钟触发一次）
    // @Scheduled(fixedRate = 60000)
    @Scheduled(cron = "0 11 9 * * ?")
    public void executeDailyPush() {
        System.out.println("====== 开始执行定时推荐任务 ======");
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("is_active", true);
        List<User> users = userMapper.selectList(queryWrapper);

        for (User user : users) {
            List<Article> articles = recommendationEngine.getTopArticlesForUser(user.getId());

            if (articles != null && !articles.isEmpty()) {
                mailPushService.sendRecommendationEmail(
                        user.getEmail(),
                        user.getUsername(),
                        user.getId(),
                        articles);
            }
        }
        System.out.println("====== 定时推荐任务执行完毕 ======");
    }
}
