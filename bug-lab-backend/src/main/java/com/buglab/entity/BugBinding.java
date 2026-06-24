package com.buglab.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("bug_binding")
public class BugBinding {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long bugId;
    private String targetType;
    private String targetId;
    private String createTime;
}
