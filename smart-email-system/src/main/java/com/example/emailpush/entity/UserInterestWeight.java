package com.example.emailpush.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("user_interest_weights")
public class UserInterestWeight {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private Long tagId;

    private Integer weight = 0; // 权重值，初始默认可选例如 10
    
    @TableField(exist = false)
    private User user;
    
    @TableField(exist = false)
    private Tag tag;
}
