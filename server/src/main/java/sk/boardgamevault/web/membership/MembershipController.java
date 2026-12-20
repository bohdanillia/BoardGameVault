package sk.boardgamevault.web.membership;

import java.security.Principal;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
class MembershipController {
    private final JdbcClient jdbc;

    MembershipController(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @PostMapping("/groups/{groupId}/join")
    String join(@PathVariable int groupId, Principal principal, RedirectAttributes redirect) {
        int inserted = jdbc.sql("""
                INSERT INTO member (user_id, group_id)
                SELECT u.id, g.id FROM "user" u CROSS JOIN game_group g
                WHERE u.email = :email AND g.id = :groupId
                ON CONFLICT (user_id, group_id) DO NOTHING
                """).param("email", principal.getName()).param("groupId", groupId).update();
        redirect.addFlashAttribute("notice", inserted == 1 ? "You joined the group." : "No new membership was created.");
        return "redirect:/groups/" + groupId;
    }
}
