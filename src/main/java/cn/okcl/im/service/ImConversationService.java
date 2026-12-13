package cn.okcl.im.service;


import cn.okcl.im.model.dto.ConversationOpenDto;
import cn.okcl.im.model.entity.ImConversation;
import cn.okcl.im.model.vo.ConversationVo;
import com.baomidou.mybatisplus.spring.service.IService;

import java.util.List;

/**
 * @author 20846
 * @description 针对表【im_conversation(会话表)】的数据库操作Service
 * @createDate 2026-11-09 00:02:08
 */
public interface ImConversationService extends IService<ImConversation> {
    /**
     * 获取所有会话
     *
     * @param userId 用户ID
     * @return 会话列表
     */
    List<ConversationVo> getAllConversation(Long userId);

    /**
     * 开启会话
     *
     * @param conversationOpenDto 会话开启DTO
     * @return 会话ID
     */
    Long openConversation(ConversationOpenDto conversationOpenDto);
}
