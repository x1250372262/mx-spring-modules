package com.mx.spring.security.web.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.IdUtil;
import com.mx.spring.dev.constants.Constants;
import com.mx.spring.dev.result.MxResult;
import com.mx.spring.dev.support.i18n.I18nHelper;
import com.mx.spring.dev.util.BeanUtil;
import com.mx.spring.security.SaUtil;
import com.mx.spring.security.base.annotation.OperationLog;
import com.mx.spring.security.base.bean.SecurityMenuBean;
import com.mx.spring.security.base.config.MxSecurityConfig;
import com.mx.spring.security.base.enums.MenuType;
import com.mx.spring.security.base.enums.OperationType;
import com.mx.spring.security.base.model.SecurityMenu;
import com.mx.spring.security.base.vo.SecurityMenuListVO;
import com.mx.spring.security.base.vo.SecurityMenuNavVO;
import com.mx.spring.security.base.vo.SecurityMenuVO;
import com.mx.spring.security.web.mapper.ISecurityMenuMapper;
import com.mx.spring.security.web.service.ISecurityMenuService;
import com.mx.spring.security.web.service.ISecurityUserRoleService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import static com.mx.spring.security.base.code.SecurityCode.SECURITY_MENU_HAS_CHILD_NOT_DELETE;
import static com.mx.spring.security.base.constant.PermissionConstant.*;


/**
 * @Author: mengxiang.
 * @Date 2025/04/24.
 * @Time: 11:00.
 * @Description:
 */
@Service
@RequiredArgsConstructor
public class SecurityMenuServiceImpl implements ISecurityMenuService {

    private final ISecurityMenuMapper iSecurityMenuMapper;
    private final ISecurityUserRoleService iSecurityUserRoleService;
    private final MxSecurityConfig config;
    private final SaUtil saUtil;


    @Override
    public MxResult nav() throws Exception {
        List<String> permissionList = iSecurityUserRoleService.securityUserPermissionList(saUtil.loginId());
        List<SecurityMenuNavVO> navList = navList(saUtil.loginId(), permissionList, saUtil.isFounder());
        return MxResult.ok().data(navList);
    }

    @Override
    public List<SecurityMenuNavVO> navList(String userId, List<String> permissionList, boolean isFounder) throws Exception {
        //取出来这个人所有的菜单
        List<SecurityMenuNavVO> menuAllList = iSecurityMenuMapper.findAll(null, Constants.BOOL_FALSE, config.getClient());
        List<SecurityMenuNavVO> resultList = BeanUtil.copyList(menuAllList, SecurityMenuNavVO::new, (s, t) -> t.setName(I18nHelper.getMsg(s.getI18nKey(), s.getName())));
        if (isFounder) {
            return resultList;
        }
        //不是总管理的前提下
        //首先是公开的
        List<SecurityMenuNavVO> permissionMenuList = resultList.stream().filter(m -> Objects.equals(MenuType.PUBLIC.value(), m.getType())).collect(Collectors.toList());
        List<SecurityMenuNavVO> defaultPermissionsList = resultList.stream().filter(m -> Objects.equals(MenuType.DEFAULT.value(), m.getType())).toList();
        if (permissionList.isEmpty()) {
            return permissionMenuList;
        }
        for (SecurityMenuNavVO securityMenuNavVO : defaultPermissionsList) {
            //获取用户所有的权限
            String permission = securityMenuNavVO.getPermission();
            //如果菜单不需要权限  或者 用户有这个权限
            boolean flag = (StringUtils.isBlank(permission)) || (StringUtils.isNotBlank(permission) && permissionList.contains(permission));
            if (flag) {
                permissionMenuList.add(securityMenuNavVO);
            }
        }
        return permissionMenuList;
    }

