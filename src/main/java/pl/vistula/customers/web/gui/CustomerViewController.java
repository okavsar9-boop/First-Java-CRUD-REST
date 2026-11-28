package pl.vistula.customers.web.gui;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import pl.vistula.customers.exception.CustomerNotFoundException;
import pl.vistula.customers.exception.DuplicateEmailException;
import pl.vistula.customers.model.Customer;
import pl.vistula.customers.model.CustomerRequest;
import pl.vistula.customers.service.CustomerService;

/** Server-rendered web interface (Thymeleaf). Uses the same CustomerService as the REST API. */
@Controller
public class CustomerViewController {

    private final CustomerService service;

    public CustomerViewController(CustomerService service) {
        this.service = service;
    }

    @GetMapping("/")
    String home() {
        return "redirect:/customers";
    }

    @GetMapping("/customers")
    String list(@RequestParam(required = false) String name, Model model) {
        model.addAttribute("customers", service.findAll(name));
        model.addAttribute("name", name == null ? "" : name);
        return "customers/list";
    }

    @GetMapping("/customers/new")
    String newForm(Model model) {
        model.addAttribute("customer", new CustomerRequest("", "", ""));
        model.addAttribute("customerId", null);
        return "customers/form";
    }

    @PostMapping("/customers")
    String create(@Valid @ModelAttribute("customer") CustomerRequest request, BindingResult result,
                  Model model, RedirectAttributes flash) {
        if (!result.hasErrors()) {
            try {
                Customer created = service.create(request);
                flash.addFlashAttribute("message", "Customer " + created.getFirstName() + " " + created.getLastName() + " was added.");
                return "redirect:/customers";
            } catch (DuplicateEmailException ex) {
                result.rejectValue("email", "duplicate", ex.getMessage());
            }
        }
        model.addAttribute("customerId", null);
        return "customers/form";
    }

    @GetMapping("/customers/{id}/edit")
    String editForm(@PathVariable Long id, Model model, RedirectAttributes flash) {
        try {
            model.addAttribute("customer", CustomerRequest.from(service.getById(id)));
            model.addAttribute("customerId", id);
            return "customers/form";
        } catch (CustomerNotFoundException ex) {
            flash.addFlashAttribute("error", ex.getMessage());
            return "redirect:/customers";
        }
    }

    @PostMapping("/customers/{id}")
    String update(@PathVariable Long id, @Valid @ModelAttribute("customer") CustomerRequest request,
                  BindingResult result, Model model, RedirectAttributes flash) {
        try {
            if (!result.hasErrors()) {
                service.update(id, request);
                flash.addFlashAttribute("message", "Customer #" + id + " was updated.");
                return "redirect:/customers";
            }
        } catch (DuplicateEmailException ex) {
            result.rejectValue("email", "duplicate", ex.getMessage());
        } catch (CustomerNotFoundException ex) {
            flash.addFlashAttribute("error", ex.getMessage());
            return "redirect:/customers";
        }
        model.addAttribute("customerId", id);
        return "customers/form";
    }

    @PostMapping("/customers/{id}/delete")
    String delete(@PathVariable Long id, RedirectAttributes flash) {
        try {
            service.delete(id);
            flash.addFlashAttribute("message", "Customer #" + id + " was deleted.");
        } catch (CustomerNotFoundException ex) {
            flash.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/customers";
    }
}
