package ru.learningplatform.service;

import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.learningplatform.dto.UserDto.ProfileRequest;
import ru.learningplatform.dto.UserDto.ProfileResponse;
import ru.learningplatform.dto.UserDto.UserRequest;
import ru.learningplatform.dto.UserDto.UserResponse;
import ru.learningplatform.dto.UserDto.UserUpdateRequest;
import ru.learningplatform.entity.Profile;
import ru.learningplatform.entity.User;
import ru.learningplatform.repository.ProfileRepository;
import ru.learningplatform.repository.UserRepository;

@Service
@Transactional(readOnly = true)
public class UserService {
    private final UserRepository users;
    private final ProfileRepository profiles;

    public UserService(UserRepository users,
                       ProfileRepository profiles) {
        this.users = users;
        this.profiles = profiles;
    }

    @Transactional
    public UserResponse createUser(UserRequest input) {
        String email = input.email().toLowerCase(Locale.ROOT);
        if (users.existsByEmail(email)) {
            throw ApiException.conflict("Пользователь с таким email уже существует");
        }
        User user = new User(input.name().strip(), email, input.role());
        return UserResponse.from(users.save(user));
    }

    public List<UserResponse> users() {
        return users.findAll().stream().map(UserResponse::from).toList();
    }

    public UserResponse user(Long id) {
        return UserResponse.from(findUser(id));
    }

    @Transactional
    public UserResponse updateUser(Long id, UserUpdateRequest input) {
        User user = findUser(id);
        String email = input.email().toLowerCase(Locale.ROOT);
        if (!email.equals(user.getEmail()) && users.existsByEmail(email)) {
            throw ApiException.conflict("Пользователь с таким email уже существует");
        }
        user.update(input.name().strip(), email);
        return UserResponse.from(user);
    }

    @Transactional
    public void deleteUser(Long id) {
        User user = findUser(id);
        profiles.findByUserId(id).ifPresent(profiles::delete);
        users.delete(user);
    }

    @Transactional
    public ProfileResponse putProfile(Long id, ProfileRequest input) {
        User user = findUser(id);
        var profile = profiles.findByUserId(id);
        if (profile.isPresent()) {
            profile.get().update(input.bio());
            return ProfileResponse.from(profile.get());
        }
        return ProfileResponse.from(profiles.save(new Profile(user, input.bio())));
    }

    public ProfileResponse profile(Long id) {
        return ProfileResponse.from(findProfile(id));
    }

    @Transactional
    public void deleteProfile(Long id) {
        profiles.delete(findProfile(id));
    }

    private Profile findProfile(Long userId) {
        return profiles.findByUserId(userId).orElseThrow(() -> ApiException.notFound("Профиль не найден"));
    }

    private User findUser(Long id) {
        return users.findById(id).orElseThrow(() -> ApiException.notFound("Пользователь не найден"));
    }
}
