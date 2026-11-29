package cn.okcl.im.controller;

import cn.okcl.im.common.Result;
import cn.okcl.im.model.vo.ConversationVo;
import cn.okcl.im.service.ImConversationService;
import cn.okcl.im.utils.UserHolder;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
}
