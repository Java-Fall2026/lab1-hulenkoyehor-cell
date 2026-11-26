package ua.fitness.io;

import ua.fitness.model.Member;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class MemberLoader {

    public static List<Member> loadMembers(Path filePath) {
        List<Member> members = new ArrayList<>();
        try {
            List<String> lines = Files.readAllLines(filePath, StandardCharsets.UTF_8);
            for (int i = 1; i < lines.size(); i++) {
                String line = lines.get(i).trim();
                if (line.isEmpty()) {
                    continue;
                }
                String[] parts = line.split(",");
                if (parts.length >= 3) {
                    String taxId = parts[0].trim();
                    String fullName = parts[1].trim();
                    LocalDate birthDate = LocalDate.parse(parts[2].trim());
                    members.add(new Member(taxId, fullName, birthDate));
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Не вдалося прочитати CSV-файл: " + filePath, e);
        }
        return members;
    }
}