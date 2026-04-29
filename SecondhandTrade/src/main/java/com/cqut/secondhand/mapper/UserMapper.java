package com.cqut.secondhand.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cqut.secondhand.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 用户Mapper接口
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {

    /**
     * 根据用户名查询用户
     */
    @Select("SELECT * FROM user WHERE username = #{username} AND status = 1")
    User selectByUsername(@Param("username") String username);

    /**
     * 根据学号查询用户
     */
    @Select("SELECT * FROM user WHERE student_id = #{studentId} AND status = 1")
    User selectByStudentId(@Param("studentId") String studentId);

    /**
     * 根据邮箱查询用户
     */
    @Select("SELECT * FROM user WHERE email = #{email} AND status = 1")
    User selectByEmail(@Param("email") String email);

    /**
     * 根据手机号查询用户
     */
    @Select("SELECT * FROM user WHERE phone = #{phone} AND status = 1")
    User selectByPhone(@Param("phone") String phone);

    /**
     * 根据用户ID查询用户信息（包含脱敏）
     */
    @Select("SELECT id, username, student_id, real_name, email, phone, " +
            "college, grade, avatar_url, user_type, create_time " +
            "FROM user WHERE id = #{id} AND status = 1")
    User selectSafeInfoById(@Param("id") Long id);

    /**
     * 更新用户头像
     */
    @Select("UPDATE user SET avatar_url = #{avatarUrl}, update_time = NOW() " +
            "WHERE id = #{userId} AND status = 1")
    int updateAvatar(@Param("userId") Long userId, @Param("avatarUrl") String avatarUrl);

    /**
     * 更新用户状态
     */
    int updateStatus(@Param("userId") Long userId, @Param("status") Integer status);

    /**
     * 分页查询用户列表
     */
    IPage<User> selectUserPage(Page<User> page, @Param("condition") UserCondition condition);

    /**
     * 根据学院查询用户
     */
    List<User> selectByCollege(@Param("college") String college);

    /**
     * 获取用户统计信息
     */
    UserStatistics getStatistics();
}

/**
 * 用户查询条件类
 */
class UserCondition {
    private String keyword;
    private String college;
    private Integer userType;
    private Integer status;
    private String startTime;
    private String endTime;

    // getter和setter方法
    public String getKeyword() { return keyword; }
    public void setKeyword(String keyword) { this.keyword = keyword; }
    public String getCollege() { return college; }
    public void setCollege(String college) { this.college = college; }
    public Integer getUserType() { return userType; }
    public void setUserType(Integer userType) { this.userType = userType; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
    public String getStartTime() { return startTime; }
    public void setStartTime(String startTime) { this.startTime = startTime; }
    public String getEndTime() { return endTime; }
    public void setEndTime(String endTime) { this.endTime = endTime; }
}

/**
 * 用户统计信息类
 */
class UserStatistics {
    private Integer totalCount;
    private Integer studentCount;
    private Integer teacherCount;
    private Integer activeCount;
    private Integer inactiveCount;

    // getter和setter方法
    public Integer getTotalCount() { return totalCount; }
    public void setTotalCount(Integer totalCount) { this.totalCount = totalCount; }
    public Integer getStudentCount() { return studentCount; }
    public void setStudentCount(Integer studentCount) { this.studentCount = studentCount; }
    public Integer getTeacherCount() { return teacherCount; }
    public void setTeacherCount(Integer teacherCount) { this.teacherCount = teacherCount; }
    public Integer getActiveCount() { return activeCount; }
    public void setActiveCount(Integer activeCount) { this.activeCount = activeCount; }
    public Integer getInactiveCount() { return inactiveCount; }
    public void setInactiveCount(Integer inactiveCount) { this.inactiveCount = inactiveCount; }
}