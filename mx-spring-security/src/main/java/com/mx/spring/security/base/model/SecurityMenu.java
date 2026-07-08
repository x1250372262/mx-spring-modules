package com.mx.spring.security.base.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

/**
 * security_menu
 *
 * @author mx-maven-plugin
 * @date 2026/07/03
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName(value = SecurityMenu.TABLE_NAME, keepGlobalPrefix = true)
public class SecurityMenu implements Serializable {

    public static final String TABLE_NAME = "security_menu";
    @Serial
    private static final long serialVersionUID = 1L;
    /**
     * id
     */
    @TableId(value = Fields.ID, type = IdType.INPUT)
    private java.lang.String id;

    /**
     * 客户端
     */
    @TableField(value = Fields.CLIENT)
    private java.lang.String client;

    /**
     * 菜单类型;0默认 1公开 2拥有者可看
     */
    @TableField(value = Fields.TYPE)
    private java.lang.Integer type;

    /**
     * 父id
     */
    @TableField(value = Fields.PARENT_ID)
    private java.lang.String parentId;

    /**
     * 菜单名称
     */
    @TableField(value = Fields.NAME)
    private java.lang.String name;

    /**
     * i18nkey
     */
    @TableField(value = Fields.I18N_KEY)
    private java.lang.String i18nKey;

    /**
     * 图标
     */
    @TableField(value = Fields.ICON)
    private java.lang.String icon;

    /**
     * 路径
     */
    @TableField(value = Fields.PATH)
    private java.lang.String path;

    /**
     * 地址
     */
    @TableField(value = Fields.URL)
    private java.lang.String url;

    /**
     * 排序
     */
    @TableField(value = Fields.SORT)
    private java.lang.Integer sort;

    /**
     * 是否隐藏 0否 1是
     */
    @TableField(value = Fields.HIDE_STATUS)
    private java.lang.Integer hideStatus;

    /**
     * 权限码
     */
    @TableField(value = Fields.PERMISSION)
    private java.lang.String permission;

    /**
     * 创建时间
     */
    @TableField(value = Fields.CREATE_TIME)
    private java.lang.Long createTime;

    /**
     * 创建人
     */
    @TableField(value = Fields.CREATE_USER)
    private java.lang.String createUser;

    /**
     * 最后修改时间
     */
    @TableField(value = Fields.LAST_MODIFY_TIME)
    private java.lang.Long lastModifyTime;

    /**
     * 最后修改人
     */
    @TableField(value = Fields.LAST_MODIFY_USER)
    private java.lang.String lastModifyUser;


    public static class Fields {
        public static final String ID = "id";
        public static final String CLIENT = "client";
        public static final String TYPE = "type";
        public static final String PARENT_ID = "parent_id";
        public static final String NAME = "name";
        public static final String I18N_KEY = "i18n_key";
        public static final String ICON = "icon";
        public static final String PATH = "path";
        public static final String URL = "url";
        public static final String SORT = "sort";
        public static final String HIDE_STATUS = "hide_status";
        public static final String PERMISSION = "permission";
        public static final String CREATE_TIME = "create_time";
        public static final String CREATE_USER = "create_user";
        public static final String LAST_MODIFY_TIME = "last_modify_time";
        public static final String LAST_MODIFY_USER = "last_modify_user";
    }

}
