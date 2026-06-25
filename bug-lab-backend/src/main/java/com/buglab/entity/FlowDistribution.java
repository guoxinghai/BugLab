package com.buglab.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("flow_distribution")
public class FlowDistribution {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long instanceId;
    private Long roleId;
    private Long userId;
    private String userName;
    private String createTime;
}
