// IAuthService.java
package com.bus_safety_management.service;

import com.bus_safety_management.dto.user.LoginRequestDTO;
import com.bus_safety_management.dto.user.ResetPasswordDTO;
import com.bus_safety_management.dto.user.UpdatePersonalDTO;
import com.bus_safety_management.pojo.SysUser;

public interface IAuthService {
    SysUser login(LoginRequestDTO dto);
    void resetPassword(ResetPasswordDTO dto);
    public SysUser updatePersonalInfo(String currentUserId, UpdatePersonalDTO dto);
    String getTeamIdByUserId(String userId);
}