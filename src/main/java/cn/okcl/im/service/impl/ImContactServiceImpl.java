package cn.okcl.im.service.impl;

import cn.okcl.im.mapper.ImContactMapper;
import cn.okcl.im.mapper.ImUserMapper;
import cn.okcl.im.model.entity.ImContact;
import cn.okcl.im.model.entity.ImUser;
import cn.okcl.im.model.vo.ContactVo;
import cn.okcl.im.service.ImContactService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author 20846
 * @description 针对表【im_contact(联系人表)】的数据库操作Service实现
 * @createDate 2026-11-09 00:02:08
 */
@Service
@RequiredArgsConstructor
public class ImContactServiceImpl extends ServiceImpl<ImContactMapper, ImContact> implements ImContactService {
    private final ImContactMapper imContactMapper;
    private final ImUserMapper imUserMapper;

    /**
     * 获取所有联系人
     *
     * @param loginUserId 登录用户ID
     * @return 联系人列表
     */
    @Override
    public List<ContactVo> getAllContact(Long loginUserId) {
        //查询联系人表中对应的记录
        List<ImContact> imContactList = imContactMapper.selectList(
                new LambdaQueryWrapper<ImContact>()
                        .eq(ImContact::getUserId, loginUserId)
        );
        if (CollectionUtils.isEmpty(imContactList)) {
            return Collections.emptyList();
        }
        //收集所有联系人的id
        Set<Long> contactIds = imContactList.stream()
                .map(ImContact::getContactUserId)
                .collect(Collectors.toSet());
        //批量查询联系人信息
        Map<Long, ImUser> userMap = imUserMapper.selectByIds(contactIds).stream()
                .collect(Collectors.toMap(
                        ImUser::getId,
                        Function.identity(),
                        (a, b) -> a
                ));
        List<ContactVo> contactVoList = new ArrayList<>();
        for (ImContact imContact : imContactList) {
            //根据联系人表中的记录id去userMap中去对应的用户信息
            ImUser imUser = userMap.get(imContact.getContactUserId());
            if (imUser == null) {
                continue; //防止用户已经注销
            }
            ContactVo contactVo = new ContactVo();
            contactVo.setId(imContact.getId());
            contactVo.setContactUserId(imContact.getContactUserId());
            contactVo.setContactAvatar(imUser.getAvatar());
            contactVo.setContactRemark(imContact.getRemark());
            contactVo.setContactNickname(imUser.getNickname());
            contactVoList.add(contactVo);
        }
        return contactVoList;
    }
}




