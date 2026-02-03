package com.acc.serviceimpl;

import com.acc.config.JwtUtil;
import com.acc.dto.*;
import com.acc.entity.*;
import com.acc.exception.ResourceNotFoundException;
import com.acc.repository.*;
import com.acc.service.CustomerService;
import com.acc.util.CustomerCodeGenerator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Set;

@Service
@Transactional
public class CustomerServiceImpl implements CustomerService {

    private static final Logger log = LoggerFactory.getLogger(CustomerServiceImpl.class);

    private static final String CUSTOMER_RESOURCE = "Customer";

    private final CustomerRepository customerRepository;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final ProfileRepository profileRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final CustomerCodeGenerator customerCodeGenerator;
    private final CustomerServiceImpl self;

    public CustomerServiceImpl(
            CustomerRepository customerRepository,
            UserRepository userRepository,
            RoleRepository roleRepository,
            ProfileRepository profileRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtUtil jwtUtil,
            CustomerCodeGenerator customerCodeGenerator,
            @Lazy CustomerServiceImpl self) {
        this.customerRepository = customerRepository;
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.profileRepository = profileRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
        this.customerCodeGenerator = customerCodeGenerator;
        this.self = self;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public Customer generateAndSaveCustomerCode(Customer customer) {
        if (log.isDebugEnabled()) {
            log.debug("Entering generateAndSaveCustomerCode method in a new transaction.");
        }

        Customer savedCustomer = customerRepository.save(customer);
        if (savedCustomer.getId() == null) {
            throw new IllegalStateException("Failed to generate customer ID during initial save.");
        }
        String customerCode = customerCodeGenerator.generateCode(savedCustomer.getId());
        savedCustomer.setCustomerCode(customerCode);
        return customerRepository.save(savedCustomer);
    }

    @Override
    public CustomerDTO saveCustomer(CustomerDTO customerDto) {
        UserDTO userDetails = customerDto.getUserDetails();
        if (userDetails == null) throw new IllegalArgumentException("User details required");

        validateUniqueUser(userDetails);

        Customer customer = new Customer();
        customer.setUsername(userDetails.getUsername());
        customer.setEmail(userDetails.getEmail());
        customer.setPassword(passwordEncoder.encode(userDetails.getPassword()));

        Role role = roleRepository.findByName("ROLE_CUSTOMER")
                .orElseThrow(() -> new ResourceNotFoundException("Role", "name", "ROLE_CUSTOMER"));
        customer.setRoles(Set.of(role));

        customer = self.generateAndSaveCustomerCode(customer);

        ProfileDTO profileDTO = customerDto.getProfileDetails();
        if (profileDTO != null) {
            mapProfileDetailsToEntity(profileDTO, customer);
        }

        return mapCustomerToDTO(customerRepository.save(customer));
    }

    private void validateUniqueUser(UserDTO userDetails) {
        if (userRepository.findByUsername(userDetails.getUsername()).isPresent()) {
            throw new IllegalArgumentException("Username already exists");
        }
        if (userRepository.findByEmail(userDetails.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Email already exists");
        }
    }

    private void mapProfileDetailsToEntity(ProfileDTO profileDTO, Customer customer) {
        Profile profile = new Profile();
        profile.setFirstName(profileDTO.getFirstName());
        profile.setLastName(profileDTO.getLastName());
        profile.setPhoneNumber(profileDTO.getPhoneNumber());
        profile.setEmail(profileDTO.getEmail() != null ? profileDTO.getEmail() : customer.getEmail());
        profile.setCustomer(customer);
        customer.setProfile(profile);

        if (profileDTO.getAddresses() != null) {
            profileDTO.getAddresses().forEach(aDto -> profile.addAddress(mapAddressToEntity(aDto)));
        }
    }

    @Override
    public AuthResponseDTO loginCustomer(UserDTO userDto) {
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(userDto.getEmail(), userDto.getPassword()));
        String token = jwtUtil.generateToken((UserDetails) auth.getPrincipal());
        return new AuthResponseDTO(token, "Customer login successful!");
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerDTO getCustomerById(Long id) {
        return customerRepository.findById(id)
                .map(this::mapCustomerToDTO)
                .orElseThrow(() -> new ResourceNotFoundException(CUSTOMER_RESOURCE, "Id", id));
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerDTO getCustomerByEmail(String email) {
        return customerRepository.findByEmail(email)
                .map(this::mapCustomerToDTO)
                .orElseThrow(() -> new ResourceNotFoundException(CUSTOMER_RESOURCE, "Email", email));
    }

    @Override
    @Transactional(readOnly = true)
    public List<CustomerDTO> getAllCustomers() {
        return customerRepository.findAll().stream()
                .map(this::mapCustomerToDTO)
                .toList();
    }

    @Override
    public CustomerDTO updateCustomer(Long id, CustomerDTO dto) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(CUSTOMER_RESOURCE, "Id", id));

        if (dto.getUserDetails() != null) {
            updateUserFields(customer, dto.getUserDetails());
        }

        if (dto.getProfileDetails() != null) {
            updateProfileFields(customer, dto.getProfileDetails());
        }

        return mapCustomerToDTO(customerRepository.save(customer));
    }

    private void updateUserFields(Customer customer, UserDTO u) {
        if (!customer.getUsername().equals(u.getUsername()) && userRepository.findByUsername(u.getUsername()).isPresent()) {
            throw new IllegalArgumentException("Username already exists: " + u.getUsername());
        }
        customer.setUsername(u.getUsername());
        customer.setEmail(u.getEmail());
    }

    private void updateProfileFields(Customer customer, ProfileDTO pDto) {
        Profile profile = customer.getProfile() == null ? new Profile() : customer.getProfile();
        profile.setCustomer(customer);
        customer.setProfile(profile);

        profile.setFirstName(pDto.getFirstName());
        profile.setLastName(pDto.getLastName());
        profile.setPhoneNumber(pDto.getPhoneNumber());
        profile.setEmail(pDto.getEmail() != null ? pDto.getEmail() : customer.getEmail());

        if (pDto.getAddresses() != null) {
            profile.setAddresses(pDto.getAddresses().stream().map(this::mapAddressToEntity).toList());
        }
        profileRepository.save(profile);
    }

    @Override
    public void deleteCustomer(Long id) {
        Customer c = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(CUSTOMER_RESOURCE, "Id", id));
        customerRepository.delete(c);
    }

