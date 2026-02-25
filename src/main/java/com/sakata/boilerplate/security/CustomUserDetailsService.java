package com.sakata.boilerplate.security;

import lombok.RequiredArgsConstructor;

import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

import com.sakata.boilerplate.repository.UserRepository;
import com.sakata.boilerplate.models.User;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

        /**
         * Authorities = ROLE_xxx + permissions (e.g. user:read)
         * ["ROLE_ADMIN", "user:read", "user:write"].
         */
        var authorities = user.getRoles().stream()
                .flatMap(role -> Stream.concat(
                        Stream.of(new SimpleGrantedAuthority("ROLE_" + role.getName())),
                        role.getPermissions().stream()
                                .map(p -> new SimpleGrantedAuthority(p.getName()))))
                .collect(Collectors.toSet());

        return org.springframework.security.core.userdetails.User
                .withUsername(user.getUsername())
                .password(user.getPassword()) // Mật khẩu đã mã hóa từ DB
                .authorities(authorities) // Danh sách quyền vừa tạo ở trên
                .disabled(!user.isEnabled()) // Kiểm tra user có bị vô hiệu hóa không
                .build();
    }
}
