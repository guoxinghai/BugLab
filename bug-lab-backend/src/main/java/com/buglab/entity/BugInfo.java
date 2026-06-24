package com.buglab.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("bug_info")
public class BugInfo {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String bugName;
    private String bugType;
    private String triggerLocation;
    private String effectDescription;
    private String effectConfig;
    private Integer status;
    private String createTime;
    private String updateTime;
}
