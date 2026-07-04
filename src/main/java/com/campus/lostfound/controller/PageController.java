package com.campus.lostfound.controller;

import com.campus.lostfound.entity.Category;
import com.campus.lostfound.entity.Notice;
import com.campus.lostfound.service.CategoryService;
import com.campus.lostfound.service.NoticeService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import javax.annotation.Resource;
import java.util.List;

@Controller
public class PageController {

    @Resource
    private CategoryService categoryService;
    @Resource
    private NoticeService noticeService;

    @GetMapping("/")
    public String welcome(Model model) {
        List<Category> list = categoryService.list();
        List<Notice> notices = noticeService.list();
        model.addAttribute("categoryList", list);
        model.addAttribute("noticeList", notices);
        return "index";
    }

    @GetMapping("/index")
    public String index(Model model) {
        return welcome(model);
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String register() {
        return "register";
    }

    @GetMapping("/publish/lost")
    public String publishLost(Model model) {
        List<Category> list = categoryService.list();
        model.addAttribute("categoryList", list);
        return "publishLost";
    }

    @GetMapping("/publish/found")
    public String publishFound(Model model) {
        List<Category> list = categoryService.list();
        model.addAttribute("categoryList", list);
        return "publishFound";
    }

    @GetMapping("/detail")
    public String detail() {
        return "detail";
    }

    @GetMapping("/user/my")
    public String myCenter() {
        return "myCenter";
    }

    @GetMapping("/admin")
    public String admin() {
        return "admin";
    }
}