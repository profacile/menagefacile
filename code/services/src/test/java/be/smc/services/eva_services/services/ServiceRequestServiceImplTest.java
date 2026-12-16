package be.smc.services.eva_services.services;

import be.smc.services.eva_services.domain.enums.ServiceRequestStatus;
import be.smc.services.eva_services.domain.models.EvaClient;
import be.smc.services.eva_services.domain.models.EvaProvider;
import be.smc.services.eva_services.domain.models.ServiceRequest;
import be.smc.services.eva_services.domain.repositories.EvaClientRepository;
import be.smc.services.eva_services.domain.repositories.EvaProviderRepository;
import be.smc.services.eva_services.domain.repositories.ServiceRequestRepository;
import be.smc.services.eva_services.services.impl.ServiceRequestServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ServiceRequestServiceImplTest {

    @Mock
    private ServiceRequestRepository serviceRequestRepository;

    @Mock
    private EvaClientRepository clientRepository;

    @Mock
    private EvaProviderRepository providerRepository;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private ServiceRequestServiceImpl serviceRequestService;

    private EvaClient client;
    private EvaProvider provider;
    private ServiceRequest serviceRequest;

    @BeforeEach
    public void setup() {
        // Setup client
        client = new EvaClient();
        client.setUserId(1L);
        client.setServiceRequests(new ArrayList<>());
        
        // Setup provider
        provider = new EvaProvider();
        provider.setUserId(2L);
        
        // Setup service request
        serviceRequest = new ServiceRequest();
        serviceRequest.setId(1L);
        serviceRequest.setTitle("Test Service Request");
        serviceRequest.setDescription("Test Description");
        serviceRequest.setServiceType("Plumbing");
        serviceRequest.setLocation("Paris");
        serviceRequest.setStatus(ServiceRequestStatus.PENDING);
        serviceRequest.setClient(client);
        serviceRequest.setCreatedAt(LocalDateTime.now());
    }

    @Test
    public void whenCreateServiceRequest_thenSuccessful() {
        // given
        when(clientRepository.findById(1L)).thenReturn(Optional.of(client));
        when(serviceRequestRepository.save(any(ServiceRequest.class))).thenReturn(serviceRequest);
        
        // when
        ServiceRequest created = serviceRequestService.createServiceRequest(
                1L, 
                "Test Service Request", 
                "Test Description", 
                "Plumbing", 
                "Paris", 
                "Monday to Friday", 
                new HashMap<>()
        );
        
        // then
        assertThat(created).isNotNull();
        assertEquals("Test Service Request", created.getTitle());
        
        verify(clientRepository).findById(1L);
        verify(serviceRequestRepository).save(any(ServiceRequest.class));
        verify(clientRepository).save(client);
    }

    @Test
    public void whenGetServiceRequestById_thenReturnServiceRequest() {
        // given
        when(serviceRequestRepository.findById(1L)).thenReturn(Optional.of(serviceRequest));
        
        // when
        Optional<ServiceRequest> found = serviceRequestService.getServiceRequestById(1L);
        
        // then
        assertThat(found).isPresent();
        assertEquals(serviceRequest, found.get());
        
        verify(serviceRequestRepository).findById(1L);
    }

    @Test
    public void whenGetClientServiceRequests_thenReturnRequests() {
        // given
        List<ServiceRequest> requests = List.of(serviceRequest);
        when(serviceRequestRepository.findByClient_UserId(1L)).thenReturn(requests);
        
        // when
        List<ServiceRequest> found = serviceRequestService.getClientServiceRequests(1L);
        
        // then
        assertThat(found).hasSize(1);
        assertEquals(serviceRequest, found.get(0));
        
        verify(serviceRequestRepository).findByClient_UserId(1L);
    }

    @Test
    public void whenUpdateServiceRequestStatus_thenSuccessful() {
        // given
        serviceRequest.setStatus(ServiceRequestStatus.PENDING);
        when(serviceRequestRepository.findById(1L)).thenReturn(Optional.of(serviceRequest));
        when(serviceRequestRepository.save(any(ServiceRequest.class))).thenReturn(serviceRequest);
        
        // when
        ServiceRequest updated = serviceRequestService.updateServiceRequestStatus(1L, ServiceRequestStatus.OPEN);
        
        // then
        assertThat(updated).isNotNull();
        assertEquals(ServiceRequestStatus.OPEN, updated.getStatus());
        
        verify(serviceRequestRepository).findById(1L);
        verify(serviceRequestRepository).save(serviceRequest);
    }

    @Test
    public void whenUpdateServiceRequestStatusWithInvalidTransition_thenThrowException() {
        // given
        serviceRequest.setStatus(ServiceRequestStatus.COMPLETED);
        when(serviceRequestRepository.findById(1L)).thenReturn(Optional.of(serviceRequest));
        
        // when & then
        assertThrows(IllegalStateException.class, () -> {
            serviceRequestService.updateServiceRequestStatus(1L, ServiceRequestStatus.PENDING);
        });
        
        verify(serviceRequestRepository).findById(1L);
        verify(serviceRequestRepository, never()).save(any(ServiceRequest.class));
    }

    @Test
    public void whenAssignProviderToRequest_thenSuccessful() {
        // given
        serviceRequest.setStatus(ServiceRequestStatus.OPEN);
        when(serviceRequestRepository.findById(1L)).thenReturn(Optional.of(serviceRequest));
        when(providerRepository.findById(2L)).thenReturn(Optional.of(provider));
        when(serviceRequestRepository.save(any(ServiceRequest.class))).thenReturn(serviceRequest);
        
        // when
        ServiceRequest updated = serviceRequestService.assignProviderToRequest(1L, 2L);
        
        // then
        assertThat(updated).isNotNull();
        assertEquals(provider, updated.getSelectedProvider());
        assertEquals(ServiceRequestStatus.ASSIGNED, updated.getStatus());
        
        verify(serviceRequestRepository).findById(1L);
        verify(providerRepository).findById(2L);
        verify(serviceRequestRepository).save(serviceRequest);
    }

    @Test
    public void whenScheduleServiceRequest_thenSuccessful() {
        // given
        serviceRequest.setStatus(ServiceRequestStatus.ASSIGNED);
        serviceRequest.setSelectedProvider(provider);
        LocalDateTime scheduledDate = LocalDateTime.now().plusDays(1);
        
        when(serviceRequestRepository.findById(1L)).thenReturn(Optional.of(serviceRequest));
        when(serviceRequestRepository.save(any(ServiceRequest.class))).thenReturn(serviceRequest);
        
        // when
        ServiceRequest updated = serviceRequestService.scheduleServiceRequest(1L, scheduledDate);
        
        // then
        assertThat(updated).isNotNull();
        assertEquals(scheduledDate, updated.getScheduledDate());
        assertEquals(ServiceRequestStatus.SCHEDULED, updated.getStatus());
        
        verify(serviceRequestRepository).findById(1L);
        verify(serviceRequestRepository).save(serviceRequest);
        verify(notificationService).sendAppointmentReminderNotification(1L, 24);
    }

    @Test
    public void whenCompleteServiceRequest_thenSuccessful() {
        // given
        serviceRequest.setStatus(ServiceRequestStatus.SCHEDULED);
        
        when(serviceRequestRepository.findById(1L)).thenReturn(Optional.of(serviceRequest));
        when(serviceRequestRepository.save(any(ServiceRequest.class))).thenReturn(serviceRequest);
        
        // when
        ServiceRequest updated = serviceRequestService.completeServiceRequest(1L);
        
        // then
        assertThat(updated).isNotNull();
        assertEquals(ServiceRequestStatus.COMPLETED, updated.getStatus());
        assertThat(updated.getCompletedAt()).isNotNull();
        
        verify(serviceRequestRepository).findById(1L);
        verify(serviceRequestRepository).save(serviceRequest);
        verify(notificationService).sendReviewRequestNotification(1L);
    }

    @Test
    public void whenCancelServiceRequest_thenSuccessful() {
        // given
        serviceRequest.setStatus(ServiceRequestStatus.SCHEDULED);
        
        when(serviceRequestRepository.findById(1L)).thenReturn(Optional.of(serviceRequest));
        when(serviceRequestRepository.save(any(ServiceRequest.class))).thenReturn(serviceRequest);
        
        // when
        ServiceRequest updated = serviceRequestService.cancelServiceRequest(1L);
        
        // then
        assertThat(updated).isNotNull();
        assertEquals(ServiceRequestStatus.CANCELLED, updated.getStatus());
        
        verify(serviceRequestRepository).findById(1L);
        verify(serviceRequestRepository).save(serviceRequest);
    }

    @Test
    public void whenSearchServiceRequests_thenReturnMatchingRequests() {
        // given
        List<ServiceRequest> requests = List.of(serviceRequest);
        Page<ServiceRequest> page = new PageImpl<>(requests);
        Pageable pageable = Pageable.unpaged();
        
        when(serviceRequestRepository.searchServiceRequests(
                ServiceRequestStatus.PENDING, 
                "Plumbing", 
                "Paris", 
                pageable
        )).thenReturn(page);
        
        // when
        Page<ServiceRequest> found = serviceRequestService.searchServiceRequests(
                ServiceRequestStatus.PENDING,
                "Plumbing",
                "Paris",
                pageable
        );
        
        // then
        assertThat(found).isNotNull();
        assertThat(found.getContent()).hasSize(1);
        assertEquals(serviceRequest, found.getContent().get(0));
        
        verify(serviceRequestRepository).searchServiceRequests(
                ServiceRequestStatus.PENDING,
                "Plumbing",
                "Paris",
                pageable
        );
    }
}