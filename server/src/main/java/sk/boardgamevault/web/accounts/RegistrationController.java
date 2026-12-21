package sk.boardgamevault.web.accounts;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
class RegistrationController {
    private final JdbcClient jdbc;
    private final PasswordEncoder passwords;

    RegistrationController(JdbcClient jdbc, PasswordEncoder passwords) {
        this.jdbc = jdbc;
        this.passwords = passwords;
    }

    @GetMapping("/register")
    String form() {
        return "register";
    }

    @PostMapping("/register")
    String register(@RequestParam String name, @RequestParam String email, @RequestParam String password,
                    @RequestParam String confirmation, Model model) {
        String cleanName = name.strip();
        String cleanEmail = email.strip().toLowerCase(Locale.ROOT);
        model.addAttribute("name", cleanName);
        model.addAttribute("email", cleanEmail);

        if (cleanName.isEmpty() || cleanName.length() > 255) {
            model.addAttribute("error", "Enter a name of up to 255 characters.");
            return "register";
        }
        if (cleanEmail.length() > 255 || !cleanEmail.matches("\\S+@\\S+\\.\\S+")) {
            model.addAttribute("error", "Enter a valid email address.");
            return "register";
        }
        if (password.length() < 8 || password.getBytes(StandardCharsets.UTF_8).length > 72) {
            model.addAttribute("error", "Use at least 8 characters and at most 72 UTF-8 bytes for your password.");
            return "register";
        }
        if (!password.equals(confirmation)) {
            model.addAttribute("error", "The passwords do not match.");
            return "register";
        }

        int inserted = jdbc.sql("""
                INSERT INTO "user" (name, email, password_hash)
                VALUES (:name, :email, :passwordHash)
                ON CONFLICT (email) DO NOTHING
                """).param("name", cleanName).param("email", cleanEmail)
                .param("passwordHash", passwords.encode(password)).update();
        if (inserted == 0) {
            model.addAttribute("error", "An account already uses this email address.");
            return "register";
        }
        return "redirect:/login?registered";
    }
}
