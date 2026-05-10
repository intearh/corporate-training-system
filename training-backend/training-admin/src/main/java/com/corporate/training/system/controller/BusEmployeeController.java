package com.corporate.training.system.controller;

import java.util.Objects;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.corporate.training.common.annotation.Anonymous;
import com.corporate.training.common.annotation.Log;
import com.corporate.training.common.core.controller.BaseController;
import com.corporate.training.common.core.domain.AjaxResult;
import com.corporate.training.common.core.domain.entity.SysUser;
import com.corporate.training.common.core.domain.model.LoginUser;
import com.corporate.training.common.enums.BusinessType;
import com.corporate.training.common.utils.SecurityUtils;
import com.corporate.training.common.utils.StringUtils;
import com.corporate.training.framework.web.service.TokenService;
import com.corporate.training.system.service.ISysConfigService;
import com.corporate.training.system.service.ISysUserService;

/**
 * Employee portal user controller.
 */
@Validated
@RestController
@RequestMapping("/system/employee")
public class BusEmployeeController extends BaseController
{
    @Autowired
    private ISysUserService userService;

    @Autowired
    private ISysConfigService configService;

    @Autowired
    private TokenService tokenService;

    /**
     * Employee self-service registration.
     */
    @Anonymous
    @Log(title = "员工注册", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult register(@Validated @RequestBody EmployeeRegisterBody body)
    {
        if (!"true".equals(configService.selectConfigByKey("sys.account.registerUser")))
        {
            return error("当前系统没有开启注册功能！");
        }

        SysUser user = new SysUser();
        user.setUserName(body.getUsername());
        user.setNickName(body.getRealName());
        user.setPhonenumber(body.getPhone());
        user.setRemark(buildRemark(body.getCollege(), body.getMajor()));
        user.setStatus("0");
        user.setCreateBy(body.getUsername());
        user.setPassword(SecurityUtils.encryptPassword(body.getPassword()));

        if (!userService.checkUserNameUnique(user))
        {
            return error("注册失败，登录账号已存在");
        }
        if (StringUtils.isNotEmpty(user.getPhonenumber()) && !userService.checkPhoneUnique(user))
        {
            return error("注册失败，手机号已存在");
        }

        return toAjax(userService.insertUser(user));
    }

    /**
     * Query current employee profile.
     */
    @GetMapping("/{userId}")
    public AjaxResult getInfo(@PathVariable("userId") Long userId)
    {
        if (!Objects.equals(userId, getUserId()))
        {
            return error("只能查询当前登录员工资料");
        }

        SysUser user = userService.selectUserById(userId);
        if (StringUtils.isNull(user))
        {
            return error("当前员工不存在");
        }

        return success(buildProfile(user));
    }

    /**
     * Update current employee profile.
     */
    @Log(title = "员工资料", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult updateProfile(@Validated @RequestBody EmployeeUpdateBody body)
    {
        Long currentUserId = getUserId();
        Long requestUserId = body.resolveUserId();
        if (!Objects.equals(requestUserId, currentUserId))
        {
            return error("只能修改当前登录员工资料");
        }

        SysUser currentUser = userService.selectUserById(currentUserId);
        if (StringUtils.isNull(currentUser))
        {
            return error("当前员工不存在");
        }

        boolean changed = false;
        if (StringUtils.isNotBlank(body.resolveRealName()))
        {
            currentUser.setNickName(body.resolveRealName());
            changed = true;
        }
        if (StringUtils.isNotBlank(body.resolvePhone()))
        {
            currentUser.setPhonenumber(body.resolvePhone());
            changed = true;
        }
        if (StringUtils.isNotBlank(body.getAvatar()))
        {
            currentUser.setAvatar(body.getAvatar());
            changed = true;
        }
        if (StringUtils.isNotBlank(body.getPassword()))
        {
            currentUser.setPassword(SecurityUtils.encryptPassword(body.getPassword()));
            changed = true;
        }

        if (!changed)
        {
            return error("未提供可修改的员工资料字段");
        }

        if (StringUtils.isNotEmpty(currentUser.getPhonenumber()) && !userService.checkPhoneUnique(currentUser))
        {
            return error("修改失败，手机号已存在");
        }

        currentUser.setUpdateBy(getUsername());
        if (userService.updateUserProfile(currentUser) <= 0)
        {
            return error("修改员工资料异常，请稍后重试");
        }

        refreshLoginUser(currentUser);
        return success(buildProfile(currentUser));
    }

    private EmployeeProfileVO buildProfile(SysUser user)
    {
        EmployeeProfileVO profile = new EmployeeProfileVO();
        profile.setUserId(user.getUserId());
        profile.setUserName(user.getUserName());
        profile.setNickName(user.getNickName());
        profile.setPhonenumber(user.getPhonenumber());
        profile.setAvatar(user.getAvatar());
        return profile;
    }

    private String buildRemark(String college, String major)
    {
        return "department=" + StringUtils.trim(college) + "; post=" + StringUtils.trim(major);
    }

    private void refreshLoginUser(SysUser user)
    {
        LoginUser loginUser = getLoginUser();
        loginUser.setUser(user);
        loginUser.setUserId(user.getUserId());
        loginUser.setDeptId(user.getDeptId());
        tokenService.setLoginUser(loginUser);
    }

    public static class EmployeeRegisterBody
    {
        @NotBlank(message = "登录账号不能为空")
        @Size(max = 30, message = "登录账号长度不能超过30个字符")
        private String username;

        @NotBlank(message = "密码不能为空")
        @Size(max = 100, message = "密码长度不能超过100个字符")
        private String password;

        @NotBlank(message = "姓名不能为空")
        @Size(max = 30, message = "姓名长度不能超过30个字符")
        private String realName;

        @NotBlank(message = "手机号不能为空")
        @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
        private String phone;

        @NotBlank(message = "所属部门不能为空")
        @Size(max = 100, message = "所属部门长度不能超过100个字符")
        private String college;

        @NotBlank(message = "岗位名称不能为空")
        @Size(max = 100, message = "岗位名称长度不能超过100个字符")
        private String major;

        public String getUsername()
        {
            return username;
        }

        public void setUsername(String username)
        {
            this.username = username;
        }

        public String getPassword()
        {
            return password;
        }

        public void setPassword(String password)
        {
            this.password = password;
        }

        public String getRealName()
        {
            return realName;
        }

        public void setRealName(String realName)
        {
            this.realName = realName;
        }

        public String getPhone()
        {
            return phone;
        }

        public void setPhone(String phone)
        {
            this.phone = phone;
        }

        public String getCollege()
        {
            return college;
        }

        public void setCollege(String college)
        {
            this.college = college;
        }

        public String getMajor()
        {
            return major;
        }

        public void setMajor(String major)
        {
            this.major = major;
        }
    }

    public static class EmployeeUpdateBody
    {
        private Long id;

        private Long userId;

        @Size(max = 30, message = "姓名长度不能超过30个字符")
        private String realName;

        @Size(max = 30, message = "姓名长度不能超过30个字符")
        private String nickName;

        @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
        private String phone;

        @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
        private String phonenumber;

        @Size(max = 255, message = "头像地址长度不能超过255个字符")
        private String avatar;

        @Size(max = 100, message = "密码长度不能超过100个字符")
        private String password;

        @NotNull(message = "用户ID不能为空")
        public Long resolveUserId()
        {
            return StringUtils.isNotNull(userId) ? userId : id;
        }

        public String resolveRealName()
        {
            return StringUtils.isNotBlank(realName) ? realName : nickName;
        }

        public String resolvePhone()
        {
            return StringUtils.isNotBlank(phone) ? phone : phonenumber;
        }

        public Long getId()
        {
            return id;
        }

        public void setId(Long id)
        {
            this.id = id;
        }

        public Long getUserId()
        {
            return userId;
        }

        public void setUserId(Long userId)
        {
            this.userId = userId;
        }

        public String getRealName()
        {
            return realName;
        }

        public void setRealName(String realName)
        {
            this.realName = realName;
        }

        public String getNickName()
        {
            return nickName;
        }

        public void setNickName(String nickName)
        {
            this.nickName = nickName;
        }

        public String getPhone()
        {
            return phone;
        }

        public void setPhone(String phone)
        {
            this.phone = phone;
        }

        public String getPhonenumber()
        {
            return phonenumber;
        }

        public void setPhonenumber(String phonenumber)
        {
            this.phonenumber = phonenumber;
        }

        public String getAvatar()
        {
            return avatar;
        }

        public void setAvatar(String avatar)
        {
            this.avatar = avatar;
        }

        public String getPassword()
        {
            return password;
        }

        public void setPassword(String password)
        {
            this.password = password;
        }
    }

    public static class EmployeeProfileVO
    {
        private Long userId;

        private String userName;

        private String nickName;

        private String phonenumber;

        private String avatar;

        public Long getUserId()
        {
            return userId;
        }

        public void setUserId(Long userId)
        {
            this.userId = userId;
        }

        public String getUserName()
        {
            return userName;
        }

        public void setUserName(String userName)
        {
            this.userName = userName;
        }

        public String getNickName()
        {
            return nickName;
        }

        public void setNickName(String nickName)
        {
            this.nickName = nickName;
        }

        public String getPhonenumber()
        {
            return phonenumber;
        }

        public void setPhonenumber(String phonenumber)
        {
            this.phonenumber = phonenumber;
        }

        public String getAvatar()
        {
            return avatar;
        }

        public void setAvatar(String avatar)
        {
            this.avatar = avatar;
        }
    }
}
