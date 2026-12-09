import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Scanner;

public class Main {

    // Общие для методов переменные со стандартными значениями
    static String[] titles;
    static double[] prices;
    static int pos_cnt = 0;
    static boolean isAdmin = false;

    static Path filepath = Path.of(System.getProperty("user.home"), "coffee_data", "base.txt");

    public static void main(String[] args) throws IOException {
        // ANSI-коды цветов
        final String RESET  = "\u001B[0m";
        final String BOLD   = "\u001B[1m";
        final String BROWN  = "\u001B[33m";
        final String GREEN  = "\u001B[32m";
        final String CYAN   = "\u001B[36m";

        String[] adminFunctional = {
                "Add product",
                "Drop Product",
                "Exit system menu"
        };

        readFile();
        Scanner sc = new Scanner(System.in);

        while (true) {
            // Вывод рамки меню
            System.out.println(BROWN + "╔════╦═══════════════════╦═══════════╗" + RESET);
            System.out.printf(BROWN + "║" + BOLD + " №  " + RESET + BROWN + "║" + BOLD + " %-17s " + RESET + BROWN + "║" + BOLD + " %-9s " + RESET + BROWN + "║%n" + RESET, "Напиток / Еда", "Цена");
            System.out.println(BROWN + "╠════╬═══════════════════╬═══════════╣" + RESET);

            if (pos_cnt == 0) {
                System.out.printf(BROWN + "║    ║ %-17s ║           ║%n" + RESET, "Меню пока пусто");
            } else {
                for (int i = 0; i < pos_cnt; i++) {
                    System.out.printf(
                            BROWN + "║" + RESET + " %-2d " +
                                    BROWN + "║" + RESET + " %-17s " +
                                    BROWN + "║" + GREEN + " %6.1f ₽  " +
                                    BROWN + "║%n" + RESET,
                            (i + 1), titles[i], prices[i]
                    );
                }
            }

            System.out.println(BROWN + "╚════╩═══════════════════╩═══════════╝" + RESET);

            // Если включён режим администратора — показываем панель управления
            if (isAdmin) {
                System.out.println(CYAN + "\n--- РЕЖИМ АДМИНИСТРАТОРА ---" + RESET);
                for (int i = 0; i < adminFunctional.length; i++) {
                    System.out.println((i + 1) + " - " + adminFunctional[i]);
                }
                System.out.print("Выберите действие: ");

                if (!sc.hasNextInt()) {
                    sc.nextLine();
                    System.out.println("Некорректный ввод. Введите номер действия.");
                    continue;
                }

                int adminChoice = sc.nextInt();
                sc.nextLine(); // Очищаем буфер от переноса строки

                if (adminChoice == 1) {
                    // Добавление товара
                    System.out.print("Введите название напитка/еды: ");
                    String newTitle = sc.nextLine().trim();

                    System.out.print("Введите цену: ");
                    if (!sc.hasNextDouble()) {
                        sc.nextLine();
                        System.out.println("Ошибка: цена должна быть числом!");
                        continue;
                    }
                    double newPrice = sc.nextDouble();
                    sc.nextLine(); // Очищаем буфер

                    if (newTitle.isEmpty() || newPrice <= 0) {
                        System.out.println("Ошибка: некорректное название или цена.");
                        continue;
                    }

                    addNewRow(newPrice, newTitle);
                    System.out.println(GREEN + "Позиция успешно добавлена!" + RESET);

                } else if (adminChoice == 2) {
                    // Удаление товара
                    if (pos_cnt == 0) {
                        System.out.println("Удалять нечего, меню пустое.");
                        continue;
                    }
                    System.out.print("Введите номер позиции из таблицы для удаления: ");
                    if (!sc.hasNextInt()) {
                        sc.nextLine();
                        System.out.println("Ошибка: введите число.");
                        continue;
                    }
                    int dropIndex = sc.nextInt() - 1;
                    sc.nextLine(); // Очищаем буфер

                    removeRow(dropIndex);
                    System.out.println(GREEN + "Операция удаления выполнена." + RESET);

                } else if (adminChoice == 3) {
                    // Выход из меню администратора
                    isAdmin = false;
                    System.out.println("Вы вышли из режима администратора.");
                } else {
                    System.out.println("Неизвестная команда администратора.");
                }
                continue; // Возвращаемся к отрисовке обновлённого меню
            }

            // Обычный режим покупателя
            System.out.print("\nВыберите номер позиции (или 0 для выхода): ");

            if (!sc.hasNextInt()) {
                sc.nextLine();
                System.out.println("Некорректный ввод. Введите номер позиции.");
                continue;
            }

            int rawInput = sc.nextInt();
            sc.nextLine(); // Очищаем буфер

            if (rawInput == 0) {
                System.out.println("До свидания!");
                break;
            }

            if (rawInput == 1111) {
                isAdmin = true;
                continue;
            }

            int choice = rawInput - 1;
            if (choice < 0 || choice >= pos_cnt) {
                System.out.println("Некорректный ввод. Такой позиции нет.");
                continue;
            }

            System.out.println("=".repeat(25));
            System.out.printf(BOLD + "Вы выбрали: %s%n" + RESET, titles[choice]);
            System.out.printf(BOLD + "К оплате: %6.1f ₽%n" + RESET, prices[choice]);
            System.out.println("=".repeat(25) + "\n");
        }
        sc.close();
    }

    public static void readFile() throws IOException {
        // Инициализируем массивы сразу, чтобы при пустом файле они не были null
        titles = new String[30];
        prices = new double[30];
        pos_cnt = 0;

        // Если папки и файла нет - создаём их
        Files.createDirectories(filepath.getParent());
        if (Files.notExists(filepath)) {
            Files.createFile(filepath);
            return;
        }

        // Чтение файла
        try (Scanner fileScanner = new Scanner(filepath)) {
            while (pos_cnt < 30 && fileScanner.hasNextDouble()) {
                prices[pos_cnt] = fileScanner.nextDouble();
                titles[pos_cnt] = fileScanner.nextLine().trim();
                pos_cnt++;
            }
        }
    }

    public static void addNewRow(double price, String title) throws IOException {
        if (pos_cnt >= 30) {
            System.err.println("Превышено количество добавлений.");
            return;
        }
        Files.writeString(filepath, price + " " + title + System.lineSeparator(),
                StandardOpenOption.CREATE,
                StandardOpenOption.APPEND);
        titles[pos_cnt] = title;
        prices[pos_cnt] = price;
        pos_cnt++;
    }

    public static void removeRow(int index) throws IOException {
        // Проверяем, что индекс существует
        if (index < 0 || index >= pos_cnt) {
            System.err.println("Неверный номер позиции.");
            return;
        }

        // Сдвигаем все элементы после удаляемого на 1 позицию влево
        for (int i = index; i < pos_cnt - 1; i++) {
            titles[i] = titles[i + 1];
            prices[i] = prices[i + 1];
        }

        // Уменьшаем счётчик и очищаем последний продублированный элемент
        pos_cnt--;
        titles[pos_cnt] = null;
        prices[pos_cnt] = 0.0;

        // Перезаписываем файл заново из актуальных массивов
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < pos_cnt; i++) {
            sb.append(prices[i]).append(" ").append(titles[i]).append(System.lineSeparator());
        }
        Files.writeString(filepath, sb.toString());
    }
}
