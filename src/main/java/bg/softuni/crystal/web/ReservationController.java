package bg.softuni.crystal.web;

import bg.softuni.crystal.domain.dtos.binding.ReservationCreateDto;
import bg.softuni.crystal.domain.enums.ReservationCreationResultEnum;
import bg.softuni.crystal.repositories.TableRepository;
import bg.softuni.crystal.service.ReservationService;
import jakarta.validation.Valid;
import org.springframework.ui.Model;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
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
    public String showReservationForm(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate date,
            @RequestParam(required = false) Integer guestCount,
            Model model) {

        ReservationCreateDto reservation = new ReservationCreateDto();
        reservation.setGuestCount(guestCount);

        if (date == null) {
            model.addAttribute("tables", tableRepository.findAll());
        } else {
            reservation.setReservationDate(date);
            model.addAttribute(
                    "tables",
                    reservationService.findAvailableTablesForDate(date, guestCount)
            );
        }

        model.addAttribute("selectedDate", date);
        model.addAttribute("selectedGuestCount", guestCount);
        model.addAttribute("reservation", reservation);

        return "reservations/new";
    }

    @PostMapping("/new")
    public String createReservation(
            @Valid @ModelAttribute("reservation") ReservationCreateDto reservation,
            BindingResult bindingResult,
            Model model,
            Principal principal) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("selectedDate", reservation.getReservationDate());
            return "reservations/new";
        }

        ReservationCreationResultEnum result = reservationService.createReservation(
                reservation,
                principal.getName()
        );

        if (result != ReservationCreationResultEnum.CREATED) {
            model.addAttribute(
                    "tables",
                    reservation.getReservationDate() == null
                            ? tableRepository.findAll()
                            : reservationService.findAvailableTablesForDate(
                            reservation.getReservationDate(),
                            reservation.getGuestCount()
                    )
            );

            model.addAttribute("reservationError", switch (result) {
                case INVALID_TIME -> "Choose a time between 09:00 and 21:30.";
                case TABLE_NOT_FOUND -> "The selected table could not be found.";
                case USER_NOT_FOUND -> "Your account could not be found. Please sign in again.";
                case CAPACITY_EXCEEDED -> "The selected table do not have enough combined seats";
                case INVALID_TABLE_COMBINATION -> "Choose tables from the same area: smoking or non-smoking.";
                case TABLE_ALREADY_RESERVED ->
                        "This table is already reserved for this date. Choose another table or date.";
                case CREATED -> "Reservation created successfully.";
            });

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

    @PostMapping("/{id}/cancel")
    public String cancelReservation(
            @PathVariable Long id,
            Principal principal) {

        boolean cancelled = reservationService.cancelReservationByUser(
                id,
                principal.getName()
        );

        if (cancelled) {
            return "redirect:/reservations/mine?cancelled";
        }

        return "redirect:/reservations/mine?cancelError";
    }
}
