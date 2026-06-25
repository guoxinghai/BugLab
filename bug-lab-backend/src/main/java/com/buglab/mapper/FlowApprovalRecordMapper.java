package com.buglab.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.buglab.entity.FlowApprovalRecord;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface FlowApprovalRecordMapper extends BaseMapper<FlowApprovalRecord> {

    @Select("SELECT * FROM flow_approval_record WHERE instance_id = #{instanceId} ORDER BY create_time")
    List<FlowApprovalRecord> selectByInstanceId(@Param("instanceId") Long instanceId);

    @Delete("DELETE FROM flow_approval_record WHERE instance_id = #{instanceId}")
    void deleteByInstanceId(@Param("instanceId") Long instanceId);
}
