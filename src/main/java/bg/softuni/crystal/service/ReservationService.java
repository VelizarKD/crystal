package bg.softuni.crystal.service;

import bg.softuni.crystal.domain.dtos.binding.ReservationCreateDto;

public interface ReservationService {

    boolean createReservation(ReservationCreateDto reservationData, String userEmail);
}
