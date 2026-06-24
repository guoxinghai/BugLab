package com.buglab.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.buglab.entity.FlowInstance;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface FlowInstanceMapper extends BaseMapper<FlowInstance> {

    @Select("SELECT DISTINCT fi.* FROM flow_instance fi " +
            "INNER JOIN flow_approval_record far ON fi.id = far.instance_id " +
            "WHERE far.handler_id = #{userId} " +
            "ORDER BY fi.create_time DESC")
    List<FlowInstance> selectHandledByUserId(@Param("userId") Long userId);
}
