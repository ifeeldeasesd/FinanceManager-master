package finance.service;

import finance.model.User;
import finance.storage.FileStorage;
import java.util.HashMap;
import java.util.Map;

public class AuthService {
    private Map<String, User> users;
    private User currentUser;
    private FileStorage fileStorage;

    public AuthService() {
        this.users = new HashMap<>();
        this.fileStorage = new FileStorage();
        // Добавляем тестового пользователя
        users.put("test", new User("test", "test"));
    }

    public boolean login(String login, String password) {
        User user = users.get(login);
        if (user != null && user.checkPassword(password)) {
            this.currentUser = user;
            fileStorage.loadUserData(currentUser);
            return true;
        }
        return false;
    }

    public boolean register(String login, String password) {
        if (users.containsKey(login)) {
            return false;
        }
        users.put(login, new User(login, password));
        return true;
    }

    public void logout() {
        if (currentUser != null) {
            fileStorage.saveUserData(currentUser);
            currentUser = null;
        }
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public boolean isAuthenticated() {
        return currentUser != null;
    }
}