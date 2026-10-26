-- ----------------------------
-- 人脸考勤用户表
-- ----------------------------
-- 只存 128 维特征（512 字节），不存原始照片。
-- 100 人规模全表约 60 KB，可以直接常驻内存做 1:N 比对。
-- ----------------------------
DROP TABLE IF EXISTS `mx_face_user`;
CREATE TABLE `mx_face_user` (
  `id` varchar(32) NOT NULL COMMENT '主键',
  `name` varchar(64) NOT NULL COMMENT '姓名',
  `feature` varbinary(512) NOT NULL COMMENT '人脸特征：128维 float32 小端序，固定 512 字节',
  `feature_dim` smallint NOT NULL DEFAULT '128' COMMENT '特征维度，用于识别特征格式是否匹配当前模型',
  `model_version` varchar(64) DEFAULT NULL COMMENT '录入时的模型版本；换模型后旧特征失效，据此找出需要重录的人',
  `blur_score` float DEFAULT NULL COMMENT '录入时清晰度（拉普拉斯方差，人脸区域缩到128x128后计算）',
  `brightness` float DEFAULT NULL COMMENT '录入时平均亮度 0-255',
  `face_ratio` float DEFAULT NULL COMMENT '录入时人脸框宽度占整图宽度的比例',
  `yaw_ratio` float DEFAULT NULL COMMENT '录入时偏航比，正脸接近 0，越大说明越侧脸',
  `image_bytes` int DEFAULT NULL COMMENT '录入时原图字节数（仅记录，不存图）',
  `create_time` bigint NOT NULL DEFAULT '0' COMMENT '录入时间（毫秒时间戳）',
  `last_modify_time` bigint NOT NULL DEFAULT '0' COMMENT '最后修改时间（毫秒时间戳）',
  PRIMARY KEY (`id`),
  KEY `name_idx` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='人脸考勤用户表';
