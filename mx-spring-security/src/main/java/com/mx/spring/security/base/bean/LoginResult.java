package com.mx.spring.security.base.bean;

import com.mx.spring.security.base.vo.SecurityMenuNavVO;
import com.mx.spring.security.base.vo.SecurityUserVO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 登录结果
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginResult implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    public String tokenName;

    public String tokenValue;

    public Boolean isLogin;

    public Object loginId;

    public String loginType;

    public long tokenTimeout;

    public long sessionTimeout;

    public long tokenSessionTimeout;

    public long tokenActivityTimeout;

    public String loginDevice;

    public String tag;

    private Integer defaultPasswordStatus;

    private Map<String, Object> attrs = new HashMap<>();

    private List<SecurityMenuNavVO> navList;

    private SecurityUserVO userInfo;

    private List<String> permissionList;

}
