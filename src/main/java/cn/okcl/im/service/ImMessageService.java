package cn.okcl.im.service;


import cn.okcl.im.model.dto.MessageQueryDto;
import cn.okcl.im.model.dto.SendMessageDto;
import cn.okcl.im.model.entity.ImMessage;
import cn.okcl.im.model.vo.MessageVo;
import com.baomidou.mybatisplus.spring.service.IService;

import java.util.List;

/**
 * @author 20846
 * @description 针对表【im_message(聊天消息表)】的数据库操作Service
 * @createDate 2026-11-09 00:02:09
 */
public interface ImMessageService extends IService<ImMessage> {
    /**
     * 获取用户消息列表
     *
     * @param messageQueryDto 消息查询DTO
     * @return 消息列表
     */
    List<MessageVo> getMessageList(MessageQueryDto messageQueryDto);

    /**
     * 发送消息
     *
     * @param sendMessageDto 发送消息DTO
     * @return 发送结果结果VO
     */
    MessageVo sendMessage(SendMessageDto sendMessageDto);
}
