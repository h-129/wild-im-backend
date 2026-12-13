package cn.okcl.im.controller;

import cn.okcl.im.common.Result;
import cn.okcl.im.model.dto.ConversationOpenDto;
import cn.okcl.im.model.vo.ConversationVo;
import cn.okcl.im.service.ImConversationService;
import cn.okcl.im.utils.UserHolder;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 会话控制器
 */
@Slf4j
@RestController
@RequestMapping("/conversation")
public class ConversationController {
    @Resource
    private ImConversationService imConversationService;

    /**
     * 获取所有会话
     *
     * @return 会话列表
     */
    @GetMapping("/list")
    public Result<List<ConversationVo>> getAllConversation() {
        Long userId = UserHolder.getUserId();
        log.info("获取用户会话列表，userId: {}", userId);
        List<ConversationVo> conversationVos = imConversationService.getAllConversation(userId);
        return Result.success(conversationVos);
    }

    /**
     * 开启会话
     *
     * @param conversationOpenDto 会话开启DTO
     * @return 会话ID
     */
    @PostMapping("/open")
    public Result<Long> openConversation(@Valid @RequestBody ConversationOpenDto conversationOpenDto) {
        Long conversationId = imConversationService.openConversation(conversationOpenDto);
        return Result.success(conversationId);
    }
}
