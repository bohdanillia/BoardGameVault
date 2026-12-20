package sk.boardgamevault.web;

import java.security.Principal;
import java.util.Set;
import sk.boardgamevault.web.sessions.SignupService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

@Controller
class GroupController {
    private final GameGroupRepository groups;
    private final GameSessionRepository sessions;

    private final SignupService signups;

    GroupController(GameGroupRepository groups, GameSessionRepository sessions, SignupService signups) {
        this.groups = groups;
        this.sessions = sessions;
        this.signups = signups;
    }

    @GetMapping("/")
    String home() {
        return "redirect:/groups";
    }

    @GetMapping("/groups")
    String list(@RequestParam(defaultValue = "") String q, Principal principal, Model model) {
        String search = q.strip();
        model.addAttribute("q", search);
        model.addAttribute("viewer", principal);
        model.addAttribute("groups",
                groups.findByNameContainingIgnoreCaseOrGameContainingIgnoreCaseOrderByNameAscIdAsc(search, search));
        return "groups";
    }

    @GetMapping("/groups/{id}")
    String detail(@PathVariable int id, Principal principal, Model model) {
        var group = groups.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        model.addAttribute("group", group);
        model.addAttribute("sessions", sessions.findUpcomingByGroupId(id));
        model.addAttribute("viewer", principal);
        model.addAttribute("member", principal != null && signups.isMember(id, principal.getName()));
        model.addAttribute("signedUp", principal == null ? Set.of() : signups.signedUpSessions(id, principal.getName()));
        return "group";
    }
}
