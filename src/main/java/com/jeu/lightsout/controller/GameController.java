package com.jeu.lightsout.controller;

import com.jeu.lightsout.model.User;
import com.jeu.lightsout.repository.UserRepository;
import com.jeu.lightsout.service.GameService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class GameController {

    private final GameService gameService;
    private final UserRepository userRepository;

    // Constructor Injection لإدارة التبعيات
    public GameController(GameService gameService, UserRepository userRepository) {
        this.gameService = gameService;
        this.userRepository = userRepository;
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String username, @RequestParam String password, HttpSession session) {
        // البحث عن المستخدم أو إنشاؤه إذا كان جديداً في قاعدة البيانات
        User user = userRepository.findByUsername(username);
        if (user == null) {
            user = new User();
            user.setUsername(username);
            user.setPassword(password);
            user.setHighScore(0);
            userRepository.save(user);
        }
        
        session.setAttribute("user", username);
        return "redirect:/";
    }

    @GetMapping("/")
    public String index(@RequestParam(defaultValue = "1") int level, HttpSession session, Model model) {
        if (session.getAttribute("user") == null) return "redirect:/login";
        
        gameService.initGame(level);
        session.setAttribute("moves", 0);
        updateModel(model, session, level);
        return "game";
    }

    @PostMapping("/play")
    public String play(@RequestParam int row, 
                       @RequestParam int col, 
                       @RequestParam(required = false, defaultValue = "1") Integer level, 
                       Model model, 
                       HttpSession session) {
        
        if (session.getAttribute("user") == null) return "redirect:/login";
        
        // 1. حساب الحركات
        Integer moves = (Integer) session.getAttribute("moves");
        moves = (moves == null) ? 1 : moves + 1;
        
        // 2. تحديد سقف الحركات
        int maxMoves = (level == 1) ? 20 : (level == 2) ? 45 : 80;

        // 3. تنفيذ الحركة وتحديث الجلسة
        if (moves <= maxMoves) {
            gameService.makeMove(row, col);
            session.setAttribute("moves", moves);
        }

        boolean won = gameService.isWon();

        // 4. تحديث الـ High Score في قاعدة البيانات عند الفوز
        if (won) {
            String currentUsername = (String) session.getAttribute("user");
            User user = userRepository.findByUsername(currentUsername);
            if (user != null) {
                // حفظ النتيجة إذا كانت أول مرة أو حقق عدداً أقل من الحركات
                if (user.getHighScore() == 0 || moves < user.getHighScore()) {
                    user.setHighScore(moves);
                    userRepository.save(user);
                }
            }
        }

        updateModel(model, session, level);
        model.addAttribute("won", won);
        model.addAttribute("lost", moves >= maxMoves && !won);
        model.addAttribute("maxMoves", maxMoves);
        
        return "game";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }

    private void updateModel(Model model, HttpSession session, int level) {
        String username = (String) session.getAttribute("user");
        User user = userRepository.findByUsername(username);

        model.addAttribute("username", username);
        model.addAttribute("bestScore", (user != null) ? user.getHighScore() : 0);
        model.addAttribute("moves", session.getAttribute("moves"));
        model.addAttribute("grid", gameService.getGrid());
        model.addAttribute("size", gameService.getSize());
        model.addAttribute("currentLevel", level);
    }
}