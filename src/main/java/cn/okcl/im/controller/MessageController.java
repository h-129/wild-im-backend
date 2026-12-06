package cn.okcl.im.controller;

import cn.okcl.im.common.Result;
import cn.okcl.im.model.dto.MessageQueryDto;
import cn.okcl.im.model.dto.SendMessageDto;
import cn.okcl.im.model.vo.MessageVo;
import cn.okcl.im.service.ImMessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 消息控制器
 */
@RestController
@RequestMapping("/message")
@RequiredArgsConstructor
public class MessageController {
    private final ImMessageService imMessageService;

    /**
     * 获取用户消息列表
     *
     * @param messageQueryDto 消息查询DTO
     * @return 消息列表
     */
    @PostMapping("/list")
    public Result<List<MessageVo>> list(@Validated @RequestBody MessageQueryDto messageQueryDto) {
        List<MessageVo> messageVos = imMessageService.getMessageList(messageQueryDto);
        return Result.success(messageVos);
    }

    /**
     * 发送消息
     *
     * @param sendMessageDto 发送消息DTO
     * @return 发送结果结果
     */
    @PostMapping("/send")
    public Result<MessageVo> sendMessage(@Validated @RequestBody SendMessageDto sendMessageDto) {
        MessageVo messageVo = imMessageService.sendMessage(sendMessageDto);
        return Result.success(messageVo);
    }
}
