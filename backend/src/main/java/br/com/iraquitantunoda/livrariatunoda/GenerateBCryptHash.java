package br.com.iraquitantunoda.livrariatunoda;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.nio.CharBuffer;
import java.util.Arrays;

/** Utilitário local para gerar o verificador de uma nova senha administrativa. */
public final class GenerateBCryptHash {

    private GenerateBCryptHash() {
    }

    public static void main(String[] args) {
        var console = System.console();
        if (console == null || args.length != 0) {
            throw new IllegalStateException("Execute em terminal privado, sem argumentos.");
        }

        var password = console.readPassword("Nova senha administrativa: ");
        if (password == null) {
            return;
        }
        try {
            var confirmation = console.readPassword("Confirme a senha: ");
            try {
                if (CharBuffer.wrap(password).chars().allMatch(Character::isWhitespace) || !Arrays.equals(password, confirmation)) {
                    throw new IllegalArgumentException("Senha em branco ou confirmação diferente.");
                }
                var hash = new BCryptPasswordEncoder(12).encode(CharBuffer.wrap(password));
                console.printf("Verificador BCrypt para uso restrito%n%s%n", hash);
            } finally {
                if (confirmation != null) {
                    Arrays.fill(confirmation, '\0');
                }
            }
        } finally {
            Arrays.fill(password, '\0');
        }
    }
}
