package com.atguigu.eduservice.controller;


import com.atguigu.common_utils.R;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/eduservice/user")
@CrossOrigin  //解决跨域
public class EduLoginController {
    //login
    @PostMapping("login")
    public R login() {
        return R.ok().data("token","admin");
    }

    //info
    @GetMapping("info")
    public R info() {
        return R.ok().data("roles","[admin]").data("name","admin").data("avatar","https://wpimg.wallstcn.com/f778738c-e4f8-4870-b634-56703b4acafe.gif");
    }

    // logout
    @PostMapping("logout")
    public R logout() {
        // 当前演示项目使用前端本地 token 模拟登录态，这里直接返回成功即可。
        return R.ok();
    }
}
