package com.buglab.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("flow_approval_record")
public class FlowApprovalRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long instanceId;
    private Long nodeId;
    private String nodeName;
    private Long handlerId;
    private String handlerName;
    private String action;
    private String comment;
    private String createTime;
}
