package org.example.service;

import org.example.dao.UserDao;
import org.example.entity.User;
import org.mindrot.jbcrypt.BCrypt;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Optional;

public class AuthService {
    private final UserDao userDao;
    public AuthService(UserDao userDao){
        this.userDao = userDao;
    }


    public void register(String name, String email, String password, String confirmation) {
        String cleanName = name.strip();
        String cleanEmail = normalizeEmail(email);

        //перевіре чи емейл у формі something@something.something
        if (cleanName.isEmpty() || !cleanEmail.matches("\\S+@\\S+\\.\\S+")) {
            throw new IllegalArgumentException("Zadajte meno a platný e-mail.");
        }
        if (!password.equals(confirmation)) {
            throw new IllegalArgumentException("Heslá sa nezhodujú.");
        }
        if (cleanName.length() > 255 || cleanEmail.length() > 255) {
            throw new IllegalArgumentException("Meno a e-mail môžu mať najviac 255 znakov.");
        }
        if (password.length() < 8) {
            throw new IllegalArgumentException("Heslo musí mať aspoň 8 znakov.");
        }
        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException("Heslo môže mať najviac 72 bajtov.");
        }

        // jBCrypt API reference: https://github.com/jeremyh/jBCrypt#readme
        String passwordHash = BCrypt.hashpw(password, BCrypt.gensalt());
        userDao.createUser(cleanName, cleanEmail, passwordHash);
    }

    public Optional<User> login(String email, String password) {
        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            return Optional.empty();
        }

        return userDao.findByEmail(normalizeEmail(email))
                .filter(user -> BCrypt.checkpw(password, user.passwordHash()));
    }

    private String normalizeEmail(String email) {
        return email.strip().toLowerCase(Locale.ROOT);
    }
}


