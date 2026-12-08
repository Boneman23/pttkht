package repository;

import entity.UserAccount;

/**
 * Giao diện (<<Interface>>) truy xuất và lưu trữ thông tin tài khoản người dùng.
 */
public interface IUserRepository {
    UserAccount findByUsername(String username);

    void save(UserAccount account);
}
