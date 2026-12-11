package edu.campus.maintenance.requests;

import edu.campus.maintenance.catalog.CategoryStore;
import jakarta.validation.Valid;
import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/student/requests")
public class StudentPages {
    private final StudentRequests service;
    private final CategoryStore categories;
    public StudentPages(StudentRequests service, CategoryStore categories) {
        this.service = service;
        this.categories = categories;
    }
    @GetMapping
    public String list(Principal user, Model model) {
        model.addAttribute("requests", service.list(user.getName()));
        return "student/requests";
    }
    @GetMapping("/new")
    public String newRequest(Model model) {
        model.addAttribute("form", new RequestForm());
        return formPage(model, null);
    }
    @PostMapping("/new")
    public String create(@Valid @ModelAttribute("form") RequestForm form, BindingResult result,
                         Principal user, Model model, RedirectAttributes redirect) {
        if (!result.hasErrors()) {
            try {
                service.create(user.getName(), form);
                redirect.addFlashAttribute("message", "Maintenance request submitted.");
                return "redirect:/student/requests";
            } catch (IllegalArgumentException ex) { result.rejectValue("categoryId", "category", ex.getMessage()); }
        }
        return formPage(model, null);
    }
    @GetMapping("/{id}/edit")
    public String edit(@PathVariable Long id, Principal user, Model model, RedirectAttributes redirect) {
        try { model.addAttribute("form", new RequestForm(service.editable(id, user.getName()))); }
        catch (IllegalStateException ex) { return rejected(redirect, ex.getMessage()); }
        return formPage(model, id);
    }
    @PostMapping("/{id}/edit")
    public String update(@PathVariable Long id, @Valid @ModelAttribute("form") RequestForm form,
                         BindingResult result, Principal user, Model model, RedirectAttributes redirect) {
        try {
            service.editable(id, user.getName());
            if (!result.hasErrors()) {
                service.edit(id, user.getName(), form);
                redirect.addFlashAttribute("message", "Request updated.");
                return "redirect:/student/requests";
            }
        } catch (IllegalArgumentException ex) { result.rejectValue("categoryId", "category", ex.getMessage()); }
        catch (IllegalStateException ex) { return rejected(redirect, ex.getMessage()); }
        return formPage(model, id);
    }
    @PostMapping("/{id}/cancel")
    public String cancel(@PathVariable Long id, Principal user, RedirectAttributes redirect) {
        try {
            service.cancel(id, user.getName());
            redirect.addFlashAttribute("message", "Request cancelled.");
        } catch (IllegalStateException ex) { return rejected(redirect, ex.getMessage()); }
        return "redirect:/student/requests";
    }
    private String formPage(Model model, Long id) {
        model.addAttribute("categories", categories.findAllByOrderByNameAsc());
        model.addAttribute("requestId", id);
        model.addAttribute("editing", id != null);
        return "student/request-form";
    }
    private String rejected(RedirectAttributes redirect, String message) {
        redirect.addFlashAttribute("error", message);
        return "redirect:/student/requests";
    }
}
