// AuthServiceImpl.java
package com.bus_safety_management.service.impl;

import com.bus_safety_management.dto.user.LoginRequestDTO;
import com.bus_safety_management.dto.user.ResetPasswordDTO;
import com.bus_safety_management.dto.user.UpdatePersonalDTO;
import com.bus_safety_management.pojo.SysUser;
import com.bus_safety_management.repository.CaptainRepository;
import com.bus_safety_management.repository.SysUserRepository;
import com.bus_safety_management.service.IAuthService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.security.access.AccessDeniedException;


@Service
public class AuthServiceImpl implements IAuthService {

    @Autowired
    private SysUserRepository sysUserRepository;

    @Autowired
    private CaptainRepository captainRepository;

    @Override
    public SysUser login(LoginRequestDTO dto) {
        SysUser user = sysUserRepository.findByUserIdAndPassword(dto.getUserId(), dto.getPassword())
                .orElseThrow(() -> new IllegalArgumentException("用户不存在或密码错误"));
        return user;
    }

    @Override
    public void resetPassword(ResetPasswordDTO dto) {
        SysUser user = sysUserRepository.findById(dto.getTargetUserId())
                .orElseThrow(() -> new IllegalArgumentException("目标用户不存在"));
        user.setPassword(dto.getNewPassword());
        sysUserRepository.save(user);
    }

    @Override
    public SysUser updatePersonalInfo(String currentUserId, UpdatePersonalDTO dto) {

        // DTO 中的 @NotBlank 已经校验了密码非空，这里不再重复校验，但为了健壮性保留查找逻辑。

        // 1. 根据 Token 中获取的 ID 查找用户 (SELECT)
        SysUser user = sysUserRepository.findById(currentUserId)
                .orElseThrow(() -> new IllegalArgumentException("用户不存在或登录状态异常。"));

        // 2. 旧密码校验
        if (!dto.getOldPassword().equals(user.getPassword())) {
            // 抛出 SecurityException 表示认证失败/权限问题（针对旧密码）
            throw new SecurityException("旧密码不正确，请重新输入。");
        }

        // 3. 更新新密码
        user.setPassword(dto.getNewPassword());

        // 4. 提交更新 (UPDATE)
        return sysUserRepository.save(user);
    }

    // AuthServiceImpl.java 实现中
    @Override
    public String getTeamIdByUserId(String userId) {
        return captainRepository.findTeamIdByCaptainId(userId)
                .orElseThrow(() -> new AccessDeniedException("用户身份信息异常或未关联车队"));
    }
}