package com.system.reservation.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.system.reservation.dto.ReservationRequest;
import com.system.reservation.dto.ReservationResponse;
import com.system.reservation.exception.ResourceNotFoundException;
import com.system.reservation.model.Reservation;
import com.system.reservation.model.Reservation.Status;
import com.system.reservation.repository.ReservationRepository;
import com.system.reservation.service.impl.ReservationServiceImpl;

@ExtendWith(MockitoExtension.class)
public class ReservationServiceImplTest {

    @Mock 
    private ReservationRepository reservationRepository;

    @InjectMocks 
    private ReservationServiceImpl reservationServiceImpl;

    @Test 
    void getAllReservations(){
        List<Reservation> reservations = List.of(
            Reservation.builder()
            .id(0L)
            .date(LocalDate.of(2023, 1, 1))
            .time(LocalTime.of(10, 0))
            .build(),

            Reservation.builder()
            .id(1L)
            .date(LocalDate.of(2026, 1, 1))
            .time(LocalTime.of(12, 0))
            .build()
        );

        when(reservationRepository.findAll()).thenReturn(reservations);

        List<ReservationResponse> reservationResponses = reservationServiceImpl.getAllReservations();

        assertThat(reservationResponses).hasSize(2);

        assertThat(reservationResponses.get(0).id()).isEqualTo(0L);
        assertThat(reservationResponses.get(0).date()).isEqualTo(LocalDate.of(2023, 1, 1));
        assertThat(reservationResponses.get(0).time()).isEqualTo(LocalTime.of(10, 0));

        assertThat(reservationResponses.get(1).id()).isEqualTo(1L);
        assertThat(reservationResponses.get(1).date()).isEqualTo(LocalDate.of(2026, 1, 1));
        assertThat(reservationResponses.get(1).time()).isEqualTo(LocalTime.of(12, 0));

        verify(reservationRepository).findAll();
    }

    @Test 
    void getAllReservationsEmptyTest(){
        when(reservationRepository.findAll()).thenReturn(List.of());

        List<ReservationResponse> reservationResponses = reservationServiceImpl.getAllReservations();

        assertThat(reservationResponses).isEmpty();

        verify(reservationRepository).findAll();
    }

