package cn.okcl.im.strategy.push;

import cn.okcl.im.enums.ConversationType;
import cn.okcl.im.enums.ResultCodeEnum;
import cn.okcl.im.exception.BusinessException;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 消息推送工厂类
 */
@Component
public class MessagePushFactory {
    // 消息推送策略映射
    private final Map<ConversationType, MessagePushStrategy> strategyMap;

    /**
     * 构造函数
     * 初始化策略映射
     *
     * @param strategies 消息推送策略列表
     */
    public MessagePushFactory(List<MessagePushStrategy> strategies) {
        this.strategyMap = strategies.stream()
                .collect(Collectors.toMap(MessagePushStrategy::getSupportType, strategy -> strategy));
    }

    /**
     * 获取消息推送策略
     *
     * @param supportType 支持的会话类型
     * @return 消息推送策略
     */
    public MessagePushStrategy getStrategy(ConversationType supportType) {
        MessagePushStrategy pushStrategy = strategyMap.get(supportType);
        if (pushStrategy == null) {
            throw new BusinessException(ResultCodeEnum.FAILED, "不支持的会话类型：" + supportType);
        }
        return pushStrategy;
    }
}