    private List<SecurityMenuListVO> createTree(List<SecurityMenuNavVO> resultSet, List<SecurityMenuNavVO> allCategory) {
        List<SecurityMenuListVO> treeList = new ArrayList<>();
        if (CollUtil.isEmpty(resultSet)) {
            return treeList;
        }
        resultSet.forEach(menuNavVO -> {
            SecurityMenuListVO treeVO = new SecurityMenuListVO();
            treeVO.setText(I18nHelper.getMsg(menuNavVO.getI18nKey(), menuNavVO.getName()));
            treeVO.setState("{ \"opened\" : false }");
            List<SecurityMenuNavVO> childrenCategory = allCategory.stream().filter(cs -> menuNavVO.getId().equals(cs.getPid())).collect(Collectors.toList());
            if (CollUtil.isNotEmpty(childrenCategory)) {
                List<SecurityMenuListVO> children = createTree(childrenCategory, allCategory);
                treeVO.setChildren(children);
                treeVO.setIcon("mdi mdi-folder-outline");
            } else {
                treeVO.setIcon("mdi mdi-file-outline");
            }

            treeVO.setAttr(MapUtil.builder().put("data_id", menuNavVO.getId()).build());
            treeVO.setSort(menuNavVO.getSort());
            treeList.add(treeVO);
        });
        return treeList;
    }


    @Override
    public MxResult list() throws Exception {
        List<SecurityMenuNavVO> menuNavVOList = iSecurityMenuMapper.findAll(null, null, config.getClient());
        List<SecurityMenuListVO> menuListVOList = new ArrayList<>();
        if (CollUtil.isEmpty(menuNavVOList)) {
            return MxResult.ok().data(menuListVOList);
        }
        List<SecurityMenuNavVO> topMenuList = menuNavVOList.stream().filter(menuNavVO -> "0".equals(menuNavVO.getPid())).collect(Collectors.toList());
        menuListVOList = createTree(topMenuList, menuNavVOList);
        if (CollUtil.isNotEmpty(menuListVOList)) {
            menuListVOList = menuListVOList.stream().sorted(Comparator.comparing(SecurityMenuListVO::getSort)).collect(Collectors.toList());
        }
        return MxResult.ok().data(menuListVOList);
    }

    @Override
    @OperationLog(operationType = OperationType.CREATE, title = LOG_MENU_CREATE_TITLE_MSG, i18nKey = LOG_MENU_CREATE_TITLE_I18N_KEY)
    public MxResult create(SecurityMenuBean menuBean) throws Exception {
        SecurityMenu menu = BeanUtil.copy(menuBean, SecurityMenu::new);
        long time = System.currentTimeMillis();
        String userId = saUtil.loginId();
        menu.setId(IdUtil.fastSimpleUUID());
        menu.setClient(config.getClient());
        menu.setCreateTime(time);
        menu.setCreateUser(userId);
        menu.setLastModifyTime(time);
        menu.setLastModifyUser(userId);
        int result = iSecurityMenuMapper.insert(menu);
        return MxResult.result(result);
    }

    @Override
    @OperationLog(operationType = OperationType.UPDATE, title = LOG_MENU_UPDATE_TITLE_MSG, i18nKey = LOG_MENU_UPDATE_TITLE_I18N_KEY)
    public MxResult update(String id, SecurityMenuBean menuBean) throws Exception {
        SecurityMenu menu = iSecurityMenuMapper.selectById(id);
        if (menu == null) {
            return MxResult.noData();
        }
        menu = BeanUtil.duplicate(menuBean, menu);
        menu.setLastModifyTime(System.currentTimeMillis());
        menu.setLastModifyUser(saUtil.loginId());

        int result = iSecurityMenuMapper.update(menu, List.of(SecurityMenu::getParentId,SecurityMenu::getName,SecurityMenu::getI18nKey,SecurityMenu::getIcon,
                SecurityMenu::getPath,SecurityMenu::getUrl,SecurityMenu::getSort,SecurityMenu::getType,
                SecurityMenu::getHideStatus,SecurityMenu::getPermission,SecurityMenu::getLastModifyTime,SecurityMenu::getLastModifyUser));
        return MxResult.result(result);
    }

    @Override
    public MxResult detail(String id) throws Exception {
        return MxResult.ok().data(iSecurityMenuMapper.selectVoById(id, SecurityMenuVO::new));
    }

    @Override
    @OperationLog(operationType = OperationType.DELETE, title = LOG_MENU_DELETE_TITLE_MSG, i18nKey = LOG_MENU_DELETE_TITLE_I18N_KEY)
    public MxResult delete(String id) throws Exception {
        SecurityMenu menu = iSecurityMenuMapper.findByParentId(id,List.of(SecurityMenu::getId));
        if (menu != null) {
            return MxResult.create(SECURITY_MENU_HAS_CHILD_NOT_DELETE);
        }
        return MxResult.result(iSecurityMenuMapper.deleteById(id));
    }

}
