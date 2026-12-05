package bg.softuni.crystal.service;

import bg.softuni.crystal.domain.dtos.binding.ReservationCreateDto;
import bg.softuni.crystal.domain.entities.TableReservation;

import java.util.List;

public interface ReservationService {

    boolean createReservation(ReservationCreateDto reservationData, String userEmail);
    List<TableReservation> findReservationsByUserEmail(String userEmail);
    List<TableReservation> findAllReservations();

}
