package repository;

import entity.AccountStatus;
import entity.UserAccount;
import entity.UserRole;
import security.PasswordHasher;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Cài đặt lưu trữ tài khoản xuống tệp văn bản UTF-8 để minh họa cơ chế bền vững (Persistency).
 * Định dạng mỗi dòng: username|passwordHash|status|failedAttempts|role|assignedArea|fullName
 */
public class FileUserRepository implements IUserRepository {
    private final Path filePath;

    public FileUserRepository(Path filePath) {
        this.filePath = filePath;
    }

    @Override
    public UserAccount findByUsername(String username) {
        if (username == null) {
            return null;
        }
        Map<String, UserAccount> accounts = loadAll();
        return accounts.get(username);
    }

    @Override
    public void save(UserAccount account) {
        if (account == null) {
            throw new IllegalArgumentException("Tài khoản cần lưu không được null");
        }
        Map<String, UserAccount> accounts = loadAll();
        accounts.put(account.getUsername(), account);
        writeAll(accounts);
    }

    /**
     * Khởi tạo dữ liệu tài khoản mẫu nếu tệp lưu trữ chưa tồn tại hoặc rỗng.
     */
    public void seedDefaultUsersIfEmpty(PasswordHasher hasher) {
        Map<String, UserAccount> accounts = loadAll();
        if (!accounts.isEmpty()) {
            return;
        }
        accounts.put("admin", new UserAccount(
            "admin",
            hasher.hash("123456"),
            "Nguyễn Minh Quản (Quản lý)",
            AccountStatus.ACTIVE,
            0,
            UserRole.MANAGER,
            "Tất cả khu vực"
        ));
        accounts.put("phucvu1", new UserAccount(
            "phucvu1",
            hasher.hash("123456"),
            "Trần Thị Lan (Phục vụ)",
            AccountStatus.ACTIVE,
            0,
            UserRole.WAITER,
            "Khu A - Trong nhà & Khu B - Sân vườn"
        ));
        accounts.put("bep1", new UserAccount(
            "bep1",
            hasher.hash("123456"),
            "Lê Văn Hùng (Bếp / Quầy)",
            AccountStatus.ACTIVE,
            0,
            UserRole.KITCHEN_BAR,
            "Bếp & Quầy bia"
        ));
        accounts.put("thungan", new UserAccount(
            "thungan",
            hasher.hash("123456"),
            "Phạm Thu Hà (Thu ngân)",
            AccountStatus.ACTIVE,
            0,
            UserRole.CASHIER,
            "Quầy thu ngân"
        ));
        accounts.put("sinhvien", new UserAccount(
            "sinhvien",
            hasher.hash("Hust@2026"),
            "Nguyễn Văn An",
            AccountStatus.ACTIVE,
            0,
            UserRole.WAITER,
            "Tất cả khu vực"
        ));
        accounts.put("locked_user", new UserAccount(
            "locked_user",
            hasher.hash("123456"),
            "Tài khoản đang bị khóa",
            AccountStatus.LOCKED,
            3,
            UserRole.WAITER,
            "Khu A - Trong nhà"
        ));
        writeAll(accounts);
    }

    private Map<String, UserAccount> loadAll() {
        Map<String, UserAccount> accounts = new LinkedHashMap<>();
        if (!Files.exists(filePath)) {
            return accounts;
        }
        try {
            List<String> lines = Files.readAllLines(filePath, StandardCharsets.UTF_8);
            for (String line : lines) {
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                    continue;
                }
                String[] parts = trimmed.split("\\|", 7);
                if (parts.length == 5) {
                    accounts.put(parts[0], new UserAccount(
                        parts[0],
                        parts[1],
                        parts[4],
                        AccountStatus.valueOf(parts[2]),
                        Integer.parseInt(parts[3])
                    ));
                } else if (parts.length >= 7) {
                    accounts.put(parts[0], new UserAccount(
                        parts[0],
                        parts[1],
                        parts[6],
                        AccountStatus.valueOf(parts[2]),
                        Integer.parseInt(parts[3]),
                        UserRole.valueOf(parts[4]),
                        parts[5]
                    ));
                }
            }
            return accounts;
        } catch (IOException e) {
            throw new IllegalStateException("Lỗi đọc dữ liệu tài khoản từ " + filePath, e);
        }
    }

    private void writeAll(Map<String, UserAccount> accounts) {
        try {
            Path parent = filePath.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            List<String> lines = accounts.values().stream()
                .map(acc -> String.join("|",
                    acc.getUsername(),
                    acc.getPasswordHash(),
                    acc.getStatus().name(),
                    String.valueOf(acc.getFailedAttempts()),
                    acc.getRole().name(),
                    acc.getAssignedArea().replace("|", "/"),
                    acc.getFullName().replace("|", "/")
                ))
                .collect(Collectors.toList());
            Files.write(filePath, lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("Lỗi ghi dữ liệu tài khoản xuống " + filePath, e);
        }
    }
}
