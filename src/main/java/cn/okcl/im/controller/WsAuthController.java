package cn.okcl.im.controller;

import cn.okcl.im.common.Result;
import cn.okcl.im.model.vo.WsTicketVo;
import cn.okcl.im.socket.WsTicketManager;
import cn.okcl.im.utils.UserHolder;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * ws控制器
 */
@RestController
@RequestMapping("/im")
@RequiredArgsConstructor
public class WsAuthController {
    private final WsTicketManager wsTicketManager;

    /**
     * 获取ws临时票据
     *
     * @return 临时票据视图对象
     */
    @GetMapping("/ws-ticket")
    public Result<WsTicketVo> getWsTicket() {
        //获取当前登录用户id
        Long userId = UserHolder.getUserId();
        return Result.success(wsTicketManager.createTicket(userId));
    }
}
