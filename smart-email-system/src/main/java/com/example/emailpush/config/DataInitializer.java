package com.example.emailpush.config;

import com.example.emailpush.entity.Article;
import com.example.emailpush.entity.Tag;
import com.example.emailpush.entity.User;
import com.example.emailpush.entity.UserInterestWeight;
import com.example.emailpush.mapper.ArticleMapper;
import com.example.emailpush.mapper.TagMapper;
import com.example.emailpush.mapper.UserInterestWeightMapper;
import com.example.emailpush.mapper.UserMapper;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Arrays;

/**
 * 方便大家测试：系统启动时自动向数据库塞入一些测试数据
 */
@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner initData(
            UserMapper userMapper,
            TagMapper tagMapper,
            ArticleMapper articleMapper,
            UserInterestWeightMapper weightMapper) {
        return args -> {
            if(userMapper.selectCount(null) > 0) return; // 已经有数据就不插入

            // 创建标签
            Tag t1 = new Tag(); t1.setName("AI"); tagMapper.insert(t1);
            Tag t2 = new Tag(); t2.setName("Java"); tagMapper.insert(t2);
            Tag t3 = new Tag(); t3.setName("动漫"); tagMapper.insert(t3);

            // 创建测试内容
            Article a1 = new Article(); a1.setTitle("大模型Transformer架构详解"); a1.setSummary("深度解析GPT底层的机制..."); a1.setTagId(t1.getId()); a1.setUrl("https://example.com/ai/1");
            Article a2 = new Article(); a2.setTitle("Spring Boot 3.0 新特性全览"); a2.setSummary("学习最新微服务框架..."); a2.setTagId(t2.getId()); a2.setUrl("https://example.com/java/1");
            Article a3 = new Article(); a3.setTitle("进击的巨人：最终季大结局分析"); a3.setSummary("献出你的心脏！"); a3.setTagId(t3.getId()); a3.setUrl("https://example.com/anime/1");
            Article a4 = new Article(); a4.setTitle("2024 AI 趋势报告"); a4.setSummary("AI的下一步何去何从？"); a4.setTagId(t1.getId()); a4.setUrl("https://example.com/ai/2");
            for (Article a : Arrays.asList(a1, a2, a3, a4)) {
                articleMapper.insert(a);
            }

            // 创建假用户 (记得把 email 换成你能接收到的邮箱)
            User u1 = new User(); u1.setUsername("TestUser"); u1.setEmail("YOUR_EMAIL@test.com");
            userMapper.insert(u1);

            // 初始化兴趣权重：默认对 AI 有10点权重，对 Java 有5点权重
            UserInterestWeight uw1 = new UserInterestWeight(); uw1.setUserId(u1.getId()); uw1.setTagId(t1.getId()); uw1.setWeight(10);
            UserInterestWeight uw2 = new UserInterestWeight(); uw2.setUserId(u1.getId()); uw2.setTagId(t2.getId()); uw2.setWeight(5);
            for (UserInterestWeight uw : Arrays.asList(uw1, uw2)) {
                weightMapper.insert(uw);
            }
            
            System.out.println("== 测试数据初始化完毕 ==");
        };
    }
}
