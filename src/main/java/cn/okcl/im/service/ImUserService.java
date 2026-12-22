package cn.okcl.im.service;


import cn.okcl.im.model.dto.UserEditDto;
import cn.okcl.im.model.dto.UserLoginDto;
import cn.okcl.im.model.dto.UserRegisterDto;
import cn.okcl.im.model.entity.ImUser;
import cn.okcl.im.model.vo.LoginVo;
import cn.okcl.im.model.vo.UserInfoVo;
import com.baomidou.mybatisplus.spring.service.IService;

/**
 * @author 20846
 * @description 针对表【im_user(用户表)】的数据库操作Service
 * @createDate 2026-11-09 00:02:09
 */
public interface ImUserService extends IService<ImUser> {
    /**
     * 注册用户
     *
     * @param userRegisterDto 注册用户DTO
     * @return 是否注册成功
     */
    boolean register(UserRegisterDto userRegisterDto);

    /**
     * 用户登录
     *
     * @param userLoginDto 用户登录DTO
     * @return 登录结果
     */
    LoginVo login(UserLoginDto userLoginDto);

    /**
     * 获取用户信息
     *
     * @param userId 用户 ID
     * @return 用户信息VO
     */
    UserInfoVo getUserInfo(Long userId);

    /**
     * 更新用户信息
     *
     * @param userEditDto 用户编辑DTO
     * @return 更新结果
     */
    boolean updateUserInfo(UserEditDto userEditDto);
}
