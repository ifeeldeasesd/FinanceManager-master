package finance.storage;

import finance.model.Wallet;
import java.io.*;

public class FileStorage {
    private static final String DATA_DIR = "data/";

    public FileStorage() {
        new File(DATA_DIR).mkdirs();
    }

    public void saveUserData(finance.model.User user) {
        String filename = DATA_DIR + user.getLogin() + ".dat";
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filename))) {
            oos.writeObject(user.getWallet());
            System.out.println("Данные успешно сохранены для пользователя: " + user.getLogin());
        } catch (IOException e) {
            System.out.println("Ошибка при сохранении данных: " + e.getMessage());
        }
    }

    public void loadUserData(finance.model.User user) {
        String filename = DATA_DIR + user.getLogin() + ".dat";
        File file = new File(filename);
        if (!file.exists()) {
            System.out.println("Файл с данными не найден. Будет создан новый кошелек.");
            return;
        }

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(filename))) {
            Wallet wallet = (Wallet) ois.readObject();
            System.out.println("Данные успешно загружены для пользователя: " + user.getLogin());
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Ошибка при загрузке данных: " + e.getMessage());
        }
    }
}