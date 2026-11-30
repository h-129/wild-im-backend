package cn.okcl.im.socket;

import cn.okcl.im.constant.RedisConstants;
import cn.okcl.im.model.vo.WsTicketVo;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * websocket票据管理
 */
@Component
@AllArgsConstructor
public class WsTicketManager {
    private final StringRedisTemplate stringRedisTemplate;

    /**
     * 生成一次性票据
     *
     * @param userId 用户id
     * @return 票据视图对象
     */
    public WsTicketVo createTicket(Long userId) {
        //使用uuid生成一次性票据
        String ticket = UUID.randomUUID().toString().replace("-", "");
        //存入redis中
        stringRedisTemplate.opsForValue()
                .set(
                        RedisConstants.WS_TICKET_KEY_PREFIX + ticket,
                        String.valueOf(userId),
                        RedisConstants.WS_TICKET_EXPIRE_SECONDS,
                        TimeUnit.SECONDS
                );
        return WsTicketVo.builder()
                .ticket(ticket)
                .expireTime(RedisConstants.WS_TICKET_EXPIRE_SECONDS)
                .build();

    }

    /**
     * 消费票据
     *
     * @param ticket 一次性票据
     * @return 当前登录用户id
     */
    public Long consumeTicket(String ticket) {
        if (!StringUtils.isEmpty(ticket)) {
            return null;
        }
        String key = RedisConstants.WS_TICKET_KEY_PREFIX + ticket;
        //从redis中取出用户id
        String userId = stringRedisTemplate.opsForValue().getAndDelete(key);
        return StringUtils.isNotEmpty(userId) ? Long.valueOf(userId) : null;
    }
}
