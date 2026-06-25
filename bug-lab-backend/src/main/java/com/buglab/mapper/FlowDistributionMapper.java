package com.buglab.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.buglab.entity.FlowDistribution;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface FlowDistributionMapper extends BaseMapper<FlowDistribution> {

    @Select("SELECT * FROM flow_distribution WHERE instance_id = #{instanceId}")
    List<FlowDistribution> selectByInstanceId(@Param("instanceId") Long instanceId);

    @Select("SELECT * FROM flow_distribution WHERE instance_id = #{instanceId} AND role_id = #{roleId}")
    List<FlowDistribution> selectByInstanceAndRole(@Param("instanceId") Long instanceId, @Param("roleId") Long roleId);

    @Delete("DELETE FROM flow_distribution WHERE instance_id = #{instanceId}")
    void deleteByInstanceId(@Param("instanceId") Long instanceId);
}
