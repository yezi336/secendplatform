package com.cqut.secondhand.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cqut.secondhand.dto.UserLoginDTO;
import com.cqut.secondhand.dto.UserRegisterDTO;
import com.cqut.secondhand.entity.User;
import com.cqut.secondhand.exception.BusinessException;
import com.cqut.secondhand.mapper.UserMapper;
import com.cqut.secondhand.service.UserService;
import com.cqut.secondhand.util.JwtUtil;
import com.cqut.secondhand.vo.ResultVO;
import com.cqut.secondhand.util.ValidateUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

/**
 * {@link UserService} 实现：密码 BCrypt、JWT、演示环境验证码等。
 */
@Slf4j
@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    /** 手机号 -> "验证码:过期时间戳"，用于忘记密码，5分钟有效 */
    private static final ConcurrentHashMap<String, String> RESET_CODE_STORE = new ConcurrentHashMap<>();
    private static final int CODE_EXPIRE_MINUTES = 5;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResultVO<?> register(UserRegisterDTO registerDTO) {
        try {
            // 1. 验证两次密码是否一致
            ValidateUtil.isTrue(
                    registerDTO.getPassword().equals(registerDTO.getConfirmPassword()),
                    "两次输入的密码不一致"
            );

            // 2. 检查用户名是否已存在
            QueryWrapper<User> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("username", registerDTO.getUsername());
            if (userMapper.selectCount(queryWrapper) > 0) {
                return ResultVO.badRequest("用户名已存在");
            }

            // 3. 检查学号是否已存在
            queryWrapper.clear();
            queryWrapper.eq("student_id", registerDTO.getStudentId());
            if (userMapper.selectCount(queryWrapper) > 0) {
                return ResultVO.badRequest("该学号已注册");
            }

            // 4. 检查邮箱是否已存在
            queryWrapper.clear();
            queryWrapper.eq("email", registerDTO.getEmail());
            if (userMapper.selectCount(queryWrapper) > 0) {
                return ResultVO.badRequest("该邮箱已注册");
            }

            // 5. 检查手机号是否已存在
            queryWrapper.clear();
            queryWrapper.eq("phone", registerDTO.getPhone());
            if (userMapper.selectCount(queryWrapper) > 0) {
                return ResultVO.badRequest("该手机号已注册");
            }

            // 6. 创建用户
            User user = new User();
            BeanUtils.copyProperties(registerDTO, user);
            user.setPassword(passwordEncoder.encode(registerDTO.getPassword()));
            user.setStatus(1); // 正常状态
            user.setAvatarUrl("/default-avatar.png"); // 设置默认头像

            int result = userMapper.insert(user);
            if (result <= 0) {  // 直接检查而不是使用ValidateUtil
                return ResultVO.error("注册失败，请稍后重试");
            }
            log.info("用户注册成功，用户名：{}，学号：{}", registerDTO.getUsername(), registerDTO.getStudentId());
            return ResultVO.success("注册成功");
        } catch (BusinessException e) {
            log.warn("用户注册失败：{}", e.getMessage());
            return ResultVO.badRequest(e.getMessage());
        } catch (Exception e) {
            log.error("用户注册系统异常", e);
            return ResultVO.internalError("系统异常，请稍后重试");
        }
    }

    @Override
    public ResultVO<?> login(UserLoginDTO loginDTO) {
        try {
            // 1. 自动识别学号或手机号登录（两者同为11位时，通过字段匹配识别）
            String loginId = loginDTO.getUsername();
            QueryWrapper<User> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("student_id", loginId).or().eq("phone", loginId);
            queryWrapper.last("limit 2");
            List<User> matchedUsers = userMapper.selectList(queryWrapper);

            if (matchedUsers == null || matchedUsers.isEmpty()) {
                return ResultVO.unauthorized("学号或手机号或密码错误");
            }
            if (matchedUsers.size() > 1) {
                return ResultVO.badRequest("登录账号冲突，请联系管理员处理学号/手机号数据");
            }
            User user = matchedUsers.get(0);

            // 2. 验证密码（兼容历史明文数据，成功后自动升级为加密）
            String rawPassword = loginDTO.getPassword();
            String storedPassword = user.getPassword();
            boolean passwordValid = false;
            boolean needUpgradeToBcrypt = false;

            if (storedPassword != null && isLikelyBcryptHash(storedPassword)) {
                passwordValid = passwordEncoder.matches(rawPassword, storedPassword);
            } else if (storedPassword != null && storedPassword.equals(rawPassword)) {
                passwordValid = true;
                needUpgradeToBcrypt = true;
            }

            if (!passwordValid) {
                return ResultVO.unauthorized("学号或手机号或密码错误");
            }

            if (needUpgradeToBcrypt) {
                user.setPassword(passwordEncoder.encode(rawPassword));
                userMapper.updateById(user);
                log.info("检测到历史明文密码并已自动升级为加密存储，用户ID：{}", user.getId());
            }

            // 3. 检查用户状态
            if (user.getStatus() != 1) {
                return ResultVO.forbidden("账号已被禁用，请联系管理员");
            }

            // 4. 生成JWT Token
            Map<String, Object> claims = new HashMap<>();
            claims.put("userId", user.getId());
            claims.put("username", user.getUsername());
            claims.put("userType", user.getUserType());

            String token = jwtUtil.generateToken(claims);

            // 5. 返回用户信息（脱敏）
            Map<String, Object> userInfo = new HashMap<>();
            userInfo.put("id", user.getId());
            userInfo.put("username", user.getUsername());
            userInfo.put("realName", user.getRealName());
            userInfo.put("college", user.getCollege());
            userInfo.put("grade", user.getGrade());
            userInfo.put("avatarUrl", user.getAvatarUrl());
            userInfo.put("userType", user.getUserType());
            userInfo.put("email", user.getEmail());
            userInfo.put("phone", user.getPhone());
            userInfo.put("studentId", user.getStudentId());
            userInfo.put("createTime", user.getCreateTime());
            userInfo.put("token", token);

            log.info("用户登录成功，用户名：{}，用户ID：{}", user.getUsername(), user.getId());
            return ResultVO.success("登录成功", userInfo);
        } catch (Exception e) {
            log.error("用户登录系统异常", e);
            return ResultVO.internalError("系统异常，请稍后重试");
        }
    }

    @Override
    public ResultVO<?> logout(HttpServletRequest request) {
        try {
            // 实际项目中可能需要将token加入黑名单
            String authHeader = request.getHeader(jwtUtil.getHeader());
            if (authHeader != null && authHeader.startsWith(jwtUtil.getTokenPrefix())) {
                String token = authHeader.substring(jwtUtil.getTokenPrefix().length()).trim();
                log.info("用户注销，token：{}", token);
            }
            return ResultVO.success("注销成功");
        } catch (Exception e) {
            log.error("用户注销异常", e);
            return ResultVO.error("注销失败");
        }
    }

    private boolean isLikelyBcryptHash(String password) {
        if (password == null || password.length() < 4) {
            return false;
        }
        String prefix = password.substring(0, 4).toLowerCase(Locale.ROOT);
        return prefix.equals("$2a$") || prefix.equals("$2b$") || prefix.equals("$2y$");
    }

    @Override
    public ResultVO<?> getUserInfo(Long userId) {
        try {
            if (userId == null) {
                return ResultVO.badRequest("用户ID不能为空");
            }

            User user = userMapper.selectById(userId);
            if (user == null) {
                return ResultVO.notFound("用户不存在");
            }

            if (user.getStatus() != 1) {
                return ResultVO.forbidden("用户已被禁用");
            }

            // 脱敏处理
            Map<String, Object> userInfo = new HashMap<>();
            userInfo.put("id", user.getId());
            userInfo.put("username", user.getUsername());
            userInfo.put("realName", user.getRealName());
            userInfo.put("college", user.getCollege());
            userInfo.put("grade", user.getGrade());
            userInfo.put("avatarUrl", user.getAvatarUrl());
            userInfo.put("userType", user.getUserType());
            userInfo.put("email", user.getEmail());
            userInfo.put("phone", user.getPhone());
            userInfo.put("studentId", user.getStudentId());
            userInfo.put("createTime", user.getCreateTime());

            return ResultVO.success(userInfo);
        } catch (Exception e) {
            log.error("获取用户信息异常", e);
            return ResultVO.internalError("系统异常，请稍后重试");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResultVO<?> updateUserInfo(User user) {
        try {
            if (user.getId() == null) {
                return ResultVO.badRequest("用户ID不能为空");
            }

            // 检查用户是否存在
            User existingUser = userMapper.selectById(user.getId());
            if (existingUser == null) {
                return ResultVO.notFound("用户不存在");
            }

            if (existingUser.getStatus() != 1) {
                return ResultVO.forbidden("用户已被禁用");
            }

            // 更新用户信息
            int result = userMapper.updateById(user);
            if (result <= 0) {
                return ResultVO.error("更新用户信息失败");
            }

            log.info("用户信息更新成功，用户ID：{}", user.getId());
            return ResultVO.success("更新成功");
        } catch (Exception e) {
            log.error("更新用户信息异常", e);
            return ResultVO.internalError("系统异常，请稍后重试");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResultVO<?> updatePassword(Long userId, String oldPassword, String newPassword) {
        try {
            if (userId == null) {
                return ResultVO.badRequest("用户ID不能为空");
            }

            if (oldPassword == null || oldPassword.trim().isEmpty()) {
                return ResultVO.badRequest("原密码不能为空");
            }

            if (newPassword == null || newPassword.trim().isEmpty()) {
                return ResultVO.badRequest("新密码不能为空");
            }

            if (oldPassword.equals(newPassword)) {
                return ResultVO.badRequest("新密码不能与原密码相同");
            }

            // 验证原密码
            User user = userMapper.selectById(userId);
            if (user == null) {
                return ResultVO.notFound("用户不存在");
            }

            if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
                return ResultVO.unauthorized("原密码错误");
            }

            // 更新密码
            user.setPassword(passwordEncoder.encode(newPassword));
            int result = userMapper.updateById(user);
            if (result <= 0) {
                return ResultVO.error("修改密码失败");
            }

            log.info("用户修改密码成功，用户ID：{}", userId);
            return ResultVO.success("密码修改成功");
        } catch (Exception e) {
            log.error("修改密码异常", e);
            return ResultVO.internalError("系统异常，请稍后重试");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResultVO<?> updateAvatar(Long userId, String avatarUrl) {
        try {
            if (userId == null) {
                return ResultVO.badRequest("用户ID不能为空");
            }

            if (avatarUrl == null || avatarUrl.trim().isEmpty()) {
                return ResultVO.badRequest("头像URL不能为空");
            }

            User user = new User();
            user.setId(userId);
            user.setAvatarUrl(avatarUrl);

            int result = userMapper.updateById(user);
            if (result <= 0) {
                return ResultVO.error("更新头像失败");
            }

            log.info("用户更新头像成功，用户ID：{}", userId);
            return ResultVO.success("头像更新成功");
        } catch (Exception e) {
            log.error("更新头像异常", e);
            return ResultVO.internalError("系统异常，请稍后重试");
        }
    }

    @Override
    public IPage<User> getUserList(Page<User> page, String keyword, String college, Integer userType) {
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();

        // 添加查询条件
        if (keyword != null && !keyword.trim().isEmpty()) {
            queryWrapper.like(User::getUsername, keyword)
                    .or()
                    .like(User::getRealName, keyword)
                    .or()
                    .like(User::getStudentId, keyword);
        }

        if (college != null && !college.trim().isEmpty()) {
            queryWrapper.eq(User::getCollege, college);
        }

        if (userType != null) {
            queryWrapper.eq(User::getUserType, userType);
        }

        // 只查询正常状态的用户
        queryWrapper.eq(User::getStatus, 1);

        // 按创建时间倒序排列
        queryWrapper.orderByDesc(User::getCreateTime);

        return userMapper.selectPage(page, queryWrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResultVO<?> updateUserStatus(Long userId, Integer status) {
        try {
            if (userId == null) {
                return ResultVO.badRequest("用户ID不能为空");
            }

            if (status == null) {
                return ResultVO.badRequest("状态不能为空");
            }

            if (status != 0 && status != 1) {
                return ResultVO.badRequest("状态值无效");
            }

            User user = userMapper.selectById(userId);
            if (user == null) {
                return ResultVO.notFound("用户不存在");
            }

            // 不能重复设置状态
            if (user.getStatus().equals(status)) {
                String message = status == 1 ? "用户已启用" : "用户已禁用";
                return ResultVO.badRequest(message);
            }

            user.setStatus(status);
            int result = userMapper.updateById(user);
            if (result <= 0) {
                return ResultVO.error("更新用户状态失败");
            }

            String action = status == 1 ? "启用" : "禁用";
            log.info("{}用户成功，用户ID：{}，用户名：{}", action, userId, user.getUsername());
            return ResultVO.success(action + "成功");
        } catch (Exception e) {
            log.error("更新用户状态异常", e);
            return ResultVO.internalError("系统异常，请稍后重试");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResultVO<?> deleteUser(Long userId) {
        try {
            if (userId == null) {
                return ResultVO.badRequest("用户ID不能为空");
            }

            int result = userMapper.deleteById(userId);
            if (result <= 0) {
                return ResultVO.error("删除用户失败");
            }

            log.info("删除用户成功，用户ID：{}", userId);
            return ResultVO.success("删除成功");
        } catch (Exception e) {
            log.error("删除用户异常", e);
            return ResultVO.internalError("系统异常，请稍后重试");
        }
    }

    @Override
    public ResultVO<?> resetPassword(String email, String newPassword) {
        try {
            if (email == null || email.trim().isEmpty()) {
                return ResultVO.badRequest("邮箱不能为空");
            }

            if (newPassword == null || newPassword.trim().isEmpty()) {
                return ResultVO.badRequest("新密码不能为空");
            }

            // 验证邮箱是否存在
            QueryWrapper<User> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("email", email);
            User user = userMapper.selectOne(queryWrapper);
            if (user == null) {
                return ResultVO.notFound("该邮箱未注册");
            }

            if (user.getStatus() != 1) {
                return ResultVO.forbidden("账号已被禁用");
            }

            // 重置密码
            user.setPassword(passwordEncoder.encode(newPassword));
            int result = userMapper.updateById(user);
            if (result <= 0) {
                return ResultVO.error("重置密码失败");
            }

            log.info("重置密码成功，邮箱：{}", email);
            return ResultVO.success("密码重置成功");
        } catch (Exception e) {
            log.error("重置密码异常", e);
            return ResultVO.internalError("系统异常，请稍后重试");
        }
    }

    @Override
    public ResultVO<?> sendResetCode(String phone) {
        try {
            if (phone == null || !phone.matches("^1[3-9]\\d{9}$")) {
                return ResultVO.badRequest("手机号格式不正确");
            }
            QueryWrapper<User> q = new QueryWrapper<>();
            q.eq("phone", phone);
            User user = userMapper.selectOne(q);
            if (user == null) {
                return ResultVO.notFound("该手机号未注册");
            }
            if (user.getStatus() != 1) {
                return ResultVO.forbidden("账号已被禁用");
            }
            String code = String.format("%06d", ThreadLocalRandom.current().nextInt(1000000));
            long expireAt = System.currentTimeMillis() + CODE_EXPIRE_MINUTES * 60 * 1000L;
            RESET_CODE_STORE.put(phone, code + ":" + expireAt);
            // 实际项目这里应调用短信服务发送 code；毕设演示可打印到日志便于测试
            log.info("忘记密码验证码[{}] -> 手机号: {}，验证码: {}（5分钟内有效）", phone, phone, code);
            return ResultVO.success("验证码已发送");
        } catch (Exception e) {
            log.error("发送重置验证码异常", e);
            return ResultVO.internalError("发送失败，请稍后重试");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResultVO<?> resetPasswordByPhone(String phone, String code, String newPassword) {
        try {
            if (phone == null || !phone.matches("^1[3-9]\\d{9}$")) {
                return ResultVO.badRequest("手机号格式不正确");
            }
            if (code == null || code.length() != 6) {
                return ResultVO.badRequest("验证码为6位数字");
            }
            if (newPassword == null || newPassword.length() < 6 || newPassword.length() > 20) {
                return ResultVO.badRequest("新密码长度为6-20个字符");
            }
            if (!newPassword.matches("^(?=.*[a-zA-Z])(?=.*\\d).{6,20}$")) {
                return ResultVO.badRequest("新密码须包含字母和数字");
            }
            String stored = RESET_CODE_STORE.get(phone);
            if (stored == null) {
                return ResultVO.badRequest("验证码已过期或未获取，请重新获取");
            }
            String[] parts = stored.split(":");
            if (parts.length != 2 || !parts[0].equals(code)) {
                return ResultVO.badRequest("验证码错误");
            }
            long expireAt = Long.parseLong(parts[1]);
            if (System.currentTimeMillis() > expireAt) {
                RESET_CODE_STORE.remove(phone);
                return ResultVO.badRequest("验证码已过期，请重新获取");
            }
            QueryWrapper<User> q = new QueryWrapper<>();
            q.eq("phone", phone);
            User user = userMapper.selectOne(q);
            if (user == null) {
                return ResultVO.notFound("该手机号未注册");
            }
            user.setPassword(passwordEncoder.encode(newPassword));
            userMapper.updateById(user);
            RESET_CODE_STORE.remove(phone);
            log.info("通过手机号+验证码重置密码成功，手机号：{}", phone);
            return ResultVO.success("密码已重置，请使用新密码登录");
        } catch (Exception e) {
            log.error("手机号重置密码异常", e);
            return ResultVO.internalError("重置失败，请稍后重试");
        }
    }
}