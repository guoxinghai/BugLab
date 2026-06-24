package com.buglab.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.buglab.entity.BugBinding;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface BugBindingMapper extends BaseMapper<BugBinding> {

    @Delete("DELETE FROM bug_binding WHERE bug_id = #{bugId}")
    void deleteByBugId(@Param("bugId") Long bugId);

    @Select("SELECT * FROM bug_binding WHERE bug_id = #{bugId}")
    List<BugBinding> selectByBugId(@Param("bugId") Long bugId);
}
