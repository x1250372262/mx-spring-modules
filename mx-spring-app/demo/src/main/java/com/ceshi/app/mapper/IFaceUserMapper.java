package com.ceshi.app.mapper;

import com.ceshi.app.model.FaceUser;
import com.mx.spring.jdbc.mybatis.plus.MxBaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * mx_face_user Mapper
 * <p>
 * 没有复杂查询，直接复用 MyBatis-Plus 的条件构造器，不需要 XML。
 *
 * @author mengxiang
 */
@Mapper
public interface IFaceUserMapper extends MxBaseMapper<FaceUser> {

}
