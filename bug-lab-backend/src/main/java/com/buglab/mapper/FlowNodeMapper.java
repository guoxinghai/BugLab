package com.buglab.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.buglab.entity.FlowNode;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface FlowNodeMapper extends BaseMapper<FlowNode> {

    @Select("SELECT * FROM flow_node WHERE flow_id = #{flowId} ORDER BY node_order")
    List<FlowNode> selectByFlowId(@Param("flowId") Long flowId);

    @Delete("DELETE FROM flow_node WHERE flow_id = #{flowId}")
    void deleteByFlowId(@Param("flowId") Long flowId);
}
