package com.iaforge.IAForger.model;
import org.bouncycastle.crypto.generators.Argon2BytesGenerator;
import org.bouncycastle.crypto.params.Argon2Parameters;
import java.security.SecureRandom;
import java.util.Base64;

public class PasswordUtils {

    private static final int SALT_LENGTH_BYTES = 16; // 16 bytes = 128 bits
    private static final int HASH_LENGTH_BYTES = 32; // 32 bytes = 256 bits

    // Parâmetros do Argon2 - ajuste conforme necessário e teste no seu servidor
    private static final int ITERATIONS = 2; // Custo de tempo
    private static final int MEMORY_COST_KIB = 19 * 1024; // 19 MiB (OWASP recommendation)
    private static final int PARALLELISM = 1; // Número de threads

    // Gera um salt aleatório seguro
    public static byte[] generateSalt() {
        SecureRandom random = new SecureRandom();
        byte[] salt = new byte[SALT_LENGTH_BYTES];
        random.nextBytes(salt);
        return salt;
    }

    // Gera o hash da senha usando Argon2id
    public static String hashPassword(String password, byte[] salt) {
        Argon2Parameters.Builder builder = new Argon2Parameters.Builder(Argon2Parameters.ARGON2_id)
                .withVersion(Argon2Parameters.ARGON2_VERSION_13) // Argon2 v1.3
                .withIterations(ITERATIONS)
                .withMemoryAsKB(MEMORY_COST_KIB)
                .withParallelism(PARALLELISM)
                .withSalt(salt);

        Argon2BytesGenerator generator = new Argon2BytesGenerator();
        generator.init(builder.build());

        byte[] hash = new byte[HASH_LENGTH_BYTES];
        generator.generateBytes(password.toCharArray(), hash);

        return Base64.getEncoder().encodeToString(hash); // Armazene o hash como Base64 string
    }

    private PasswordUtils() {}
}