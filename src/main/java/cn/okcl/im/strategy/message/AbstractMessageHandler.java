package cn.okcl.im.strategy.message;

import cn.okcl.im.enums.ConversationType;
import cn.okcl.im.model.dto.SendMessageDto;
import cn.okcl.im.model.entity.ImMessage;
import org.springframework.beans.BeanUtils;

import java.util.Date;

/**
 * 抽象消息处理类
 */
public abstract class AbstractMessageHandler implements MessageContentHandler {
    /**
     * 构建并验证消息内容
     * 锁死方法，防止子类重写
     *
     * @param sendMessageDto 发送消息DTO
     * @return 构建后的消息实体
     */
    @Override
    public final ImMessage buildAndValidate(SendMessageDto sendMessageDto) {
        //先执行子类的专属参数校验
        validate(sendMessageDto);
        ImMessage imMessage = new ImMessage();
        BeanUtils.copyProperties(sendMessageDto, imMessage);
        //手动设置目标ID
        if (sendMessageDto.getConversationType() == ConversationType.SINGLE) {
            imMessage.setTargetUserId(sendMessageDto.getTargetId());
        } else if (sendMessageDto.getConversationType() == ConversationType.GROUP) {
            imMessage.setGroupId(sendMessageDto.getTargetId());
        }
        //设置创建时间
        imMessage.setCreateTime(new Date());
        return imMessage;
    }

    /**
     * 交由具体消息子类实现各自必填项校验
     */
    protected abstract void validate(SendMessageDto sendMessageDto);
}
