package cn.okcl.im.controller;

import cn.okcl.im.common.Result;
import cn.okcl.im.model.vo.ContactVo;
import cn.okcl.im.service.ImContactService;
import cn.okcl.im.utils.UserHolder;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 联系人控制器
 */
@RequestMapping("/contact")
@RestController
@RequiredArgsConstructor
public class ContactController {
    private final ImContactService imContactService;

    @GetMapping("/list")
    public Result<List<ContactVo>> getAllContact() {
        Long loginUserId = UserHolder.getUserId();
        List<ContactVo> contactList = imContactService.getAllContact(loginUserId);
        return Result.success(contactList);
    }
}
