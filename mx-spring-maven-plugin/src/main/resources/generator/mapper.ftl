package ${mapperPackageName};

import ${entityFullClassName};
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.mx.spring.jdbc.mybatis.plus.MxBaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * ${modelName} Mapper
 *
 * @author mx-maven-plugin
 * @date ${createTime?string("yyyy/MM/dd")}
 */
@Mapper
public interface I${modelName}Mapper extends MxBaseMapper<${modelName}> {

    @Override
    default SFunction<${modelName}, ?> pkField(){
      return ${modelName}::getId;
    }
}
