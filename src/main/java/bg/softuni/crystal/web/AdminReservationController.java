package bg.softuni.crystal.web;

import bg.softuni.crystal.domain.enums.ReservationStatusEnum;
import bg.softuni.crystal.service.ReservationService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin")
public class AdminReservationController {

    private final ReservationService reservationService;

    public AdminReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @GetMapping("/reservations")
    public String showReservations(Model model) {
        model.addAttribute(
                "reservations",
                reservationService.findAllReservations()
        );
        model.addAttribute("statuses", ReservationStatusEnum.values());

        return "admin/reservations";
    }

    @PostMapping("/reservations/{id}/status")
    public String updateStatus(
            @PathVariable Long id,
            @RequestParam ReservationStatusEnum status) {

        boolean updated = reservationService.updateReservationStatus(id, status);

        if (updated) {
            return "redirect:/admin/reservations?error";
        }
        return "redirect:/admin/reservations?updated";
    }
}
