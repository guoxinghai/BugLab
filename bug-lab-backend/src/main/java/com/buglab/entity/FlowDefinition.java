package com.buglab.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("flow_definition")
public class FlowDefinition {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String flowName;
    private Integer status;
    private String createTime;
    private String updateTime;
}
