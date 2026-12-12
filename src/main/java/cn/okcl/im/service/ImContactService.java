package cn.okcl.im.service;

import cn.okcl.im.model.entity.ImContact;
import cn.okcl.im.model.vo.ContactDetailVo;
import cn.okcl.im.model.vo.ContactVo;
import com.baomidou.mybatisplus.spring.service.IService;

import java.util.List;


/**
 * @author 20846
 * @description 针对表【im_contact(联系人表)】的数据库操作Service
 * @createDate 2026-11-09 00:02:08
 */
public interface ImContactService extends IService<ImContact> {
    /**
     * 获取所有联系人
     *
     * @param loginUserId 登录用户ID
     * @return 联系人列表
     */
    List<ContactVo> getAllContact(Long loginUserId);

    /**
     * 获取联系人详情
     *
     * @param id 联系人ID
     * @return 联系人详情
     */
    ContactDetailVo getContactDetail(Long id);
}
