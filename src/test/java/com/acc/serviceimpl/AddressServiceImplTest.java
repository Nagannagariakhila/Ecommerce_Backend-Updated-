package com.acc.serviceimpl;

import com.acc.dto.AddressDTO;
import com.acc.entity.Address;
import com.acc.entity.Customer;
import com.acc.entity.Profile;
import com.acc.exception.ResourceNotFoundException;
import com.acc.repository.AddressRepository;
import com.acc.repository.CustomerRepository;
import com.acc.repository.ProfileRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Address Service Unit Tests")
class AddressServiceImplTest {

    @Mock
    private AddressRepository addressRepository;
    @Mock
    private ProfileRepository profileRepository;
    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private AddressServiceImpl addressService;

    private Profile testProfile;
    private AddressDTO addressDTO;

    @BeforeEach
    void setUp() {
        testProfile = new Profile();
        testProfile.setId(10L);
        testProfile.setAddresses(new ArrayList<>());

        addressDTO = new AddressDTO();
        addressDTO.setId(1L);
        addressDTO.setProfileId(10L);
        addressDTO.setStreet("123 Tech Lane");
        addressDTO.setCity("Mumbai");
    }

    @Nested
    @DisplayName("Delete Operation Tests")
    class DeleteTests {

        @Test
        @DisplayName("Should successfully delete address")
        void deleteAddress_Success() {
            // Arrange
            Address address = new Address();
            address.setId(1L);

            // We use a mock for Profile here because your Service calls
            // address.getProfile().getId() AFTER the relationship is severed.
            // A mock Profile will return the ID even if the address link is gone.
            Profile mockProfile = mock(Profile.class);
            when(mockProfile.getId()).thenReturn(10L);

            address.setProfile(mockProfile);

            when(addressRepository.findById(1L)).thenReturn(Optional.of(address));

            // Act
            addressService.deleteAddress(1L);

            // Assert
            verify(addressRepository).delete(address);
            verify(mockProfile).removeAddress(address);
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException for invalid ID")
        void deleteAddress_NotFound() {
            when(addressRepository.findById(1L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> addressService.deleteAddress(1L))
                    .isInstanceOf(ResourceNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("Update Operation Tests")
    class UpdateTests {

        @Test
        @DisplayName("Should update address successfully")
        void updateAddress_Success() {
            Address existingAddress = new Address();
            existingAddress.setId(1L);
            existingAddress.setProfile(testProfile);

            when(addressRepository.findById(1L)).thenReturn(Optional.of(existingAddress));
            when(addressRepository.save(any(Address.class))).thenReturn(existingAddress);

            AddressDTO result = addressService.updateAddress(1L, addressDTO);

            assertThat(result.getId()).isEqualTo(1L);
            verify(addressRepository).save(any(Address.class));
        }
    }

    @Nested
    @DisplayName("Retrieval Tests")
    class RetrievalTests {

        @Test
        @DisplayName("Should fetch addresses by Customer ID")
        void getAddressesByCustomerId_Success() {
            Customer customer = new Customer();
            customer.setId(5L);
            customer.setProfile(testProfile);

            Address addr = new Address();
            addr.setId(1L);
            testProfile.addAddress(addr);

            when(customerRepository.findById(5L)).thenReturn(Optional.of(customer));

            List<AddressDTO> result = addressService.getAddressesByCustomerId(5L);

            assertThat(result).hasSize(1);
        }
    }
}