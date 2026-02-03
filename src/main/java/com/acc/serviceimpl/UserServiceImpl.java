package com.acc.serviceimpl;

import com.acc.dto.UserDTO;
import com.acc.entity.*;
import com.acc.repository.RoleRepository;
import com.acc.repository.UserRepository;
import com.acc.service.UserService;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Primary;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@Primary
public class UserServiceImpl implements UserService, UserDetailsService {

    private static final Logger log = LoggerFactory.getLogger(UserServiceImpl.class);
    private static final String ROLE_NOT_FOUND_MSG = "Role not found: ";
    private static final String USER_NOT_FOUND_MSG = "User not found with identifier: ";
    private static final String ROLE_CUSTOMER = "ROLE_CUSTOMER";

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(UserRepository userRepository,
                           RoleRepository roleRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    private String getFullRoleName(String roleName) {
        String upperRoleName = roleName.toUpperCase();
        return upperRoleName.startsWith("ROLE_") ? upperRoleName : "ROLE_" + upperRoleName;
    }

    @Override
    public UserDTO convertToDTO(User user) {
        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setEmail(user.getEmail());

        if (user.getRoles() != null) {
            dto.setRoles(user.getRoles().stream()
                    .map(Role::getName)
                    .collect(Collectors.toSet()));
        }
        return dto;
    }

    @Override
    @Transactional
    public UserDTO registerUser(UserDTO userDto) {
        if (userRepository.findByUsername(userDto.getUsername()).isPresent()) {
            throw new IllegalArgumentException("Username already exists: " + userDto.getUsername());
        }
        if (userRepository.findByEmail(userDto.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Email already registered: " + userDto.getEmail());
        }

        User user = createUserEntityFromDTO(userDto);
        User savedUser = userRepository.save(user);
        return convertToDTO(savedUser);
    }

    @Override
    public UserDTO createUser(UserDTO userDTO) {
        return registerUser(userDTO);
    }

    @Override
    public UserDTO getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with ID: " + id));
        return convertToDTO(user);
    }

    @Override
    public UserDTO getUserByUsername(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
        return convertToDTO(user);
    }

    @Override
    public List<UserDTO> getAllUsers() {
        return userRepository.findAll().stream()
                .map(this::convertToDTO)
                .toList();
    }

    @Override
    @Transactional
    public UserDTO updateUser(Long id, UserDTO userDTO) {
        User existingUser = userRepository.findById(id)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with ID: " + id));

        if (userDTO.getRoles() != null && !userDTO.getRoles().isEmpty()) {
            Set<Role> newRoles = userDTO.getRoles().stream()
                    .map(roleName -> roleRepository.findByName(getFullRoleName(roleName))
                            .orElseThrow(() -> new IllegalArgumentException(ROLE_NOT_FOUND_MSG + roleName)))
                    .collect(Collectors.toSet());
            existingUser.setRoles(newRoles);
        }

        return convertToDTO(userRepository.save(existingUser));
    }

    @Override
    @Transactional
    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }

    @Override
    public UserDetails loadUserByUsername(String identifier) throws UsernameNotFoundException {
        return userRepository.findByEmail(identifier)
                .map(u -> buildUserDetails(u.getEmail(), u.getPassword(), u.getRoles()))
                .or(() -> userRepository.findByUsernameWithRoles(identifier)
                        .map(u -> buildUserDetails(u.getUsername(), u.getPassword(), u.getRoles())))
                .orElseThrow(() -> new UsernameNotFoundException(USER_NOT_FOUND_MSG + identifier));
    }

    private UserDetails buildUserDetails(String username, String password, Set<Role> roles) {
        List<SimpleGrantedAuthority> authorities = roles.stream()
                .map(role -> new SimpleGrantedAuthority(role.getName()))
                .toList();

        return org.springframework.security.core.userdetails.User.builder()
                .username(username)
                .password(password)
                .authorities(authorities)
                .build();
    }

    @Override
    @Transactional
    public User save(UserDTO userDto) {
        return userRepository.save(createUserEntityFromDTO(userDto));
    }

    private User createUserEntityFromDTO(UserDTO userDto) {
        Set<Role> assignedRoles = resolveRoles(userDto.getRoles());

        User user;
        if (assignedRoles.stream().anyMatch(r -> r.getName().equals("ROLE_SUPER_ADMIN"))) {
            user = new SuperAdmin();
        } else if (assignedRoles.stream().anyMatch(r -> r.getName().equals("ROLE_ADMIN"))) {
            user = new Admin();
        } else {
            // Instantiate Customer
            Customer customer = new Customer();
            customer.setCustomerCode("CUST-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());

            // Initialize Profile
            Profile profile = new Profile();
            profile.setFirstName(userDto.getFirstName());
            profile.setLastName(userDto.getLastName());
            profile.setPhoneNumber(userDto.getPhoneNumber());
            profile.setEmail(userDto.getEmail());

            // Create Address entity matching your Address.java fields
            Address address = new Address();
            address.setStreet(userDto.getStreetAddress()); // Corrected from setStreetAddress
            address.setCity(userDto.getCity());
            address.setState(userDto.getState());
            address.setZipCode(userDto.getPostalCode());  // Corrected from setPostalCode
            address.setCountry(userDto.getCountry());
            address.setType("HOME");                       // Provided default for non-null field
            address.setActive(true);

            // Bi-directional link handled by your Profile.addAddress(address) helper
            profile.addAddress(address);

            // Link Profile to Customer
            customer.setProfile(profile);
            user = customer;
        }

        user.setUsername(userDto.getUsername());
        user.setEmail(userDto.getEmail());
        user.setPassword(passwordEncoder.encode(userDto.getPassword()));
        user.setRoles(assignedRoles);
        return user;
    }

    private Set<Role> resolveRoles(Set<String> roleNames) {
        if (roleNames == null || roleNames.isEmpty()) {
            return Set.of(roleRepository.findByName(ROLE_CUSTOMER)
                    .orElseThrow(() -> new IllegalArgumentException(ROLE_NOT_FOUND_MSG + ROLE_CUSTOMER)));
        }
        return roleNames.stream()
                .map(name -> roleRepository.findByName(getFullRoleName(name))
                        .orElseThrow(() -> new IllegalArgumentException(ROLE_NOT_FOUND_MSG + name)))
                .collect(Collectors.toSet());
    }

    @Override
    @Transactional
    public UserDTO updateUserRoles(String identifier, Set<String> newRoleNames) {
        User user = userRepository.findByEmail(identifier)
                .orElseGet(() -> userRepository.findByUsername(identifier)
                        .orElseThrow(() -> new UsernameNotFoundException(USER_NOT_FOUND_MSG + identifier)));

        if (user instanceof SuperAdmin) {
            log.error("Modify roles denied for PERMANENT Super Admin account: {}", identifier);
            throw new IllegalArgumentException("Cannot modify roles of a Permanent Super Admin.");
        }

        user.setRoles(resolveRoles(newRoleNames));
        return convertToDTO(userRepository.save(user));
    }
}