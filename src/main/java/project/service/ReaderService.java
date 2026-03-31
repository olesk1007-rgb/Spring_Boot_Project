package project.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import project.model.Reader;
import project.repository.ReaderRepository;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
@Transactional
public class ReaderService {

    private final ReaderRepository readerRepository;

    public Reader login(String email, String password) {
        Reader reader = readerRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Читача з таким email не знайдено"));
        if (!reader.getPassword().equals(password)) {
            throw new RuntimeException("Невірний пароль");
        }
        return reader;
    }

    public Reader register(String email, String password, String username) {
        if (readerRepository.findByEmail(email).isPresent()) {
            throw new RuntimeException("Користувач з таким email вже існує");
        }
        if (readerRepository.findByUsername(username).isPresent()) {
            throw new RuntimeException("Нікнейм вже зайнятий");
        }
        Reader reader = new Reader();
        reader.setEmail(email);
        reader.setPassword(password);
        reader.setUsername(username);
        reader.setReadingPoints(1500);
        reader.setRegisteredAt(LocalDate.now());
        return readerRepository.save(reader);
    }

    public Reader findByEmail(String email) {
        return readerRepository.findByEmail(email).orElse(null);
    }
}
