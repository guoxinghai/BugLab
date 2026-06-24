package com.buglab.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.buglab.entity.BugInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface BugInfoMapper extends BaseMapper<BugInfo> {

    @Select("SELECT DISTINCT bi.* FROM bug_info bi " +
            "INNER JOIN bug_binding bb ON bi.id = bb.bug_id " +
            "WHERE bi.status = 1 " +
            "AND bb.target_type = #{targetType} " +
            "AND (bb.target_id = #{targetId} OR #{targetId} IS NULL)")
    List<BugInfo> selectEnabledByTarget(@Param("targetType") String targetType,
                                        @Param("targetId") String targetId);
}
