package com.mx.spring.security.web.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.mx.spring.dev.annotation.MxRestController;
import com.mx.spring.dev.result.MxResult;
import com.mx.spring.dev.support.i18n.I18nKey;
import com.mx.spring.dev.support.page.PageDTO;
import com.mx.spring.dev.support.page.Pages;
import com.mx.spring.security.base.vo.SecurityOperationLogListVO;
import com.mx.spring.security.base.vo.SecurityOperationLogVO;
import com.mx.spring.security.web.service.ISecurityOperationLogService;
import jakarta.validation.constraints.NotEmpty;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import static com.mx.spring.security.base.constant.PermissionConstant.*;


/**
 * @Author: mengxiang.
 * @Date 2025/04/24.
 * @Time: 11:00.
 * @Description:
 */
@MxRestController
@RequestMapping("/log")
@RequiredArgsConstructor
public class SecurityOperationLogController {

    private final ISecurityOperationLogService iLogService;


    /**
     * 日志列表
     *
     * @param title
     * @param startTime
     * @param endTime
     * @param pageDTO
     * @return
     * @throws Exception
     */
    @GetMapping("/list")
    @SaCheckPermission(value = SECURITY_LOG_LIST)
    public Pages<SecurityOperationLogListVO> list(String title, Long startTime, Long endTime, PageDTO pageDTO) {
        return iLogService.list(title, startTime, endTime, pageDTO.toBean());
    }


    /**
     * 日志详情
     *
     * @param id
     * @return
     * @throws Exception
     */
    @GetMapping("/detail/{id}")
    @SaCheckPermission(value = SECURITY_LOG_DETAIL)
    public SecurityOperationLogVO detail(@PathVariable String id) {
        return iLogService.detail(id);
    }

    /**
     * 删除日志
     *
     * @param ids
     * @return
     * @throws Exception
     */
    @PostMapping("/delete")
    @SaCheckPermission(value = SECURITY_LOG_DELETE)
    public void delete(@NotEmpty(message = IDS_NOT_EMPTY_MSG)
                           @I18nKey(IDS_NOT_EMPTY_I18N_KEY)
                           @RequestParam(value = "ids[]", required = false) String[] ids) {
         iLogService.delete(ids);
    }
}
