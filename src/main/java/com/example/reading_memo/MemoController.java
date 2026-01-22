package com.example.reading_memo;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class MemoController {

    private final UserRepository userRepository;
    private final MemoRepository memoRepository;

    public MemoController(MemoRepository memoRepository, UserRepository userRepository) {
        this.memoRepository = memoRepository;
        this.userRepository = userRepository;
    }

    // トップページ
    @GetMapping("/home")
    public String home(Model model) {
        User user = userRepository.findByEmail("test@test.com");
        model.addAttribute("memoList", memoRepository.findByUser(user));
        return "home";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String email,
                        @RequestParam String password,
                        Model model) {
        User user = userRepository.findByEmail(email);

        if (user == null || !user.getPassword().equals(password)) {
            model.addAttribute("error", "メールアドレスまたはパスワードが違います");
            return "login";
        }

        return "redirect:/home";
    }

    // 新規メモ作成ページ
    @GetMapping("/create")
    public String create(Model model) {
        model.addAttribute("memo", new Memo());
        return "create";
    }

    @PostMapping("/create")
    public String createPost(@ModelAttribute Memo memo) {
        User user = userRepository.findByEmail("test@test.com");
        memo.setUser(user);
        memoRepository.save(memo);
        return "redirect:/home";
    }

    // 編集ページ
    @GetMapping("/edit")
    public String edit() {
        return "edit";
    }

    // 登録ページ
    @GetMapping("/registration")
    public String registration(Model model) {
        model.addAttribute("user", new User());
        return "registration";
    }

    @PostMapping("/registration")
    public String registrationPost(@ModelAttribute User user, String password_confirm, Model model) {

        // パスワード確認チェック
        if (!user.getPassword().equals(password_confirm)) {
            model.addAttribute("error", "パスワードが一致しません");
            return "registration";
        }

        // メール重複チェック
        if (userRepository.findByEmail(user.getEmail()) != null) {
            model.addAttribute("error", "このメールアドレスは既に登録されています");
            return "registration";
        }

        // DBに保存
        userRepository.save(user);

        // 登録後はログインページにリダイレクト
        return "redirect:/login";
    }

    // 表示ページ
    @GetMapping("/show/{id}")
    public String show(@PathVariable Long id, Model model) {
        Memo memo = memoRepository.findById(id).orElse(null);
        if (memo == null) {
            return "redirect:/home";
        }
        model.addAttribute("memo", memo);
        return "show";
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable Long id, Model model) {
        Memo memo = memoRepository.findById(id).orElse(null);
        model.addAttribute("memo", memo);
        return "edit";
    }

    @PostMapping("/edit/{id}")
    public String update(@PathVariable Long id,
                         @ModelAttribute Memo memo) {

        Memo existingMemo = memoRepository.findById(id).orElse(null);

        if (existingMemo == null) {
            return "redirect:/home";
        }

        existingMemo.setTitle(memo.getTitle());
        existingMemo.setContent(memo.getContent());
        existingMemo.setCategory(memo.getCategory());

        memoRepository.save(existingMemo);

        return "redirect:/show/" + id;
    }

}
