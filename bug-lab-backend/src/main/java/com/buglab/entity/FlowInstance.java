package com.buglab.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("flow_instance")
public class FlowInstance {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long flowId;
    private String flowName;
    private String formData;
    private String status;
    private Long currentNodeId;
    private Long startUserId;
    private String startUserName;
    private String createTime;
    private String updateTime;
}
