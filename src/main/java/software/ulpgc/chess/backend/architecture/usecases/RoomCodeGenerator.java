package software.ulpgc.chess.backend.architecture.usecases;

import software.ulpgc.chess.backend.architecture.ports.out.RoomRepository;

import java.security.SecureRandom;

final class RoomCodeGenerator {

    private static final String CHARACTERS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    private RoomCodeGenerator() {
    }

    static String generate(RoomRepository repository) {
        String code;
        do {
            StringBuilder candidate = new StringBuilder(6);
            for (int i = 0; i < 6; i++) {
                candidate.append(CHARACTERS.charAt(RANDOM.nextInt(CHARACTERS.length())));
            }
            code = candidate.toString();
        } while (repository.findByCode(code).isPresent());
        return code;
    }
}