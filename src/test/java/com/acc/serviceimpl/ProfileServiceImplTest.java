package com.acc.serviceimpl;

import com.acc.dto.AddressDTO;
import com.acc.dto.ProfileDTO;
import com.acc.entity.Address;
import com.acc.entity.Customer;
import com.acc.entity.Profile;
import com.acc.exception.ResourceNotFoundException;
import com.acc.repository.CustomerRepository;
import com.acc.repository.ProfileRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProfileServiceImplTest {

    @Mock
    private ProfileRepository profileRepository;

    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private ProfileServiceImpl profileService;

    private Customer customer;
    private Profile profile;
    private ProfileDTO profileDTO;
    private AddressDTO addressDTO;

    @BeforeEach
    void setUp() {
        customer = new Customer();
        customer.setId(101L);

        addressDTO = new AddressDTO();
        addressDTO.setStreet("123 Main St");
        addressDTO.setCity("New York");
        addressDTO.setState("NY");
        addressDTO.setCountry("USA");
        addressDTO.setZipCode("10001");
        addressDTO.setType("HOME");
        addressDTO.setActive(true);

        profileDTO = new ProfileDTO();
        profileDTO.setCustomerId(101L);
        profileDTO.setFirstName("John");
        profileDTO.setLastName("Doe");
        profileDTO.setEmail("john.doe@example.com");
        profileDTO.setAddresses(List.of(addressDTO));

        profile = new Profile();
        profile.setId(1L);
        profile.setFirstName("John");
        profile.setAddresses(new ArrayList<>());
    }

    // --- Save Profile Scenarios ---

    @Test
    @DisplayName("Should save profile successfully when customer has no existing profile")
    void saveProfile_Success() {
        when(customerRepository.findById(101L)).thenReturn(Optional.of(customer));
        when(profileRepository.save(any(Profile.class))).thenReturn(profile);

        ProfileDTO saved = profileService.saveProfile(profileDTO);

        assertNotNull(saved);
        verify(customerRepository).save(customer);
        verify(profileRepository).save(any(Profile.class));
    }

    @Test
    @DisplayName("Should throw IllegalArgumentException when customerId is missing")
    void saveProfile_MissingCustomerId() {
        profileDTO.setCustomerId(null);
        assertThrows(IllegalArgumentException.class, () -> profileService.saveProfile(profileDTO));
    }

    @Test
    @DisplayName("Should throw IllegalStateException when customer already has a profile")
    void saveProfile_DuplicateProfile() {
        customer.setProfile(new Profile()); // Simulate existing profile
        when(customerRepository.findById(101L)).thenReturn(Optional.of(customer));

        assertThrows(IllegalStateException.class, () -> profileService.saveProfile(profileDTO));
    }

    // --- Update Profile Scenarios ---

    @Test
    @DisplayName("Should update profile and existing addresses")
    void updateProfile_UpdateExistingAddress() {
        Address existingAddress = new Address();
        existingAddress.setId(50L);
        profile.setAddresses(List.of(existingAddress));

        addressDTO.setId(50L); // DTO matches existing ID
        profileDTO.setAddresses(List.of(addressDTO));

        when(profileRepository.findById(1L)).thenReturn(Optional.of(profile));
        when(profileRepository.save(any(Profile.class))).thenReturn(profile);

        ProfileDTO result = profileService.updateProfile(1L, profileDTO);

        assertNotNull(result);
        verify(profileRepository).save(profile);
        // Verify address was updated (logic check)
        assertEquals("New York", existingAddress.getCity());
    }

    @Test
    @DisplayName("Should add new address during update if ID is new and valid")
    void updateProfile_AddNewAddress() {
        profile.setAddresses(new ArrayList<>()); // Empty existing addresses
        when(profileRepository.findById(1L)).thenReturn(Optional.of(profile));
        when(profileRepository.save(any(Profile.class))).thenReturn(profile);

        profileService.updateProfile(1L, profileDTO);

        verify(profileRepository).save(argThat(p -> p.getAddresses().size() == 1));
    }

    // --- Fetch & Delete Scenarios ---

    @Test
    @DisplayName("Should fetch profile by ID")
    void getProfileById_Success() {
        when(profileRepository.findById(1L)).thenReturn(Optional.of(profile));
        ProfileDTO result = profileService.getProfileById(1L);
        assertNotNull(result);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException for invalid ID")
    void getProfileById_NotFound() {
        when(profileRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> profileService.getProfileById(1L));
    }

    @Test
    @DisplayName("Should delete profile successfully")
    void deleteProfile_Success() {
        when(profileRepository.findById(1L)).thenReturn(Optional.of(profile));
        profileService.deleteProfile(1L);
        verify(profileRepository).delete(profile);
    }

    @Test
    @DisplayName("Should skip invalid addresses (Validation Logic)")
    void saveProfile_SkipInvalidAddress() {
        addressDTO.setStreet(null); // Make address invalid
        profileDTO.setAddresses(List.of(addressDTO));

        when(customerRepository.findById(101L)).thenReturn(Optional.of(customer));
        when(profileRepository.save(any(Profile.class))).thenReturn(profile);

        profileService.saveProfile(profileDTO);

        // Verify save was called but with 0 addresses added due to validation
        verify(profileRepository).save(argThat(p -> p.getAddresses().isEmpty()));
    }
}