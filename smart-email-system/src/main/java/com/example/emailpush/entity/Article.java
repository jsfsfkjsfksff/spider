package com.example.emailpush.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("articles")
public class Article {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String title;

    private String url;

    private Long tagId;

    private LocalDateTime createdAt = LocalDateTime.now();
    
    // 摘要信息，可展示在邮件里
    private String summary;
    
    // MyBatis-Plus ignore field for compatibility
    @TableField(exist = false)
    private Tag tag;
}
