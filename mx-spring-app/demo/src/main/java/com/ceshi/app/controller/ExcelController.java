package com.ceshi.app.controller;

import cn.hutool.core.io.FileUtil;
import com.ceshi.app.mapper.IProductMapper;
import com.ceshi.app.model.Product;
import com.ceshi.app.vo.ProductVO;
import com.ceshi.app.vo.UserVO;
import com.mx.spring.dev.annotation.MxRestController;
import com.mx.spring.dev.result.MxRestClient;
import com.mx.spring.dev.result.MxResult;
import com.mx.spring.dev.support.json.JSON;
import com.mx.spring.dev.util.BeanUtil;
import com.mx.spring.excel.ExcelUtil;
import com.mx.spring.excel.bean.ResultBean;
import com.mx.spring.excel.converter.DateToTimestampConverter;
import com.mx.spring.excel.converter.TimestampToStringConverter;
import com.mx.spring.security.base.annotation.NoLogin;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.io.File;
import java.util.List;
import java.util.Map;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @Description: 全局异常处理
 */
@Slf4j
@MxRestController
@RequestMapping("/excel")
@NoLogin
@RequiredArgsConstructor
public class ExcelController {

    private final IProductMapper iProductMapper;

    @GetMapping("/test")
    public MxResult test() {
        List<Product> productList = iProductMapper.selectList();
        List<ProductVO> result = BeanUtil.copyList(productList,ProductVO::new);
        ExcelUtil.write("/Users/xujianpeng/ideaProject/zijixiangmu/最新维护/spring/mx-spring-modules/mx-spring-app/demo/file/product.xlsx", ProductVO.class,result);
        return MxResult.ok();
    }

    @GetMapping("/test1")
    public void test1(HttpServletResponse response) {
        List<Product> productList = iProductMapper.selectList();
        List<ProductVO> result = BeanUtil.copyList(productList,ProductVO::new);
        ExcelUtil.writeResponse(response,"/Users/xujianpeng/ideaProject/zijixiangmu/最新维护/spring/mx-spring-modules/mx-spring-app/demo/file/product.xlsx", ProductVO.class,result);
    }


    public static void main(String[] args) {
        File file = new File("/Users/xujianpeng/ideaProject/zijixiangmu/最新维护/spring/mx-spring-modules/mx-spring-app/demo/file/base.xlsx");
       ResultBean<UserVO> result = ExcelUtil.read(FileUtil.getInputStream(file), UserVO.class);
        System.out.println(JSON.toJSONString(result));
    }


}