    private CustomerDTO mapCustomerToDTO(Customer c) {
        CustomerDTO dto = new CustomerDTO();
        UserDTO u = new UserDTO();
        u.setId(c.getId());
        u.setUsername(c.getUsername());
        u.setEmail(c.getEmail());

        c.getRoles().stream().findFirst()
                .ifPresent(r -> u.addRole(r.getName()));

        dto.setUserDetails(u);
        dto.setCustomerCode(c.getCustomerCode());

        if (c.getProfile() != null) {
            dto.setProfileDetails(mapProfileToDTO(c.getProfile(), c.getId()));
        }
        return dto;
    }

    private ProfileDTO mapProfileToDTO(Profile profile, Long customerId) {
        ProfileDTO pdto = new ProfileDTO();
        pdto.setId(profile.getId());
        pdto.setFirstName(profile.getFirstName());
        pdto.setLastName(profile.getLastName());
        pdto.setPhoneNumber(profile.getPhoneNumber());
        pdto.setEmail(profile.getEmail());
        pdto.setCustomerId(customerId);

        if (profile.getAddresses() != null) {
            pdto.setAddresses(profile.getAddresses().stream().map(addr -> {
                AddressDTO adto = new AddressDTO();
                adto.setId(addr.getId());
                adto.setStreet(addr.getStreet());
                adto.setCity(addr.getCity());
                adto.setState(addr.getState());
                adto.setCountry(addr.getCountry());
                adto.setZipCode(addr.getZipCode());
                adto.setType(addr.getType());
                adto.setProfileId(profile.getId());
                return adto;
            }).toList());
        }
        return pdto;
    }

    private Address mapAddressToEntity(AddressDTO d) {
        Address a = new Address();
        a.setStreet(d.getStreet());
        a.setCity(d.getCity());
        a.setState(d.getState());
        a.setCountry(d.getCountry());
        a.setZipCode(d.getZipCode());
        a.setType(d.getType());
        return a;
    }

    @Override
    public List<CustomerDTO> searchCustomers(String query) {
        return Collections.emptyList();
    }
}