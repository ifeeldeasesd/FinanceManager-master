package finance.cli;

import finance.service.AuthService;
import finance.service.WalletService;
import finance.model.*;
import java.util.Scanner;
import java.util.List;
import java.util.Map;
import java.util.Arrays;

public class FinanceCLI {
    private AuthService authService;
    private WalletService walletService;
    private Scanner scanner;
    private boolean running;

    public FinanceCLI() {
        this.authService = new AuthService();
        this.walletService = new WalletService();
        this.scanner = new Scanner(System.in);
        this.running = true;
    }

    public void start() {
        System.out.println("=== Система управления личными финансами ===");

        while (running) {
            if (!authService.isAuthenticated()) {
                showAuthMenu();
            } else {
                showMainMenu();
            }
        }

        scanner.close();
        System.out.println("До свидания!");
    }

    private void showAuthMenu() {
        System.out.println("\n--- Авторизация ---");
        System.out.println("1. Вход");
        System.out.println("2. Регистрация");
        System.out.println("3. Выход");
        System.out.print("Выберите действие: ");

        String choice = scanner.nextLine();

        switch (choice) {
            case "1":
                login();
                break;
            case "2":
                register();
                break;
            case "3":
                running = false;
                break;
            default:
                System.out.println("Неверный выбор. Попробуйте снова.");
        }
    }

    private void login() {
        System.out.print("Логин: ");
        String login = scanner.nextLine();
        System.out.print("Пароль: ");
        String password = scanner.nextLine();

        if (authService.login(login, password)) {
            walletService.setCurrentUser(authService.getCurrentUser());
            System.out.println("Успешный вход! Добро пожаловать, " + login + "!");
        } else {
            System.out.println("Неверный логин или пароль!");
        }
    }

    private void register() {
        System.out.print("Логин: ");
        String login = scanner.nextLine();
        System.out.print("Пароль: ");
        String password = scanner.nextLine();

        if (authService.register(login, password)) {
            System.out.println("Регистрация успешна! Теперь вы можете войти.");
        } else {
            System.out.println("Пользователь с таким логином уже существует!");
        }
    }

    private void showMainMenu() {
        System.out.println("\n--- Главное меню ---");
        System.out.println("1. Добавить доход");
        System.out.println("2. Добавить расход");
        System.out.println("3. Установить бюджет");
        System.out.println("4. Показать статистику");
        System.out.println("5. Показать оповещения");
        System.out.println("6. Подсчет по категориям");
        System.out.println("7. Добавить категорию");
        System.out.println("8. Выход");
        System.out.print("Выберите действие: ");

        String choice = scanner.nextLine();

        switch (choice) {
            case "1":
                addIncome();
                break;
            case "2":
                addExpense();
                break;
            case "3":
                setBudget();
                break;
            case "4":
                showStatistics();
                break;
            case "5":
                showAlerts();
                break;
            case "6":
                calculateByCategories();
                break;
            case "7":
                addCategory();
                break;
            case "8":
                logout();
                break;
            default:
                System.out.println("Неверный выбор. Попробуйте снова.");
        }
    }

    private void addIncome() {
        try {
            System.out.print("Сумма дохода: ");
            double amount = Double.parseDouble(scanner.nextLine());
            System.out.print("Категория: ");
            String category = scanner.nextLine();
            System.out.print("Описание: ");
            String description = scanner.nextLine();

            walletService.addIncome(amount, category, description);
            System.out.println("Доход успешно добавлен!");
        } catch (NumberFormatException e) {
            System.out.println("Ошибка: неверный формат суммы!");
        } catch (Exception e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    private void addExpense() {
        try {
            System.out.print("Сумма расхода: ");
            double amount = Double.parseDouble(scanner.nextLine());
            System.out.print("Категория: ");
            String category = scanner.nextLine();
            System.out.print("Описание: ");
            String description = scanner.nextLine();

            walletService.addExpense(amount, category, description);
            System.out.println("Расход успешно добавлен!");
        } catch (NumberFormatException e) {
            System.out.println("Ошибка: неверный формат суммы!");
        } catch (Exception e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    private void setBudget() {
        try {
            System.out.print("Категория: ");
            String category = scanner.nextLine();
            System.out.print("Бюджет: ");
            double amount = Double.parseDouble(scanner.nextLine());

            walletService.setBudget(category, amount);
            System.out.println("Бюджет установлен!");
        } catch (NumberFormatException e) {
            System.out.println("Ошибка: неверный формат суммы!");
        } catch (Exception e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    private void showStatistics() {
        System.out.println("\n--- Статистика ---");
        System.out.printf("Общий доход: %,10.2f%n", walletService.getTotalIncome());
        System.out.printf("Общий расход: %,10.2f%n", walletService.getTotalExpense());
        System.out.printf("Баланс: %,10.2f%n",
                walletService.getTotalIncome() - walletService.getTotalExpense());

        System.out.println("\nДоходы по категориям:");
        Map<String, Double> incomeByCategory = walletService.getIncomeByCategory();
        for (Map.Entry<String, Double> entry : incomeByCategory.entrySet()) {
            System.out.printf("  %s: %,10.2f%n", entry.getKey(), entry.getValue());
        }

        System.out.println("\nРасходы по категориям:");
        Map<String, Double> expenseByCategory = walletService.getExpenseByCategory();
        for (Map.Entry<String, Double> entry : expenseByCategory.entrySet()) {
            System.out.printf("  %s: %,10.2f%n", entry.getKey(), entry.getValue());
        }

        System.out.println("\nБюджеты по категориям:");
        Map<String, Budget> budgets = authService.getCurrentUser().getWallet().getBudgets();
        for (Map.Entry<String, Budget> entry : budgets.entrySet()) {
            String category = entry.getKey();
            Budget budget = entry.getValue();
            double spent = expenseByCategory.getOrDefault(category, 0.0);
            double remaining = budget.getAmount() - spent;
            System.out.printf("  %s: Бюджет: %,10.2f, Потрачено: %,10.2f, Осталось: %,10.2f%n",
                    category, budget.getAmount(), spent, remaining);
        }
    }

    private void showAlerts() {
        List<String> alerts = walletService.checkBudgetAlerts();
        if (alerts.isEmpty()) {
            System.out.println("Оповещений нет.");
        } else {
            System.out.println("\n--- ОПОВЕЩЕНИЯ ---");
            for (String alert : alerts) {
                System.out.println("⚠ " + alert);
            }
        }
    }

    private void calculateByCategories() {
        try {
            System.out.print("Введите категории через запятую: ");
            String input = scanner.nextLine();
            List<String> categories = Arrays.asList(input.split(","));

            double total = walletService.calculateSpentByCategories(categories);
            System.out.printf("Общая сумма по выбранным категориям: %,10.2f%n", total);
        } catch (Exception e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    private void addCategory() {
        try {
            System.out.print("Название категории: ");
            String name = scanner.nextLine();
            System.out.print("Тип (1 - доход, 2 - расход): ");
            String typeChoice = scanner.nextLine();

            CategoryType type = typeChoice.equals("1") ? CategoryType.INCOME : CategoryType.EXPENSE;
            walletService.addCategory(name, type);
            System.out.println("Категория добавлена!");
        } catch (Exception e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    private void logout() {
        authService.logout();
        walletService.setCurrentUser(null);
        System.out.println("Вы вышли из системы.");
    }

    public static void main(String[] args) {
        FinanceCLI cli = new FinanceCLI();
        cli.start();
    }
}