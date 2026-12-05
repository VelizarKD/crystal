package bg.softuni.crystal.web;

import bg.softuni.crystal.service.ReservationService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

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

        return "admin/reservations";
    }
}
