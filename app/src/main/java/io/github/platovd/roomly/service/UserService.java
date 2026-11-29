package io.github.platovd.roomly.service;

import io.github.PlatovD.svarog.annotation.AutoCreate;
import io.github.PlatovD.svarog.annotation.AutoInject;
import io.github.platovd.roomly.domain.exception.NotFoundException;
import io.github.platovd.roomly.domain.exception.ValidationException;
import io.github.platovd.roomly.domain.model.User;
import io.github.platovd.roomly.orm.query.Operator;
import io.github.platovd.roomly.orm.query.QueryCriteria;
import io.github.platovd.roomly.repository.UserRepository;
import io.github.platovd.roomly.service.validator.UserValidator;

import java.util.List;
import java.util.UUID;

@AutoCreate
public class UserService {

    @AutoInject
    private UserRepository userRepository;

    @AutoInject
    private UserValidator userValidator;

    public User create(String fullName, String email, String department) {
        userValidator.validate(fullName, email, department);
        boolean emailExists = !userRepository.findBy(
                QueryCriteria.where("email", Operator.EQ, email.trim())
        ).isEmpty();
        if (emailExists) {
            throw new ValidationException("User with email '" + email + "' already exists");
        }

        User user = new User(null, fullName.trim(), email.trim(), department);
        return userRepository.save(user);
    }

    public User getById(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("User with id=" + id + " not found"));
    }

    public List<User> getAll() {
        return userRepository.findAll();
    }

    public User update(UUID id, String fullName, String email, String department) {
        userValidator.validate(fullName, email, department);
        User existing = getById(id);
        existing.setFullName(fullName.trim());
        existing.setEmail(email.trim());
        existing.setDepartment(department);
        return userRepository.save(existing);
    }

    public void delete(UUID id) {
        if (!userRepository.deleteById(id)) {
            throw new NotFoundException("User with id=" + id + " not found");
        }
    }
}
