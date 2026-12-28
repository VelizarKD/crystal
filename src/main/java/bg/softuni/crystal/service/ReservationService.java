package bg.softuni.crystal.service;

import bg.softuni.crystal.domain.dtos.binding.ReservationCreateDto;
import bg.softuni.crystal.domain.entities.TableEntity;
import bg.softuni.crystal.domain.entities.TableReservation;
import bg.softuni.crystal.domain.enums.ReservationStatusEnum;
import bg.softuni.crystal.domain.enums.ReservationCreationResultEnum;

import java.time.LocalDate;
import java.util.List;

public interface ReservationService {

    ReservationCreationResultEnum createReservation(ReservationCreateDto reservationData, String userEmail);
    List<TableReservation> findReservationsByUserEmail(String userEmail);
    List<TableReservation> findAllReservations();
    boolean updateReservationStatus(Long reservationId, ReservationStatusEnum newStatus);
    boolean cancelReservationByUser(Long reservationId, String userEmail);
    List<TableEntity> findAvailableTablesForDate(LocalDate date, Integer guestCount);

}
