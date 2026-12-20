package sk.boardgamevault.web.sessions;

import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
class SignupController {
    private final SignupService signups;

    SignupController(SignupService signups) {
        this.signups = signups;
    }

    @PostMapping("/groups/{groupId}/sessions/{sessionId}/signup")
    String signUp(@PathVariable int groupId, @PathVariable int sessionId, Principal principal, RedirectAttributes redirect) {
        redirect.addFlashAttribute("notice", signups.signUp(groupId, sessionId, principal.getName()));
        return "redirect:/groups/" + groupId;
    }

    @PostMapping("/groups/{groupId}/sessions/{sessionId}/withdraw")
    String withdraw(@PathVariable int groupId, @PathVariable int sessionId, Principal principal, RedirectAttributes redirect) {
        redirect.addFlashAttribute("notice", signups.withdraw(groupId, sessionId, principal.getName()));
        return "redirect:/groups/" + groupId;
    }
}
