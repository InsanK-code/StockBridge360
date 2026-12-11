package ca.humber.stockbridge.web;
import ca.humber.stockbridge.service.AlertClient;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
@Controller public class AlertsPageController {
 private final AlertClient client;
 public AlertsPageController(AlertClient client){this.client=client;}
 @GetMapping("/alerts") String page(Model model){model.addAttribute("remote",client.fetch());return "alerts";}
 @PostMapping("/admin/alerts/create") String create(@RequestParam String message,@RequestParam String severity){return result(client.create(message,severity));}
 @PostMapping("/admin/alerts/{id}/update") String update(@PathVariable Long id,@RequestParam String message,@RequestParam String severity,@RequestParam String status){return result(client.update(id,message,severity,status));}
 @PostMapping("/admin/alerts/{id}/delete") String delete(@PathVariable Long id){return result(client.delete(id));}
 private String result(boolean ok){return "redirect:/alerts?"+(ok?"saved":"failed");}
}
