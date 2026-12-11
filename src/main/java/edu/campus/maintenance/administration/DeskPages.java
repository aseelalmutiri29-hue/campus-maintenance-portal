package edu.campus.maintenance.administration;

import edu.campus.maintenance.requests.RequestStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/requests")
public class DeskPages {
    private final MaintenanceDesk desk;
    public DeskPages(MaintenanceDesk desk) { this.desk = desk; }
    @GetMapping
    public String list(@RequestParam(defaultValue = "") String q,
                       @RequestParam(required = false) RequestStatus status, Model model) {
        model.addAttribute("requests", desk.search(q, status));
        model.addAttribute("q", q);
        model.addAttribute("selectedStatus", status);
        model.addAttribute("statuses", RequestStatus.values());
        return "management/requests";
    }
    @PostMapping("/{id}/update")
    public String update(@PathVariable Long id, @RequestParam RequestStatus status,
                         @RequestParam(defaultValue = "") String note, RedirectAttributes redirect) {
        try {
            desk.update(id, status, note);
            redirect.addFlashAttribute("message", "Maintenance request updated.");
        } catch (IllegalArgumentException ex) { redirect.addFlashAttribute("error", ex.getMessage()); }
        return "redirect:/admin/requests";
    }
}
