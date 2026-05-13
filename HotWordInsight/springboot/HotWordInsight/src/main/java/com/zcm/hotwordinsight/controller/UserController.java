package com.zcm.hotwordinsight.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.zcm.hotwordinsight.dto.LogQueryDTO;
import com.zcm.hotwordinsight.entity.ChangePasswordParams;
import com.zcm.hotwordinsight.entity.PreprocessLog;
import com.zcm.hotwordinsight.entity.User;
import com.zcm.hotwordinsight.exception.BussinessException;
import com.zcm.hotwordinsight.response.R;
import com.zcm.hotwordinsight.response.ResponseCode;
import com.zcm.hotwordinsight.service.PreprocessService;
import com.zcm.hotwordinsight.service.UserService;
import com.zcm.hotwordinsight.util.CaptchaCache;
import com.zcm.hotwordinsight.vo.PageResult;
import io.micrometer.common.util.StringUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

/**
 * Created with IntelliJ IDEA.
 *
 * @author： ZhangChenMing
 * @date： 周三 2026-3-18
 * @description：
 * @modifiedBy：
 * @version:
 */
@Slf4j
@RestController
@CrossOrigin
@Tag(name = "用户管理")
public class UserController {
    
    @Resource
    private UserService userService;

    @Resource
    private CaptchaCache captchaCache;

    @Resource
    private PreprocessService preprocessService;

    @Operation(summary = "添加用户相关信息")
    @PostMapping("/admin/add")
    @SaCheckLogin
    @CrossOrigin
    public R add(@RequestBody User user){
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, user.getUsername());
        long count = userService.count(wrapper);
        if (count > 0){
            throw new BussinessException(ResponseCode.USER_EXIST);
        }
        userService.save(user);
        return R.success("添加用户成功！");
    }

    @Operation(summary = "查询用户")
    @PostMapping("/admin/list")
    @SaCheckLogin
    @CrossOrigin
    public R<PageInfo<User>> list(@RequestBody User user, @RequestParam Integer pageNum, @RequestParam Integer pageSize){
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(user.getUsername()!=null, User::getUsername, user.getUsername());
        wrapper.like(user.getRole()!=null, User::getRole, user.getRole());
        wrapper.orderByDesc(User::getId);
        PageHelper.startPage(pageNum, pageSize);
        List<User> list = userService.list(wrapper);
        PageInfo<User> pageInfo = new PageInfo(list);
        return R.data(pageInfo);
    }

    @Operation(summary = "修改用户相关信息")
    @PostMapping("/admin/update")
    @SaCheckLogin
    @CrossOrigin
    public R update(@RequestBody User user){
        userService.updateById(user);
        return R.success();
    }

    @Operation(summary = "根据id删除用户相关信息")
    @PostMapping("/admin/delete")
    @SaCheckLogin
    @CrossOrigin
    public R delete(@RequestParam List<Long> ids){
        if (ids == null || ids.isEmpty()) {
            throw new BussinessException(ResponseCode.ERROR);
        }
        userService.removeByIds(ids);
        return R.success();
    }

    @Operation(summary = "登录")
    @PostMapping("/admin/login")
    @CrossOrigin
    public R<User> login(@RequestBody User user){
        /**
         * 1.验证验证码
         * 2.用户名密码验证
         * 3.satoken登录后，获取token
         */
        String username = user.getUsername();

        if (StringUtils.isBlank(user.getCaptchaId()) || StringUtils.isBlank(user.getCaptchaCode())){
            saveLoginLog(username, "failed", "验证码为空");
            throw new BussinessException(ResponseCode.CAPTCHA_ERROR);
        }
        boolean flag = captchaCache.validateCaptcha(user.getCaptchaId(), user.getCaptchaCode());
        if (!flag){
            saveLoginLog(username, "failed", "验证码错误");
            throw new BussinessException(ResponseCode.CAPTCHA_ERROR);
        }
        LambdaQueryWrapper<User> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(User::getUsername, username);
        lambdaQueryWrapper.eq(User::getPassword, user.getPassword());
        User user1 = userService.getOne(lambdaQueryWrapper);
        if (user1 == null){
            saveLoginLog(username, "failed", "用户名或密码错误");
            throw new BussinessException(ResponseCode.USERNAME_USERPWD_ERROR);
        }
        // 登录，使用用户ID作为登录标识
        StpUtil.login(user1.getId());
        user1.setToken(StpUtil.getTokenValue());
        saveLoginLog(username, "success", "用户 " + username + " 登录成功");
        return R.data(user1);
    }

    private void saveLoginLog(String username, String status, String message) {
        try {
            PreprocessLog loginLog = new PreprocessLog();
            loginLog.setDataType("login");
            loginLog.setOperation("用户登录");
            loginLog.setTotalCount(0);
            loginLog.setCleanCount(0);
            loginLog.setOutlierCount(0);
            loginLog.setVectorCount(0);
            loginLog.setStatus(status);
            loginLog.setMessage(message != null ? message : (username + " 登录" + ("success".equals(status) ? "成功" : "失败")));
            loginLog.setCreateTime(new Date());
            preprocessService.save(loginLog);
        } catch (Exception e) {
            log.error("保存登录日志失败: {}", e.getMessage());
        }
    }

    @Operation(summary = "登出")
    @PostMapping("/admin/logout")
    @CrossOrigin
    public R logout(){
        StpUtil.logout();
        return R.success();
    }

    @Operation(summary = "修改密码")
    @PostMapping("/user/changePassword")
    @SaCheckLogin
    @CrossOrigin
    @org.springframework.transaction.annotation.Transactional
    public R changePassword(@RequestBody ChangePasswordParams params){
        // 获取当前登录用户ID
        Object loginId = StpUtil.getLoginId();
        Integer userId;
        if (loginId instanceof String) {
            userId = Integer.parseInt((String) loginId);
        } else {
            userId = (Integer) loginId;
        }
        log.info("修改密码 - 用户ID: {}", userId);
        // 根据ID获取用户信息
        User user = userService.getById(userId);
        log.info("修改密码 - 获取用户信息: {}", user);
        if (user == null){
            throw new BussinessException(ResponseCode.USER_NOT_EXIST);
        }
        // 验证旧密码是否正确
        log.info("修改密码 - 验证旧密码");
        if (!user.getPassword().equals(params.getOldPassword())){
            throw new BussinessException(ResponseCode.OLDPASSWORD_ERROR);
        }
        // 更新新密码
        user.setPassword(params.getNewPassword());
        log.info("修改密码 - 设置新密码");
        boolean result = userService.updateById(user);
        log.info("修改密码 - 更新结果: {}", result);
        // 强制刷新缓存
        userService.getById(userId);
        return R.success("密码修改成功！");
    }

    @Operation(summary = "查询系统日志")
    @PostMapping("/admin/log/list")
    @SaCheckLogin
    @CrossOrigin
    public R<PageResult<PreprocessLog>> logList(@RequestBody LogQueryDTO dto) {
        PageResult<PreprocessLog> result = preprocessService.queryLogs(dto);
        return R.data(result);
    }
}