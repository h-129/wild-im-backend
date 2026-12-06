package cn.okcl.im.strategy.message.impl;

import cn.okcl.im.enums.MessageType;
import cn.okcl.im.enums.ResultCodeEnum;
import cn.okcl.im.exception.BusinessException;
import cn.okcl.im.model.dto.SendMessageDto;
import cn.okcl.im.strategy.message.AbstractMessageHandler;
import org.springframework.stereotype.Component;

/**
 * 图片消息处理类
 */
@Component
public class ImageMessageHandler extends AbstractMessageHandler {
    /**
     * 交由具体消息子类实现各自必填项校验
     *
     * @param sendMessageDto 发送消息DTO
     */
    @Override
    protected void validate(SendMessageDto sendMessageDto) {
        // 图片消息必填项校验
        String fileName = sendMessageDto.getFileName();
        Long fileSize = sendMessageDto.getFileSize();
        String fileType = sendMessageDto.getFileType();
        String fileUrl = sendMessageDto.getFileUrl();
        String thumbUrl = sendMessageDto.getThumbUrl();
        if (fileName == null || fileSize == null || fileType.isEmpty() || fileUrl == null || thumbUrl == null) {
            throw new BusinessException(ResultCodeEnum.PARAM_ERROR, "图片消息必填项不能为空");
        }
        if (fileSize > 1024 * 1024 * 10) {
            throw new BusinessException(ResultCodeEnum.PARAM_ERROR, "图片消息大小不能超过10MB");
        }

    }

    /**
     * 获取支持的消息类型
     *
     * @return 支持的消息类型
     */
    @Override
    public MessageType getSupportType() {
        return MessageType.IMAGE;
    }
}
