package com.buglab.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("flow_form_field")
public class FlowFormField {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long flowId;
    private String fieldName;
    private String fieldType;
    private Integer maxLength;
    private Integer required;
    private Integer sort;
    private String createTime;
}
