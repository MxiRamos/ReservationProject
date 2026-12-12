package com.system.reservation.service;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.system.reservation.dto.ServiceRequest;
import com.system.reservation.dto.ServiceResponse;
import com.system.reservation.exception.ResourceNotFoundException;
import com.system.reservation.model.Services;
import com.system.reservation.repository.ServiceRepository;
import com.system.reservation.service.impl.ServiceServiceImpl;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.assertj.core.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
public class ServicesImplTest {

    @Mock 
    private ServiceRepository serviceRepository;

    @InjectMocks 
    private ServiceServiceImpl serviceImpl;

    @Test 
    void getAllServicesTest(){
        // Test implementation for getting all services
        List<Services> services = List.of(
            Services.builder()
            .id(0L)
            .name("ServiceName")
            .description("ServiceDescription")
            .build(),

            Services.builder()
            .id(1L)
            .name("ServiceName2")
            .description("ServiceDescription2")
            .build()
        );

        when(serviceRepository.findAll()).thenReturn(services);

        List<ServiceResponse> serviceResponses = serviceImpl.getAllServices();

        assertThat(serviceResponses).hasSize(2);

        assertThat(serviceResponses.get(0).id()).isEqualTo(0L);
        assertThat(serviceResponses.get(0).name()).isEqualTo("ServiceName");
        assertThat(serviceResponses.get(0).description()).isEqualTo("ServiceDescription");

        assertThat(serviceResponses.get(1).id()).isEqualTo(1L);
        assertThat(serviceResponses.get(1).name()).isEqualTo("ServiceName2");
        assertThat(serviceResponses.get(1).description()).isEqualTo("ServiceDescription2");

        verify(serviceRepository).findAll();
    }

    @Test 
    void getAllTaskEmptyTest(){
        when(serviceRepository.findAll()).thenReturn(List.of());

        List<ServiceResponse> serviceResponses = serviceImpl.getAllServices();

        assertThat(serviceResponses).isEmpty();

        verify(serviceRepository).findAll();
    }

    @Test 
    void getServiceById(){
        Services service = new Services(
            1L,
            "ServiceName",
            "ServiceDescription"
        );

        when(serviceRepository.findById(1L)).thenReturn(Optional.of(service));

        ServiceResponse serviceResponse = serviceImpl.getServiceById(1L);

        assertThat(serviceResponse.id()).isEqualTo(1L);
        assertThat(serviceResponse.name()).isEqualTo("ServiceName");
        assertThat(serviceResponse.description()).isEqualTo("ServiceDescription");

        verify(serviceRepository).findById(1L);
    }

    @Test 
    void getServiceNotFoundTest(){
        when(serviceRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> serviceImpl.getServiceById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Service not found with id: 99");
    }


    @Test 
    void createService(){
        ServiceRequest serviceRequest = new ServiceRequest(
            "ServiceName",
            "ServiceDescription"
        );

        when(serviceRepository.save(any(Services.class))).thenAnswer(invocation -> {
            Services service = invocation.getArgument(0);
            service.setId(1L); // Simulate setting the ID after saving
            return service;
        });

        ServiceResponse serviceResponse = serviceImpl.createService(serviceRequest);

        assertThat(serviceResponse.id()).isEqualTo(1L);
        assertThat(serviceResponse.name()).isEqualTo("ServiceName");
        assertThat(serviceResponse.description()).isEqualTo("ServiceDescription");

        verify(serviceRepository).save(any(Services.class));

        assertThat(serviceResponse.name()).isEqualTo("ServiceName");
        assertThat(serviceResponse.description()).isEqualTo("ServiceDescription");
    }

    @Test
    void updateService(){
        ServiceRequest serviceRequest = new ServiceRequest(
            "UpdatedServiceName",
            "UpdatedServiceDescription"
        );

        Services existingService = new Services(
            1L,
            "OldServiceName",
            "OldServiceDescription"
        );

        when(serviceRepository.findById(1L)).thenReturn(Optional.of(existingService));
        when(serviceRepository.save(any(Services.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ServiceResponse serviceResponse = serviceImpl.updateService(1L, serviceRequest);

        assertThat(serviceResponse.id()).isEqualTo(1L);
        assertThat(serviceResponse.name()).isEqualTo("UpdatedServiceName");
        assertThat(serviceResponse.description()).isEqualTo("UpdatedServiceDescription");

        verify(serviceRepository).findById(1L);
        verify(serviceRepository).save(existingService);
    }

    @Test
    void updateServiceNotFoundTest(){
        ServiceRequest serviceRequest = new ServiceRequest(
            "UpdatedServiceName",
            "UpdatedServiceDescription"
        );

        when(serviceRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> serviceImpl.updateService(99L, serviceRequest))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Service not found with id: 99");
    }

    @Test
    void deleteService(){
        Services existingService = new Services(
            1L,
            "ServiceName",
            "ServiceDescription"
        );

        when(serviceRepository.findById(1L)).thenReturn(Optional.of(existingService));

        serviceImpl.deleteService(1L);

        verify(serviceRepository).findById(1L);
        verify(serviceRepository).delete(existingService);
    }

    @Test
    void deleteServiceNotFoundTest(){
        when(serviceRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> serviceImpl.deleteService(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Service not found with id: 99");
    }
    
}
