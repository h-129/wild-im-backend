package cn.okcl.im.strategy.push;

import cn.okcl.im.mapper.ImContactMapper;
import cn.okcl.im.model.entity.ImContact;
import cn.okcl.im.model.vo.MessageVo;
import cn.okcl.im.socket.ResponseMessage;
import cn.okcl.im.socket.SessionManager;
import cn.okcl.im.socket.SocketMessageType;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.annotation.Resource;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 消息推送策略抽象类
 */
public abstract class AbstractMessagePushStrategy implements MessagePushStrategy {

    @Resource
    private ImContactMapper imContactMapper;

    /**
     * 推送消息
     *
     * @param messagePushContent 消息推送上下文对象
     */
    @Override
    public final void push(MessagePushContent messagePushContent) {
        Long senderId = messagePushContent.getMessageVo().getFromUserId();
        //调用子类获取候选人，剔除发送者自己
        List<Long> receiverIds = this.resolveReceiverIds(messagePushContent);
        if (CollectionUtils.isEmpty(receiverIds)) {
            return;
        }
        //过滤出在线的接收者
        List<Long> onlineReceiverIds = receiverIds.stream()
                .filter(id -> !id.equals(senderId))
                .filter(SessionManager::isOnline)
                .distinct()
                .toList();
        if (onlineReceiverIds.isEmpty()) {
            return;
        }
        //查询在线的好友备注 查询在线的接收者给发送者设置的好友备注
        Map<Long, String> remarkMap = imContactMapper.selectList(
                        new LambdaQueryWrapper<ImContact>()
                                //查询好友ID和备注
                                .select(ImContact::getUserId, ImContact::getRemark)
                                //查询好友ID为发送者的好友
                                .eq(ImContact::getContactUserId, senderId)
                                //查询好友ID在在线的接收者列表中的好友
                                .in(ImContact::getUserId, onlineReceiverIds)
                ).stream()
                //过滤出有备注的好友
                .filter(c -> StringUtils.isNotEmpty(c.getRemark()))
                .collect(
                        //将好友备注转换为Map，key为好友ID，value为备注
                        Collectors.toMap(
                                ImContact::getUserId,
                                ImContact::getRemark,
                                (a, b) -> a //防止重复设置备注，取第一个
                        )
                );
        //为每一个在线接收人拷贝独立的消息VO
        for (Long receiverId : onlineReceiverIds) {
            //根据接收者ID获取好友备注
            String remark = remarkMap.get(receiverId);
            MessageVo messageVo = this.buildMessageVo(messagePushContent, remark);
            //调用会话管理工具类推送消息
            //封装ws会话对象
            ResponseMessage<MessageVo> responseMessage = new ResponseMessage<>();
            responseMessage.setType(SocketMessageType.MESSAGE);
            responseMessage.setData(messageVo);
            responseMessage.setMessage("消息推送成功");
            SessionManager.sendMessage(receiverId, responseMessage);
        }
    }

    /**
     * 解析接收者ID列表
     *
     * @param messagePushContent 消息推送上下文对象
     * @return 接收者ID列表
     */
    protected abstract List<Long> resolveReceiverIds(MessagePushContent messagePushContent);

    /**
     * 构建消息VO
     *
     * @param messagePushContent 消息推送上下文对象
     * @param remark             备注信息
     * @return 消息VO
     */
    protected MessageVo buildMessageVo(MessagePushContent messagePushContent, String remark) {
        MessageVo messageVo = new MessageVo();
        BeanUtils.copyProperties(messagePushContent.getMessageVo(), messageVo);
        //有好友备注名，就用备注名 ，否则用默认名称
        String displayName = StringUtils.isNotEmpty(remark)
                ? remark : messagePushContent.getDefaultName();
        messageVo.setFromUserName(displayName);
        return messageVo;
    }
}
