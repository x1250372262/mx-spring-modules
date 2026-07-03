/*
 Navicat Premium Dump SQL

 Source Server         : localhost
 Source Server Type    : MySQL
 Source Server Version : 80035 (8.0.35)
 Source Host           : localhost:3306
 Source Schema         : mx_demo

 Target Server Type    : MySQL
 Target Server Version : 80035 (8.0.35)
 File Encoding         : 65001

 Date: 03/07/2026 11:17:38
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for mx_order
-- ----------------------------
DROP TABLE IF EXISTS `mx_order`;
CREATE TABLE `mx_order` (
  `id` varchar(32) COLLATE utf8mb4_general_ci NOT NULL,
  `product_id` varchar(32) COLLATE utf8mb4_general_ci NOT NULL COMMENT '产品id',
  `price` bigint NOT NULL DEFAULT '0' COMMENT '单价',
  `num` int NOT NULL DEFAULT '0' COMMENT '数量',
  `total_price` bigint NOT NULL DEFAULT '0' COMMENT '总价',
  `create_time` bigint NOT NULL DEFAULT '0' COMMENT '创建时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- ----------------------------
-- Records of mx_order
-- ----------------------------
BEGIN;
INSERT INTO `mx_order` (`id`, `product_id`, `price`, `num`, `total_price`, `create_time`) VALUES ('c821bbb5c17947d09974ce1f36384824', 'f5470d10de41472c93fe660633cd45dd', 10, 5, 50, 1783048186652);
COMMIT;

-- ----------------------------
-- Table structure for mx_product
-- ----------------------------
DROP TABLE IF EXISTS `mx_product`;
CREATE TABLE `mx_product` (
  `id` varchar(255) COLLATE utf8mb4_general_ci NOT NULL,
  `name` varchar(255) COLLATE utf8mb4_general_ci NOT NULL COMMENT '名称',
  `create_time` bigint NOT NULL DEFAULT '0' COMMENT '创建时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- ----------------------------
-- Records of mx_product
-- ----------------------------
BEGIN;
INSERT INTO `mx_product` (`id`, `name`, `create_time`) VALUES ('05cd796e831a4915bb22e1cc68822849', '手机4', 1783047032540);
INSERT INTO `mx_product` (`id`, `name`, `create_time`) VALUES ('142f456826f04633b1dfbdbeec5f62d8', '手机3', 1783047029966);
INSERT INTO `mx_product` (`id`, `name`, `create_time`) VALUES ('4f760b42bd2e4aa6ae22d175a33dfad2', '手机5', 1783047035300);
INSERT INTO `mx_product` (`id`, `name`, `create_time`) VALUES ('f5470d10de41472c93fe660633cd45dd', '测试修改1', 1);
COMMIT;

-- ----------------------------
-- Table structure for mx_security_menu
-- ----------------------------
DROP TABLE IF EXISTS `mx_security_menu`;
CREATE TABLE `mx_security_menu` (
  `id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'id',
  `client` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT 'default' COMMENT '客户端',
  `type` smallint NOT NULL DEFAULT '0' COMMENT '菜单类型;0默认 1公开 2拥有者可看',
  `parent_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '父id',
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '菜单名称',
  `i18n_key` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT 'i18nkey',
  `icon` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '图标',
  `path` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '路径',
  `url` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci COMMENT '地址',
  `sort` int NOT NULL DEFAULT '0' COMMENT '排序',
  `hide_status` smallint NOT NULL DEFAULT '0' COMMENT '是否隐藏 0否 1是',
  `permission` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '权限码',
  `create_time` bigint NOT NULL DEFAULT '0' COMMENT '创建时间',
  `create_user` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '创建人',
  `last_modify_time` bigint NOT NULL DEFAULT '0' COMMENT '最后修改时间',
  `last_modify_user` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '最后修改人',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `parent_id_idx` (`parent_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='菜单表';

-- ----------------------------
-- Records of mx_security_menu
-- ----------------------------
BEGIN;
INSERT INTO `mx_security_menu` (`id`, `client`, `type`, `parent_id`, `name`, `i18n_key`, `icon`, `path`, `url`, `sort`, `hide_status`, `permission`, `create_time`, `create_user`, `last_modify_time`, `last_modify_user`) VALUES ('1ee5152de56a4a46af358f5bd6aa4da8', 'default', 0, 'a6d980a036ed4b469f11b59e1ddda0b3', '日志管理', 'MX.MENU.SECURITY_LOG_LIST', '', '', '/security/log/list.html', 4, 0, 'SECURITY_LOG_LIST', 1782976983871, 'd25560d7b69348718f9fdbd38b175d84', 1782976983871, 'd25560d7b69348718f9fdbd38b175d84');
INSERT INTO `mx_security_menu` (`id`, `client`, `type`, `parent_id`, `name`, `i18n_key`, `icon`, `path`, `url`, `sort`, `hide_status`, `permission`, `create_time`, `create_user`, `last_modify_time`, `last_modify_user`) VALUES ('23c572bd9cc9461b8562abbd25f69483', 'default', 1, '0', '首页', 'MX.MENU.INDEX', 'mdi mdi-home', '', '/admin/page_index.html', 0, 0, '', 1782976983871, 'd25560d7b69348718f9fdbd38b175d84', 1782976983871, 'd25560d7b69348718f9fdbd38b175d84');
INSERT INTO `mx_security_menu` (`id`, `client`, `type`, `parent_id`, `name`, `i18n_key`, `icon`, `path`, `url`, `sort`, `hide_status`, `permission`, `create_time`, `create_user`, `last_modify_time`, `last_modify_user`) VALUES ('2ff3258c32b04cc3ae5b80e4fd989997', 'default', 0, 'a6d980a036ed4b469f11b59e1ddda0b3', '人员管理', 'MX.MENU.SECURITY_USER_LIST', '', '', '/security/user/list.html', 3, 0, 'SECURITY_USER_LIST', 1782976983871, 'd25560d7b69348718f9fdbd38b175d84', 1782976983871, 'd25560d7b69348718f9fdbd38b175d84');
INSERT INTO `mx_security_menu` (`id`, `client`, `type`, `parent_id`, `name`, `i18n_key`, `icon`, `path`, `url`, `sort`, `hide_status`, `permission`, `create_time`, `create_user`, `last_modify_time`, `last_modify_user`) VALUES ('641937c3815849a2bfc39ec0eb72ead9', 'default', 0, 'a6d980a036ed4b469f11b59e1ddda0b3', '角色管理', 'MX.MENU.SECURITY_ROLE_LIST', '', '', '/security/role/list.html', 2, 0, 'SECURITY_ROLE_LIST', 1782976983871, 'd25560d7b69348718f9fdbd38b175d84', 1782976983871, 'd25560d7b69348718f9fdbd38b175d84');
INSERT INTO `mx_security_menu` (`id`, `client`, `type`, `parent_id`, `name`, `i18n_key`, `icon`, `path`, `url`, `sort`, `hide_status`, `permission`, `create_time`, `create_user`, `last_modify_time`, `last_modify_user`) VALUES ('a6d980a036ed4b469f11b59e1ddda0b3', 'default', 2, '0', '安全管理', 'MX.MENU.SECURITY_MANAGER', 'mdi mdi-alarm-light', '/security', '', 100, 0, 'SECURITY_MANAGER', 1782976983871, 'd25560d7b69348718f9fdbd38b175d84', 1782976983871, 'd25560d7b69348718f9fdbd38b175d84');
INSERT INTO `mx_security_menu` (`id`, `client`, `type`, `parent_id`, `name`, `i18n_key`, `icon`, `path`, `url`, `sort`, `hide_status`, `permission`, `create_time`, `create_user`, `last_modify_time`, `last_modify_user`) VALUES ('df65bc11d9f84bdbbaf58397ff5f53ad', 'default', 0, 'a6d980a036ed4b469f11b59e1ddda0b3', '菜单管理', 'MX.MENU.SECURITY_MENU_LIST', '', '', '/security/menu/list.html', 1, 0, 'SECURITY_MENU_LIST', 1782976983871, 'd25560d7b69348718f9fdbd38b175d84', 1782976983871, 'd25560d7b69348718f9fdbd38b175d84');
COMMIT;

-- ----------------------------
-- Table structure for mx_security_operation_log
-- ----------------------------
DROP TABLE IF EXISTS `mx_security_operation_log`;
CREATE TABLE `mx_security_operation_log` (
  `id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'id',
  `resource_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '资源id 默认和客户端一致',
  `client` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '客户端',
  `title` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '标题',
  `type` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '类型具体看配置',
  `type_name` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '类型名称',
  `user_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '操作人',
  `user_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '操作人名称',
  `create_time` bigint NOT NULL DEFAULT '0' COMMENT '创建时间',
  `request_url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '请求路径',
  `request_param` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci COMMENT '请求参数',
  `return_code` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '返回错误码',
  `return_message` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '返回错误信息',
  `return_result` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '返回结果',
  `class_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '类名称',
  `method_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '方法名',
  `ip` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'ip地址',
  `location` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '位置',
  `os` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '操作系统',
  `browser` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '浏览器',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='操作日志表';

-- ----------------------------
-- Records of mx_security_operation_log
-- ----------------------------
BEGIN;
COMMIT;

-- ----------------------------
-- Table structure for mx_security_permission
-- ----------------------------
DROP TABLE IF EXISTS `mx_security_permission`;
CREATE TABLE `mx_security_permission` (
  `id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'id',
  `client` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '客户端',
  `group_name` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '权限组名称',
  `group_i18n_key` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '组名称i18nkey',
  `permission_name` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '权限名称',
  `permission_i18n_key` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '权限名i18nkey',
  `permission_code` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '权限码',
  `create_user` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '创建人',
  `create_time` bigint NOT NULL DEFAULT '0' COMMENT '创建时间',
  `last_modify_user` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '最后更新人',
  `last_modify_time` bigint NOT NULL DEFAULT '0' COMMENT '最后更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='权限表';

-- ----------------------------
-- Records of mx_security_permission
-- ----------------------------
BEGIN;
INSERT INTO `mx_security_permission` (`id`, `client`, `group_name`, `group_i18n_key`, `permission_name`, `permission_i18n_key`, `permission_code`, `create_user`, `create_time`, `last_modify_user`, `last_modify_time`) VALUES ('02720ad8b83443a99b79eebe10e1810e', 'default', '菜单管理', 'MX.GROUP.SECURITY_MENU', '添加菜单', 'MX.PERMISSION.SECURITY_MENU_CREATE', 'SECURITY_MENU_CREATE', 'd25560d7b69348718f9fdbd38b175d84', 1782976983871, 'd25560d7b69348718f9fdbd38b175d84', 1782976983871);
INSERT INTO `mx_security_permission` (`id`, `client`, `group_name`, `group_i18n_key`, `permission_name`, `permission_i18n_key`, `permission_code`, `create_user`, `create_time`, `last_modify_user`, `last_modify_time`) VALUES ('0fdb8f93b4d848f8a4a61802227987b4', 'default', '人员管理', 'MX.GROUP.SECURITY_USER', '人员列表', 'MX.PERMISSION.SECURITY_USER_LIST', 'SECURITY_USER_LIST', 'd25560d7b69348718f9fdbd38b175d84', 1782976983871, 'd25560d7b69348718f9fdbd38b175d84', 1782976983871);
INSERT INTO `mx_security_permission` (`id`, `client`, `group_name`, `group_i18n_key`, `permission_name`, `permission_i18n_key`, `permission_code`, `create_user`, `create_time`, `last_modify_user`, `last_modify_time`) VALUES ('121c7ba3c8504bd6904113dfa4f0ba70', 'default', '日志管理', 'MX.GROUP.SECURITY_LOG', '删除日志', 'MX.PERMISSION.SECURITY_LOG_DELETE', 'SECURITY_LOG_DELETE', 'd25560d7b69348718f9fdbd38b175d84', 1782976983871, 'd25560d7b69348718f9fdbd38b175d84', 1782976983871);
INSERT INTO `mx_security_permission` (`id`, `client`, `group_name`, `group_i18n_key`, `permission_name`, `permission_i18n_key`, `permission_code`, `create_user`, `create_time`, `last_modify_user`, `last_modify_time`) VALUES ('170763156ec04561bfd7336a5569037f', 'default', '人员管理', 'MX.GROUP.SECURITY_USER', '人员详情', 'MX.PERMISSION.SECURITY_USER_DETAIL', 'SECURITY_USER_DETAIL', 'd25560d7b69348718f9fdbd38b175d84', 1782976983871, 'd25560d7b69348718f9fdbd38b175d84', 1782976983871);
INSERT INTO `mx_security_permission` (`id`, `client`, `group_name`, `group_i18n_key`, `permission_name`, `permission_i18n_key`, `permission_code`, `create_user`, `create_time`, `last_modify_user`, `last_modify_time`) VALUES ('2af18e0e325742f5b866d0b37144930e', 'default', '人员管理', 'MX.GROUP.SECURITY_USER', '人员角色列表', 'MX.PERMISSION.SECURITY_USER_ROLE_LIST', 'SECURITY_USER_ROLE_LIST', 'd25560d7b69348718f9fdbd38b175d84', 1782976983871, 'd25560d7b69348718f9fdbd38b175d84', 1782976983871);
INSERT INTO `mx_security_permission` (`id`, `client`, `group_name`, `group_i18n_key`, `permission_name`, `permission_i18n_key`, `permission_code`, `create_user`, `create_time`, `last_modify_user`, `last_modify_time`) VALUES ('31e2ee1ab2e54a24b3b52c6429cc231a', 'default', '安全管理', 'MX.GROUP.SECURITY_MANAGER', '安全管理', 'MX.PERMISSION.SECURITY_MANAGER', 'SECURITY_MANAGER', 'd25560d7b69348718f9fdbd38b175d84', 1782976983871, 'd25560d7b69348718f9fdbd38b175d84', 1782976983871);
INSERT INTO `mx_security_permission` (`id`, `client`, `group_name`, `group_i18n_key`, `permission_name`, `permission_i18n_key`, `permission_code`, `create_user`, `create_time`, `last_modify_user`, `last_modify_time`) VALUES ('322964f2e39e4ff9b2cf6b184086cec3', 'default', '人员管理', 'MX.GROUP.SECURITY_USER', '添加人员', 'MX.PERMISSION.SECURITY_USER_CREATE', 'SECURITY_USER_CREATE', 'd25560d7b69348718f9fdbd38b175d84', 1782976983871, 'd25560d7b69348718f9fdbd38b175d84', 1782976983871);
INSERT INTO `mx_security_permission` (`id`, `client`, `group_name`, `group_i18n_key`, `permission_name`, `permission_i18n_key`, `permission_code`, `create_user`, `create_time`, `last_modify_user`, `last_modify_time`) VALUES ('36193fa6d2bf4542971606a359a215c1', 'default', '人员管理', 'MX.GROUP.SECURITY_USER', '删除人员角色', 'MX.PERMISSION.SECURITY_USER_ROLE_DELETE', 'SECURITY_USER_ROLE_DELETE', 'd25560d7b69348718f9fdbd38b175d84', 1782976983871, 'd25560d7b69348718f9fdbd38b175d84', 1782976983871);
INSERT INTO `mx_security_permission` (`id`, `client`, `group_name`, `group_i18n_key`, `permission_name`, `permission_i18n_key`, `permission_code`, `create_user`, `create_time`, `last_modify_user`, `last_modify_time`) VALUES ('4349f6e1e4534ecf8c947ce5b4058e46', 'default', '人员管理', 'MX.GROUP.SECURITY_USER', '添加人员角色', 'MX.PERMISSION.SECURITY_USER_ROLE_CREATE', 'SECURITY_USER_ROLE_CREATE', 'd25560d7b69348718f9fdbd38b175d84', 1782976983871, 'd25560d7b69348718f9fdbd38b175d84', 1782976983871);
INSERT INTO `mx_security_permission` (`id`, `client`, `group_name`, `group_i18n_key`, `permission_name`, `permission_i18n_key`, `permission_code`, `create_user`, `create_time`, `last_modify_user`, `last_modify_time`) VALUES ('6adef9dffb744d87ba8eac00ab0ac268', 'default', '日志管理', 'MX.GROUP.SECURITY_LOG', '日志详情', 'MX.PERMISSION.SECURITY_LOG_DETAIL', 'SECURITY_LOG_DETAIL', 'd25560d7b69348718f9fdbd38b175d84', 1782976983871, 'd25560d7b69348718f9fdbd38b175d84', 1782976983871);
INSERT INTO `mx_security_permission` (`id`, `client`, `group_name`, `group_i18n_key`, `permission_name`, `permission_i18n_key`, `permission_code`, `create_user`, `create_time`, `last_modify_user`, `last_modify_time`) VALUES ('6c189ef0062c4f4eb330a9f4db0d22a6', 'default', '角色管理', 'MX.GROUP.SECURITY_ROLE', '删除角色', 'MX.PERMISSION.SECURITY_ROLE_DELETE', 'SECURITY_ROLE_DELETE', 'd25560d7b69348718f9fdbd38b175d84', 1782976983871, 'd25560d7b69348718f9fdbd38b175d84', 1782976983871);
INSERT INTO `mx_security_permission` (`id`, `client`, `group_name`, `group_i18n_key`, `permission_name`, `permission_i18n_key`, `permission_code`, `create_user`, `create_time`, `last_modify_user`, `last_modify_time`) VALUES ('86005c1b6fae4b3694bea233adcb7d1c', 'default', '菜单管理', 'MX.GROUP.SECURITY_MENU', '删除菜单', 'MX.PERMISSION.SECURITY_MENU_DELETE', 'SECURITY_MENU_DELETE', 'd25560d7b69348718f9fdbd38b175d84', 1782976983871, 'd25560d7b69348718f9fdbd38b175d84', 1782976983871);
INSERT INTO `mx_security_permission` (`id`, `client`, `group_name`, `group_i18n_key`, `permission_name`, `permission_i18n_key`, `permission_code`, `create_user`, `create_time`, `last_modify_user`, `last_modify_time`) VALUES ('8e6a8c535df4418fadb702749b19a73f', 'default', '菜单管理', 'MX.GROUP.SECURITY_MENU', '修改菜单', 'MX.PERMISSION.SECURITY_MENU_UPDATE', 'SECURITY_MENU_UPDATE', 'd25560d7b69348718f9fdbd38b175d84', 1782976983871, 'd25560d7b69348718f9fdbd38b175d84', 1782976983871);
INSERT INTO `mx_security_permission` (`id`, `client`, `group_name`, `group_i18n_key`, `permission_name`, `permission_i18n_key`, `permission_code`, `create_user`, `create_time`, `last_modify_user`, `last_modify_time`) VALUES ('97c1b407195748439adad4716b311387', 'default', '日志管理', 'MX.GROUP.SECURITY_LOG', '日志列表', 'MX.PERMISSION.SECURITY_LOG_LIST', 'SECURITY_LOG_LIST', 'd25560d7b69348718f9fdbd38b175d84', 1782976983871, 'd25560d7b69348718f9fdbd38b175d84', 1782976983871);
INSERT INTO `mx_security_permission` (`id`, `client`, `group_name`, `group_i18n_key`, `permission_name`, `permission_i18n_key`, `permission_code`, `create_user`, `create_time`, `last_modify_user`, `last_modify_time`) VALUES ('a17b28f0460f49c984e062b4fd015cc4', 'default', '人员管理', 'MX.GROUP.SECURITY_USER', '重置人员密码', 'MX.PERMISSION.SECURITY_USER_RESET_PASSWORD', 'SECURITY_USER_RESET_PASSWORD', 'd25560d7b69348718f9fdbd38b175d84', 1782976983871, 'd25560d7b69348718f9fdbd38b175d84', 1782976983871);
INSERT INTO `mx_security_permission` (`id`, `client`, `group_name`, `group_i18n_key`, `permission_name`, `permission_i18n_key`, `permission_code`, `create_user`, `create_time`, `last_modify_user`, `last_modify_time`) VALUES ('b90ba62b1b794e9194a12cb17e66215e', 'default', '菜单管理', 'MX.GROUP.SECURITY_MENU', '菜单列表', 'MX.PERMISSION.SECURITY_MENU_LIST', 'SECURITY_MENU_LIST', 'd25560d7b69348718f9fdbd38b175d84', 1782976983871, 'd25560d7b69348718f9fdbd38b175d84', 1782976983871);
INSERT INTO `mx_security_permission` (`id`, `client`, `group_name`, `group_i18n_key`, `permission_name`, `permission_i18n_key`, `permission_code`, `create_user`, `create_time`, `last_modify_user`, `last_modify_time`) VALUES ('ba2dc3e3479e42b0be79383b6c9292b6', 'default', '人员管理', 'MX.GROUP.SECURITY_USER', '解除人员冻结', 'MX.PERMISSION.SECURITY_USER_UNLOCK', 'SECURITY_USER_UNLOCK', 'd25560d7b69348718f9fdbd38b175d84', 1782976983871, 'd25560d7b69348718f9fdbd38b175d84', 1782976983871);
INSERT INTO `mx_security_permission` (`id`, `client`, `group_name`, `group_i18n_key`, `permission_name`, `permission_i18n_key`, `permission_code`, `create_user`, `create_time`, `last_modify_user`, `last_modify_time`) VALUES ('c694c26cc9754478a0768fad2b295191', 'default', '角色管理', 'MX.GROUP.SECURITY_ROLE', '角色详情', 'MX.PERMISSION.SECURITY_ROLE_DETAIL', 'SECURITY_ROLE_DETAIL', 'd25560d7b69348718f9fdbd38b175d84', 1782976983871, 'd25560d7b69348718f9fdbd38b175d84', 1782976983871);
INSERT INTO `mx_security_permission` (`id`, `client`, `group_name`, `group_i18n_key`, `permission_name`, `permission_i18n_key`, `permission_code`, `create_user`, `create_time`, `last_modify_user`, `last_modify_time`) VALUES ('c79bf906511e4dd1bbe3dbf277564204', 'default', '角色管理', 'MX.GROUP.SECURITY_ROLE', '修改角色', 'MX.PERMISSION.SECURITY_ROLE_UPDATE', 'SECURITY_ROLE_UPDATE', 'd25560d7b69348718f9fdbd38b175d84', 1782976983871, 'd25560d7b69348718f9fdbd38b175d84', 1782976983871);
INSERT INTO `mx_security_permission` (`id`, `client`, `group_name`, `group_i18n_key`, `permission_name`, `permission_i18n_key`, `permission_code`, `create_user`, `create_time`, `last_modify_user`, `last_modify_time`) VALUES ('c8147d4bb4124e2b9539592be7e4e1d0', 'default', '角色管理', 'MX.GROUP.SECURITY_ROLE', '角色授权', 'MX.PERMISSION.SECURITY_ROLE_PERMISSION_BIND', 'SECURITY_ROLE_PERMISSION_BIND', 'd25560d7b69348718f9fdbd38b175d84', 1782976983871, 'd25560d7b69348718f9fdbd38b175d84', 1782976983871);
INSERT INTO `mx_security_permission` (`id`, `client`, `group_name`, `group_i18n_key`, `permission_name`, `permission_i18n_key`, `permission_code`, `create_user`, `create_time`, `last_modify_user`, `last_modify_time`) VALUES ('ca5d435196054597b5bcd23edff2bd4d', 'default', '角色管理', 'MX.GROUP.SECURITY_ROLE', '角色权限列表', 'MX.PERMISSION.SECURITY_ROLE_PERMISSION_LIST', 'SECURITY_ROLE_PERMISSION_LIST', 'd25560d7b69348718f9fdbd38b175d84', 1782976983871, 'd25560d7b69348718f9fdbd38b175d84', 1782976983871);
INSERT INTO `mx_security_permission` (`id`, `client`, `group_name`, `group_i18n_key`, `permission_name`, `permission_i18n_key`, `permission_code`, `create_user`, `create_time`, `last_modify_user`, `last_modify_time`) VALUES ('da56facfda0f46c8a0314da09ae369d7', 'default', '人员管理', 'MX.GROUP.SECURITY_USER', '修改人员状态', 'MX.PERMISSION.SECURITY_USER_UPDATE_STATUS', 'SECURITY_USER_UPDATE_STATUS', 'd25560d7b69348718f9fdbd38b175d84', 1782976983871, 'd25560d7b69348718f9fdbd38b175d84', 1782976983871);
INSERT INTO `mx_security_permission` (`id`, `client`, `group_name`, `group_i18n_key`, `permission_name`, `permission_i18n_key`, `permission_code`, `create_user`, `create_time`, `last_modify_user`, `last_modify_time`) VALUES ('ddaf2a811b614ceda94b905bedb5fe95', 'default', '角色管理', 'MX.GROUP.SECURITY_ROLE', '添加角色', 'MX.PERMISSION.SECURITY_ROLE_CREATE', 'SECURITY_ROLE_CREATE', 'd25560d7b69348718f9fdbd38b175d84', 1782976983871, 'd25560d7b69348718f9fdbd38b175d84', 1782976983871);
INSERT INTO `mx_security_permission` (`id`, `client`, `group_name`, `group_i18n_key`, `permission_name`, `permission_i18n_key`, `permission_code`, `create_user`, `create_time`, `last_modify_user`, `last_modify_time`) VALUES ('f62af44d4b1e46ec9a3a45506e011762', 'default', '角色管理', 'MX.GROUP.SECURITY_ROLE', '角色列表', 'MX.PERMISSION.SECURITY_ROLE_LIST', 'SECURITY_ROLE_LIST', 'd25560d7b69348718f9fdbd38b175d84', 1782976983871, 'd25560d7b69348718f9fdbd38b175d84', 1782976983871);
INSERT INTO `mx_security_permission` (`id`, `client`, `group_name`, `group_i18n_key`, `permission_name`, `permission_i18n_key`, `permission_code`, `create_user`, `create_time`, `last_modify_user`, `last_modify_time`) VALUES ('fc588a5cd4c44ea98c0810efe3197d1f', 'default', '菜单管理', 'MX.GROUP.SECURITY_MENU', '菜单详情', 'MX.PERMISSION.SECURITY_MENU_DETAIL', 'SECURITY_MENU_DETAIL', 'd25560d7b69348718f9fdbd38b175d84', 1782976983871, 'd25560d7b69348718f9fdbd38b175d84', 1782976983871);
COMMIT;

-- ----------------------------
-- Table structure for mx_security_role
-- ----------------------------
DROP TABLE IF EXISTS `mx_security_role`;
CREATE TABLE `mx_security_role` (
  `id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'id',
  `resource_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '资源id 默认和客户端一致',
  `client` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '客户端',
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '名称',
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '备注',
  `create_user` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '创建人',
  `create_time` bigint NOT NULL DEFAULT '0' COMMENT '创建时间',
  `last_modify_user` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '最后更新人',
  `last_modify_time` bigint NOT NULL DEFAULT '0' COMMENT '最后更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='角色表';

-- ----------------------------
-- Records of mx_security_role
-- ----------------------------
BEGIN;
COMMIT;

-- ----------------------------
-- Table structure for mx_security_role_permission
-- ----------------------------
DROP TABLE IF EXISTS `mx_security_role_permission`;
CREATE TABLE `mx_security_role_permission` (
  `id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'id',
  `client` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '客户端',
  `role_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '角色id',
  `permisson_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '权限id',
  `create_time` bigint NOT NULL DEFAULT '0' COMMENT '创建时间',
  `group_name` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '权限组名称',
  `permission_name` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '权限名称',
  `permission_code` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '权限码',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `permission_id_idx` (`permisson_id`) USING BTREE,
  KEY `role_id_idx` (`role_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='角色权限表';

-- ----------------------------
-- Records of mx_security_role_permission
-- ----------------------------
BEGIN;
COMMIT;

-- ----------------------------
-- Table structure for mx_security_user
-- ----------------------------
DROP TABLE IF EXISTS `mx_security_user`;
CREATE TABLE `mx_security_user` (
  `id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'id',
  `resource_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '资源id 默认和客户端一致',
  `client` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '客户端',
  `user_name` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '用户名',
  `real_name` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '真实姓名',
  `photo_uri` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci COMMENT '头像',
  `password` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '密码',
  `mobile` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '手机号',
  `gender` smallint DEFAULT '0' COMMENT '性别',
  `create_user` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '创建人',
  `create_time` bigint NOT NULL DEFAULT '0' COMMENT '创建时间',
  `last_modify_time` bigint NOT NULL DEFAULT '0' COMMENT '最后修改时间',
  `last_modify_user` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '最后修改人',
  `salt` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '密码加密字符串',
  `disable_status` smallint NOT NULL DEFAULT '0' COMMENT '禁用状态',
  `founder` smallint NOT NULL DEFAULT '0' COMMENT '是否是总管理员',
  `login_error_count` int DEFAULT '0' COMMENT '登录错误次数',
  `login_lock_status` smallint DEFAULT '0' COMMENT '锁定状态',
  `login_lock_start_time` bigint DEFAULT '0' COMMENT '锁定开始时间',
  `login_lock_end_time` bigint DEFAULT '0' COMMENT '锁定结束时间',
  `login_time` bigint DEFAULT NULL COMMENT '登录时间',
  `login_ip` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '登录ip',
  `default_password_status` smallint NOT NULL DEFAULT '0' COMMENT '默认密码修改状态 0未修改 1已修改',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='管理员表';

-- ----------------------------
-- Records of mx_security_user
-- ----------------------------
BEGIN;
INSERT INTO `mx_security_user` (`id`, `resource_id`, `client`, `user_name`, `real_name`, `photo_uri`, `password`, `mobile`, `gender`, `create_user`, `create_time`, `last_modify_time`, `last_modify_user`, `salt`, `disable_status`, `founder`, `login_error_count`, `login_lock_status`, `login_lock_start_time`, `login_lock_end_time`, `login_time`, `login_ip`, `default_password_status`) VALUES ('d25560d7b69348718f9fdbd38b175d84', 'default', 'default', 'admin', '管理员', '', 'af2486618b1ed356efd2d89cd77cbcc7', '13111111111', 1, 'd25560d7b69348718f9fdbd38b175d84', 1782976983871, 1782976983871, 'd25560d7b69348718f9fdbd38b175d84', 'I0vX9m', 0, 1, 0, 0, 0, 0, NULL, NULL, 0);
COMMIT;

-- ----------------------------
-- Table structure for mx_security_user_role
-- ----------------------------
DROP TABLE IF EXISTS `mx_security_user_role`;
CREATE TABLE `mx_security_user_role` (
  `id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'id',
  `client` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '客户端',
  `user_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '管理员id',
  `role_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '角色id',
  `create_user` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '创建人',
  `create_time` bigint NOT NULL DEFAULT '0' COMMENT '创建时间',
  `last_modify_user` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '最后更新人',
  `last_modify_time` bigint NOT NULL DEFAULT '0' COMMENT '最后更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `admin_id_idx` (`user_id`) USING BTREE,
  KEY `role_id_idx` (`role_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='管理员角色表';

-- ----------------------------
-- Records of mx_security_user_role
-- ----------------------------
BEGIN;
COMMIT;

SET FOREIGN_KEY_CHECKS = 1;