    @Test 
    void getReservationById(){
        Reservation reservation = new Reservation(
            1L,
            LocalDate.of(2026, 1, 2),
            LocalTime.of(12, 0, 0),
            Status.PENDING,
            null,
            null
        );

        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));

        ReservationResponse reservationResponse = reservationServiceImpl.getReservationById(1L);

        assertThat(reservationResponse.id()).isEqualTo(1L);
        assertThat(reservationResponse.date()).isEqualTo(LocalDate.of(2026, 1, 2));
        assertThat(reservationResponse.time()).isEqualTo(LocalTime.of(12, 0, 0));
        assertThat(reservationResponse.status()).isEqualTo(Status.PENDING);

        verify(reservationRepository).findById(1L);
    }

    @Test 
    void getReservationByIdNotFoundTest(){
        when(reservationRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> reservationServiceImpl.getReservationById(99L))
            .isInstanceOf(ResourceNotFoundException.class)
            .hasMessage("Reservation not found with id: 99");
    }

    @Test 
    void getAvailableReservationsByDate(){
        List<Reservation> reservations = List.of(
            Reservation.builder()
            .id(0L)
            .date(LocalDate.of(2023, 1, 1))
            .time(LocalTime.of(10, 0))
            .build(),

            Reservation.builder()
            .id(1L)
            .date(LocalDate.of(2023, 1, 1))
            .time(LocalTime.of(12, 0))
            .build()
        );

        when(reservationRepository.findByDate(LocalDate.of(2023, 1, 1))).thenReturn(reservations);

        List<ReservationResponse> reservationResponses = reservationServiceImpl.getAvailableReservationsByDate(LocalDate.of(2023, 1, 1));

        assertThat(reservationResponses).hasSize(2);

        assertThat(reservationResponses.get(0).id()).isEqualTo(0L);
        assertThat(reservationResponses.get(0).date()).isEqualTo(LocalDate.of(2023, 1, 1));
        assertThat(reservationResponses.get(0).time()).isEqualTo(LocalTime.of(10, 0));

        assertThat(reservationResponses.get(1).id()).isEqualTo(1L);
        assertThat(reservationResponses.get(1).date()).isEqualTo(LocalDate.of(2023, 1, 1));
        assertThat(reservationResponses.get(1).time()).isEqualTo(LocalTime.of(12, 0));

        verify(reservationRepository).findByDate(LocalDate.of(2023, 1, 1));
    }

    @Test 
    void getAvailableReservationsByDateEmptyTest(){
        when(reservationRepository.findByDate(LocalDate.of(2023, 1, 1))).thenReturn(List.of());

        List<ReservationResponse> reservationResponses = reservationServiceImpl.getAvailableReservationsByDate(LocalDate.of(2023, 1, 1));

        assertThat(reservationResponses).isEmpty();

        verify(reservationRepository).findByDate(LocalDate.of(2023, 1, 1));
    }

    @Test
    void createReservation(){
        ReservationRequest reservationRequest = new ReservationRequest(
            LocalDate.of(2026, 12, 3),
            LocalTime.of(11, 20, 0)
        );

        when(reservationRepository.save(any(Reservation.class))).thenAnswer(invocation -> {
        Reservation reservation = invocation.getArgument(0);
        reservation.setId(1L);
        return reservation;
        });

        ReservationResponse reservationResponse = reservationServiceImpl.createReservation(reservationRequest);

        assertThat(reservationResponse.id()).isEqualTo(1L);
        assertThat(reservationResponse.date()).isEqualTo(LocalDate.of(2026, 12, 3));
        assertThat(reservationResponse.time()).isEqualTo(LocalTime.of(11, 20, 0));

        ArgumentCaptor<Reservation> captor = ArgumentCaptor.forClass(Reservation.class);
        verify(reservationRepository).save(captor.capture());

        assertThat(captor.getValue().getDate()).isEqualTo(LocalDate.of(2026, 12, 3));
        assertThat(captor.getValue().getTime()).isEqualTo(LocalTime.of(11, 20, 0));
    }

    @Test 
    void updatedReservation(){
        ReservationRequest reservationRequest = new ReservationRequest(
            LocalDate.of(2026, 12, 3),
            LocalTime.of(11, 20, 0)
        );

        Reservation reservation = Reservation.builder()
            .id(1L)
            .date(LocalDate.of(2023, 1, 1))
            .time(LocalTime.of(10, 0))
            .build();

        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));

        when(reservationRepository.save(any(Reservation.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        ReservationResponse response = reservationServiceImpl.updateReservation(1L, reservationRequest);

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.date()).isEqualTo(LocalDate.of(2026, 12, 3));
        assertThat(response.time()).isEqualTo(LocalTime.of(11, 20, 0));

        verify(reservationRepository).findById(1L);
        verify(reservationRepository).save(reservation);
    }

    @Test 
    void updateReservationNotFoundTest(){
        ReservationRequest reservationRequest = new ReservationRequest(
            LocalDate.of(2026, 12, 3),
            LocalTime.of(11, 20, 0)
        );

        when(reservationRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> reservationServiceImpl.updateReservation(99L, reservationRequest))
            .isInstanceOf(ResourceNotFoundException.class)
            .hasMessage("Reservation not found with id: 99");
    }

    @Test 
    void deleteReservation(){
        Reservation reservation = Reservation.builder()
            .id(1L)
            .date(LocalDate.of(2023, 1, 1))
            .time(LocalTime.of(10, 0))
            .build();
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));

        reservationServiceImpl.deleteReservation(1L);

        verify(reservationRepository).findById(1L);
        verify(reservationRepository).delete(reservation);
    }

    @Test 
    void deleteReservationNotFoundTest(){
        when(reservationRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> reservationServiceImpl.deleteReservation(99L))
            .isInstanceOf(ResourceNotFoundException.class)
            .hasMessage("Reservation not found with id: 99");

        verify(reservationRepository).findById(99L);
        verify(reservationRepository, never()).delete(any(Reservation.class));
    }
}
