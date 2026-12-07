package bg.softuni.crystal.service;

import bg.softuni.crystal.domain.dtos.binding.ReservationCreateDto;
import bg.softuni.crystal.domain.entities.TableReservation;
import bg.softuni.crystal.domain.enums.ReservationStatusEnum;

import java.util.List;

public interface ReservationService {

    boolean createReservation(ReservationCreateDto reservationData, String userEmail);
    List<TableReservation> findReservationsByUserEmail(String userEmail);
    List<TableReservation> findAllReservations();
    boolean updateReservationStatus(Long reservationId, ReservationStatusEnum newStatus);
    boolean cancelReservationByUser(Long reservationId, String userEmail);

}
