package com.mzt.note.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mzt.note.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {
}
