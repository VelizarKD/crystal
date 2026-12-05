package bg.softuni.crystal.web;

import bg.softuni.crystal.domain.dtos.binding.ReservationCreateDto;
import bg.softuni.crystal.repositories.TableRepository;
import bg.softuni.crystal.service.ReservationService;
import jakarta.validation.Valid;
import org.springframework.ui.Model;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.GetMapping;

import java.security.Principal;

@Controller
@RequestMapping("/reservations")
public class ReservationController {

    private final TableRepository tableRepository;
    private final ReservationService reservationService;

    public ReservationController(TableRepository tableRepository,
                                 ReservationService reservationService) {
        this.tableRepository = tableRepository;
        this.reservationService = reservationService;
    }

    @GetMapping("/new")
    public String showReservationForm(Model model) {
        model.addAttribute("reservation", new ReservationCreateDto());
        model.addAttribute("tables", tableRepository.findAll());

        return "reservations/new";
    }
    @PostMapping("/new")
    public String createReservation(
            @Valid @ModelAttribute("reservation") ReservationCreateDto reservation,
            BindingResult bindingResult,
            Model model,
            Principal principal) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("tables", tableRepository.findAll());
            return "reservations/new";
        }

        boolean created = reservationService.createReservation(
                reservation,
                principal.getName()
        );

        if (!created) {
            model.addAttribute("tables", tableRepository.findAll());
            model.addAttribute(
                    "reservationError",
                    "The table is unavailable or does not have enough capacity."
            );
            return "reservations/new";
        }

        return "redirect:/reservations/new?success";

    }
    @GetMapping("/mine")
    public String showMyReservations(Model model, Principal principal) {
        model.addAttribute(
                "reservations",
                reservationService.findReservationsByUserEmail(principal.getName())
        );
        return "reservations/mine";
    }
}
