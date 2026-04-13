package com.example.emailpush.service;

import com.example.emailpush.entity.Article;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import jakarta.mail.internet.MimeMessage;
import java.util.List;

@Service
public class MailPushService {

    @Autowired
    private JavaMailSender mailSender;

    @Autowired
    private TemplateEngine templateEngine;

    @Value("${spring.mail.username}")
    private String fromEmail;

    @Value("${app.track-domain}")
    private String trackDomain;

    public void sendRecommendationEmail(String userEmail, String username, Long userId, List<Article> articles) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            // true 表示需要创建一个 multipart message (支持HTML)
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(fromEmail);
            helper.setTo(userEmail);
            helper.setSubject("【SmartPush】为您独家定制的今日干货！");

            // 封装给 Thymeleaf 模板渲染的数据
            Context context = new Context();
            context.setVariable("username", username);
            context.setVariable("articles", articles);
            context.setVariable("userId", userId);
            context.setVariable("trackDomain", trackDomain);

            String htmlContent = templateEngine.process("email-template", context);

            helper.setText(htmlContent, true);
            mailSender.send(message);

            System.out.println("成功发送推荐邮件给用户: " + userEmail);
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("发送邮件失败: " + userEmail);
        }
    }
}
