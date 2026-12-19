package sk.boardgamevault.web;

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

    GroupController(GameGroupRepository groups, GameSessionRepository sessions) {
        this.groups = groups;
        this.sessions = sessions;
    }

    @GetMapping("/")
    String home() {
        return "redirect:/groups";
    }

    @GetMapping("/groups")
    String list(@RequestParam(defaultValue = "") String q, Model model) {
        String search = q.strip();
        model.addAttribute("q", search);
        model.addAttribute("groups",
                groups.findByNameContainingIgnoreCaseOrGameContainingIgnoreCaseOrderByNameAscIdAsc(search, search));
        return "groups";
    }

    @GetMapping("/groups/{id}")
    String detail(@PathVariable int id, Model model) {
        var group = groups.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        model.addAttribute("group", group);
        model.addAttribute("sessions", sessions.findUpcomingByGroupId(id));
        return "group";
    }
}
