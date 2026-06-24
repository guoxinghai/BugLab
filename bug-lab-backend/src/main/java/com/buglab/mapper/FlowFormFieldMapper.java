package com.buglab.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.buglab.entity.FlowFormField;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface FlowFormFieldMapper extends BaseMapper<FlowFormField> {

    @Select("SELECT * FROM flow_form_field WHERE flow_id = #{flowId} ORDER BY sort")
    List<FlowFormField> selectByFlowId(@Param("flowId") Long flowId);

    @Delete("DELETE FROM flow_form_field WHERE flow_id = #{flowId}")
    void deleteByFlowId(@Param("flowId") Long flowId);
}
