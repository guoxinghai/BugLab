package com.buglab.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("flow_node")
public class FlowNode {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long flowId;
    private String nodeName;
    private String nodeType;
    private Long roleId;
    private Integer nodeOrder;
    private Integer rejectTarget;
    private String createTime;
    private String updateTime;
}
