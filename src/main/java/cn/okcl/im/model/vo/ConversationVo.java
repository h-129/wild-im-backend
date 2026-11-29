package cn.okcl.im.model.vo;

import cn.okcl.im.enums.ConversationStatus;
import cn.okcl.im.enums.ConversationType;
import lombok.Data;

/**
 * 会话列表视图对象
 */
@Data
public class ConversationVo {
    private Long id;                      // 会话ID
    private ConversationType type;        // 会话类型
    private ConversationStatus status;    // 会话状态
    private Long userId;                  // 当前用户ID
    private Integer unreadMessageCount;   // 未读消息数量

    // 统一展示信息（后端组装好，前端直接渲染）
    private Long targetId;                // 目标ID（单聊为对方userId，群聊为groupId）
    private String title;                 // 展示名称（备注 > 昵称 / 群名）
    private String avatar;                // 展示头像

    // 群聊特有（单聊为 null）
    private Integer groupMemberCount;     // 群成员数量

    // 最近一条消息（没有消息时为 null）
    private MessageVo latestMessage;
}